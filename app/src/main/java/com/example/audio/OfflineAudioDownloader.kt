package com.example.audio

import android.content.Context
import com.example.data.QuranReciter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

/**
 * Downloads Quran surah MP3 files privately into context.filesDir/offline_audio/
 * so no broad storage permissions are required and downloaded audio works
 * 100% offline in deserts, border crossings, and Android Auto.
 */
object OfflineAudioDownloader {

    private const val FOLDER_NAME = "offline_audio"
    private const val MIN_VALID_BYTES = 8_192L

    private fun audioDir(context: Context): File =
        File(context.filesDir, FOLDER_NAME).apply { if (!exists()) mkdirs() }

    fun surahFileName(reciter: QuranReciter, surahNumber: Int): String {
        val padded = surahNumber.toString().padStart(3, '0')
        return "quran_${reciter.id}_$padded.mp3"
    }

    fun localSurahFile(context: Context, reciter: QuranReciter, surahNumber: Int): File {
        return File(audioDir(context), surahFileName(reciter, surahNumber))
    }

    fun isSurahDownloaded(context: Context, reciter: QuranReciter, surahNumber: Int): Boolean {
        val file = localSurahFile(context, reciter, surahNumber)
        return file.exists() && file.length() >= MIN_VALID_BYTES
    }

    fun downloadedSurahIds(context: Context, reciter: QuranReciter): Set<Int> {
        val prefix = "quran_${reciter.id}_"
        return audioDir(context).listFiles()
            ?.filter { it.isFile && it.name.startsWith(prefix) && it.name.endsWith(".mp3") && it.length() >= MIN_VALID_BYTES }
            ?.mapNotNull { it.name.removePrefix(prefix).removeSuffix(".mp3").toIntOrNull() }
            ?.toSet()
            ?: emptySet()
    }

    fun deleteSurah(context: Context, reciter: QuranReciter, surahNumber: Int): Boolean {
        val file = localSurahFile(context, reciter, surahNumber)
        return if (file.exists()) file.delete() else false
    }

    fun totalOfflineSizeMb(context: Context): Double {
        val bytes = audioDir(context).listFiles()?.sumOf { if (it.isFile) it.length() else 0L } ?: 0L
        return bytes / (1024.0 * 1024.0)
    }

    suspend fun downloadSurah(
        context: Context,
        reciter: QuranReciter,
        surahNumber: Int,
        onProgress: (Float) -> Unit = {}
    ): Result<File> = withContext(Dispatchers.IO) {
        val target = localSurahFile(context, reciter, surahNumber)
        if (target.exists() && target.length() >= MIN_VALID_BYTES) {
            onProgress(1f)
            return@withContext Result.success(target)
        }
        val tmp = File(audioDir(context), "${target.name}.tmp")
        var conn: HttpURLConnection? = null
        try {
            val url = URL(reciter.surahUrl(surahNumber))
            conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 30_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "ArabanlaUmre/1.0")
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                return@withContext Result.failure(IllegalStateException("Sunucu hatası (HTTP $code)"))
            }
            val totalBytes = conn.contentLengthLong
            var downloaded = 0L
            conn.inputStream.use { input ->
                BufferedOutputStream(FileOutputStream(tmp), 16_384).use { output ->
                    val buffer = ByteArray(16_384)
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        if (totalBytes > 0L) {
                            onProgress((downloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f))
                        }
                    }
                    output.flush()
                }
            }
            if (downloaded < MIN_VALID_BYTES) {
                tmp.delete()
                return@withContext Result.failure(IllegalStateException("İndirilen ses dosyası eksik."))
            }
            if (target.exists()) target.delete()
            if (!tmp.renameTo(target)) {
                tmp.copyTo(target, overwrite = true)
                tmp.delete()
            }
            onProgress(1f)
            Result.success(target)
        } catch (e: Exception) {
            tmp.delete()
            Result.failure(e)
        } finally {
            conn?.disconnect()
        }
    }
}
