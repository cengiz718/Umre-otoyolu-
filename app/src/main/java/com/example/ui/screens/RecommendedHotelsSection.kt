package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.LocalParking
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FormatUtils
import com.example.data.RecommendedHotel
import com.example.data.RecommendedHotelsRepository
import com.example.data.VoiceGuideController
import com.example.data.VoiceSegment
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
fun RecommendedHotelsSection(
    favoriteIds: Set<String>,
    onToggleFavorite: (String) -> Unit,
    voice: VoiceGuideController
) {
    val context = LocalContext.current
    val allHotels = RecommendedHotelsRepository.hotels
    val cities = listOf("Tümü", "Favoriler", "Mekke", "Medine", "Tebük", "Amman")
    var selectedCity by remember { mutableStateOf("Tümü") }

    val filtered = when (selectedCity) {
        "Tümü" -> allHotels
        "Favoriler" -> allHotels.filter { favoriteIds.contains(it.id) }
        else -> allHotels.filter { it.city == selectedCity }
    }

    val playlist = remember(filtered) {
        filtered.map { h ->
            VoiceSegment(
                id = h.id,
                title = "${h.city}: ${h.name}",
                text = "${h.city}, ${h.district}. ${h.name}. ${h.description} Otopark: ${h.parkingNote}. Ulaşım: ${h.shuttleNote}."
            )
        }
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
                cities.forEach { city ->
                    FilterChip(
                        selected = selectedCity == city,
                        onClick = { selectedCity = city },
                        label = {
                            Text(
                                if (city == "Favoriler") {
                                    "Favoriler (${allHotels.count { favoriteIds.contains(it.id) }})"
                                } else {
                                    city
                                },
                                maxLines = 1
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MetallicGold,
                            selectedLabelColor = ObsidianBlack
                        )
                    )
                }
            }
        }

        if (filtered.isNotEmpty()) {
            item {
                VoicePlayAllBanner(
                    title = "Önerilen Otelleri Sesli Dinle",
                    subtitle = "Otoparklı ve Harem servisli ${filtered.size} gerçek oteli sesli karşılaştırın",
                    isPlaying = isPlaylistActive,
                    onTogglePlayAll = {
                        if (isPlaylistActive) voice.stop() else voice.speakPlaylist(playlist)
                    },
                    testTag = "hotels_play_all_voice"
                )
            }
        }

        items(filtered, key = { it.id }) { hotel ->
            RecommendedHotelCard(
                hotel = hotel,
                isFavorite = favoriteIds.contains(hotel.id),
                voice = voice,
                onToggleFavorite = { onToggleFavorite(hotel.id) },
                onOpenMaps = { FormatUtils.openGoogleMaps(context, hotel.lat, hotel.lng, hotel.name) }
            )
        }

        item {
            Text(
                text = "* Otel fiyatları ve otopark müsaitliği Ramazan, Hac ve tatil dönemlerine göre değişiklik gösterebilir. Rezervasyon öncesi tesisle teyit ediniz.",
                style = MaterialTheme.typography.labelSmall,
                color = SlateText,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun RecommendedHotelCard(
    hotel: RecommendedHotel,
    isFavorite: Boolean,
    voice: VoiceGuideController,
    onToggleFavorite: () -> Unit,
    onOpenMaps: () -> Unit
) {
    val isPlaying = voice.isSpeaking && voice.activeId == hotel.id

    MetallicCard(
        borderColor = when {
            isPlaying -> GoldBright
            hotel.hasUserPhoto -> MetallicGold.copy(alpha = 0.65f)
            hotel.isFeatured -> MetallicGold.copy(alpha = 0.42f)
            else -> NavyOutline
        },
        contentPadding = PaddingValues(14.dp)
    ) {
        // Real photo banner for Elaf Al Sagryah Hotel (attached by user)
        if (hotel.hasUserPhoto) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
                    .clip(RoundedCornerShape(14.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hotel_elaf_sagryah),
                    contentDescription = "${hotel.name} tabelası",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.72f))
                            )
                        )
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MetallicGold,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = ObsidianBlack, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "ÖNE ÇIKAN ÖNERİ",
                            style = MaterialTheme.typography.labelSmall,
                            color = ObsidianBlack,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = GoldTintBg,
                        border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = "${hotel.city} • ${hotel.district}",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldBright,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = hotel.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = IvoryText,
                    fontWeight = FontWeight.Bold
                )
                hotel.arabicName?.let { ar ->
                    Text(
                        text = ar,
                        style = MaterialTheme.typography.bodySmall,
                        color = MetallicGold.copy(alpha = 0.9f)
                    )
                }
            }
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("fav_${hotel.id}")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = if (isFavorite) "Favorilerden çıkar" else "Favorilere ekle",
                    tint = if (isFavorite) GoldBright else SlateText
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = hotel.description,
            style = MaterialTheme.typography.bodySmall,
            color = IvoryText.copy(alpha = 0.92f)
        )

        Spacer(modifier = Modifier.height(10.dp))
        // Badges row: price + distance
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = EmeraldContainer
            ) {
                Text(
                    text = hotel.priceRange,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                    color = EmeraldSuccess,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = MetallicGold, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(3.dp))
                Text(hotel.distanceNote, style = MaterialTheme.typography.labelSmall, color = SlateText)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        // Parking & Shuttle detail rows
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.LocalParking, contentDescription = null, tint = GoldBright, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(hotel.parkingNote, style = MaterialTheme.typography.bodySmall, color = IvoryText)
        }
        Spacer(modifier = Modifier.height(3.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.DirectionsBus, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(hotel.shuttleNote, style = MaterialTheme.typography.bodySmall, color = SlateText)
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            VoiceListenButton(
                label = "Dinle",
                isActive = isPlaying,
                onClick = {
                    val script = "${hotel.city}, ${hotel.district}. ${hotel.name}. ${hotel.description} Otopark: ${hotel.parkingNote}. Ulaşım: ${hotel.shuttleNote}."
                    voice.toggleSpeak(hotel.id, hotel.name, script)
                },
                testTag = "listen_${hotel.id}"
            )
            OutlinedButton(
                onClick = onOpenMaps,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("map_${hotel.id}"),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MetallicGold),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldBright)
            ) {
                Icon(Icons.Rounded.Navigation, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Haritada Aç", style = MaterialTheme.typography.labelLarge, maxLines = 1)
            }
        }
    }
}
