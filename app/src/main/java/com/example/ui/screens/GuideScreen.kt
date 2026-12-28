package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.LocalParking
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.AppSeedData
import com.example.data.GuideItem
import com.example.data.VoiceGuideController
import com.example.data.VoiceSegment
import com.example.data.rememberVoiceGuideController
import com.example.viewmodel.GuideResearchViewModel
import com.example.ui.components.AsyncAssetBanner
import com.example.ui.components.MetallicCard
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldTintBg
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlateText

@Composable
fun GuideScreen(
    seedData: AppSeedData?,
    favoriteIds: Set<String>,
    onToggleFavorite: (String) -> Unit,
    isDeviceOnline: Boolean = true,
    onOpenCompanionTools: () -> Unit = {},
    modifier: Modifier = Modifier,
    researchViewModel: GuideResearchViewModel = viewModel()
) {
    val voice = rememberVoiceGuideController()
    val selectedTopic by researchViewModel.selectedTopic.collectAsStateWithLifecycle()
    val researchState by researchViewModel.uiState.collectAsStateWithLifecycle()
    val lastUpdatedMs by researchViewModel.lastUpdatedMs.collectAsStateWithLifecycle()

    LaunchedEffect(isDeviceOnline) {
        researchViewModel.maybeAutoRefresh(isDeviceOnline)
    }

    var selectedSection by remember { mutableIntStateOf(0) }
    val sectionTitles = listOf("Umre & Dualar", "Oteller", "Ziyaret Yerleri", "Sınır & Yol", "Yemek & Mola", "Güncel Araştır", "Dini Bilgiler")
    val sectionIcons = listOf(
        Icons.Rounded.Mosque,
        Icons.Rounded.Hotel,
        Icons.Rounded.Place,
        Icons.Rounded.DirectionsCar,
        Icons.Rounded.LocationOn,
        Icons.Rounded.AutoAwesome,
        Icons.Rounded.MenuBook
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScrollableTabRow(
                selectedTabIndex = selectedSection,
                containerColor = ObsidianBlack,
                contentColor = GoldBright,
                edgePadding = 12.dp,
                indicator = { tabPositions ->
                    if (selectedSection in tabPositions.indices) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedSection]),
                            color = MetallicGold,
                            height = 2.5.dp
                        )
                    }
                },
                divider = {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(NavyOutline.copy(alpha = 0.5f))
                    )
                }
            ) {
                sectionTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedSection == index,
                        onClick = { selectedSection = index },
                        modifier = Modifier.testTag("guide_tab_$index"),
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = sectionIcons[index],
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (selectedSection == index) GoldBright else SlateText
                                )
                                Text(
                                    text = title,
                                    maxLines = 1,
                                    color = if (selectedSection == index) GoldBright else SlateText,
                                    fontWeight = if (selectedSection == index) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    )
                }
            }

            when (selectedSection) {
                0 -> UmrahAndDuasSection(
                    voice = voice,
                    onOpenCompanionTools = onOpenCompanionTools
                )
                1 -> RecommendedHotelsSection(
                    favoriteIds = favoriteIds,
                    onToggleFavorite = onToggleFavorite,
                    voice = voice
                )
                2 -> ZiyaratSection(voice = voice)
                3 -> BorderRoadGuideSection(voice = voice)
                4 -> AccommodationAndFoodSection(
                    seedData = seedData,
                    favoriteIds = favoriteIds,
                    onToggleFavorite = onToggleFavorite,
                    voice = voice
                )
                5 -> LiveResearchSection(
                    selectedTopic = selectedTopic,
                    uiState = researchState,
                    lastUpdatedMs = lastUpdatedMs,
                    isDeviceOnline = isDeviceOnline,
                    voice = voice,
                    onSelectTopic = { researchViewModel.selectTopic(it) },
                    onRefreshClick = { researchViewModel.runResearch(it) }
                )
                6 -> UmrahDiniBilgilerSection(voice = voice)
            }
        }

        // Sticky floating voice mini-player bar
        VoiceMiniPlayerBar(
            controller = voice,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun AccommodationAndFoodSection(
    seedData: AppSeedData?,
    favoriteIds: Set<String>,
    onToggleFavorite: (String) -> Unit,
    voice: VoiceGuideController
) {
    val allItems = seedData?.guideItems.orEmpty()
    val cities = listOf("Tümü", "Favoriler", "Şam", "Amman", "Tebük", "Medine", "Mekke")
    val categories = listOf("Tümü", "Konaklama", "Yemek", "Dinlenme Tesisi")
    var selectedCity by remember { mutableStateOf("Tümü") }
    var selectedCategory by remember { mutableStateOf("Tümü") }

    val filtered = allItems.filter { item ->
        val cityOk = when (selectedCity) {
            "Tümü" -> true
            "Favoriler" -> favoriteIds.contains(item.id)
            else -> item.city == selectedCity
        }
        val catOk = selectedCategory == "Tümü" || item.category == selectedCategory
        cityOk && catOk
    }

    val playlist = remember(filtered) {
        filtered.map {
            VoiceSegment(
                id = it.id,
                title = "${it.city}: ${it.title}",
                text = "${it.city}, ${it.category}. ${it.title}. ${it.description} Fiyat aralığı: ${it.priceRange}. İpucu: ${it.tip}"
            )
        }
    }
    val isPlaylistActive = voice.isSpeaking && voice.playlistSize > 0 && filtered.any { it.id == voice.activeId }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // City Filter Chips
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
                                if (city == "Favoriler") "Favoriler (${favoriteIds.size})" else city,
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

        // Category Filter Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldTintBg,
                            selectedLabelColor = GoldBright
                        )
                    )
                }
            }
        }

        // Play all voice banner
        if (filtered.isNotEmpty()) {
            item {
                VoicePlayAllBanner(
                    title = "Konaklama & Yemek Önerilerini Dinle",
                    subtitle = "Listelenen ${filtered.size} öneriyi fiyat ve ipuçlarıyla sesli dinleyin",
                    isPlaying = isPlaylistActive,
                    onTogglePlayAll = {
                        if (isPlaylistActive) voice.stop() else voice.speakPlaylist(playlist)
                    },
                    testTag = "guide_play_all_places"
                )
            }
        }

        // Featured visual pair for Makkah & Madinah
        if (selectedCity == "Tümü" || selectedCity == "Mekke" || selectedCity == "Medine") {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GuideCityPhotoCard(
                        title = "Mekke",
                        subtitle = "~80 SAR / gece • 40 SAR yemek",
                        drawableRes = R.drawable.img_guide_makkah,
                        cd = stringResource(R.string.cd_guide_makkah),
                        modifier = Modifier.weight(1f)
                    )
                    GuideCityPhotoCard(
                        title = "Medine",
                        subtitle = "250-350 SAR / gece",
                        drawableRes = R.drawable.img_guide_madinah,
                        cd = stringResource(R.string.cd_guide_madinah),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                MetallicCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BookmarkBorder,
                            contentDescription = null,
                            tint = MetallicGold,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Bu filtrede henüz kayıt yok", style = MaterialTheme.typography.titleSmall, color = IvoryText)
                        Text(
                            "Rehber kartlarındaki yer imi ikonuna dokunarak favorilerinize ekleyebilirsiniz.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateText
                        )
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { item ->
                GuideItemCard(
                    item = item,
                    isFavorite = favoriteIds.contains(item.id),
                    voice = voice,
                    onToggleFavorite = { onToggleFavorite(item.id) }
                )
            }
        }
    }
}

@Composable
private fun GuideCityPhotoCard(
    title: String,
    subtitle: String,
    drawableRes: Int,
    cd: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.clip(RoundedCornerShape(18.dp))
    ) {
        AsyncAssetBanner(
            drawableRes = drawableRes,
            contentDescription = cd,
            aspectRatioValue = 4f / 3f
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = GoldBright, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = IvoryText)
        }
    }
}

@Composable
private fun GuideItemCard(
    item: GuideItem,
    isFavorite: Boolean,
    voice: VoiceGuideController,
    onToggleFavorite: () -> Unit
) {
    val isPlaying = voice.isSpeaking && voice.activeId == item.id
    MetallicCard(
        borderColor = if (isPlaying) GoldBright else NavyOutline,
        contentPadding = PaddingValues(14.dp)
    ) {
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
                            text = "${item.city} • ${item.category}",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldBright,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = item.country,
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateText
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = IvoryText,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MetallicGold.copy(alpha = 0.9f)
                )
            }
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("fav_${item.id}")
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
            text = item.description,
            style = MaterialTheme.typography.bodySmall,
            color = IvoryText.copy(alpha = 0.9f)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MidnightNavy
            ) {
                Text(
                    text = item.priceRange,
                    style = MaterialTheme.typography.labelMedium,
                    color = EmeraldSuccess,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            if (item.parking) {
                Icon(Icons.Rounded.LocalParking, contentDescription = "Otopark var", tint = SlateText, modifier = Modifier.size(16.dp))
            }
            if (item.familyFriendly) {
                Icon(Icons.Rounded.FamilyRestroom, contentDescription = "Aileye uygun", tint = SlateText, modifier = Modifier.size(16.dp))
            }
            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = MetallicGold, modifier = Modifier.size(14.dp))
            Text(
                text = item.haramAccess,
                style = MaterialTheme.typography.labelSmall,
                color = SlateText,
                maxLines = 1
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.Top) {
            Icon(Icons.Rounded.TipsAndUpdates, contentDescription = null, tint = GoldBright, modifier = Modifier.size(15.dp).padding(top = 2.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(item.tip, style = MaterialTheme.typography.labelSmall, color = SlateText)
        }
        Spacer(modifier = Modifier.height(10.dp))
        VoiceListenButton(
            label = "Sesli Dinle",
            isActive = isPlaying,
            onClick = {
                voice.toggleSpeak(
                    id = item.id,
                    title = "${item.city}: ${item.title}",
                    text = "${item.city}, ${item.category}. ${item.title}. ${item.description} Fiyat aralığı: ${item.priceRange}. İpucu: ${item.tip}"
                )
            },
            testTag = "listen_${item.id}"
        )
    }
}
