package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AltRoute
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AlternateRoutesRepository
import com.example.data.AppSeedData
import com.example.data.CalculatorInputs
import com.example.data.FormatUtils
import com.example.data.RouteStop
import com.example.data.VoiceGuideController
import com.example.data.VoiceSegment
import com.example.data.rememberVoiceGuideController
import com.example.ui.components.AsyncAssetBanner
import com.example.ui.components.CrimsonAlertCard
import com.example.ui.components.MetallicCard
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
fun RouteScreen(
    seedData: AppSeedData?,
    inputs: CalculatorInputs,
    onOriginCityChange: (String) -> Unit,
    smoothAnimations: Boolean = true,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val voice = rememberVoiceGuideController()
    val corridors = remember(seedData?.routeStops) {
        AlternateRoutesRepository.buildCorridors(seedData?.routeStops.orEmpty())
    }
    var selectedCorridorId by remember { mutableStateOf(AlternateRoutesRepository.ID_SYRIA_JORDAN) }
    val selectedCorridor = corridors.firstOrNull { it.id == selectedCorridorId } ?: corridors.first()
    val stops = selectedCorridor.stops

    val originCities = seedData?.originCities.orEmpty()
    val selectedOrigin = originCities.firstOrNull { it.id == inputs.originCityId }
        ?: originCities.firstOrNull()
    val extraKm = if (selectedCorridor.id == AlternateRoutesRepository.ID_SYRIA_JORDAN) {
        selectedOrigin?.extraKmToBorder ?: 0
    } else {
        // Approximate additional domestic leg when exiting via Habur instead of Cilvegözü
        when (selectedOrigin?.id) {
            "istanbul" -> 1520
            "ankara" -> 1130
            "izmir" -> 1590
            "bursa" -> 1440
            "konya" -> 1010
            "kayseri" -> 860
            "adana" -> 670
            "mersin" -> 740
            "gaziantep" -> 455
            "diyarbakir" -> 275
            "trabzon" -> 695
            else -> 0
        }
    }
    val totalOneWay = selectedCorridor.baseOneWayKm + extraKm
    val totalRoundTrip = totalOneWay * 2

    var expandedStopId by remember(selectedCorridorId) { mutableStateOf<String?>(stops.firstOrNull()?.id) }
    var showMapMode by remember { mutableStateOf(false) }
    var originMenuExpanded by remember { mutableStateOf(false) }

    val routePlaylist = remember(selectedCorridor) {
        selectedCorridor.stops.map { stop ->
            VoiceSegment(
                id = stop.id,
                title = "${stop.order}. ${stop.name}",
                text = buildString {
                    append("${stop.order}. durak: ${stop.name}, ${stop.country}. ")
                    if (stop.legKmToNext > 0) append("Sonraki etaba mesafe ${stop.legKmToNext} kilometre, tahmini ${stop.legDriveHours}. ")
                    append("Yol durumu: ${stop.roadCondition} ")
                    append("Önemli uyarı: ${stop.borderWarning} ")
                    append("Yakıt ve mola: ${stop.fuelAndBreak}")
                }
            )
        }
    }
    val isRoutePlaylistPlaying = voice.isSpeaking && voice.playlistSize > 0 && stops.any { it.id == voice.activeId }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Alternate Route Corridor Selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AltRoute,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Güzergah Seçimi (${corridors.size} Alternatif Koridor)",
                            style = MaterialTheme.typography.titleSmall,
                            color = GoldBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        corridors.forEach { corridor ->
                            val selected = corridor.id == selectedCorridorId
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedCorridorId = corridor.id
                                    if (voice.isSpeaking) voice.stop()
                                },
                                label = {
                                    Column {
                                        Text(
                                            text = corridor.shortTitle,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    }
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MetallicGold,
                                    selectedLabelColor = ObsidianBlack
                                ),
                                modifier = Modifier.testTag("route_corridor_${corridor.id}")
                            )
                        }
                    }
                }
            }

            // Direct navigation panel replaces the former route video.
            if (stops.isNotEmpty()) {
                item {
                    RouteDirectNavigationCard(
                        corridorTitle = selectedCorridor.shortTitle,
                        firstStop = stops.first(),
                        stopCount = stops.size,
                        totalKm = totalOneWay,
                        onStartNavigation = {
                            val firstStop = stops.first()
                            FormatUtils.openGoogleMaps(
                                context,
                                firstStop.lat,
                                firstStop.lng,
                                firstStop.name
                            )
                        }
                    )
                }
            }

            // Selected Corridor Summary Strip
            item {
                MetallicCard(
                    borderColor = MetallicGold.copy(alpha = 0.45f),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = GoldTintBg,
                        border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "${selectedCorridor.highlightTag} • ${selectedCorridor.countriesSummary}",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldBright,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${FormatUtils.formatKm(totalOneWay)} Tek Yön",
                        style = MaterialTheme.typography.headlineLarge.copy(fontFamily = MonoFontFamily),
                        color = GoldBright
                    )
                    Text(
                        text = "${FormatUtils.formatKm(totalRoundTrip)} Gidiş-Dönüş • ${stops.size} Durak • ${selectedCorridor.estimatedDaysNote}",
                        style = MaterialTheme.typography.bodySmall,
                        color = IvoryText.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }



            // Route corridor comparison/info strip
            if (selectedCorridor.isSyriaAvoided) {
                item {
                    MetallicCard(
                        borderColor = MetallicGold.copy(alpha = 0.45f),
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                Icons.Rounded.Info,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(18.dp).padding(top = 1.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = selectedCorridor.visaAndFeeNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = IvoryText.copy(alpha = 0.92f)
                            )
                        }
                    }
                }
            }

            // Voice play all corridor button
            item {
                VoicePlayAllBanner(
                    title = "Bu Güzergahı Sesli Dinle",
                    subtitle = "${selectedCorridor.shortTitle} rotasındaki ${stops.size} durağın tamamını sırayla dinleyin",
                    isPlaying = isRoutePlaylistPlaying,
                    onTogglePlayAll = {
                        if (isRoutePlaylistPlaying) voice.stop() else voice.speakPlaylist(routePlaylist)
                    },
                    testTag = "route_play_all_voice"
                )
            }

            // Origin selector & Timeline/Map view toggle
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { originMenuExpanded = true }
                                .testTag("route_origin_selector"),
                            shape = RoundedCornerShape(12.dp),
                            color = MidnightNavy,
                            border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Çıkış Şehriniz", style = MaterialTheme.typography.labelSmall, color = SlateText)
                                    Text(
                                        text = if (selectedOrigin?.id == "cilvegozu" && selectedCorridor.isSyriaAvoided) {
                                            "Habur (Şırnak)"
                                        } else {
                                            selectedOrigin?.name ?: selectedCorridor.borderGateLabel
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = IvoryText,
                                        maxLines = 1
                                    )
                                }
                                Icon(Icons.Rounded.ExpandMore, contentDescription = "Şehir seç", tint = MetallicGold)
                            }
                        }
                        DropdownMenu(
                            expanded = originMenuExpanded,
                            onDismissRequest = { originMenuExpanded = false },
                            modifier = Modifier.background(NavyElevated)
                        ) {
                            originCities.forEach { city ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = if (selectedCorridor.id == AlternateRoutesRepository.ID_SYRIA_JORDAN) {
                                                "${city.name} (+${city.extraKmToBorder} km)"
                                            } else {
                                                if (city.id == "cilvegozu") "Sınır Kapısından Başla (0 km)" else city.name
                                            },
                                            color = if (city.id == inputs.originCityId) GoldBright else IvoryText
                                        )
                                    },
                                    onClick = {
                                        onOriginCityChange(city.id)
                                        originMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Mode switch buttons
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MidnightNavy,
                        border = BorderStroke(1.dp, NavyOutline)
                    ) {
                        Row(modifier = Modifier.padding(4.dp)) {
                            ModeChip(
                                icon = Icons.Rounded.Timeline,
                                selected = !showMapMode,
                                onClick = { showMapMode = false },
                                contentDesc = "Zaman çizelgesi"
                            )
                            ModeChip(
                                icon = Icons.Rounded.Map,
                                selected = showMapMode,
                                onClick = { showMapMode = true },
                                contentDesc = "Şematik harita"
                            )
                        }
                    }
                }
            }

            // Schematic Map Card when toggled
            if (showMapMode && stops.isNotEmpty()) {
                item {
                    SchematicRouteMap(
                        title = "${selectedCorridor.shortTitle} Şematik Haritası",
                        stops = stops,
                        selectedStopId = expandedStopId,
                        onSelectStop = { expandedStopId = it }
                    )
                }
            }

            // Extra leg from user origin city to border gate
            if (extraKm > 0 && selectedOrigin != null) {
                item {
                    MetallicCard(
                        borderColor = EmeraldSuccess.copy(alpha = 0.45f),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.DirectionsCar,
                                contentDescription = null,
                                tint = EmeraldSuccess,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${selectedOrigin.name} → ${selectedCorridor.borderGateLabel} (Ek Etap)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = IvoryText
                                )
                                Text(
                                    text = "Türkiye içi bağlantı yolu (+${FormatUtils.formatKm(extraKm)} tek yön)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateText
                                )
                            }
                        }
                    }
                }
            }

            // Vertical timeline stops
            itemsIndexed(stops, key = { _, s -> s.id }) { index, stop ->
                val isExpanded = expandedStopId == stop.id
                RouteStopTimelineCard(
                    stop = stop,
                    isLast = index == stops.lastIndex,
                    isExpanded = isExpanded,
                    voice = voice,
                    onToggle = {
                        expandedStopId = if (isExpanded) null else stop.id
                    },
                    onOpenMaps = {
                        FormatUtils.openGoogleMaps(context, stop.lat, stop.lng, stop.name)
                    }
                )
            }
        }

        VoiceMiniPlayerBar(
            controller = voice,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun ModeChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    contentDesc: String
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) MetallicGold else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDesc,
            tint = if (selected) ObsidianBlack else SlateText,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SchematicRouteMap(
    title: String,
    stops: List<RouteStop>,
    selectedStopId: String?,
    onSelectStop: (String) -> Unit
) {
    val minLat = stops.minOf { it.lat }
    val maxLat = stops.maxOf { it.lat }
    val minLng = stops.minOf { it.lng }
    val maxLng = stops.maxOf { it.lng }
    val latSpan = (maxLat - minLat).coerceAtLeast(1.0)
    val lngSpan = (maxLng - minLng).coerceAtLeast(1.0)

    // Normalize real coordinates into left 60% of the map canvas so legend stays crisp on the right
    val points = remember(stops) {
        stops.map { stop ->
            val nx = 0.08f + ((stop.lng - minLng) / lngSpan).toFloat() * 0.44f
            val ny = 0.08f + ((maxLat - stop.lat) / latSpan).toFloat() * 0.84f
            Offset(nx, ny)
        }
    }

    MetallicCard(borderColor = MetallicGold.copy(alpha = 0.4f)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = GoldBright,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Gerçek koordinatlara dayalı görünüm. Kırmızı noktalar sınır kapılarını gösterir.",
            style = MaterialTheme.typography.bodySmall,
            color = SlateText
        )
        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(290.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(ObsidianBlack.copy(alpha = 0.65f))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 48.dp.toPx()
                var x = step
                while (x < size.width) {
                    drawLine(NavyOutline.copy(alpha = 0.22f), Offset(x, 0f), Offset(x, size.height), 1f)
                    x += step
                }
                var y = step
                while (y < size.height) {
                    drawLine(NavyOutline.copy(alpha = 0.22f), Offset(0f, y), Offset(size.width, y), 1f)
                    y += step
                }

                val path = Path()
                points.forEachIndexed { idx, p ->
                    val px = p.x * size.width
                    val py = p.y * size.height
                    if (idx == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                drawPath(
                    path = path,
                    color = MetallicGold.copy(alpha = 0.28f),
                    style = Stroke(width = 16f, cap = StrokeCap.Round)
                )
                drawPath(
                    path = path,
                    color = MetallicGold,
                    style = Stroke(width = 5f, cap = StrokeCap.Round)
                )

                stops.forEachIndexed { idx, stop ->
                    val center = Offset(points[idx].x * size.width, points[idx].y * size.height)
                    val isSelected = stop.id == selectedStopId
                    val dotColor = if (stop.isBorder) SoftCrimson else GoldBright
                    if (isSelected) {
                        drawCircle(dotColor.copy(alpha = 0.35f), radius = 20f, center = center)
                    }
                    drawCircle(ObsidianBlack, radius = 11f, center = center)
                    drawCircle(dotColor, radius = 7f, center = center)
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                stops.forEach { stop ->
                    val active = stop.id == selectedStopId
                    Surface(
                        modifier = Modifier.clickable { onSelectStop(stop.id) },
                        shape = RoundedCornerShape(6.dp),
                        color = if (active) MetallicGold.copy(alpha = 0.25f) else Color.Transparent
                    ) {
                        Text(
                            text = "${stop.order}. ${stop.name.substringBefore(" (")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) GoldBright else SlateText,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RouteStopTimelineCard(
    stop: RouteStop,
    isLast: Boolean,
    isExpanded: Boolean,
    voice: VoiceGuideController,
    onToggle: () -> Unit,
    onOpenMaps: () -> Unit
) {
    val isPlaying = voice.isSpeaking && voice.activeId == stop.id
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(34.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (stop.isBorder) SoftCrimson else MetallicGold),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stop.order.toString(),
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                    color = if (stop.isBorder) IvoryText else ObsidianBlack,
                    fontWeight = FontWeight.Bold
                )
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(if (isExpanded) 210.dp else 56.dp)
                        .background(MetallicGold.copy(alpha = 0.35f))
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        MetallicCard(
            modifier = Modifier
                .weight(1f)
                .testTag("route_stop_${stop.order}"),
            borderColor = when {
                isPlaying -> GoldBright
                stop.isBorder -> SoftCrimson.copy(alpha = 0.45f)
                else -> MetallicGold.copy(alpha = 0.22f)
            },
            onClick = onToggle,
            contentPadding = PaddingValues(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stop.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryText,
                            fontWeight = FontWeight.Bold
                        )
                        if (stop.isBorder) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = SoftCrimson.copy(alpha = 0.22f)
                            ) {
                                Text(
                                    text = "SINIR",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFFA5A5),
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = if (stop.legKmToNext > 0) {
                            "${stop.country} • Sonraki etap: ${FormatUtils.formatKm(stop.legKmToNext)} (${stop.legDriveHours})"
                        } else {
                            "${stop.country} • Toplam sürüş: ~${stop.estimatedDriveHours}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateText
                    )
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = MetallicGold
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HorizontalDivider(color = NavyOutline.copy(alpha = 0.6f))
                    Text(
                        text = "Yol Durumu: ${stop.roadCondition}",
                        style = MaterialTheme.typography.bodySmall,
                        color = IvoryText
                    )
                    CrimsonAlertCard(
                        title = if (stop.isBorder) "Sınır & Geçiş Uyarısı" else "Önemli Yol Notu",
                        message = stop.borderWarning,
                        icon = Icons.Rounded.WarningAmber
                    )
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Rounded.LocalGasStation,
                            contentDescription = null,
                            tint = MetallicGold,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stop.fuelAndBreak,
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateText
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        VoiceListenButton(
                            label = "Dinle",
                            isActive = isPlaying,
                            onClick = {
                                val text = buildString {
                                    append("${stop.name}, ${stop.country}. ")
                                    append("Yol durumu: ${stop.roadCondition} ")
                                    append("Uyarı: ${stop.borderWarning} ")
                                    append("Yakıt ve mola: ${stop.fuelAndBreak}")
                                }
                                voice.toggleSpeak(stop.id, "${stop.order}. ${stop.name}", text)
                            },
                            testTag = "voice_route_stop_${stop.order}"
                        )
                        OutlinedButton(
                            onClick = onOpenMaps,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("open_maps_${stop.order}"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MetallicGold),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldBright)
                        ) {
                            Icon(Icons.Rounded.Navigation, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Navigasyonu Başlat", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RouteDirectNavigationCard(
    corridorTitle: String,
    firstStop: RouteStop,
    stopCount: Int,
    totalKm: Int,
    onStartNavigation: () -> Unit
) {
    MetallicCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = MetallicGold.copy(alpha = 0.55f),
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = CircleShape,
                color = MetallicGold.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.6f))
            ) {
                Icon(
                    imageVector = Icons.Rounded.Navigation,
                    contentDescription = null,
                    tint = GoldBright,
                    modifier = Modifier.padding(12.dp).size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "CANLI GÜZERGÂH NAVİGASYONU",
                    style = MaterialTheme.typography.titleSmall,
                    color = GoldBright,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = corridorTitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = IvoryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$stopCount durak • ${FormatUtils.formatKm(totalKm)} • İlk hedef: ${firstStop.name}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        OutlinedButton(
            onClick = onStartNavigation,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("start_route_navigation"),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.5.dp, MetallicGold),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldBright)
        ) {
            Icon(Icons.Rounded.Navigation, contentDescription = null, modifier = Modifier.size(21.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "Güzergâh Navigasyonunu Başlat",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text = "Navigasyon seçili rotanın ilk durağına açılır. Diğer duraklardan etap navigasyonunu başlatabilirsiniz.",
            style = MaterialTheme.typography.bodySmall,
            color = SlateText,
            modifier = Modifier.padding(top = 8.dp, start = 4.dp, end = 4.dp)
        )
    }
}
