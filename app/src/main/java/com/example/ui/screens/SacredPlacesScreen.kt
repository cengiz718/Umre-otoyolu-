package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.data.SacredCity
import com.example.data.SacredPlace
import com.example.data.SacredPlacesCatalog
import com.example.data.rememberVoiceGuideController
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

@Composable
fun SacredPlacesScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val voice = rememberVoiceGuideController()
    val amiriFont = remember { FontFamily(Font(R.font.amiri)) }

    var selectedCity by remember { mutableStateOf(SacredCity.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var sortByDistance by remember { mutableStateOf(false) }
    var activePlaceDetail by remember { mutableStateOf<SacredPlace?>(null) }

    var userLocation by remember { mutableStateOf<Location?>(readLastKnownLocation(context)) }
    var locationMessage by remember { mutableStateOf<String?>(null) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            val loc = readLastKnownLocation(context)
            userLocation = loc
            if (loc != null) {
                sortByDistance = true
                val nearest = SacredPlacesCatalog.nearestTo(loc.latitude, loc.longitude)
                if (nearest != null) {
                    val (place, dist) = nearest
                    locationMessage = "Konum alındı • En yakın: ${place.name} (${SacredPlacesCatalog.formatDistance(dist)})"
                    voice.toggleSpeak(
                        id = "nearest_${place.id}",
                        title = place.name,
                        text = "Şu anki konumunuza en yakın kutsal nokta: ${place.name}, mesafe yaklaşık ${SacredPlacesCatalog.formatDistance(dist)}. ${place.audioSummary}"
                    )
                }
            } else {
                locationMessage = "GPS sinyali bekleniyor. Konum servislerinin açık olduğundan emin olun."
            }
        } else {
            locationMessage = "Konum izni verilmedi. Tüm 105 kutsal yeri liste üzerinden sesli dinleyebilirsiniz."
        }
    }

    val nearestPair = remember(userLocation) {
        userLocation?.let { SacredPlacesCatalog.nearestTo(it.latitude, it.longitude) }
    }

    val filteredPlaces = remember(selectedCity, searchQuery, sortByDistance, userLocation) {
        val base = SacredPlacesCatalog.filter(selectedCity, searchQuery)
        val loc = userLocation
        if (sortByDistance && loc != null) {
            base.sortedBy { SacredPlacesCatalog.distanceMeters(loc.latitude, loc.longitude, it.latitude, it.longitude) }
        } else {
            base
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
                    IconButton(onClick = onBack, modifier = Modifier.testTag("sacred_places_back")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri", tint = GoldBright)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Mekke & Medine (105 Kutsal Yer)",
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldBright,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "HD Görseller • Konum Bazlı Sesli Rehber",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateText
                        )
                    }
                    IconButton(
                        onClick = {
                            locationPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        },
                        modifier = Modifier.testTag("sacred_locate_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = "Konumumu bul ve en yakın yeri anlat",
                            tint = if (userLocation != null) EmeraldSuccess else GoldBright
                        )
                    }
                }
                HorizontalDivider(color = MetallicGold.copy(alpha = 0.25f))
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Live Location Audio Guide Hero Card
            item {
                GoldAccentCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(if (voice.isSpeaking) EmeraldContainer else GoldTintBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (voice.isSpeaking) Icons.Rounded.GraphicEq else Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = if (voice.isSpeaking) EmeraldSuccess else GoldBright
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Canlı Konum & Sesli Tarih Rehberi",
                                style = MaterialTheme.typography.titleSmall,
                                color = GoldBright,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = nearestPair?.let { (place, dist) ->
                                    "En yakın: ${place.name} (${SacredPlacesCatalog.formatDistance(dist)})"
                                } ?: "Şu anki konumunuza en yakın kutsal yeri bulup sesli dinleyin.",
                                style = MaterialTheme.typography.bodySmall,
                                color = IvoryText.copy(alpha = 0.9f)
                            )
                        }
                    }
                    locationMessage?.let {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(it, style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GoldPrimaryButton(
                            text = "Yakınımdakini Anlat",
                            icon = Icons.Rounded.MyLocation,
                            onClick = {
                                val loc = readLastKnownLocation(context)
                                if (loc != null) {
                                    userLocation = loc
                                    sortByDistance = true
                                    val nearest = SacredPlacesCatalog.nearestTo(loc.latitude, loc.longitude)
                                    if (nearest != null) {
                                        val (p, d) = nearest
                                        locationMessage = "En yakın kutsal nokta: ${p.name} (${SacredPlacesCatalog.formatDistance(d)})"
                                        voice.toggleSpeak(
                                            id = "nearest_${p.id}",
                                            title = p.name,
                                            text = "Şu anki konumunuza en yakın kutsal yer ${p.name}. Uzaklık yaklaşık ${SacredPlacesCatalog.formatDistance(d)}. ${p.audioSummary}"
                                        )
                                    }
                                } else {
                                    locationPermissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                }
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "sacred_narrate_nearest"
                        )
                        if (voice.isSpeaking) {
                            OutlinedButton(
                                onClick = { voice.stop() },
                                modifier = Modifier.height(50.dp).testTag("sacred_stop_audio"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, MetallicGold)
                            ) {
                                Icon(Icons.Rounded.Stop, contentDescription = "Sesi durdur", tint = GoldBright)
                            }
                        }
                    }
                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Kabe, Uhud, Bedir, Kuba, Hira ara...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = GoldBright) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("sacred_search_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MetallicGold,
                        unfocusedBorderColor = NavyOutline,
                        focusedTextColor = IvoryText,
                        unfocusedTextColor = IvoryText,
                        focusedPlaceholderColor = SlateText,
                        unfocusedPlaceholderColor = SlateText
                    )
                )
            }

            // City Filter Chips + Distance Sort
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SacredCity.entries.forEach { city ->
                        val selected = selectedCity == city
                        FilterChip(
                            selected = selected,
                            onClick = { selectedCity = city },
                            label = { Text(city.label, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MetallicGold,
                                selectedLabelColor = ObsidianBlack,
                                containerColor = MidnightNavy,
                                labelColor = SlateText
                            ),
                            modifier = Modifier.testTag("sacred_city_${city.id}")
                        )
                    }
                    FilterChip(
                        selected = sortByDistance,
                        onClick = {
                            if (userLocation == null) {
                                locationPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            } else {
                                sortByDistance = !sortByDistance
                            }
                        },
                        label = { Text("Mesafeye Göre", maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldSuccess,
                            selectedLabelColor = ObsidianBlack,
                            containerColor = MidnightNavy,
                            labelColor = SlateText
                        )
                    )
                }
            }

            item {
                Text(
                    text = "Gösterilen kutsal nokta: ${filteredPlaces.size} / ${SacredPlacesCatalog.allPlaces.size}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                    color = SlateText
                )
            }

            items(filteredPlaces, key = { it.id }) { place ->
                val distText = userLocation?.let { loc ->
                    SacredPlacesCatalog.formatDistance(
                        SacredPlacesCatalog.distanceMeters(loc.latitude, loc.longitude, place.latitude, place.longitude)
                    )
                }
                val isSpeakingThis = voice.isSpeaking && voice.activeId == place.id
                SacredPlaceCard(
                    place = place,
                    arabicFont = amiriFont,
                    distanceLabel = distText,
                    isSpeaking = isSpeakingThis,
                    onToggleAudio = {
                        voice.toggleSpeak(place.id, place.name, place.audioSummary)
                    },
                    onOpenDirections = { openMapsDirections(context, place) },
                    onOpenDetail = { activePlaceDetail = place }
                )
            }
        }
    }

    activePlaceDetail?.let { place ->
        SacredPlaceDetailDialog(
            place = place,
            arabicFont = amiriFont,
            distanceLabel = userLocation?.let { loc ->
                SacredPlacesCatalog.formatDistance(
                    SacredPlacesCatalog.distanceMeters(loc.latitude, loc.longitude, place.latitude, place.longitude)
                )
            },
            isSpeaking = voice.isSpeaking && voice.activeId == place.id,
            onToggleAudio = { voice.toggleSpeak(place.id, place.name, place.audioSummary) },
            onOpenDirections = { openMapsDirections(context, place) },
            onDismiss = { activePlaceDetail = null }
        )
    }
}

@Composable
private fun SacredPlaceCard(
    place: SacredPlace,
    arabicFont: FontFamily,
    distanceLabel: String?,
    isSpeaking: Boolean,
    onToggleAudio: () -> Unit,
    onOpenDirections: () -> Unit,
    onOpenDetail: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(place.imageKey.drawableRes())
    } else null

    MetallicCard(
        borderColor = if (isSpeaking) EmeraldSuccess else NavyOutline,
        onClick = onOpenDetail,
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier.testTag("sacred_card_${place.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
        ) {
            AsyncImage(
                model = place.imageKey.drawableRes(),
                contentDescription = place.name,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.72f)
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
                    .align(Alignment.TopStart),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ObsidianBlack.copy(alpha = 0.75f),
                    border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "#${place.index} • ${place.category}",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldBright,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                if (distanceLabel != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = EmeraldContainer.copy(alpha = 0.9f)
                    ) {
                        Text(
                            text = distanceLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                            color = EmeraldSuccess,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(
                    text = place.arabicName,
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = arabicFont),
                    color = GoldBright
                )
                Text(
                    text = place.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = IvoryText,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = place.detail,
                style = MaterialTheme.typography.bodySmall,
                color = IvoryText.copy(alpha = 0.9f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSpeaking) EmeraldContainer else GoldTintBg,
                    border = BorderStroke(1.dp, if (isSpeaking) EmeraldSuccess else MetallicGold.copy(alpha = 0.6f)),
                    onClick = onToggleAudio,
                    modifier = Modifier.weight(1f).testTag("sacred_audio_${place.id}")
                ) {
                    Row(
                        modifier = Modifier.height(44.dp).padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = if (isSpeaking) EmeraldSuccess else GoldBright,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isSpeaking) "Durdur" else "Sesli Dinle",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSpeaking) EmeraldSuccess else GoldBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MidnightNavy,
                    border = BorderStroke(1.dp, NavyOutline),
                    onClick = onOpenDirections,
                    modifier = Modifier.weight(1f).testTag("sacred_nav_${place.id}")
                ) {
                    Row(
                        modifier = Modifier.height(44.dp).padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Directions,
                            contentDescription = null,
                            tint = IvoryText,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Yol Tarifi",
                            style = MaterialTheme.typography.labelMedium,
                            color = IvoryText,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SacredPlaceDetailDialog(
    place: SacredPlace,
    arabicFont: FontFamily,
    distanceLabel: String?,
    isSpeaking: Boolean,
    onToggleAudio: () -> Unit,
    onOpenDirections: () -> Unit,
    onDismiss: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(place.imageKey.drawableRes())
    } else null

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            shape = RoundedCornerShape(22.dp),
            color = MidnightNavy,
            border = BorderStroke(1.5.dp, MetallicGold)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                ) {
                    AsyncImage(
                        model = place.imageKey.drawableRes(),
                        contentDescription = place.name,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .clip(CircleShape)
                            .background(ObsidianBlack.copy(alpha = 0.7f))
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = IvoryText)
                    }
                }
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = place.arabicName,
                        style = MaterialTheme.typography.headlineSmall.copy(fontFamily = arabicFont),
                        color = GoldBright,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = place.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = IvoryText,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = buildString {
                            append("#${place.index} • ${place.city.label} • ${place.category}")
                            if (distanceLabel != null) append(" • $distanceLabel")
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                        color = EmeraldSuccess
                    )
                    HorizontalDivider(color = NavyOutline)
                    Text(
                        text = place.detail,
                        style = MaterialTheme.typography.bodyMedium,
                        color = IvoryText
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = GoldTintBg,
                        border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "Ziyaret Tavsiyesi: ${place.visitingTip}",
                            style = MaterialTheme.typography.bodySmall,
                            color = GoldBright,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Text(
                        text = "GPS: ${"%.5f".format(place.latitude)}, ${"%.5f".format(place.longitude)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                        color = SlateText
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GoldPrimaryButton(
                            text = if (isSpeaking) "Durdur" else "Sesli Anlat",
                            icon = if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                            onClick = onToggleAudio,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = onOpenDirections,
                            modifier = Modifier.weight(1f).height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MetallicGold)
                        ) {
                            Icon(Icons.Rounded.Directions, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Yol Tarifi", color = GoldBright)
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("MissingPermission")
private fun readLastKnownLocation(context: Context): Location? {
    val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
    val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
    if (!fine && !coarse) return null
    return try {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val providers = lm.getProviders(true)
        providers.mapNotNull { lm.getLastKnownLocation(it) }
            .maxByOrNull { it.time }
    } catch (_: Exception) {
        null
    }
}

private fun openMapsDirections(context: Context, place: SacredPlace) {
    val uri = Uri.parse("geo:${place.latitude},${place.longitude}?q=${place.latitude},${place.longitude}(${Uri.encode(place.name)})")
    val intent = Intent(Intent.ACTION_VIEW, uri).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(intent)
    } catch (_: Exception) {
        val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=${place.latitude},${place.longitude}")
        context.startActivity(Intent(Intent.ACTION_VIEW, webUri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
