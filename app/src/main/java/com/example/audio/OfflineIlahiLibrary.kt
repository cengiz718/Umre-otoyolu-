package com.example.audio

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import java.io.File
import java.util.Locale

data class OfflineIlahiTrack(val id: String, val title: String, val file: File) {
    val mediaId: String get() = "offline_ilahi_$id"
    val sizeLabel: String get() = String.format(Locale.getDefault(), "%.1f MB", file.length() / (1024.0 * 1024.0))
}

object OfflineIlahiLibrary {
    private const val DIRECTORY = "offline_ilahiler"
    private val supportedExtensions = setOf("mp3", "m4a", "aac", "ogg", "wav", "flac")

    fun sanitizeDisplayName(name: String): String =
        name.substringBeforeLast('.', name)
            .replace(Regex("""[\\/:*?"<>|]"""), "_")
            .replace(Regex("\\s+"), " ")
            .trim().take(80).ifBlank { "İsimsiz İlahi" }

    private fun directory(context: Context) = File(context.filesDir, DIRECTORY).apply { mkdirs() }

    fun list(context: Context): List<OfflineIlahiTrack> =
        directory(context).listFiles()
            ?.filter { it.isFile && it.extension.lowercase(Locale.ROOT) in supportedExtensions && it.length() > 0L }
            ?.sortedBy { it.name.lowercase(Locale.ROOT) }
            ?.map { OfflineIlahiTrack(it.nameWithoutExtension, sanitizeDisplayName(it.name), it) }
            ?: emptyList()

    fun importFromUri(context: Context, uri: Uri): Result<OfflineIlahiTrack> = runCatching {
        val resolver = context.contentResolver
        val name = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null } ?: "ilahi.mp3"
        val extension = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
        require(extension in supportedExtensions) { "Desteklenmeyen ses biçimi." }
        val title = sanitizeDisplayName(name)
        val base = title.replace(Regex("[^\\p{L}\\p{N}_-]"), "_").ifBlank { "ilahi" }
        var target = File(directory(context), "$base.$extension")
        var suffix = 2
        while (target.exists()) target = File(directory(context), "$base-${suffix++}.$extension")
        val temp = File(directory(context), target.name + ".tmp")
        resolver.openInputStream(uri)?.use { input -> temp.outputStream().buffered().use { input.copyTo(it) } }
            ?: error("Dosya okunamadı.")
        require(temp.length() > 0L) { "Ses dosyası boş." }
        check(temp.renameTo(target)) { "Dosya kaydedilemedi." }
        OfflineIlahiTrack(target.nameWithoutExtension, title, target)
    }

    fun delete(context: Context, id: String): Boolean =
        directory(context).listFiles()?.firstOrNull { it.nameWithoutExtension == id }?.delete() ?: false

    fun toMediaItem(track: OfflineIlahiTrack, artworkUri: Uri): MediaItem =
        MediaItem.Builder().setMediaId(track.mediaId).setUri(Uri.fromFile(track.file))
            .setMediaMetadata(
                MediaMetadata.Builder().setTitle(track.title)
                    .setArtist("Telefondan eklenen çevrimdışı ilahi")
                    .setAlbumTitle("Çevrimdışı İlahiler").setArtworkUri(artworkUri)
                    .setIsBrowsable(false).setIsPlayable(true)
                    .setMediaType(MediaMetadata.MEDIA_TYPE_MUSIC).build()
            ).build()
}
