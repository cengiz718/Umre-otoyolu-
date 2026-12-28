package com.example.data

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class RemoteUpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val releaseNotes: String
)

sealed interface UpdateCheckResult {
    data class UpdateAvailable(val info: RemoteUpdateInfo) : UpdateCheckResult
    data class UpToDate(val currentVersionName: String, val currentVersionCode: Int) : UpdateCheckResult
    data class Error(val message: String) : UpdateCheckResult
}

/**
 * Handles safe sharing, APK link opening, and remote version.json checking.
 * In-place updates preserve user data automatically when the APK keeps the same
 * applicationId (com.aistudio.arabanlaumre.kqzpmx), same signing certificate,
 * and an incremented versionCode. Uses the system browser / Package Installer
 * so no sensitive REQUEST_INSTALL_PACKAGES permission is needed.
 */
object AppDistributionManager {

    fun currentVersionLabel(): String = "v${BuildConfig.VERSION_NAME} (Yapı ${BuildConfig.VERSION_CODE})"

    fun shareApp(context: Context, downloadUrl: String) {
        val safeUrl = downloadUrl.trim().ifBlank { LocalStorageManager.DEFAULT_APK_DOWNLOAD_URL }
        val shareText = buildString {
            appendLine("Arabanla Umre — Karayoluyla Umre Yolculuğu Rehberi")
            appendLine()
            appendLine("• Rota, sınır geçişi ve maliyet hesaplayıcı")
            appendLine("• Diyanet tarzı renkli Kur'an, 8 hafız, Vav & Diyanet canlı radyolar")
            appendLine("• Çevrimdışı ilahi indirme, canlı Arapça-Türkçe ses/kamera çevirisi")
            appendLine("• Park yeri bulma & güvenli grup konum takibi")
            appendLine()
            appendLine("İndirme & Güncelleme Bağlantısı:")
            append(safeUrl)
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Arabanla Umre Uygulaması")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        val chooser = Intent.createChooser(intent, "Arabanla Umre'yi Paylaş")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    fun copyDownloadLink(context: Context, downloadUrl: String): Boolean {
        return try {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("Arabanla Umre APK Linki", downloadUrl.trim()))
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openDownloadLink(context: Context, downloadUrl: String): Boolean {
        return try {
            val url = downloadUrl.trim().ifBlank { LocalStorageManager.DEFAULT_APK_DOWNLOAD_URL }
            val normalized = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(normalized)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Checks an optional remote JSON manifest formatted as:
     * { "versionCode": 2, "versionName": "1.1", "apkUrl": "https://...", "releaseNotes": "..." }
     */
    suspend fun checkForUpdate(updateJsonUrl: String): UpdateCheckResult = withContext(Dispatchers.IO) {
        val trimmed = updateJsonUrl.trim()
        if (trimmed.isBlank()) {
            return@withContext UpdateCheckResult.Error(
                "Otomatik sürüm kontrolü için aşağıya bir JSON güncelleme linki girin veya doğrudan APK İndirme Bağlantısını kullanın."
            )
        }
        if (!trimmed.startsWith("https://")) {
            return@withContext UpdateCheckResult.Error("Güvenlik için güncelleme linki https:// ile başlamalıdır.")
        }
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(trimmed).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 12_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "ArabanlaUmre/${BuildConfig.VERSION_NAME}")
            }
            if (conn.responseCode !in 200..299) {
                return@withContext UpdateCheckResult.Error("Güncelleme sunucusuna ulaşılamadı (HTTP ${conn.responseCode}).")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val remoteCode = json.optInt("versionCode", BuildConfig.VERSION_CODE)
            val remoteName = json.optString("versionName", BuildConfig.VERSION_NAME)
            val apkUrl = json.optString("apkUrl", LocalStorageManager.DEFAULT_APK_DOWNLOAD_URL)
            val notes = json.optString("releaseNotes", "Performans iyileştirmeleri ve güncel içerikler.")

            if (remoteCode > BuildConfig.VERSION_CODE) {
                UpdateCheckResult.UpdateAvailable(
                    RemoteUpdateInfo(
                        versionCode = remoteCode,
                        versionName = remoteName,
                        apkUrl = apkUrl,
                        releaseNotes = notes
                    )
                )
            } else {
                UpdateCheckResult.UpToDate(BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE)
            }
        } catch (e: Exception) {
            UpdateCheckResult.Error("Güncelleme kontrol edilemedi: ${e.localizedMessage ?: "Bağlantı hatası"}")
        } finally {
            conn?.disconnect()
        }
    }
}
