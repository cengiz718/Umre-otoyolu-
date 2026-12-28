package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.IlahiWavGenerator
import com.example.data.AppDistributionManager
import com.example.data.FormatUtils
import com.example.data.IlahiTrack
import com.example.data.LocalStorageManager
import com.example.data.OfflineCacheStatus
import com.example.data.QuranReciter
import com.example.data.SpiritualAudioCatalog
import com.example.data.UpdateCheckResult
import com.example.ui.components.GoldAccentCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.MetallicCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldBright
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlateText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SettingsScreen(
    themeModeId: String,
    aeropackEnabled: Boolean,
    smoothAnimations: Boolean,
    quranReciterId: String,
    quranFontSize: Int,
    quranCompletedCount: Int,
    offlineStatus: OfflineCacheStatus,
    isSyncingCache: Boolean,
    apkDownloadUrl: String = LocalStorageManager.DEFAULT_APK_DOWNLOAD_URL,
    updateCheckUrl: String = "",
    onSaveApkDownloadUrl: (String) -> Unit = {},
    onSaveUpdateCheckUrl: (String) -> Unit = {},
    onSelectTheme: (String) -> Unit,
    onToggleAeropack: (Boolean) -> Unit,
    onToggleSmoothAnimations: (Boolean) -> Unit,
    onSelectReciter: (String) -> Unit,
    onQuranFontSizeChange: (Int) -> Unit,
    onResetQuranProgress: () -> Unit,
    onToggleManualOffline: (Boolean) -> Unit,
    onRefreshOfflineCache: () -> Unit,
    onOpenTourPricing: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentTheme = AppThemeMode.fromId(themeModeId)

    var showResetDialog by remember { mutableStateOf(false) }
    var isCachingIlahi by remember { mutableStateOf(false) }
    var ilahiCacheStatus by remember { mutableStateOf<String?>(null) }
    var apkLinkInput by remember(apkDownloadUrl) { mutableStateOf(apkDownloadUrl) }
    var updateUrlInput by remember(updateCheckUrl) { mutableStateOf(updateCheckUrl) }
    var linkFeedback by remember { mutableStateOf<String?>(null) }
    var isCheckingUpdate by remember { mutableStateOf(false) }
    var updateResult by remember { mutableStateOf<UpdateCheckResult?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 6.dp) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Geri dön",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ayarlar & Temalar",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Görünüm, çevrimdışı paket, Kur'an & performans",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Theme Selection
            item {
                MetallicCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Palette, contentDescription = null, tint = GoldBright)
                        Spacer(modifier = Modifier.width(8.dp))
                        SectionHeader(title = "Uygulama Teması")
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppThemeMode.entries.forEach { mode ->
                            val selected = currentTheme == mode
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectTheme(mode.id) }
                                    .testTag("theme_${mode.id}"),
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) mode.swatchPrimary.copy(alpha = 0.16f) else MidnightNavy,
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) mode.swatchPrimary else NavyOutline
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(mode.swatchBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(mode.swatchPrimary)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = mode.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (selected) GoldBright else IvoryText,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = mode.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SlateText
                                        )
                                    }
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Seçili tema",
                                            tint = mode.swatchPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // AeroPack & Performance
            item {
                MetallicCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Speed, contentDescription = null, tint = GoldBright)
                        Spacer(modifier = Modifier.width(8.dp))
                        SectionHeader(title = "AeroPack & Performans")
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SettingsToggleRow(
                        title = "AeroPack Dinamik Hızlı Menü",
                        subtitle = "Ana sayfada aerodinamik simgeli hızlı erişim şeridini göster",
                        checked = aeropackEnabled,
                        onCheckedChange = onToggleAeropack,
                        testTag = "toggle_aeropack"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = NavyOutline.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(10.dp))
                    SettingsToggleRow(
                        title = "Akıcı Animasyonlar",
                        subtitle = "Eski cihazlarda kasma/donma olmaması için kapatabilirsiniz",
                        checked = smoothAnimations,
                        onCheckedChange = onToggleSmoothAnimations,
                        testTag = "toggle_smooth_animations"
                    )
                }
            }

            // Offline Pack & Cache
            item {
                MetallicCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CloudDownload, contentDescription = null, tint = EmeraldSuccess)
                        Spacer(modifier = Modifier.width(8.dp))
                        SectionHeader(title = "Çevrimdışı Paket & Önbellek")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "İnternetin çekmediği sınır ve çöl bölgelerinde rota, evrak, acil numaralar, kısa sureler ve ilahiler önbellekten çalışır.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateText
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Önbellek: ${offlineStatus.cacheSizeKb} KB • ${offlineStatus.cachedStopsCount} durak • ${offlineStatus.cachedDocsCount} evrak • Son: ${FormatUtils.formatDateTime(offlineStatus.lastSyncedMillis)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                        color = GoldBright
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SettingsToggleRow(
                        title = "Çevrimdışı Mod Önizleme",
                        subtitle = "Yola çıkmadan önce internet olmadan nasıl çalıştığını test edin",
                        checked = offlineStatus.manualOfflinePreview,
                        onCheckedChange = onToggleManualOffline,
                        testTag = "toggle_offline_preview"
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    GoldPrimaryButton(
                        text = if (isSyncingCache) "Güncelleniyor..." else "Çevrimdışı Rehber Paketini Yenile",
                        icon = Icons.Rounded.CloudDownload,
                        enabled = !isSyncingCache,
                        onClick = onRefreshOfflineCache,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "settings_refresh_cache"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    GoldPrimaryButton(
                        text = if (isCachingIlahi) "İlahiler Hazırlanıyor..." else "Tüm İlahileri Çevrimdışı Hazırla",
                        icon = Icons.Rounded.MusicNote,
                        enabled = !isCachingIlahi,
                        onClick = {
                            isCachingIlahi = true
                            ilahiCacheStatus = null
                            scope.launch {
                                withContext(Dispatchers.IO) {
                                    IlahiTrack.entries.forEach { t ->
                                        IlahiWavGenerator.getOrCreateWavFile(context, t)
                                    }
                                }
                                isCachingIlahi = false
                                ilahiCacheStatus = "3 makam ilahi (Hicaz, Uşşak, Rast) çevrimdışı ve Android Auto için hazır."
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "settings_precache_ilahi"
                    )
                    ilahiCacheStatus?.let {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = it, style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess)
                    }
                }
            }

            // Quran & Audio Preferences
            item {
                MetallicCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = GoldBright)
                        Spacer(modifier = Modifier.width(8.dp))
                        SectionHeader(title = "Kur'an Okuma & Takip Ayarları")
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Varsayılan Hafız", style = MaterialTheme.typography.labelMedium, color = SlateText)
                    Spacer(modifier = Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        QuranReciter.entries.forEach { reciter ->
                            val selected = quranReciterId == reciter.id
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onSelectReciter(reciter.id) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) MetallicGold.copy(alpha = 0.2f) else MidnightNavy,
                                border = BorderStroke(1.dp, if (selected) MetallicGold else NavyOutline)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${reciter.displayName} (${reciter.subtitle})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (selected) GoldBright else IvoryText,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (selected) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Arapça Yazı Boyutu", style = MaterialTheme.typography.bodySmall, color = SlateText)
                        Text(
                            "$quranFontSize sp",
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                            color = GoldBright
                        )
                    }
                    Slider(
                        value = quranFontSize.toFloat(),
                        onValueChange = { onQuranFontSizeChange(it.toInt()) },
                        valueRange = 20f..38f,
                        colors = SliderDefaults.colors(
                            thumbColor = MetallicGold,
                            activeTrackColor = MetallicGold,
                            inactiveTrackColor = NavyOutline
                        )
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tamamlanan sure: $quranCompletedCount / ${SpiritualAudioCatalog.quranSurahs.size}",
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldSuccess
                        )
                        TextButton(onClick = { showResetDialog = true }) {
                            Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = SlateText, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Sıfırla", color = SlateText)
                        }
                    }
                }
            }

            // Admin Tour Price Management Shortcut
            item {
                GoldAccentCard(onClick = onOpenTourPricing) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Payments, contentDescription = null, tint = GoldBright)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Admin Fiyat & Tur Yönetimi",
                                style = MaterialTheme.typography.titleSmall,
                                color = GoldBright,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Otomatik araştırılan tur fiyatlarını görüntüleyin veya manuel olarak yeni acente fiyatı ekleyin.",
                                style = MaterialTheme.typography.bodySmall,
                                color = IvoryText.copy(alpha = 0.88f)
                            )
                        }
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GoldBright)
                    }
                }
            }

            // App Share, APK Download Link & In-Place Update
            item {
                MetallicCard(borderColor = MetallicGold.copy(alpha = 0.55f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.SystemUpdate, contentDescription = null, tint = GoldBright)
                        Spacer(modifier = Modifier.width(8.dp))
                        SectionHeader(title = "Paylaşım, APK & Güncelleme")
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Yüklü Sürüm: ${AppDistributionManager.currentVersionLabel()} • Aynı paket kimliği ve imza ile yeni APK kurulduğunda eski sürüm silinmeden üzerine yüklenir ve tüm verileriniz korunur.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateText
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GoldPrimaryButton(
                            text = "Programı Paylaş",
                            icon = Icons.Rounded.Share,
                            onClick = { AppDistributionManager.shareApp(context, apkLinkInput) },
                            modifier = Modifier.weight(1f),
                            testTag = "settings_share_app"
                        )
                        OutlinedButton(
                            onClick = {
                                val ok = AppDistributionManager.copyDownloadLink(context, apkLinkInput)
                                linkFeedback = if (ok) "APK indirme linki panoya kopyalandı." else "Kopyalanamadı."
                            },
                            modifier = Modifier.height(50.dp).testTag("settings_copy_apk_link"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.7f))
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Linki kopyala", tint = GoldBright, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Kopyala", color = GoldBright, maxLines = 1)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = apkLinkInput,
                        onValueChange = { apkLinkInput = it },
                        label = { Text("APK İndirme & Paylaşım Linki") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("settings_apk_url_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MetallicGold,
                            unfocusedBorderColor = NavyOutline,
                            focusedLabelColor = GoldBright,
                            unfocusedLabelColor = SlateText,
                            focusedTextColor = IvoryText,
                            unfocusedTextColor = IvoryText
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                onSaveApkDownloadUrl(apkLinkInput)
                                linkFeedback = "APK linki kaydedildi."
                            },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("settings_save_apk_url"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.6f))
                        ) {
                            Text("Linki Kaydet", color = GoldBright, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                val opened = AppDistributionManager.openDownloadLink(context, apkLinkInput)
                                linkFeedback = if (opened) "İndirme bağlantısı tarayıcıda açılıyor..." else "Bağlantı açılamadı."
                            },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("settings_open_apk_url"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.7f))
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("APK İndir", color = EmeraldSuccess, maxLines = 1)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = NavyOutline.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = updateUrlInput,
                        onValueChange = { updateUrlInput = it },
                        label = { Text("Otomatik Güncelleme JSON Linki (İsteğe Bağlı)") },
                        placeholder = { Text("https://.../version.json") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("settings_update_json_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MetallicGold,
                            unfocusedBorderColor = NavyOutline,
                            focusedLabelColor = GoldBright,
                            unfocusedLabelColor = SlateText,
                            focusedTextColor = IvoryText,
                            unfocusedTextColor = IvoryText
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    GoldPrimaryButton(
                        text = if (isCheckingUpdate) "Güncelleme Kontrol Ediliyor..." else "Güncelleme Kontrol Et",
                        icon = Icons.Rounded.SystemUpdate,
                        enabled = !isCheckingUpdate,
                        onClick = {
                            onSaveUpdateCheckUrl(updateUrlInput)
                            isCheckingUpdate = true
                            updateResult = null
                            scope.launch {
                                updateResult = AppDistributionManager.checkForUpdate(updateUrlInput)
                                isCheckingUpdate = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "settings_check_update"
                    )

                    linkFeedback?.let {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(it, style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess)
                    }

                    when (val res = updateResult) {
                        is UpdateCheckResult.UpdateAvailable -> {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MidnightNavy,
                                border = BorderStroke(1.dp, EmeraldSuccess)
                            ) {
                                Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                                    Text(
                                        text = "Yeni sürüm hazır: v${res.info.versionName} (Yapı ${res.info.versionCode})",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = EmeraldSuccess,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = res.info.releaseNotes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = IvoryText
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    TextButton(onClick = { AppDistributionManager.openDownloadLink(context, res.info.apkUrl) }) {
                                        Text("Silinmeden Üzerine Kur (APK İndir)", color = GoldBright, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                        is UpdateCheckResult.UpToDate -> {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Uygulamanız güncel: v${res.currentVersionName} (Yapı ${res.currentVersionCode})",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldSuccess
                            )
                        }
                        is UpdateCheckResult.Error -> {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = res.message,
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldBright
                            )
                        }
                        null -> Unit
                    }
                }
            }

            item {
                Text(
                    text = "Arabanla Umre ${AppDistributionManager.currentVersionLabel()} • Android Auto & Çevrimdışı Hazır",
                    style = MaterialTheme.typography.labelSmall,
                    color = SlateText,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                )
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = MidnightNavy,
            title = { Text("Kur'an Takibini Sıfırla", color = GoldBright) },
            text = { Text("İşaretlenen sureler ve kaldığınız yer sıfırlansın mı?", color = IvoryText) },
            confirmButton = {
                TextButton(onClick = {
                    onResetQuranProgress()
                    showResetDialog = false
                }) {
                    Text("Sıfırla", color = MetallicGold, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Vazgeç", color = SlateText)
                }
            }
        )
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = IvoryText)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = SlateText)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianBlack,
                checkedTrackColor = MetallicGold,
                uncheckedTrackColor = MidnightNavy
            )
        )
    }
}
