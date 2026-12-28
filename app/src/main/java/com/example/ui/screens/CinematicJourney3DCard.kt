package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.CloseFullscreen
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AlternateRoutesRepository
import com.example.data.FormatUtils
import com.example.data.IlahiMusicController
import com.example.data.IlahiTrack
import com.example.data.RouteStop
import com.example.data.rememberIlahiMusicController
import com.example.ui.components.MetallicCard
import com.example.ui.theme.DeepVoid
import com.example.ui.theme.GoldBright
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlateText

private data class DocumentaryChapter(
    val stopOrder: Int,
    val title: String,
    val country: String,
    val subtitle: String,
    val cumulativeKm: Int,
    @DrawableRes val imageRes: Int,
    val zoomStart: Float,
    val zoomEnd: Float,
    val panStartX: Float,
    val panEndX: Float
)

private fun buildDocumentaryChapters(
    corridorId: String,
    stops: List<RouteStop>
): List<DocumentaryChapter> {
    if (stops.isEmpty()) {
        return listOf(
            DocumentaryChapter(
                stopOrder = 1,
                title = "Türkiye → Suudi Arabistan",
                country = "Karayolu Yolculuğu",
                subtitle = "Mekke ve Medine'ye uzanan kutlu güzergah",
                cumulativeKm = 0,
                imageRes = R.drawable.img_hero_journey,
                zoomStart = 1.0f,
                zoomEnd = 1.12f,
                panStartX = -0.02f,
                panEndX = 0.02f
            )
        )
    }

    var runningKm = 0
    return stops.mapIndexed { index, stop ->
        val chapterKm = runningKm
        runningKm += stop.legKmToNext

        val img = when {
            index == 0 -> R.drawable.img_aerial_mideast_map_1798458771392
            stop.name.contains("Mekke", ignoreCase = true) || stop.name.contains("Kabe", ignoreCase = true) ->
                R.drawable.img_guide_makkah
            stop.name.contains("Medine", ignoreCase = true) -> R.drawable.img_guide_madinah
            stop.isBorder -> R.drawable.img_route_banner
            index % 2 == 0 -> R.drawable.img_hero_journey
            else -> R.drawable.img_route_banner
        }
        val subtitle = when {
            index == stops.lastIndex -> "Varış: Kutsal topraklar • Rabbim kabul eylesin"
            stop.isBorder -> "Sınır geçişi • ${stop.legDriveHours.ifBlank { stop.roadCondition }}"
            else -> stop.roadCondition.ifBlank { "Güzergah üzerinde güvenli sürüş" }
        }
        val direction = if (index % 2 == 0) 1f else -1f
        DocumentaryChapter(
            stopOrder = stop.order,
            title = stop.name,
            country = if (corridorId == AlternateRoutesRepository.ID_SYRIA_JORDAN) {
                stop.country
            } else {
                stop.country
            },
            subtitle = subtitle,
            cumulativeKm = chapterKm,
            imageRes = img,
            zoomStart = if (index % 2 == 0) 1.02f else 1.13f,
            zoomEnd = if (index % 2 == 0) 1.14f else 1.02f,
            panStartX = -0.03f * direction,
            panEndX = 0.03f * direction
        )
    }
}

@Composable
fun CinematicJourney3DCard(
    onCorridorShortcut: ((isAmber: Boolean) -> Unit)? = null,
    corridorId: String = AlternateRoutesRepository.ID_SYRIA_JORDAN,
    stops: List<RouteStop> = emptyList(),
    totalOneWayKm: Int = 2162,
    smoothAnimations: Boolean = true,
    onNavigateToStop: ((RouteStop) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val ilahiController = rememberIlahiMusicController()
    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            ilahiController.setCustomAudio(uri)
        }
    }

    val chapters = remember(corridorId, stops) { buildDocumentaryChapters(corridorId, stops) }
    var currentIndex by remember(corridorId) { mutableIntStateOf(0) }
    var chapterProgress by remember(corridorId) { mutableFloatStateOf(0f) }
    var isPlaying by remember { mutableStateOf(true) }
    var isFullscreen by remember { mutableStateOf(false) }

    val safeIndex = currentIndex.coerceIn(0, (chapters.size - 1).coerceAtLeast(0))
    val activeChapter = chapters[safeIndex]
    val nextChapter = chapters.getOrNull(safeIndex + 1)

    // Live odometer interpolating smoothly between current stop km and next stop km
    val targetKm = nextChapter?.cumulativeKm ?: totalOneWayKm
    val liveKm = (activeChapter.cumulativeKm + (targetKm - activeChapter.cumulativeKm) * chapterProgress).toInt()
        .coerceAtMost(totalOneWayKm)

    // Documentary slideshow ticker (5.5s per stop — silky smooth and calm)
    LaunchedEffect(isPlaying, safeIndex, chapters.size, smoothAnimations) {
        if (!isPlaying || !smoothAnimations) return@LaunchedEffect
        val durationSec = 5.5f
        var lastNanos = 0L
        while (isPlaying) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.08f)
                    val next = chapterProgress + dt / durationSec
                    if (next >= 1f) {
                        chapterProgress = 0f
                        currentIndex = (safeIndex + 1) % chapters.size
                    } else {
                        chapterProgress = next
                    }
                }
                lastNanos = now
            }
        }
    }

    MetallicCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = MetallicGold.copy(alpha = 0.45f)
    ) {
        // Real Stop-by-Stop Road-Trip Documentary Viewport
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9.4f)
                .clip(RoundedCornerShape(16.dp))
                .background(DeepVoid)
        ) {
            DocumentaryViewport(
                chapters = chapters,
                currentIndex = safeIndex,
                progress = chapterProgress,
                liveKm = liveKm,
                totalKm = totalOneWayKm,
                nextStopTitle = nextChapter?.title,
                smoothAnimations = smoothAnimations,
                modifier = Modifier.fillMaxSize()
            )

            IconButton(
                onClick = { isFullscreen = true },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 12.dp, end = 4.dp)
                    .size(48.dp)
                    .testTag("journey_video_fullscreen")
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(ObsidianBlack.copy(alpha = 0.62f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInFull,
                        contentDescription = "Tam ekran rota videosu",
                        tint = GoldBright,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Compact playback controls (Prev / Play-Pause / Next / Scrubber)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    currentIndex = if (safeIndex == 0) chapters.lastIndex else safeIndex - 1
                    chapterProgress = 0f
                },
                modifier = Modifier.testTag("journey_prev_stop")
            ) {
                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Önceki durak", tint = IvoryText)
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MetallicGold)
                    .clickable {
                        isPlaying = !isPlaying
                        if (isPlaying && !ilahiController.isPlaying) {
                            ilahiController.play()
                        } else if (!isPlaying && ilahiController.isPlaying) {
                            ilahiController.pause()
                        }
                    }
                    .testTag("journey_play_pause_both"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Rota videosunu duraklat" else "Rota videosu ve müziği başlat",
                    tint = ObsidianBlack,
                    modifier = Modifier.size(24.dp)
                )
            }
            IconButton(
                onClick = {
                    currentIndex = (safeIndex + 1) % chapters.size
                    chapterProgress = 0f
                },
                modifier = Modifier.testTag("journey_next_stop")
            ) {
                Icon(Icons.Rounded.SkipNext, contentDescription = "Sonraki durak", tint = IvoryText)
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Durak ${safeIndex + 1}/${chapters.size} • ${FormatUtils.formatKm(liveKm)}",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                    color = GoldBright,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = "Oynat düğmesi rota akışı ile ilahiyi birlikte başlatır",
                    style = MaterialTheme.typography.labelSmall,
                    color = SlateText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        val activeRouteStop = stops.getOrNull(safeIndex)
        if (activeRouteStop != null && onNavigateToStop != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onNavigateToStop(activeRouteStop) }
                    .testTag("journey_video_navigate_current_stop"),
                shape = RoundedCornerShape(12.dp),
                color = MetallicGold
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Navigation,
                        contentDescription = null,
                        tint = ObsidianBlack,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${activeRouteStop.order}. ${activeRouteStop.name} Durağına Navigasyonu Başlat",
                        style = MaterialTheme.typography.labelLarge,
                        color = ObsidianBlack,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(color = NavyOutline.copy(alpha = 0.6f))
        Spacer(modifier = Modifier.height(10.dp))

        // Background İlâhi Soundtrack Controls
        DocumentaryIlahiBar(
            controller = ilahiController,
            onPickAudioClick = { audioPicker.launch(arrayOf("audio/*")) }
        )
    }

    if (isFullscreen) {
        Dialog(
            onDismissRequest = { isFullscreen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DeepVoid)
            ) {
                DocumentaryViewport(
                    chapters = chapters,
                    currentIndex = safeIndex,
                    progress = chapterProgress,
                    liveKm = liveKm,
                    totalKm = totalOneWayKm,
                    nextStopTitle = nextChapter?.title,
                    smoothAnimations = smoothAnimations,
                    modifier = Modifier.fillMaxSize()
                )
                IconButton(
                    onClick = { isFullscreen = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .size(48.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(ObsidianBlack.copy(alpha = 0.72f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloseFullscreen,
                            contentDescription = "Tam ekrandan çık",
                            tint = GoldBright
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = ObsidianBlack.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(onClick = {
                            currentIndex = if (safeIndex == 0) chapters.lastIndex else safeIndex - 1
                            chapterProgress = 0f
                        }) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Önceki", tint = IvoryText)
                        }
                        IconButton(onClick = { isPlaying = !isPlaying }) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "Duraklat" else "Oynat",
                                tint = GoldBright
                            )
                        }
                        IconButton(onClick = {
                            currentIndex = (safeIndex + 1) % chapters.size
                            chapterProgress = 0f
                        }) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "Sonraki", tint = IvoryText)
                        }
                        IconButton(onClick = { ilahiController.togglePlayPause() }) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = "İlahi aç/kapat",
                                tint = if (ilahiController.isPlaying) GoldBright else SlateText
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DocumentaryViewport(
    chapters: List<DocumentaryChapter>,
    currentIndex: Int,
    progress: Float,
    liveKm: Int,
    totalKm: Int,
    nextStopTitle: String?,
    smoothAnimations: Boolean,
    modifier: Modifier = Modifier
) {
    val active = chapters[currentIndex]
    val isInspection = LocalInspectionMode.current

    Box(modifier = modifier) {
        AnimatedContent(
            targetState = active,
            transitionSpec = {
                fadeIn(animationSpec = tween(if (smoothAnimations) 700 else 100)) togetherWith
                    fadeOut(animationSpec = tween(if (smoothAnimations) 700 else 100))
            },
            label = "route_documentary_slide"
        ) { chapter ->
            val scale = if (smoothAnimations) {
                chapter.zoomStart + (chapter.zoomEnd - chapter.zoomStart) * progress
            } else {
                1.04f
            }
            val panX = if (smoothAnimations) {
                chapter.panStartX + (chapter.panEndX - chapter.panStartX) * progress
            } else {
                0f
            }
            val previewPainter = if (isInspection) painterResource(chapter.imageRes) else null

            AsyncImage(
                model = chapter.imageRes,
                contentDescription = "${chapter.title} - ${chapter.country}",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = size.width * panX
                    }
            )
        }

        // Rich cinematic gradient scrim for crisp legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianBlack.copy(alpha = 0.52f),
                            Color.Transparent,
                            ObsidianBlack.copy(alpha = 0.88f)
                        )
                    )
                )
        )

        // Top Story / Chapter Progress Bars
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            chapters.forEachIndexed { idx, _ ->
                val fill = when {
                    idx < currentIndex -> 1f
                    idx == currentIndex -> progress
                    else -> 0f
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.White.copy(alpha = 0.30f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fill)
                            .fillMaxHeight()
                            .background(GoldBright)
                    )
                }
            }
        }

        // Bottom crisp documentary stop title + live km odometer
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MetallicGold
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DirectionsCar,
                            contentDescription = null,
                            tint = ObsidianBlack,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${active.stopOrder}. DURAK",
                            style = MaterialTheme.typography.labelSmall,
                            color = ObsidianBlack,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = ObsidianBlack.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "${FormatUtils.formatKm(liveKm)} / ${FormatUtils.formatKm(totalKm)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                        color = GoldBright,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = "${active.title} (${active.country})",
                style = MaterialTheme.typography.titleMedium,
                color = IvoryText,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (!nextStopTitle.isNullOrBlank()) {
                    "${active.subtitle}  •  Sonraki: $nextStopTitle"
                } else {
                    active.subtitle
                },
                style = MaterialTheme.typography.bodySmall,
                color = IvoryText.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DocumentaryIlahiBar(
    controller: IlahiMusicController,
    onPickAudioClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = if (controller.isPlaying) GoldBright else SlateText,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (controller.isPlaying) "Arka Plan: ${controller.activeTitle}" else "Arka Plan Müziği: ${controller.activeTitle}",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (controller.isPlaying) GoldBright else IvoryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = { controller.toggleMute() },
                modifier = Modifier.testTag("doc_ilahi_mute")
            ) {
                Icon(
                    imageVector = if (controller.isMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                    contentDescription = if (controller.isMuted) "Sesi aç" else "Sessize al",
                    tint = if (controller.isMuted) SlateText else GoldBright
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IlahiTrack.entries.forEach { track ->
                val selected = !controller.useCustomAudio && controller.selectedTrack == track
                FilterChip(
                    selected = selected,
                    onClick = { controller.selectTrack(track) },
                    label = { Text(track.title, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MetallicGold,
                        selectedLabelColor = ObsidianBlack,
                        containerColor = MidnightNavy,
                        labelColor = SlateText
                    )
                )
            }
            FilterChip(
                selected = controller.useCustomAudio,
                onClick = onPickAudioClick,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.AudioFile,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = { Text("MP3 Seç", maxLines = 1) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = GoldBright.copy(alpha = 0.25f),
                    selectedLabelColor = GoldBright,
                    containerColor = MidnightNavy,
                    labelColor = SlateText
                )
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Ses", style = MaterialTheme.typography.labelSmall, color = SlateText, modifier = Modifier.width(28.dp))
            Slider(
                value = if (controller.isMuted) 0f else controller.volume,
                onValueChange = { controller.updateVolume(it) },
                valueRange = 0f..1f,
                modifier = Modifier.weight(1f),
                colors = SliderDefaults.colors(
                    thumbColor = GoldBright,
                    activeTrackColor = MetallicGold,
                    inactiveTrackColor = NavyOutline
                )
            )
        }
    }
}
