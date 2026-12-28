package com.example.ui.screens

import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.BluetoothAudio
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.audio.CarAudioOutputType
import com.example.audio.CarConnectionMonitor
import com.example.audio.CarConnectionState
import com.example.audio.IlahiWavGenerator
import com.example.audio.OfflineAudioDownloader
import com.example.audio.UmreAudioService
import com.example.data.IlahiTrack
import com.example.data.JourneyDuaAudio
import com.example.data.LiveRadioStation
import com.example.data.QuranReciter
import com.example.data.QuranSurahAudio
import com.example.data.SpiritualAudioCatalog
import com.example.data.rememberVoiceGuideController
import com.example.ui.components.CrimsonAlertCard
import com.example.ui.components.GoldAccentCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.MetallicCard
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldTintBg
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlateText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SpiritualAudioScreen(
    isDeviceOnline: Boolean,
    onBack: () -> Unit,
    defaultReciterId: String = "alafasy",
    onSelectReciter: (String) -> Unit = {},
    quranBookmarkSurah: Int = 1,
    quranCompletedSurahs: Set<String> = emptySet(),
    onOpenReader: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val voice = rememberVoiceGuideController()

    val connectionMonitor = remember { CarConnectionMonitor(context.applicationContext) }
    val carState by connectionMonitor.observeConnectionState()
        .collectAsStateWithLifecycle(initialValue = connectionMonitor.currentState())

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedReciter by remember(defaultReciterId) {
        mutableStateOf(
            QuranReciter.entries.firstOrNull { it.id == defaultReciterId } ?: QuranReciter.ALAFASY
        )
    }
    var showCarGuide by remember { mutableStateOf(false) }

    // Offline download state
    var downloadedSurahs by remember(selectedReciter) {
        mutableStateOf(OfflineAudioDownloader.downloadedSurahIds(context, selectedReciter))
    }
    var offlineSizeMb by remember { mutableStateOf(OfflineAudioDownloader.totalOfflineSizeMb(context)) }
    var downloadingSurahNumber by remember { mutableStateOf<Int?>(null) }
    var downloadProgress by remember { mutableStateOf(0f) }
    var downloadFeedback by remember { mutableStateOf<String?>(null) }
    var radioFallbackTriedIds by remember { mutableStateOf(emptySet<String>()) }

    // Media3 MediaController bound to UmreAudioService (works seamlessly with Android Auto & lock screen)
    var controller by remember { mutableStateOf<MediaController?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var isBuffering by remember { mutableStateOf(false) }
    var currentMediaId by remember { mutableStateOf<String?>(null) }
    var currentTitle by remember { mutableStateOf("Çalınan Parça Yok") }
    var currentArtist by remember { mutableStateOf("Bir sure, radyo veya ilahi seçin") }
    var durationMs by remember { mutableLongStateOf(0L) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var repeatOne by remember { mutableStateOf(false) }
    var playbackError by remember { mutableStateOf<String?>(null) }
    var isPreparingOffline by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val token = SessionToken(context, ComponentName(context, UmreAudioService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        var activeController: MediaController? = null

        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                activeController?.let { c ->
                    if (c.duration > 0) durationMs = c.duration
                }
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                currentMediaId = mediaItem?.mediaId
                currentTitle = mediaItem?.mediaMetadata?.title?.toString() ?: "Ses Kaydı"
                currentArtist = mediaItem?.mediaMetadata?.artist?.toString() ?: "Arabanla Umre"
                playbackError = null
            }

            override fun onPlayerError(error: PlaybackException) {
                val activeId = activeController?.currentMediaItem?.mediaId
                if (activeId != null && activeId.startsWith("radio_")) {
                    val station = SpiritualAudioCatalog.findRadio(activeId)
                    if (station != null && !station.fallbackUrl.isNullOrBlank() && activeId !in radioFallbackTriedIds) {
                        radioFallbackTriedIds = radioFallbackTriedIds + activeId
                        val altItem = UmreAudioService.buildRadioMediaItem(
                            station = station,
                            artworkUri = UmreAudioService.appArtworkUri(context),
                            useFallback = true
                        )
                        activeController?.setMediaItem(altItem)
                        activeController?.prepare()
                        activeController?.play()
                        return
                    }
                }
                playbackError = if (!isDeviceOnline) {
                    "Canlı radyo ve çevrimiçi sure yayını için internet gerekir. İndirdiğiniz sureleri, İlahiler veya Dualar sekmesini çevrimdışı kullanabilirsiniz."
                } else {
                    "Ses akışı başlatılamadı (${error.errorCodeName}). Tekrar deneyin veya başka bir radyo / hafız seçin."
                }
            }
        }

        future.addListener(
            {
                try {
                    val c = future.get()
                    activeController = c
                    controller = c
                    c.addListener(listener)
                    isPlaying = c.isPlaying
                    isBuffering = c.playbackState == Player.STATE_BUFFERING
                    currentMediaId = c.currentMediaItem?.mediaId
                    c.currentMediaItem?.mediaMetadata?.let { meta ->
                        currentTitle = meta.title?.toString() ?: currentTitle
                        currentArtist = meta.artist?.toString() ?: currentArtist
                    }
                    if (c.duration > 0) durationMs = c.duration
                    positionMs = c.currentPosition.coerceAtLeast(0L)
                    repeatOne = c.repeatMode == Player.REPEAT_MODE_ONE
                } catch (e: Exception) {
                    playbackError = "Medya servisine bağlanılamadı: ${e.localizedMessage ?: "Bilinmeyen hata"}"
                }
            },
            ContextCompat.getMainExecutor(context)
        )

        onDispose {
            activeController?.removeListener(listener)
            MediaController.releaseFuture(future)
        }
    }

    LaunchedEffect(controller, isPlaying) {
        while (controller != null && isPlaying) {
            positionMs = controller?.currentPosition?.coerceAtLeast(0L) ?: 0L
            val dur = controller?.duration ?: 0L
            if (dur > 0) durationMs = dur
            delay(500L)
        }
    }

    val localAudioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        val c = controller ?: return@rememberLauncherForActivityResult
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            val displayName = resolveDocumentName(context, uri) ?: "Cihaz İlahisi"
            val item = MediaItem.Builder()
                .setMediaId("local_${uri.hashCode()}")
                .setUri(uri)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(displayName)
                        .setArtist("Cihazdan Seçilen Dosya")
                        .setAlbumTitle("Özel İlahi & Tilavet")
                        .setArtworkUri(UmreAudioService.appArtworkUri(context))
                        .setIsBrowsable(false)
                        .setIsPlayable(true)
                        .setMediaType(MediaMetadata.MEDIA_TYPE_MUSIC)
                        .build()
                )
                .build()
            if (voice.isSpeaking) voice.stop()
            playbackError = null
            c.setMediaItem(item)
            c.prepare()
            c.play()
        }
    }

    fun playQuranSurah(surah: QuranSurahAudio) {
        val c = controller ?: return
        if (voice.isSpeaking) voice.stop()
        playbackError = null
        val artwork = UmreAudioService.appArtworkUri(context)
        val playlist = SpiritualAudioCatalog.quranSurahs.map {
            UmreAudioService.buildQuranMediaItem(context, it.number, selectedReciter, artwork)
        }
        val startIndex = SpiritualAudioCatalog.quranSurahs.indexOfFirst { it.number == surah.number }
            .coerceAtLeast(0)
        c.setMediaItems(playlist, startIndex, 0L)
        c.prepare()
        c.play()
    }

    fun playRadioStation(station: LiveRadioStation) {
        val c = controller ?: return
        if (voice.isSpeaking) voice.stop()
        playbackError = null
        radioFallbackTriedIds = radioFallbackTriedIds - station.id
        val item = UmreAudioService.buildRadioMediaItem(
            station = station,
            artworkUri = UmreAudioService.appArtworkUri(context)
        )
        c.setMediaItem(item)
        c.prepare()
        c.play()
    }

    fun downloadSurahOffline(surah: QuranSurahAudio) {
        if (downloadingSurahNumber != null) return
        val reciter = selectedReciter
        downloadingSurahNumber = surah.number
        downloadProgress = 0f
        downloadFeedback = "${surah.turkishName} Suresi indiriliyor..."
        scope.launch {
            val result = OfflineAudioDownloader.downloadSurah(context, reciter, surah.number) { p ->
                downloadProgress = p
            }
            downloadingSurahNumber = null
            result.onSuccess {
                downloadedSurahs = OfflineAudioDownloader.downloadedSurahIds(context, reciter)
                offlineSizeMb = OfflineAudioDownloader.totalOfflineSizeMb(context)
                downloadFeedback = "${surah.turkishName} Suresi çevrimdışı kaydedildi."
            }.onFailure { err ->
                downloadFeedback = "İndirilemedi: ${err.localizedMessage ?: "İnternet bağlantısını kontrol edin."}"
            }
        }
    }

    fun deleteSurahOffline(surah: QuranSurahAudio) {
        val reciter = selectedReciter
        OfflineAudioDownloader.deleteSurah(context, reciter, surah.number)
        downloadedSurahs = OfflineAudioDownloader.downloadedSurahIds(context, reciter)
        offlineSizeMb = OfflineAudioDownloader.totalOfflineSizeMb(context)
        downloadFeedback = "${surah.turkishName} Suresi çevrimdışı kayıttan silindi."
    }

    fun playIlahi(track: IlahiTrack) {
        val c = controller ?: return
        if (voice.isSpeaking) voice.stop()
        playbackError = null
        isPreparingOffline = true
        scope.launch {
            val artwork = UmreAudioService.appArtworkUri(context)
            val items = withContext(Dispatchers.IO) {
                IlahiTrack.entries.map { t ->
                    UmreAudioService.buildIlahiMediaItem(context, t, artwork)
                }
            }
            val startIndex = IlahiTrack.entries.indexOf(track).coerceAtLeast(0)
            isPreparingOffline = false
            c.setMediaItems(items, startIndex, 0L)
            c.prepare()
            c.play()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        // Header
        Surface(color = MidnightNavy, shadowElevation = 6.dp) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("audio_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Geri dön",
                            tint = GoldBright
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Kur'an, İlahi & Android Auto",
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldBright,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Araçta USB, Kablosuz Auto ve Bluetooth uyumlu",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateText
                        )
                    }
                    IconButton(
                        onClick = { showCarGuide = !showCarGuide },
                        modifier = Modifier.testTag("audio_car_guide_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DirectionsCar,
                            contentDescription = "Android Auto bağlantı rehberi",
                            tint = if (carState.outputType != CarAudioOutputType.PHONE_SPEAKER) EmeraldSuccess else GoldBright
                        )
                    }
                }
                HorizontalDivider(color = MetallicGold.copy(alpha = 0.22f))
            }
        }

        // Tabs
        val tabs = listOf("Kur'an", "Radyolar", "İlahiler", "Dualar")
        PrimaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MidnightNavy,
            contentColor = GoldBright,
            indicator = {
                TabRowDefaults.PrimaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(selectedTab),
                    color = MetallicGold
                )
            }
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = {
                        Text(
                            text = label,
                            color = if (selectedTab == idx) GoldBright else SlateText,
                            fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier.testTag("audio_tab_$idx")
                )
            }
        }

        // Main Scrollable Content
        Box(modifier = Modifier.weight(1f)) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 152.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Live Car / USB / Bluetooth Status Banner
                item {
                    CarConnectionBanner(
                        state = carState,
                        expanded = showCarGuide,
                        onToggleGuide = { showCarGuide = !showCarGuide },
                        onOpenBluetoothSettings = {
                            try {
                                context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
                            } catch (_: Exception) {
                                try {
                                    context.startActivity(Intent(Settings.ACTION_SETTINGS))
                                } catch (_: Exception) {
                                }
                            }
                        }
                    )
                }

                if (!playbackError.isNullOrBlank()) {
                    item {
                        CrimsonAlertCard(
                            title = "Oynatma Uyarısı",
                            message = playbackError!!
                        )
                    }
                }

                if (isPreparingOffline) {
                    item {
                        MetallicCard(borderColor = MetallicGold.copy(alpha = 0.45f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = GoldBright,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Çevrimdışı ilahi hazırlanıyor...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GoldBright
                                )
                            }
                        }
                    }
                }

                when (selectedTab) {
                    0 -> {
                        // Hatim / Reading Tracking Card
                        item {
                            val totalCount = SpiritualAudioCatalog.quranSurahs.size
                            val doneCount = quranCompletedSurahs.size.coerceAtMost(totalCount)
                            val bookmarkedName = SpiritualAudioCatalog.quranSurahs
                                .firstOrNull { it.number == quranBookmarkSurah }?.turkishName ?: "Fatiha"
                            GoldAccentCard(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Diyanet Tarzı Renkli Kur'an & Takip",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = GoldBright,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "$doneCount / $totalCount sure okundu • Ayraç: $bookmarkedName",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SlateText
                                        )
                                    }
                                    TextButton(
                                        onClick = { onOpenReader(quranBookmarkSurah) },
                                        modifier = Modifier.testTag("quran_continue_reading_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.MenuBook,
                                            contentDescription = null,
                                            tint = GoldBright,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Oku", color = GoldBright, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { if (totalCount > 0) doneCount.toFloat() / totalCount else 0f },
                                    color = EmeraldSuccess,
                                    trackColor = ObsidianBlack.copy(alpha = 0.6f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                )
                            }
                        }

                        item {
                            OfflineAudioSummaryBanner(
                                downloadedSurahCount = downloadedSurahs.size,
                                totalSizeMb = offlineSizeMb
                            )
                        }

                        // 8 Famous Reciters selector
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Ünlü Hafız Seçimi (${QuranReciter.entries.size} Hafız)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = GoldBright,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    QuranReciter.entries.forEach { reciter ->
                                        val selected = selectedReciter == reciter
                                        FilterChip(
                                            selected = selected,
                                            onClick = {
                                                selectedReciter = reciter
                                                onSelectReciter(reciter.id)
                                            },
                                            label = { Text(reciter.displayName, maxLines = 1) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MetallicGold,
                                                selectedLabelColor = ObsidianBlack,
                                                containerColor = MidnightNavy,
                                                labelColor = SlateText
                                            ),
                                            modifier = Modifier.testTag("reciter_${reciter.id}")
                                        )
                                    }
                                }
                                Text(
                                    text = "Seçili: ${selectedReciter.displayName} — ${selectedReciter.subtitle}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IvoryText.copy(alpha = 0.85f)
                                )
                                downloadFeedback?.let { msg ->
                                    Text(
                                        text = msg,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldSuccess
                                    )
                                }
                                if (!isDeviceOnline) {
                                    Text(
                                        text = "İnternet yok: İndirdiğiniz sureler, İlahiler ve Dualar çevrimdışı çalışır.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFFFA5A5)
                                    )
                                }
                            }
                        }

                        items(SpiritualAudioCatalog.quranSurahs, key = { it.number }) { surah ->
                            val isActive = currentMediaId == surah.mediaId(selectedReciter)
                            val isOffline = surah.number in downloadedSurahs
                            val isDownloading = downloadingSurahNumber == surah.number
                            QuranSurahCard(
                                surah = surah,
                                isActive = isActive,
                                isPlaying = isActive && isPlaying,
                                isBookmarked = quranBookmarkSurah == surah.number,
                                isCompleted = quranCompletedSurahs.contains(surah.number.toString()),
                                isDownloaded = isOffline,
                                isDownloading = isDownloading,
                                downloadProgress = if (isDownloading) downloadProgress else 0f,
                                onDownloadOrDelete = {
                                    if (isOffline) deleteSurahOffline(surah) else downloadSurahOffline(surah)
                                },
                                onOpenReader = { onOpenReader(surah.number) },
                                onClick = {
                                    if (isActive) {
                                        controller?.let { if (it.isPlaying) it.pause() else it.play() }
                                    } else {
                                        playQuranSurah(surah)
                                    }
                                }
                            )
                        }
                    }

                    1 -> {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Canlı İslami Radyolar & Kur'an Yayınları",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = GoldBright,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Vav Radyo, Diyanet Kur'an Radyo, Diyanet Radyo, Risalet, Akra FM, Lalegül FM ve Erkam Radyo kesintisiz olarak Android Auto'da da dinlenebilir.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateText
                                )
                                if (!isDeviceOnline) {
                                    Text(
                                        text = "Canlı radyo akışı için internet bağlantısı gerekir.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFFFA5A5)
                                    )
                                }
                            }
                        }
                        items(SpiritualAudioCatalog.liveRadios, key = { it.id }) { station ->
                            val isActive = currentMediaId == station.id
                            LiveRadioStationCard(
                                station = station,
                                isActive = isActive,
                                isPlaying = isActive && isPlaying,
                                onClick = {
                                    if (isActive) {
                                        controller?.let { if (it.isPlaying) it.pause() else it.play() }
                                    } else {
                                        playRadioStation(station)
                                    }
                                }
                            )
                        }
                    }

                    2 -> {
                        item {
                            OfflineAudioSummaryBanner(
                                downloadedSurahCount = downloadedSurahs.size,
                                totalSizeMb = offlineSizeMb
                            )
                        }
                        item {
                            GoldPrimaryButton(
                                text = "Cihazdan MP3 İlahi / Tilavet Ekle",
                                icon = Icons.Rounded.AudioFile,
                                onClick = { localAudioPicker.launch(arrayOf("audio/*")) },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "spiritual_pick_mp3"
                            )
                        }
                        item {
                            GoldPrimaryButton(
                                text = if (isPreparingOffline) "İlahiler Hazırlanıyor..." else "Tüm Çevrimdışı İlahileri İndir / Hazırla",
                                icon = Icons.Rounded.DownloadDone,
                                enabled = !isPreparingOffline,
                                onClick = {
                                    isPreparingOffline = true
                                    downloadFeedback = null
                                    scope.launch {
                                        withContext(Dispatchers.IO) {
                                            IlahiTrack.entries.forEach { t ->
                                                IlahiWavGenerator.getOrCreateWavFile(context, t)
                                            }
                                        }
                                        isPreparingOffline = false
                                        downloadFeedback = "3 makam ilahi (Hicaz, Uşşak, Rast) çevrimdışı ve Android Auto için hazır."
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "spiritual_prepare_all_ilahi"
                            )
                        }
                        downloadFeedback?.let { msg ->
                            item {
                                Text(text = msg, style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess)
                            }
                        }
                        item {
                            Text(
                                text = "Dahili makam ilahileri cihaz içinde çevrimdışı saklanır. Kur'an sekmesinden seçtiğiniz sureleri de indirip internetin çekmediği çöl ve sınır yollarında dinleyebilirsiniz.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateText
                            )
                        }
                        items(IlahiTrack.entries, key = { it.name }) { track ->
                            val isActive = currentMediaId == "ilahi_${track.name.lowercase()}"
                            IlahiTrackCard(
                                track = track,
                                isActive = isActive,
                                isPlaying = isActive && isPlaying,
                                onClick = {
                                    if (isActive) {
                                        controller?.let { if (it.isPlaying) it.pause() else it.play() }
                                    } else {
                                        playIlahi(track)
                                    }
                                }
                            )
                        }
                    }

                    3 -> {
                        item {
                            Text(
                                text = "Dualar cihaz içi sesli okuma (TTS) ile internet olmadan okunur. Araç Bluetooth veya USB çıkışından dinleyebilirsiniz.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateText
                            )
                        }
                        items(SpiritualAudioCatalog.journeyDuas, key = { it.id }) { dua ->
                            val isDuaPlaying = voice.isSpeaking && voice.activeId == dua.id
                            JourneyDuaAudioCard(
                                dua = dua,
                                isPlaying = isDuaPlaying,
                                onToggleSpeak = {
                                    controller?.pause()
                                    val speech = "${dua.title}. Okunuşu: ${dua.pronunciationTr} Anlamı: ${dua.meaningTr}"
                                    voice.toggleSpeak(dua.id, dua.title, speech)
                                }
                            )
                        }
                    }
                }
            }

            // Sticky Media3 Now-Playing Deck at bottom
            NowPlayingDeck(
                title = currentTitle,
                artist = currentArtist,
                isPlaying = isPlaying,
                isBuffering = isBuffering,
                positionMs = positionMs,
                durationMs = durationMs,
                repeatOne = repeatOne,
                onPrev = { controller?.seekToPreviousMediaItem() },
                onPlayPause = {
                    if (voice.isSpeaking) voice.stop()
                    controller?.let {
                        if (it.currentMediaItem == null) {
                            playIlahi(IlahiTrack.HICAZ)
                        } else if (it.isPlaying) {
                            it.pause()
                        } else {
                            it.play()
                        }
                    }
                },
                onNext = { controller?.seekToNextMediaItem() },
                onToggleRepeat = {
                    repeatOne = !repeatOne
                    controller?.repeatMode = if (repeatOne) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_ALL
                },
                onSeekTo = { targetMs ->
                    positionMs = targetMs
                    controller?.seekTo(targetMs)
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
private fun CarConnectionBanner(
    state: CarConnectionState,
    expanded: Boolean,
    onToggleGuide: () -> Unit,
    onOpenBluetoothSettings: () -> Unit
) {
    val isCarConnected = state.outputType != CarAudioOutputType.PHONE_SPEAKER
    val icon = when (state.outputType) {
        CarAudioOutputType.ANDROID_AUTO_CAR_MODE -> Icons.Rounded.DirectionsCar
        CarAudioOutputType.USB_AUDIO -> Icons.Rounded.Usb
        CarAudioOutputType.BLUETOOTH -> Icons.Rounded.BluetoothAudio
        CarAudioOutputType.WIRED_AUX -> Icons.Rounded.Headphones
        CarAudioOutputType.PHONE_SPEAKER -> Icons.Rounded.VolumeUp
    }
    val accent = if (isCarConnected) EmeraldSuccess else GoldBright

    MetallicCard(
        borderColor = accent.copy(alpha = 0.5f),
        onClick = onToggleGuide,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (isCarConnected) EmeraldContainer else GoldTintBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = buildString {
                        if (!state.deviceName.isNullOrBlank()) append("${state.deviceName} • ")
                        append(state.detail)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateText
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = "Bağlantı rehberi",
                tint = GoldBright
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier.padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HorizontalDivider(color = NavyOutline.copy(alpha = 0.6f))
                Text(
                    text = "Android Auto & Araç Bağlantı Yöntemleri",
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldBright,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "• USB Kablo ile Android Auto: Orijinal veri destekli USB kablosuyla telefonu aracınıza bağlayın; araç ekranındaki medya listesinde Arabanla Umre otomatik olarak Kur'an ve İlahi klasörleriyle görünür.",
                    style = MaterialTheme.typography.bodySmall,
                    color = IvoryText.copy(alpha = 0.9f)
                )
                Text(
                    text = "• Kablosuz Android Auto / Bluetooth: Aracınız kablosuz Auto veya Bluetooth A2DP destekliyorsa sesi araç hoparlörüne aktarın ve direksiyon tuşlarıyla duraklatıp parça geçin.",
                    style = MaterialTheme.typography.bodySmall,
                    color = IvoryText.copy(alpha = 0.9f)
                )
                Text(
                    text = "• Kablolu AUX / USB Ses: Sınır veya çöl güzergahında internet çekmediğinde İlahiler ve Dualar çevrimdışı çalışmaya devam eder.",
                    style = MaterialTheme.typography.bodySmall,
                    color = IvoryText.copy(alpha = 0.9f)
                )
                GoldPrimaryButton(
                    text = "Bluetooth / Bağlı Cihaz Ayarlarını Aç",
                    icon = Icons.Rounded.Settings,
                    onClick = onOpenBluetoothSettings,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "open_bt_settings"
                )
            }
        }
    }
}

@Composable
private fun QuranSurahCard(
    surah: QuranSurahAudio,
    isActive: Boolean,
    isPlaying: Boolean,
    isBookmarked: Boolean = false,
    isCompleted: Boolean = false,
    isDownloaded: Boolean = false,
    isDownloading: Boolean = false,
    downloadProgress: Float = 0f,
    onDownloadOrDelete: () -> Unit = {},
    onOpenReader: () -> Unit = {},
    onClick: () -> Unit
) {
    MetallicCard(
        borderColor = if (isActive) GoldBright else if (isCompleted) EmeraldSuccess.copy(alpha = 0.55f) else NavyOutline,
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(if (isActive) MetallicGold else if (isCompleted) EmeraldContainer else MidnightNavy),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCompleted && !isActive) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Okundu",
                            tint = EmeraldSuccess,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text(
                            text = surah.number.toString(),
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                            color = if (isActive) ObsidianBlack else GoldBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${surah.turkishName} Suresi",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isActive) GoldBright else IvoryText,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isBookmarked) {
                            Icon(
                                imageVector = Icons.Rounded.Bookmark,
                                contentDescription = "Ayraç",
                                tint = GoldBright,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        if (isDownloaded) {
                            Icon(
                                imageVector = Icons.Rounded.OfflinePin,
                                contentDescription = "Çevrimdışı hazır",
                                tint = EmeraldSuccess,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                    Text(
                        text = "${surah.arabicName} • ${surah.ayahCount} ayet",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldBright.copy(alpha = 0.8f),
                        maxLines = 1
                    )
                    Text(
                        text = surah.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onDownloadOrDelete,
                    enabled = !isDownloading,
                    modifier = Modifier.testTag("download_surah_${surah.number}")
                ) {
                    if (isDownloading) {
                        CircularProgressIndicator(
                            color = GoldBright,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Icon(
                            imageVector = if (isDownloaded) Icons.Rounded.DeleteOutline else Icons.Rounded.Download,
                            contentDescription = if (isDownloaded) "Çevrimdışı kaydı sil" else "Çevrimdışı indir",
                            tint = if (isDownloaded) EmeraldSuccess else SlateText,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onOpenReader,
                    modifier = Modifier.testTag("read_surah_${surah.number}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MenuBook,
                        contentDescription = "${surah.turkishName} suresini oku",
                        tint = GoldBright,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Duraklat" else "Oynat",
                    tint = if (isActive) GoldBright else SlateText,
                    modifier = Modifier.size(26.dp)
                )
            }
            if (isDownloading) {
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { downloadProgress.coerceIn(0.05f, 1f) },
                    color = MetallicGold,
                    trackColor = ObsidianBlack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                )
            }
        }
    }
}

@Composable
private fun IlahiTrackCard(
    track: IlahiTrack,
    isActive: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit
) {
    MetallicCard(
        borderColor = if (isActive) GoldBright else NavyOutline,
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (isActive) MetallicGold else GoldTintBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = if (isActive) ObsidianBlack else GoldBright
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isActive) GoldBright else IvoryText,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${track.subtitle} • Çevrimdışı",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateText
                )
            }
            Icon(
                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (isPlaying) "Duraklat" else "Çal",
                tint = if (isActive) GoldBright else SlateText,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun JourneyDuaAudioCard(
    dua: JourneyDuaAudio,
    isPlaying: Boolean,
    onToggleSpeak: () -> Unit
) {
    GoldAccentCard(modifier = Modifier.testTag("dua_card_${dua.id}")) {
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = MidnightNavy,
            border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.4f))
        ) {
            Text(
                text = dua.category,
                style = MaterialTheme.typography.labelSmall,
                color = GoldBright,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = dua.title,
            style = MaterialTheme.typography.titleMedium,
            color = IvoryText,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = dua.arabicText,
            style = MaterialTheme.typography.titleLarge,
            color = GoldBright,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Okunuşu: ${dua.pronunciationTr}",
            style = MaterialTheme.typography.bodySmall,
            color = IvoryText.copy(alpha = 0.92f)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Anlamı: ${dua.meaningTr}",
            style = MaterialTheme.typography.bodySmall,
            color = SlateText
        )
        Spacer(modifier = Modifier.height(10.dp))
        VoiceListenButton(
            label = if (isPlaying) "Durdur" else "Sesli Dinle",
            isActive = isPlaying,
            onClick = onToggleSpeak,
            testTag = "listen_${dua.id}"
        )
    }
}

@Composable
private fun NowPlayingDeck(
    title: String,
    artist: String,
    isPlaying: Boolean,
    isBuffering: Boolean,
    positionMs: Long,
    durationMs: Long,
    repeatOne: Boolean,
    onPrev: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onToggleRepeat: () -> Unit,
    onSeekTo: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        shape = RoundedCornerShape(20.dp),
        color = MidnightNavy.copy(alpha = 0.97f),
        border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.5f)),
        shadowElevation = 14.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.MenuBook,
                    contentDescription = null,
                    tint = GoldBright,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = GoldBright,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = artist,
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (isBuffering) {
                    CircularProgressIndicator(
                        color = GoldBright,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Text(
                        text = "${formatDuration(positionMs)} / ${formatDuration(durationMs)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                        color = SlateText
                    )
                }
            }

            if (durationMs > 0L) {
                Slider(
                    value = (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f),
                    onValueChange = { frac -> onSeekTo((frac * durationMs).toLong()) },
                    colors = SliderDefaults.colors(
                        thumbColor = MetallicGold,
                        activeTrackColor = MetallicGold,
                        inactiveTrackColor = NavyOutline
                    ),
                    modifier = Modifier.height(26.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onToggleRepeat, modifier = Modifier.testTag("player_repeat")) {
                    Icon(
                        imageVector = Icons.Rounded.RepeatOne,
                        contentDescription = "Tek parça tekrarla",
                        tint = if (repeatOne) GoldBright else SlateText
                    )
                }
                IconButton(onClick = onPrev, modifier = Modifier.testTag("player_prev")) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Önceki",
                        tint = IvoryText,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MetallicGold)
                        .clickable(onClick = onPlayPause)
                        .testTag("player_play_pause"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "Duraklat" else "Oynat",
                        tint = ObsidianBlack,
                        modifier = Modifier.size(28.dp)
                    )
                }
                IconButton(onClick = onNext, modifier = Modifier.testTag("player_next")) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Sonraki",
                        tint = IvoryText,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.size(48.dp))
            }
        }
    }
}

private fun formatDuration(ms: Long): String {
    if (ms <= 0L) return "00:00"
    val totalSec = ms / 1000L
    val m = totalSec / 60L
    val s = totalSec % 60L
    return "%02d:%02d".format(m, s)
}

private fun resolveDocumentName(context: android.content.Context, uri: Uri): String? {
    return try {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0)?.substringBeforeLast('.') else null
            }
    } catch (_: Exception) {
        null
    }
}
