package com.example.ui.screens

import android.content.ComponentName
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.R
import com.example.audio.UmreAudioService
import com.example.data.QuranReciter
import com.example.data.QuranSurahContent
import com.example.data.QuranTextRepository
import com.example.data.SpiritualAudioCatalog
import com.example.ui.components.CrimsonAlertCard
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

private enum class MushafThemeStyle(
    val id: String,
    val label: String,
    val pageBg: Color,
    val outerFrameBg: Color,
    val borderGold: Color,
    val bannerBg: Color,
    val bannerText: Color,
    val arabicInk: Color,
    val translationInk: Color,
    val badgeBg: Color,
    val badgeText: Color,
    val isDark: Boolean
) {
    DIYANET(
        id = "diyanet",
        label = "Diyanet Fildişi",
        pageBg = Color(0xFFFAF3E0),
        outerFrameBg = Color(0xFFEEDEB8),
        borderGold = Color(0xFFB8860B),
        bannerBg = Color(0xFF0E4D3B),
        bannerText = Color(0xFFFFE599),
        arabicInk = Color(0xFF1A140B),
        translationInk = Color(0xFF3E3529),
        badgeBg = Color(0xFF0E4D3B),
        badgeText = Color(0xFFFFE599),
        isDark = false
    ),
    EMERALD(
        id = "emerald",
        label = "Zümrüt Mushaf",
        pageBg = Color(0xFF0C261F),
        outerFrameBg = Color(0xFF071A15),
        borderGold = Color(0xFFD4AF37),
        bannerBg = Color(0xFF144235),
        bannerText = Color(0xFFF6D97B),
        arabicInk = Color(0xFFFBF6E8),
        translationInk = Color(0xFFB7D3C9),
        badgeBg = Color(0xFFD4AF37),
        badgeText = Color(0xFF0C261F),
        isDark = true
    ),
    NIGHT(
        id = "night",
        label = "Gece Modu",
        pageBg = Color(0xFF0D111A),
        outerFrameBg = Color(0xFF07090F),
        borderGold = Color(0xFFC8A24D),
        bannerBg = Color(0xFF1A2233),
        bannerText = Color(0xFFFFDF80),
        arabicInk = Color(0xFFF4EFE2),
        translationInk = Color(0xFFAAB4C4),
        badgeBg = Color(0xFF2B220F),
        badgeText = Color(0xFFFFDF80),
        isDark = true
    );

    companion object {
        fun fromId(id: String): MushafThemeStyle = entries.firstOrNull { it.id == id } ?: DIYANET
    }
}

@Composable
fun QuranReaderScreen(
    surahNumber: Int,
    reciterId: String,
    fontSizeSp: Int,
    isBookmarked: Boolean,
    isCompleted: Boolean,
    mushafStyleId: String = "diyanet",
    fontFamilyId: String = "amiri",
    coloredTajwid: Boolean = true,
    onSelectReciter: (String) -> Unit = {},
    onSelectMushafStyle: (String) -> Unit = {},
    onSelectFontFamily: (String) -> Unit = {},
    onToggleColoredTajwid: (Boolean) -> Unit = {},
    onFontSizeChange: (Int) -> Unit,
    onBookmarkClick: () -> Unit,
    onToggleCompleted: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val initialReciter = remember(reciterId) {
        QuranReciter.entries.firstOrNull { it.id == reciterId } ?: QuranReciter.ALAFASY
    }
    var activeReciter by remember(reciterId) { mutableStateOf(initialReciter) }
    var styleId by remember(mushafStyleId) { mutableStateOf(mushafStyleId) }
    var fontId by remember(fontFamilyId) { mutableStateOf(fontFamilyId) }
    var isColored by remember(coloredTajwid) { mutableStateOf(coloredTajwid) }
    var showReciterStrip by remember { mutableStateOf(false) }

    val style = remember(styleId) { MushafThemeStyle.fromId(styleId) }
    val amiriFont = remember { FontFamily(Font(R.font.amiri)) }
    val scheherazadeFont = remember { FontFamily(Font(R.font.scheherazade_new)) }
    val arabicFont = if (fontId == "scheherazade") scheherazadeFont else amiriFont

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

    var controller by remember { mutableStateOf<MediaController?>(null) }
    var isAudioPlaying by remember { mutableStateOf(false) }

    DisposableEffect(context, activeReciter, surahNumber) {
        val token = SessionToken(context, ComponentName(context, UmreAudioService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        var active: MediaController? = null
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                val targetId = "quran_${activeReciter.id}_$surahNumber"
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
                    val targetId = "quran_${activeReciter.id}_$surahNumber"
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

    fun playCurrentSurahWith(reciter: QuranReciter) {
        val c = controller ?: return
        val item = UmreAudioService.buildQuranMediaItem(
            context,
            surahNumber,
            reciter,
            UmreAudioService.appArtworkUri(context)
        )
        c.setMediaItem(item)
        c.prepare()
        c.play()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(style.outerFrameBg)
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
                            text = "${activeReciter.displayName} • Diyanet Meali",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateText,
                            maxLines = 1
                        )
                    }
                    IconButton(
                        onClick = { onFontSizeChange((fontSizeSp - 2).coerceAtLeast(22)) },
                        modifier = Modifier.testTag("quran_font_dec")
                    ) {
                        Icon(Icons.Rounded.TextDecrease, contentDescription = "Yazıyı küçült", tint = IvoryText)
                    }
                    IconButton(
                        onClick = { onFontSizeChange((fontSizeSp + 2).coerceAtMost(42)) },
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

                // Style, Font & Tajwid Color Toolbar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MushafThemeStyle.entries.forEach { option ->
                        val selected = style == option
                        FilterChip(
                            selected = selected,
                            onClick = {
                                styleId = option.id
                                onSelectMushafStyle(option.id)
                            },
                            leadingIcon = if (selected) {
                                { Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            label = { Text(option.label, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MetallicGold,
                                selectedLabelColor = ObsidianBlack,
                                selectedLeadingIconColor = ObsidianBlack,
                                containerColor = ObsidianBlack.copy(alpha = 0.5f),
                                labelColor = SlateText
                            ),
                            modifier = Modifier.testTag("mushaf_style_${option.id}")
                        )
                    }
                    FilterChip(
                        selected = isColored,
                        onClick = {
                            val next = !isColored
                            isColored = next
                            onToggleColoredTajwid(next)
                        },
                        label = { Text("Renkli Tecvid", maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldSuccess,
                            selectedLabelColor = ObsidianBlack,
                            containerColor = ObsidianBlack.copy(alpha = 0.5f),
                            labelColor = SlateText
                        ),
                        modifier = Modifier.testTag("mushaf_tajwid_toggle")
                    )
                    FilterChip(
                        selected = fontId == "amiri",
                        onClick = {
                            fontId = "amiri"
                            onSelectFontFamily("amiri")
                        },
                        label = { Text("Amiri Hat", maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldBright,
                            selectedLabelColor = ObsidianBlack,
                            containerColor = ObsidianBlack.copy(alpha = 0.5f),
                            labelColor = SlateText
                        ),
                        modifier = Modifier.testTag("mushaf_font_amiri")
                    )
                    FilterChip(
                        selected = fontId == "scheherazade",
                        onClick = {
                            fontId = "scheherazade"
                            onSelectFontFamily("scheherazade")
                        },
                        label = { Text("Nesih (Diyanet)", maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldBright,
                            selectedLabelColor = ObsidianBlack,
                            containerColor = ObsidianBlack.copy(alpha = 0.5f),
                            labelColor = SlateText
                        ),
                        modifier = Modifier.testTag("mushaf_font_scheherazade")
                    )
                }
                HorizontalDivider(color = MetallicGold.copy(alpha = 0.25f))
            }
        }

        // Action Bar: Play audio + Reciter Switcher + Mark Completed
        Surface(color = GoldTintBg) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quran_reader_play_audio"),
                        shape = RoundedCornerShape(12.dp),
                        color = MetallicGold,
                        onClick = {
                            val c = controller ?: return@Surface
                            val targetId = "quran_${activeReciter.id}_$surahNumber"
                            if (c.currentMediaItem?.mediaId == targetId) {
                                if (c.isPlaying) c.pause() else c.play()
                            } else {
                                playCurrentSurahWith(activeReciter)
                            }
                        }
                    ) {
                        Row(
                            modifier = Modifier.height(48.dp).padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (isAudioPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = ObsidianBlack
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isAudioPlaying) "Duraklat" else "Dinle",
                                style = MaterialTheme.typography.labelLarge,
                                color = ObsidianBlack,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quran_reader_reciter_toggle"),
                        shape = RoundedCornerShape(12.dp),
                        color = MidnightNavy,
                        border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.5f)),
                        onClick = { showReciterStrip = !showReciterStrip }
                    ) {
                        Row(
                            modifier = Modifier.height(48.dp).padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RecordVoiceOver,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Hafız Seç",
                                style = MaterialTheme.typography.labelLarge,
                                color = GoldBright,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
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
                            modifier = Modifier.height(48.dp).padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (isCompleted) EmeraldSuccess else SlateText,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isCompleted) "Okundu" else "Bitirdim",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isCompleted) EmeraldSuccess else IvoryText,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }

                if (showReciterStrip) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(start = 10.dp, end = 10.dp, bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuranReciter.entries.forEach { reciter ->
                            val selected = activeReciter == reciter
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    activeReciter = reciter
                                    onSelectReciter(reciter.id)
                                    if (isAudioPlaying) playCurrentSurahWith(reciter)
                                },
                                label = { Text(reciter.displayName, maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MetallicGold,
                                    selectedLabelColor = ObsidianBlack,
                                    containerColor = MidnightNavy,
                                    labelColor = IvoryText
                                )
                            )
                        }
                    }
                }
            }
        }

        // Mushaf Page Canvas
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (isLoading) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = style.borderGold)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Mushaf sayfası hazırlanıyor...", color = style.translationInk)
                        }
                    }
                }
            } else if (!errorMsg.isNullOrBlank()) {
                item {
                    CrimsonAlertCard(title = "Sure Yüklenemedi", message = errorMsg!!)
                }
            } else if (content != null) {
                // Ornate Diyanet-style Surah Header Banner
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = style.pageBg,
                        border = BorderStroke(2.5.dp, style.borderGold),
                        shadowElevation = 6.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                style.bannerBg,
                                                style.bannerBg.copy(alpha = 0.9f),
                                                style.bannerBg
                                            )
                                        )
                                    )
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Sure ${content!!.surahNumber}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                                        color = style.bannerText
                                    )
                                    Text(
                                        text = "سُورَةُ ${content!!.arabicName}",
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontFamily = arabicFont,
                                            fontSize = (fontSizeSp + 4).sp
                                        ),
                                        color = style.bannerText,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "${content!!.ayahs.size} Ayet",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = style.bannerText
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = arabicFont,
                                    fontSize = (fontSizeSp + 2).sp,
                                    textDirection = TextDirection.Rtl
                                ),
                                color = if (isColored) {
                                    if (style.isDark) Color(0xFFFFD54F) else Color(0xFF0E4D3B)
                                } else {
                                    style.arabicInk
                                },
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            if (isColored) {
                                TajwidColorLegend(isDark = style.isDark)
                            }
                            Text(
                                text = if (content!!.isOfflineBundled) "Çevrimdışı Paket • Renkli Mushaf Görünümü"
                                else "Önbelleğe Alındı • ${content!!.ayahs.size} Ayet",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (style.isDark) EmeraldSuccess else Color(0xFF0E6B4F),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 4.dp)
                            )
                        }
                    }
                }

                // Ornate Ayah Cards
                items(content!!.ayahs, key = { it.numberInSurah }) { ayah ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = style.pageBg,
                        border = BorderStroke(1.5.dp, style.borderGold.copy(alpha = 0.72f)),
                        shadowElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(style.badgeBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = toArabicIndicDigits(ayah.numberInSurah),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = arabicFont,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = style.badgeText
                                    )
                                }
                                Text(
                                    text = "Ayet ${ayah.numberInSurah}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                    color = style.translationInk.copy(alpha = 0.78f)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            val arabicDisplay = remember(ayah.arabicText, ayah.numberInSurah, isColored, style.id) {
                                val withMedallion = "${ayah.arabicText} ﴿${toArabicIndicDigits(ayah.numberInSurah)}﴾"
                                if (isColored) {
                                    colorizeTajwidArabic(
                                        text = withMedallion,
                                        baseColor = style.arabicInk,
                                        isDark = style.isDark
                                    )
                                } else {
                                    AnnotatedString(withMedallion)
                                }
                            }
                            Text(
                                text = arabicDisplay,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = arabicFont,
                                    fontSize = fontSizeSp.sp,
                                    lineHeight = (fontSizeSp * 1.9f).sp,
                                    textDirection = TextDirection.Rtl
                                ),
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = style.borderGold.copy(alpha = 0.35f))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = ayah.turkishTranslation,
                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                                color = style.translationInk
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TajwidColorLegend(isDark: Boolean) {
    val medColor = if (isDark) Color(0xFFFF6B6B) else Color(0xFFB71C1C)
    val gunneColor = if (isDark) Color(0xFF4ADE80) else Color(0xFF0E6B4F)
    val kalkaleColor = if (isDark) Color(0xFF60A5FA) else Color(0xFF1565C0)
    val durakColor = if (isDark) Color(0xFFFBBF24) else Color(0xFFB8860B)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        LegendDot(medColor, "Med", isDark)
        LegendDot(gunneColor, "Şedde/Gunne", isDark)
        LegendDot(kalkaleColor, "Kalkale", isDark)
        LegendDot(durakColor, "Ayet Sonu", isDark)
    }
}

@Composable
private fun LegendDot(color: Color, label: String, isDark: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = if (isDark) Color(0xFFCFD8DC) else Color(0xFF4A3F31)
        )
    }
}

private fun toArabicIndicDigits(value: Int): String {
    val digits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return value.toString().map { ch ->
        if (ch in '0'..'9') digits[ch - '0'] else ch
    }.joinToString("")
}

/**
 * Applies classic Diyanet/Tajwid Mushaf-inspired color accents to Arabic letters
 * carrying Maddah, Shaddah (ghunnah), Qalqalah marks, and ornate ayah medallions.
 */
private fun colorizeTajwidArabic(
    text: String,
    baseColor: Color,
    isDark: Boolean
): AnnotatedString {
    val medColor = if (isDark) Color(0xFFFF7A7A) else Color(0xFFB71C1C)
    val gunneColor = if (isDark) Color(0xFF52E090) else Color(0xFF0E6B4F)
    val kalkaleColor = if (isDark) Color(0xFF6BB5FF) else Color(0xFF1565C0)
    val goldColor = if (isDark) Color(0xFFFFD54F) else Color(0xFFB8860B)

    val qalqalahLetters = setOf('ق', 'ط', 'ب', 'ج', 'د')
    val sukun = '\u0652'
    val shaddah = '\u0651'
    val maddah = '\u0653'
    val daggerAlif = '\u0670'

    return buildAnnotatedString {
        append(text)
        addStyle(SpanStyle(color = baseColor), 0, text.length)
        var i = 0
        while (i < text.length) {
            val ch = text[i]
            when {
                ch == '﴿' || ch == '﴾' || ch in '٠'..'٩' -> {
                    addStyle(SpanStyle(color = goldColor, fontWeight = FontWeight.Bold), i, i + 1)
                }
                ch == maddah || ch == daggerAlif || ch == 'ٓ' -> {
                    val start = (i - 1).coerceAtLeast(0)
                    addStyle(SpanStyle(color = medColor), start, i + 1)
                }
                ch == shaddah -> {
                    val start = (i - 1).coerceAtLeast(0)
                    addStyle(SpanStyle(color = gunneColor, fontWeight = FontWeight.Bold), start, i + 1)
                }
                ch == sukun && i > 0 && text[i - 1] in qalqalahLetters -> {
                    addStyle(SpanStyle(color = kalkaleColor), i - 1, i + 1)
                }
            }
            i++
        }
    }
}
