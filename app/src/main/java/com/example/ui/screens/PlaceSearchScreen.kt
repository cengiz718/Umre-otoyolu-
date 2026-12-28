package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.GuideItem
import com.example.data.PlaceCategory
import com.example.data.PlaceSearchRepository
import com.example.data.SearchablePlace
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
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlateText
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

@Composable
fun PlaceSearchScreen(
    initialCategory: PlaceCategory = PlaceCategory.ALL,
    guideItems: List<GuideItem> = emptyList(),
    favoriteIds: Set<String> = emptySet(),
    onToggleFavorite: (String) -> Unit = {},
    isDeviceOnline: Boolean = true,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedCategory by remember { mutableStateOf(initialCategory) }
    var selectedCity by remember { mutableStateOf("Tümü") }
    var query by remember { mutableStateOf("") }
    var onlyFavorites by remember { mutableStateOf(false) }

    var aiResults by remember { mutableStateOf<List<SearchablePlace>>(emptyList()) }
    var isSearchingAi by remember { mutableStateOf(false) }
    var aiError by remember { mutableStateOf<String?>(null) }

    val allLocalPlaces = remember(guideItems) {
        PlaceSearchRepository.mergeWithGuideItems(guideItems)
    }

    val filteredPlaces = remember(allLocalPlaces, aiResults, selectedCategory, selectedCity, query, onlyFavorites, favoriteIds) {
        val combined = aiResults + allLocalPlaces
        val q = query.trim().lowercase()
        combined.filter { place ->
            val catOk = selectedCategory == PlaceCategory.ALL || place.category == selectedCategory
            val cityOk = when (selectedCity) {
                "Tümü", "Yakınımda" -> true
                else -> place.city.equals(selectedCity, ignoreCase = true) ||
                    place.districtOrRoute.contains(selectedCity, ignoreCase = true)
            }
            val favOk = !onlyFavorites || favoriteIds.contains(place.id)
            val queryOk = q.isBlank() ||
                place.name.lowercase().contains(q) ||
                place.city.lowercase().contains(q) ||
                place.districtOrRoute.lowercase().contains(q) ||
                place.description.lowercase().contains(q) ||
                place.tip.lowercase().contains(q) ||
                place.tags.any { it.lowercase().contains(q) }
            catOk && cityOk && favOk && queryOk
        }
    }

    fun openGoogleMapsSearch(searchQuery: String) {
        val encoded = Uri.encode(searchQuery)
        val geoIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$encoded"))
        val webIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://www.google.com/maps/search/?api=1&query=$encoded")
        )
        try {
            if (geoIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(geoIntent)
            } else {
                context.startActivity(webIntent)
            }
        } catch (_: Exception) {
            try {
                context.startActivity(webIntent)
            } catch (_: Exception) {
            }
        }
    }

    fun buildMapsQuery(): String {
        val catWord = selectedCategory.mapsKeyword
        val locationWord = when (selectedCity) {
            "Tümü" -> if (query.isBlank()) "Makkah Madinah" else ""
            "Yakınımda" -> "near me"
            "Yol Üzeri" -> "Saudi Arabia highway"
            else -> selectedCity
        }
        return listOf(query.trim(), catWord, locationWord)
            .filter { it.isNotBlank() }
            .joinToString(" ")
    }

    fun runAiPlaceSearch() {
        if (!isDeviceOnline) {
            aiError = "Canlı öneri araması için internet gerekir. Çevrimdışı rehberden arama yapmaya devam edebilirsiniz."
            return
        }
        isSearchingAi = true
        aiError = null
        val catLabel = if (selectedCategory == PlaceCategory.ALL) "otel, restoran, alışveriş ve yakıt istasyonu" else selectedCategory.label
        val cityLabel = if (selectedCity == "Tümü" || selectedCity == "Yakınımda") "Mekke, Medine ve Türkiye-Suudi karayolu güzergahı" else selectedCity
        val userTerm = query.trim().ifBlank { "en çok tercih edilen güvenli ve aile dostu yerler" }

        scope.launch {
            try {
                val model = Firebase.ai.generativeModel(
                    modelName = "gemini-2.5-flash",
                    generationConfig = generationConfig {
                        temperature = 0.25f
                    },
                    tools = listOf(Tool.googleSearch())
                )
                val prompt = """
                    Türkiye'den kendi aracıyla Umreye giden aileler için "$cityLabel" bölgesinde "$catLabel" kategorisinde "$userTerm" aramasıyla eşleşen 5 gerçek mekan öner.
                    SADECE geçerli bir JSON dizisi döndür (markdown/backtick ekleme):
                    [{"name":"...","category":"hotel|restaurant|shopping|fuel","city":"...","district":"...","priceHint":"...","description":"...","tip":"...","mapsQuery":"..."}]
                    Tüm metinler Türkçe olsun. Uydurma yer yazma.
                """.trimIndent()

                val response = withTimeout(25_000L) {
                    model.generateContent(content { text(prompt) })
                }
                val raw = response.text.orEmpty()
                    .replace("```json", "")
                    .replace("```", "")
                    .trim()
                val start = raw.indexOf('[')
                val end = raw.lastIndexOf(']')
                if (start >= 0 && end > start) {
                    val arr = JSONArray(raw.substring(start, end + 1))
                    val parsed = buildList {
                        for (i in 0 until arr.length()) {
                            val obj = arr.optJSONObject(i) ?: continue
                            val name = obj.optString("name").trim()
                            if (name.isBlank()) continue
                            add(
                                SearchablePlace(
                                    id = "ai_${System.currentTimeMillis()}_$i",
                                    name = name,
                                    category = PlaceCategory.fromId(obj.optString("category", selectedCategory.id)),
                                    city = obj.optString("city", selectedCity),
                                    districtOrRoute = obj.optString("district", "Canlı Öneri"),
                                    priceHint = obj.optString("priceHint", "Güncel bilgi"),
                                    ratingHint = "Canlı Web Önerisi",
                                    description = obj.optString("description"),
                                    tip = obj.optString("tip"),
                                    mapsQuery = obj.optString("mapsQuery", "$name $cityLabel"),
                                    isAiResult = true
                                )
                            )
                        }
                    }
                    if (parsed.isNotEmpty()) {
                        aiResults = parsed
                    } else {
                        aiError = "Eşleşen canlı sonuç bulunamadı. Farklı bir kelimeyle deneyin."
                    }
                } else {
                    aiError = "Canlı sonuç işlenemedi. Haritalarda Ara butonunu kullanabilirsiniz."
                }
            } catch (e: Exception) {
                aiError = "Canlı arama tamamlanamadı. Çevrimdışı sonuçlar gösteriliyor."
            } finally {
                isSearchingAi = false
            }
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
                        modifier = Modifier.testTag("place_search_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Geri dön",
                            tint = GoldBright
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Mekan & Hizmet Arama",
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Otel • Restoran • Alışveriş • Yakıt İstasyonu",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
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
            // 4 Quick Category Tile Grid (Aero style)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickCategoryTile(
                        label = "Otel",
                        icon = Icons.Rounded.Hotel,
                        accent = MetallicGold,
                        selected = selectedCategory == PlaceCategory.HOTEL,
                        onClick = {
                            selectedCategory = if (selectedCategory == PlaceCategory.HOTEL) PlaceCategory.ALL else PlaceCategory.HOTEL
                        },
                        modifier = Modifier.weight(1f).testTag("place_tile_hotel")
                    )
                    QuickCategoryTile(
                        label = "Restoran",
                        icon = Icons.Rounded.Restaurant,
                        accent = Color(0xFFFF9F43),
                        selected = selectedCategory == PlaceCategory.RESTAURANT,
                        onClick = {
                            selectedCategory = if (selectedCategory == PlaceCategory.RESTAURANT) PlaceCategory.ALL else PlaceCategory.RESTAURANT
                        },
                        modifier = Modifier.weight(1f).testTag("place_tile_restaurant")
                    )
                    QuickCategoryTile(
                        label = "Alışveriş",
                        icon = Icons.Rounded.ShoppingBag,
                        accent = Color(0xFF6DA4F5),
                        selected = selectedCategory == PlaceCategory.SHOPPING,
                        onClick = {
                            selectedCategory = if (selectedCategory == PlaceCategory.SHOPPING) PlaceCategory.ALL else PlaceCategory.SHOPPING
                        },
                        modifier = Modifier.weight(1f).testTag("place_tile_shopping")
                    )
                    QuickCategoryTile(
                        label = "Yakıt",
                        icon = Icons.Rounded.LocalGasStation,
                        accent = EmeraldSuccess,
                        selected = selectedCategory == PlaceCategory.FUEL,
                        onClick = {
                            selectedCategory = if (selectedCategory == PlaceCategory.FUEL) PlaceCategory.ALL else PlaceCategory.FUEL
                        },
                        modifier = Modifier.weight(1f).testTag("place_tile_fuel")
                    )
                }
            }

            // Search Input & Live Action Card
            item {
                GoldAccentCard(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = {
                            Text(
                                text = when (selectedCategory) {
                                    PlaceCategory.HOTEL -> "Otel, otopark, Aziziye, Merkeziye..."
                                    PlaceCategory.RESTAURANT -> "Al-Baik, Türk mutfağı, çorba..."
                                    PlaceCategory.SHOPPING -> "Hurma, Bin Dawood, AVM, SIM..."
                                    PlaceCategory.FUEL -> "SASCO, 95 oktan, mescit, bakım..."
                                    PlaceCategory.ALL -> "Otel, restoran, AVM veya yakıt ara..."
                                },
                                color = SlateText
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = GoldBright)
                        },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Rounded.Clear, contentDescription = "Temizle", tint = SlateText)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MetallicGold,
                            unfocusedBorderColor = NavyOutline,
                            focusedTextColor = IvoryText,
                            unfocusedTextColor = IvoryText,
                            focusedContainerColor = ObsidianBlack.copy(alpha = 0.65f),
                            unfocusedContainerColor = ObsidianBlack.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("place_search_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Action Buttons Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GoldPrimaryButton(
                            text = "Haritalarda Ara",
                            icon = Icons.Rounded.Map,
                            onClick = { openGoogleMapsSearch(buildMapsQuery()) },
                            modifier = Modifier.weight(1f),
                            testTag = "place_open_maps_button"
                        )
                        OutlinedButton(
                            onClick = { runAiPlaceSearch() },
                            enabled = !isSearchingAi,
                            border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                            modifier = Modifier.testTag("place_ai_search_button")
                        ) {
                            if (isSearchingAi) {
                                CircularProgressIndicator(
                                    color = EmeraldSuccess,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = "Canlı öneri bul",
                                    tint = EmeraldSuccess,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Canlı Bul",
                                color = EmeraldSuccess,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    if (!isDeviceOnline) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Çevrimdışı mod: Kayıtlı ${allLocalPlaces.size} mekan içinde anında arama yapabilirsiniz.",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateText
                        )
                    }
                }
            }

            // City + Favorites Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = onlyFavorites,
                        onClick = { onlyFavorites = !onlyFavorites },
                        leadingIcon = {
                            Icon(
                                imageVector = if (onlyFavorites) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text("Favoriler", maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldTintBg,
                            selectedLabelColor = GoldBright,
                            selectedLeadingIconColor = GoldBright,
                            containerColor = MidnightNavy,
                            labelColor = SlateText
                        ),
                        modifier = Modifier.testTag("place_filter_favorites")
                    )
                    PlaceSearchRepository.cityFilters.forEach { city ->
                        val selected = selectedCity == city
                        FilterChip(
                            selected = selected,
                            onClick = { selectedCity = city },
                            label = { Text(city, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MetallicGold,
                                selectedLabelColor = ObsidianBlack,
                                containerColor = MidnightNavy,
                                labelColor = SlateText
                            ),
                            modifier = Modifier.testTag("place_city_$city")
                        )
                    }
                }
            }

            if (!aiError.isNullOrBlank()) {
                item {
                    CrimsonAlertCard(
                        title = "Canlı Arama Bilgisi",
                        message = aiError!!
                    )
                }
            }

            // Result count header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${filteredPlaces.size} mekan bulundu",
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    if (aiResults.isNotEmpty()) {
                        Text(
                            text = "Canlı sonuçlar temizle",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateText,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { aiResults = emptyList() }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            if (filteredPlaces.isEmpty()) {
                item {
                    MetallicCard(borderColor = NavyOutline) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = "Bu filtreyle kayıtlı mekan bulunamadı",
                                style = MaterialTheme.typography.titleSmall,
                                color = IvoryText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Haritalarda Ara ile canlı konumları görebilir veya Canlı Bul ile yapay zeka araması yapabilirsiniz.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateText
                            )
                        }
                    }
                }
            } else {
                items(filteredPlaces, key = { it.id }) { place ->
                    PlaceResultCard(
                        place = place,
                        isFavorite = favoriteIds.contains(place.id),
                        onToggleFavorite = { onToggleFavorite(place.id) },
                        onOpenMaps = { openGoogleMapsSearch(place.mapsQuery) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}

@Composable
private fun QuickCategoryTile(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) accent.copy(alpha = 0.22f) else MidnightNavy,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) accent else NavyOutline
        ),
        shadowElevation = if (selected) 4.dp else 0.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (selected) accent else accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) ObsidianBlack else accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) IvoryText else SlateText,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PlaceResultCard(
    place: SearchablePlace,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onOpenMaps: () -> Unit
) {
    val accent = when (place.category) {
        PlaceCategory.HOTEL -> MetallicGold
        PlaceCategory.RESTAURANT -> Color(0xFFFF9F43)
        PlaceCategory.SHOPPING -> Color(0xFF6DA4F5)
        PlaceCategory.FUEL -> EmeraldSuccess
        PlaceCategory.ALL -> GoldBright
    }

    MetallicCard(
        borderColor = if (place.isAiResult) EmeraldSuccess.copy(alpha = 0.6f) else NavyOutline,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = place.category.icon,
                    contentDescription = place.category.label,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = place.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = IvoryText,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (place.isAiResult) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = EmeraldContainer
                        ) {
                            Text(
                                text = "CANLI",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldSuccess,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "${place.city} • ${place.districtOrRoute}",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
            }
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("place_fav_${place.id}")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = if (isFavorite) "Favoriden çıkar" else "Favoriye ekle",
                    tint = if (isFavorite) GoldBright else SlateText
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = place.description,
            style = MaterialTheme.typography.bodySmall,
            color = IvoryText.copy(alpha = 0.9f)
        )

        if (place.priceHint.isNotBlank() || place.ratingHint.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (place.priceHint.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = GoldTintBg,
                        border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = place.priceHint,
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldBright,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }

        if (place.tip.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "İpucu: ${place.tip}",
                style = MaterialTheme.typography.labelSmall,
                color = SlateText
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
            onClick = onOpenMaps,
            border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("place_directions_${place.id}")
        ) {
            Icon(
                imageVector = Icons.Rounded.Directions,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Haritada Aç / Yol Tarifi",
                color = accent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
