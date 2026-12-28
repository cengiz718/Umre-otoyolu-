package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LocalParking
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BorderGuideStep
import com.example.data.DuaGuideItem
import com.example.data.FormatUtils
import com.example.data.GuideContentRepository
import com.example.data.UmrahGuideStep
import com.example.data.VoiceGuideController
import com.example.data.VoiceSegment
import com.example.data.ZiyaratSite
import com.example.ui.components.GoldAccentCard
import com.example.ui.components.MetallicCard
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldTintBg
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlateText
import com.example.ui.theme.SoftCrimson

@Composable
fun VoicePlayAllBanner(
    title: String,
    subtitle: String,
    isPlaying: Boolean,
    onTogglePlayAll: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    GoldAccentCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag),
        onClick = onTogglePlayAll
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (isPlaying) SoftCrimson.copy(alpha = 0.25f) else GoldTintBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.Headphones,
                    contentDescription = if (isPlaying) "Sesli rehberi durdur" else "Tümünü sesli dinle",
                    tint = if (isPlaying) SoftCrimson else GoldBright,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isPlaying) "Sesli Rehber Çalıyor" else title,
                    style = MaterialTheme.typography.titleSmall,
                    color = GoldBright,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isPlaying) "Durdurmak için dokunun • Hız ve geçiş için alt çubuğu kullanın" else subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isPlaying) SoftCrimson else MetallicGold
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = if (isPlaying) IvoryText else ObsidianBlack,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isPlaying) "Durdur" else "Dinle",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isPlaying) IvoryText else ObsidianBlack,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun VoiceListenButton(
    label: String,
    isActive: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    useArabicIcon: Boolean = false
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 40.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(10.dp),
        color = if (isActive) MetallicGold else MidnightNavy,
        border = BorderStroke(
            width = 1.dp,
            color = if (isActive) GoldBright else MetallicGold.copy(alpha = 0.45f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = when {
                    isActive -> Icons.Rounded.Stop
                    useArabicIcon -> Icons.Rounded.RecordVoiceOver
                    else -> Icons.Rounded.VolumeUp
                },
                contentDescription = label,
                tint = if (isActive) ObsidianBlack else GoldBright,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isActive) "Durdur" else label,
                style = MaterialTheme.typography.labelMedium,
                color = if (isActive) ObsidianBlack else GoldBright,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun VoiceMiniPlayerBar(
    controller: VoiceGuideController,
    modifier: Modifier = Modifier
) {
    val visible = controller.isSpeaking || controller.statusNote != null
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut(),
        modifier = modifier
    ) {
        val pulse = rememberInfiniteTransition(label = "voice_pulse")
        val alphaAnim by pulse.animateFloat(
            initialValue = 0.45f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(700, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "alpha"
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            shape = RoundedCornerShape(18.dp),
            color = NavyElevated,
            border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.65f)),
            shadowElevation = 8.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                controller.statusNote?.let { note ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(GoldTintBg)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = note,
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldBright,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { controller.clearStatusNote() },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Bilgiyi kapat",
                                tint = GoldBright,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                if (controller.isSpeaking) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(GoldTintBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = "Sesli okuma aktif",
                                tint = GoldBright,
                                modifier = Modifier
                                    .size(20.dp)
                                    .alpha(alphaAnim)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = controller.activeTitle.ifBlank { "Sesli Rehber" },
                                style = MaterialTheme.typography.labelLarge,
                                color = IvoryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (controller.playlistSize > 0) {
                                    "Sıra ${controller.playlistIndex + 1}/${controller.playlistSize} • Çevrimdışı Ses"
                                } else {
                                    "Çevrimdışı Sesli Rehber"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateText
                            )
                        }
                        if (controller.playlistSize > 1) {
                            IconButton(
                                onClick = { controller.previous() },
                                modifier = Modifier.testTag("voice_prev_button")
                            ) {
                                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Önceki bölüm", tint = IvoryText)
                            }
                            IconButton(
                                onClick = { controller.next() },
                                modifier = Modifier.testTag("voice_next_button")
                            ) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = "Sonraki bölüm", tint = IvoryText)
                            }
                        }
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { controller.cycleSpeed() }
                                .testTag("voice_speed_button"),
                            shape = RoundedCornerShape(8.dp),
                            color = MidnightNavy,
                            border = BorderStroke(1.dp, NavyOutline)
                        ) {
                            val speedLabel = when {
                                controller.speechRate < 0.95f -> "0.85x"
                                controller.speechRate < 1.1f -> "1.0x"
                                else -> "1.15x"
                            }
                            Text(
                                text = speedLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                color = GoldBright,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                        IconButton(
                            onClick = { controller.stop() },
                            modifier = Modifier.testTag("voice_stop_button")
                        ) {
                            Icon(Icons.Rounded.Stop, contentDescription = "Durdur", tint = SoftCrimson)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UmrahAndDuasSection(
    voice: VoiceGuideController,
    onOpenCompanionTools: () -> Unit
) {
    var mode by remember { mutableStateOf(0) } // 0 = Adım Adım Umre, 1 = Sesli Dualar
    val steps = GuideContentRepository.umrahSteps
    val duas = GuideContentRepository.duas

    val stepsPlaylist = remember {
        steps.map { VoiceSegment(id = it.id, title = "${it.stepNumber}. ${it.title}", text = it.spokenScript) }
    }
    val duasPlaylist = remember {
        duas.map {
            VoiceSegment(
                id = "${it.id}_tr",
                title = it.title,
                text = "${it.title}. Okunuşu: ${it.pronunciation} Anlamı: ${it.turkishMeaning}"
            )
        }
    }

    val isPlaylistActive = voice.isSpeaking && voice.playlistSize > 0 && (
        (mode == 0 && steps.any { it.id == voice.activeId }) ||
            (mode == 1 && duas.any { "${it.id}_tr" == voice.activeId })
        )

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Sub-mode toggle
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = mode == 0,
                    onClick = { mode = 0 },
                    label = { Text("Adım Adım Umre (${steps.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MetallicGold,
                        selectedLabelColor = ObsidianBlack
                    ),
                    modifier = Modifier.testTag("guide_umrah_steps_chip")
                )
                FilterChip(
                    selected = mode == 1,
                    onClick = { mode = 1 },
                    label = { Text("Sesli Dualar (${duas.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MetallicGold,
                        selectedLabelColor = ObsidianBlack
                    ),
                    modifier = Modifier.testTag("guide_duas_chip")
                )
            }
        }

        // Play all banner
        item {
            VoicePlayAllBanner(
                title = if (mode == 0) "Umre Rehberini Sesli Dinle" else "Tüm Duaları Sırayla Dinle",
                subtitle = if (mode == 0) {
                    "8 adımın tamamını sürüş sırasında çevrimdışı olarak sırayla dinleyin"
                } else {
                    "Okunuş ve Türkçe anlamlarıyla 6 temel duayı sesli takip edin"
                },
                isPlaying = isPlaylistActive,
                onTogglePlayAll = {
                    if (isPlaylistActive) voice.stop()
                    else voice.speakPlaylist(if (mode == 0) stepsPlaylist else duasPlaylist)
                },
                testTag = "guide_play_all_umrah"
            )
        }

        // Shortcut to live Tawaf/Say counter
        item {
            OutlinedButton(
                onClick = onOpenCompanionTools,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("guide_open_tawaf_counter"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.55f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldBright)
            ) {
                Icon(Icons.Rounded.Mosque, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Titreşimli Tavaf & Sa'y Sayacını Aç", style = MaterialTheme.typography.labelLarge)
            }
        }

        if (mode == 0) {
            items(steps, key = { it.id }) { step ->
                UmrahStepCard(
                    step = step,
                    voice = voice
                )
            }
        } else {
            items(duas, key = { it.id }) { dua ->
                DuaVoiceCard(
                    dua = dua,
                    voice = voice
                )
            }
        }
    }
}

@Composable
private fun UmrahStepCard(
    step: UmrahGuideStep,
    voice: VoiceGuideController
) {
    var expanded by remember { mutableStateOf(step.stepNumber <= 2) }
    val isStepPlaying = voice.isSpeaking && voice.activeId == step.id
    val isArabicPlaying = voice.isSpeaking && voice.activeId == "${step.id}_ar"

    MetallicCard(
        borderColor = if (isStepPlaying || isArabicPlaying) GoldBright else NavyOutline,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (isStepPlaying) MetallicGold else GoldTintBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = step.stepNumber.toString(),
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                    color = if (isStepPlaying) ObsidianBlack else GoldBright,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MidnightNavy
                    ) {
                        Text(
                            text = step.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldSuccess,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (isStepPlaying || isArabicPlaying) {
                        Text("Çalıyor...", style = MaterialTheme.typography.labelSmall, color = GoldBright)
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = step.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = IvoryText,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = step.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateText,
                    maxLines = if (expanded) 3 else 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (expanded) "Daralt" else "Genişlet",
                tint = SlateText
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            VoiceListenButton(
                label = "Adımı Dinle",
                isActive = isStepPlaying,
                onClick = { voice.toggleSpeak(step.id, "${step.stepNumber}. ${step.title}", step.spokenScript) },
                testTag = "listen_${step.id}"
            )
            if (!step.arabicText.isNullOrBlank()) {
                VoiceListenButton(
                    label = "Arapça Dua",
                    isActive = isArabicPlaying,
                    useArabicIcon = true,
                    onClick = {
                        voice.toggleSpeak(
                            id = "${step.id}_ar",
                            title = "${step.title} (Arapça)",
                            text = step.arabicText,
                            languageTag = "ar-SA",
                            fallbackText = step.pronunciation
                        )
                    },
                    testTag = "listen_ar_${step.id}"
                )
            }
        }

        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                Text(
                    text = step.details,
                    style = MaterialTheme.typography.bodySmall,
                    color = IvoryText.copy(alpha = 0.92f)
                )
                if (!step.arabicText.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MidnightNavy,
                        border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.35f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = step.arabicText,
                                style = MaterialTheme.typography.titleMedium.copy(lineHeight = 28.sp),
                                color = GoldBright,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                            step.pronunciation?.let {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Okunuş: $it",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = IvoryText,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            step.meaning?.let {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Anlamı: $it",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateText
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        Icons.Rounded.TipsAndUpdates,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.size(16.dp).padding(top = 2.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = step.practicalTip,
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateText
                    )
                }
            }
        }
    }
}

@Composable
private fun DuaVoiceCard(
    dua: DuaGuideItem,
    voice: VoiceGuideController
) {
    val isTrActive = voice.isSpeaking && voice.activeId == "${dua.id}_tr"
    val isArActive = voice.isSpeaking && voice.activeId == "${dua.id}_ar"

    MetallicCard(
        borderColor = if (isTrActive || isArActive) GoldBright else NavyOutline,
        contentPadding = PaddingValues(14.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = GoldTintBg,
            border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.4f))
        ) {
            Text(
                text = dua.category,
                style = MaterialTheme.typography.labelSmall,
                color = GoldBright,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = dua.title,
            style = MaterialTheme.typography.titleMedium,
            color = IvoryText,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MidnightNavy
        ) {
            Text(
                text = dua.arabicText,
                style = MaterialTheme.typography.titleMedium.copy(lineHeight = 30.sp),
                color = GoldBright,
                textAlign = TextAlign.End,
                modifier = Modifier.padding(12.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Okunuş: ${dua.pronunciation}",
            style = MaterialTheme.typography.bodySmall,
            color = IvoryText
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Anlamı: ${dua.turkishMeaning}",
            style = MaterialTheme.typography.bodySmall,
            color = SlateText
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = dua.contextNote,
            style = MaterialTheme.typography.labelSmall,
            color = EmeraldSuccess
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            VoiceListenButton(
                label = "Arapça Dinle",
                isActive = isArActive,
                useArabicIcon = true,
                onClick = {
                    voice.toggleSpeak(
                        id = "${dua.id}_ar",
                        title = "${dua.title} (Arapça)",
                        text = dua.arabicText,
                        languageTag = "ar-SA",
                        fallbackText = dua.pronunciation
                    )
                },
                testTag = "listen_ar_${dua.id}"
            )
            VoiceListenButton(
                label = "Türkçe & Okunuş",
                isActive = isTrActive,
                onClick = {
                    voice.toggleSpeak(
                        id = "${dua.id}_tr",
                        title = dua.title,
                        text = "${dua.title}. Okunuşu: ${dua.pronunciation} Anlamı: ${dua.turkishMeaning}"
                    )
                },
                testTag = "listen_tr_${dua.id}"
            )
        }
    }
}

@Composable
fun ZiyaratSection(voice: VoiceGuideController) {
    val context = LocalContext.current
    val allSites = GuideContentRepository.ziyaratSites
    val cityFilters = listOf("Tümü", "Mekke", "Medine", "Güzergah")
    var selectedCity by remember { mutableStateOf("Tümü") }

    val filtered = if (selectedCity == "Tümü") allSites else allSites.filter { it.city == selectedCity }
    val playlist = remember(filtered) {
        filtered.map { VoiceSegment(id = it.id, title = "${it.city}: ${it.title}", text = it.spokenScript) }
    }
    val isPlaylistActive = voice.isSpeaking && voice.playlistSize > 0 && filtered.any { it.id == voice.activeId }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                cityFilters.forEach { city ->
                    FilterChip(
                        selected = selectedCity == city,
                        onClick = { selectedCity = city },
                        label = { Text(city) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MetallicGold,
                            selectedLabelColor = ObsidianBlack
                        )
                    )
                }
            }
        }
        item {
            VoicePlayAllBanner(
                title = "Ziyaret Yerlerini Sesli Dinle",
                subtitle = "$selectedCity için ${filtered.size} kutsal ve tarihi mekanı sesli rehberle keşfedin",
                isPlaying = isPlaylistActive,
                onTogglePlayAll = {
                    if (isPlaylistActive) voice.stop() else voice.speakPlaylist(playlist)
                },
                testTag = "guide_play_all_ziyarat"
            )
        }
        items(filtered, key = { it.id }) { site ->
            ZiyaratCard(site = site, voice = voice, onOpenMaps = {
                FormatUtils.openGoogleMaps(context, site.lat, site.lng, site.title)
            })
        }
    }
}

@Composable
private fun ZiyaratCard(
    site: ZiyaratSite,
    voice: VoiceGuideController,
    onOpenMaps: () -> Unit
) {
    val isPlaying = voice.isSpeaking && voice.activeId == site.id
    MetallicCard(
        borderColor = if (isPlaying) GoldBright else NavyOutline,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = GoldTintBg,
                border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.4f))
            ) {
                Text(
                    text = "${site.city} • ${site.distanceText}",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldBright,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = SlateText, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = site.bestTime,
                    style = MaterialTheme.typography.labelSmall,
                    color = SlateText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(site.title, style = MaterialTheme.typography.titleMedium, color = IvoryText, fontWeight = FontWeight.Bold)
        Text(site.subtitle, style = MaterialTheme.typography.bodySmall, color = MetallicGold.copy(alpha = 0.9f))
        Spacer(modifier = Modifier.height(8.dp))
        Text(site.description, style = MaterialTheme.typography.bodySmall, color = IvoryText.copy(alpha = 0.92f))
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.Top) {
            Icon(Icons.Rounded.LocalParking, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(16.dp).padding(top = 1.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(site.parkingAndAccess, style = MaterialTheme.typography.labelSmall, color = SlateText)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            VoiceListenButton(
                label = "Sesli Anlatım",
                isActive = isPlaying,
                onClick = { voice.toggleSpeak(site.id, "${site.city}: ${site.title}", site.spokenScript) },
                testTag = "listen_${site.id}"
            )
            OutlinedButton(
                onClick = onOpenMaps,
                modifier = Modifier.heightIn(min = 40.dp).testTag("map_${site.id}"),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, NavyOutline),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = IvoryText),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(16.dp), tint = GoldBright)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Haritada Aç", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
fun BorderRoadGuideSection(voice: VoiceGuideController) {
    val items = GuideContentRepository.borderGuides
    val playlist = remember {
        items.map { VoiceSegment(id = it.id, title = "${it.order}. ${it.title}", text = it.spokenScript) }
    }
    val isPlaylistActive = voice.isSpeaking && voice.playlistSize > 0 && items.any { it.id == voice.activeId }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            VoicePlayAllBanner(
                title = "Sınır & Yol Rehberini Dinle",
                subtitle = "Cilvegözü'nden Mekke'ye 6 etaplık sesli geçiş brifingi",
                isPlaying = isPlaylistActive,
                onTogglePlayAll = {
                    if (isPlaylistActive) voice.stop() else voice.speakPlaylist(playlist)
                },
                testTag = "guide_play_all_border"
            )
        }
        items(items, key = { it.id }) { step ->
            BorderGuideCard(step = step, voice = voice)
        }
    }
}

@Composable
private fun BorderGuideCard(
    step: BorderGuideStep,
    voice: VoiceGuideController
) {
    val isPlaying = voice.isSpeaking && voice.activeId == step.id
    MetallicCard(
        borderColor = if (isPlaying) GoldBright else NavyOutline,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isPlaying) MetallicGold else MidnightNavy),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.DirectionsCar,
                    contentDescription = null,
                    tint = if (isPlaying) ObsidianBlack else GoldBright,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${step.order}. ${step.countryLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldBright,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = step.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = IvoryText,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MidnightNavy
        ) {
            Text(
                text = step.feesSummary,
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                color = EmeraldSuccess,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            step.bullets.forEach { bullet ->
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MetallicGold,
                        modifier = Modifier.size(13.dp).padding(top = 3.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = bullet,
                        style = MaterialTheme.typography.bodySmall,
                        color = IvoryText.copy(alpha = 0.92f)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = CrimsonContainer,
            border = BorderStroke(1.dp, CrimsonBorder)
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = SoftCrimson,
                    modifier = Modifier.size(16.dp).padding(top = 1.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = step.warning,
                    style = MaterialTheme.typography.labelSmall,
                    color = IvoryText
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        VoiceListenButton(
            label = "Etap Bilgisini Dinle",
            isActive = isPlaying,
            onClick = { voice.toggleSpeak(step.id, "${step.order}. ${step.title}", step.spokenScript) },
            testTag = "listen_${step.id}"
        )
    }
}
