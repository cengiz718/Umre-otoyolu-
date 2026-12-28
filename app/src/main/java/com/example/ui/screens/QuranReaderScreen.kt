package com.example.ui.screens

import android.content.ComponentName
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.audio.UmreAudioService
import com.example.data.QuranReciter
import com.example.data.QuranSurahContent
import com.example.data.QuranTextRepository
import com.example.data.SpiritualAudioCatalog
import com.example.ui.components.CrimsonAlertCard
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

@Composable
fun QuranReaderScreen(
    surahNumber: Int,
    reciterId: String,
    fontSizeSp: Int,
    isBookmarked: Boolean,
    isCompleted: Boolean,
    onFontSizeChange: (Int) -> Unit,
    onBookmarkClick: () -> Unit,
    onToggleCompleted: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val reciter = remember(reciterId) {
        QuranReciter.entries.firstOrNull { it.id == reciterId } ?: QuranReciter.ALAFASY
    }
    val surahMeta = remember(surahNumber) { SpiritualAudioCatalog.findSurah(surahNumber) }

    var content by remember(surahNumber) { mutableStateOf<QuranSurahContent?>(null) }
    var errorMsg by remember(surahNumber) { mutableStateOf<String?>(null) }
    var isLoading by remember(surahNumber) { mutableStateOf(true) }

    LaunchedEffect(surahNumber) {
        isLoading = true
        errorMsg = null
        val result = QuranTextRepository.loadSurah(context, surahNumber)
        result.onSuccess { content = it }
            .onFailure { errorMsg = it.localizedMessage }
        isLoading = false
    }

    // Bind to Media3 service so user can listen right while reading
    var controller by remember { mutableStateOf<MediaController?>(null) }
    var isAudioPlaying by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val token = SessionToken(context, ComponentName(context, UmreAudioService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        var active: MediaController? = null
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                val targetId = "quran_${reciter.id}_$surahNumber"
                isAudioPlaying = playing && active?.currentMediaItem?.mediaId == targetId
            }
        }
        future.addListener(
            {
                try {
                    val c = future.get()
                    active = c
                    controller = c
                    c.addListener(listener)
                    val targetId = "quran_${reciter.id}_$surahNumber"
                    isAudioPlaying = c.isPlaying && c.currentMediaItem?.mediaId == targetId
                } catch (_: Exception) {
                }
            },
            ContextCompat.getMainExecutor(context)
        )
        onDispose {
            active?.removeListener(listener)
            MediaController.releaseFuture(future)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        // Header with font size, bookmark & complete controls
        Surface(color = MidnightNavy, shadowElevation = 6.dp) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("quran_reader_back")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri", tint = GoldBright)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = surahMeta?.let { "${it.number}. ${it.turkishName} Suresi" } ?: "Sure $surahNumber",
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${content?.arabicName ?: surahMeta?.arabicName.orEmpty()} • Diyanet Meali",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateText
                        )
                    }
                    IconButton(
                        onClick = { onFontSizeChange((fontSizeSp - 2).coerceAtLeast(20)) },
                        modifier = Modifier.testTag("quran_font_dec")
                    ) {
                        Icon(Icons.Rounded.TextDecrease, contentDescription = "Yazıyı küçült", tint = IvoryText)
                    }
                    IconButton(
                        onClick = { onFontSizeChange((fontSizeSp + 2).coerceAtMost(38)) },
                        modifier = Modifier.testTag("quran_font_inc")
                    ) {
                        Icon(Icons.Rounded.TextIncrease, contentDescription = "Yazıyı büyüt", tint = IvoryText)
                    }
                    IconButton(
                        onClick = onBookmarkClick,
                        modifier = Modifier.testTag("quran_bookmark_btn")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Kaldığım yer işaretle",
                            tint = if (isBookmarked) GoldBright else SlateText
                        )
                    }
                }
                HorizontalDivider(color = MetallicGold.copy(alpha = 0.25f))
            }
        }

        // Action Bar: Play audio + Mark Completed
        Surface(color = GoldTintBg) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quran_reader_play_audio"),
                    shape = RoundedCornerShape(12.dp),
                    color = MetallicGold,
                    onClick = {
                        val c = controller ?: return@Surface
                        val targetId = "quran_${reciter.id}_$surahNumber"
                        if (c.currentMediaItem?.mediaId == targetId) {
                            if (c.isPlaying) c.pause() else c.play()
                        } else {
                            val item = UmreAudioService.buildQuranMediaItem(
                                surahNumber,
                                reciter,
                                UmreAudioService.appArtworkUri(context)
                            )
                            c.setMediaItem(item)
                            c.prepare()
                            c.play()
                        }
                    }
                ) {
                    Row(
                        modifier = Modifier.height(48.dp).padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isAudioPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = ObsidianBlack
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isAudioPlaying) "Tilaveti Duraklat" else "Sesli Dinle",
                            style = MaterialTheme.typography.labelLarge,
                            color = ObsidianBlack,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quran_reader_complete_toggle"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (isCompleted) EmeraldContainer else MidnightNavy,
                    border = BorderStroke(1.dp, if (isCompleted) EmeraldSuccess else NavyOutline),
                    onClick = onToggleCompleted
                ) {
                    Row(
                        modifier = Modifier.height(48.dp).padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (isCompleted) EmeraldSuccess else SlateText,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isCompleted) "Okundu" else "Okundu İşaretle",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isCompleted) EmeraldSuccess else IvoryText,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Body
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isLoading) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = GoldBright)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Sure yükleniyor...", color = SlateText)
                        }
                    }
                }
            } else if (!errorMsg.isNullOrBlank()) {
                item {
                    CrimsonAlertCard(title = "Sure Yüklenemedi", message = errorMsg!!)
                }
            } else if (content != null) {
                item {
                    MetallicCard(borderColor = MetallicGold.copy(alpha = 0.35f), contentPadding = PaddingValues(12.dp)) {
                        Text(
                            text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                            style = MaterialTheme.typography.headlineSmall.copy(fontSize = (fontSizeSp + 2).sp),
                            color = GoldBright,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = if (content!!.isOfflineBundled) "Çevrimdışı Paket • ${content!!.ayahs.size} Ayet"
                            else "Önbelleğe Alındı • ${content!!.ayahs.size} Ayet",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldSuccess,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                        )
                    }
                }

                items(content!!.ayahs, key = { it.numberInSurah }) { ayah ->
                    MetallicCard(contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(GoldTintBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = ayah.numberInSurah.toString(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                    color = GoldBright,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Ayet ${ayah.numberInSurah}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateText
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = ayah.arabicText,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = fontSizeSp.sp,
                                lineHeight = (fontSizeSp * 1.65f).sp
                            ),
                            color = IvoryText,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = NavyOutline.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = ayah.turkishTranslation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateText
                        )
                    }
                }
            }
        }
    }
}
