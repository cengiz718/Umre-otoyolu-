package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CalculatorInputs
import com.example.data.CostBreakdown
import com.example.data.FormatUtils
import com.example.data.TourAgencyOffer
import com.example.data.TourComparisonSnapshot
import com.example.data.TourTierFilter
import com.example.ui.components.CrimsonAlertCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.MetallicCard
import com.example.ui.theme.ChartPlannedTrack
import com.example.ui.theme.CrimsonContainer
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
import com.example.ui.theme.SoftCrimson
import com.example.viewmodel.TourComparisonUiState

@Composable
fun TourComparisonSection(
    inputs: CalculatorInputs,
    breakdown: CostBreakdown,
    uiState: TourComparisonUiState,
    isDeviceOnline: Boolean,
    onRefreshClick: () -> Unit,
    onAddManualOffer: ((agency: String, pkg: String, duration: String, tier: String, minUsd: Double, maxUsd: Double, note: String, url: String) -> Unit)? = null,
    onDeleteManualOffer: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedFilter by remember { mutableStateOf(TourTierFilter.ALL) }
    var showAddAdminDialog by remember { mutableStateOf(false) }

    val snapshot: TourComparisonSnapshot = when (uiState) {
        is TourComparisonUiState.Ready -> uiState.snapshot
        is TourComparisonUiState.Loading -> uiState.previous
        is TourComparisonUiState.Error -> uiState.fallback
    }
    val isLoading = uiState is TourComparisonUiState.Loading

    val filteredOffers = remember(snapshot.offers, selectedFilter) {
        when (selectedFilter) {
            TourTierFilter.ALL -> snapshot.offers
            TourTierFilter.ECONOMIC -> snapshot.offers.filter { it.tier == "ECONOMIC" }
            TourTierFilter.NEAR -> snapshot.offers.filter { it.tier == "NEAR" }
            TourTierFilter.LONG -> snapshot.offers.filter { it.tier == "LONG" }
        }.sortedBy { it.minUsdPerPerson }
            .ifEmpty { snapshot.offers.sortedBy { it.minUsdPerPerson } }
    }

    val cheapestOffer = filteredOffers.minByOrNull { it.minUsdPerPerson }
    val highestOffer = filteredOffers.maxByOrNull { it.maxUsdPerPerson }
    val carPerPersonUsd = breakdown.perPersonUsd

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Main Comparison & Live Research Header Card
        MetallicCard(borderColor = EmeraldSuccess.copy(alpha = 0.42f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FlightTakeoff,
                        contentDescription = null,
                        tint = EmeraldSuccess,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Tur Şirketleri Güncel Kıyaslama",
                            style = MaterialTheme.typography.titleSmall,
                            color = IvoryText,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Kişi başı USD & TL • ${inputs.personCount} kişi / ${inputs.totalDays} gün",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateText
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                val badgeText = when {
                    snapshot.isDefaultSeed -> "2026 Baz Verisi"
                    snapshot.isWebGrounded -> "Canlı Web Kaynaklı"
                    else -> "AI Derlemesi"
                }
                val badgeBg = if (!snapshot.isDefaultSeed && snapshot.isWebGrounded) {
                    EmeraldContainer
                } else {
                    GoldTintBg
                }
                val badgeColor = if (!snapshot.isDefaultSeed && snapshot.isWebGrounded) {
                    EmeraldSuccess
                } else {
                    GoldBright
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = badgeBg,
                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            if (snapshot.updatedAtMs > 0L) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Son güncelleme: ${FormatUtils.formatDateTime(snapshot.updatedAtMs)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = SlateText
                )
            }

            if (snapshot.summary.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = snapshot.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = IvoryText.copy(alpha = 0.9f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            GoldPrimaryButton(
                text = if (isLoading) "Güncel Fiyatlar Araştırılıyor..." else "Güncel Tur Fiyatlarını Araştır",
                icon = if (isLoading) Icons.Rounded.AutoAwesome else Icons.Rounded.Refresh,
                enabled = !isLoading && isDeviceOnline,
                onClick = onRefreshClick,
                modifier = Modifier.fillMaxWidth(),
                testTag = "refresh_tour_prices_button"
            )

            if (onAddManualOffer != null) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { showAddAdminDialog = true },
                    border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_add_tour_offer_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Admin Manuel Fiyat Ekle",
                        color = GoldBright,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (!isDeviceOnline) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Çevrimdışı modda kayıtlı araştırma fiyatları gösteriliyor.",
                    style = MaterialTheme.typography.labelSmall,
                    color = SlateText
                )
            }

            if (uiState is TourComparisonUiState.Loading) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MidnightNavy, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        color = GoldBright,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = uiState.message,
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldBright
                    )
                }
            }

            if (uiState is TourComparisonUiState.Error) {
                Spacer(modifier = Modifier.height(10.dp))
                CrimsonAlertCard(
                    title = "Güncelleme Alınamadı",
                    message = uiState.message,
                    icon = Icons.Rounded.ErrorOutline
                )
            }

            // Tier filter chips
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TourTierFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter.label, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MetallicGold,
                            selectedLabelColor = ObsidianBlack,
                            containerColor = MidnightNavy,
                            labelColor = SlateText
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedFilter == filter,
                            borderColor = NavyOutline,
                            selectedBorderColor = MetallicGold
                        ),
                        modifier = Modifier.testTag("tour_filter_${filter.name}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = NavyOutline.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(12.dp))

            // Multi-agency comparative horizontal bar chart
            MultiAgencyComparisonChart(
                carPerPersonUsd = carPerPersonUsd,
                offers = filteredOffers.take(6)
            )

            // Savings / delta summary banner
            if (cheapestOffer != null && highestOffer != null) {
                Spacer(modifier = Modifier.height(12.dp))
                val minDiffPerPerson = cheapestOffer.minUsdPerPerson - carPerPersonUsd
                val maxDiffPerPerson = highestOffer.maxUsdPerPerson - carPerPersonUsd
                val isCheaperThanAll = minDiffPerPerson > 0.0
                val isInsideRange = !isCheaperThanAll && maxDiffPerPerson > 0.0
                val bannerBg = when {
                    isCheaperThanAll -> EmeraldContainer
                    isInsideRange -> GoldTintBg
                    else -> CrimsonContainer
                }
                val bannerAccent = when {
                    isCheaperThanAll -> EmeraldSuccess
                    isInsideRange -> GoldBright
                    else -> SoftCrimson
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = bannerBg,
                    border = BorderStroke(1.dp, bannerAccent.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = if (isCheaperThanAll) Icons.Rounded.Savings else Icons.Rounded.DirectionsCar,
                            contentDescription = null,
                            tint = bannerAccent,
                            modifier = Modifier.size(20.dp).padding(top = 2.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            val headline = when {
                                isCheaperThanAll -> {
                                    "Kişi başı ${FormatUtils.formatUsd(minDiffPerPerson)} – ${FormatUtils.formatUsd(maxDiffPerPerson)} tasarruf!"
                                }
                                isInsideRange -> {
                                    "Arabanla Umre (${FormatUtils.formatUsd(carPerPersonUsd)}), seçili paketlerin ortasında."
                                }
                                else -> {
                                    "Seçili en uygun paket kişi başı ${FormatUtils.formatUsd(-minDiffPerPerson)} daha ekonomik."
                                }
                            }
                            Text(
                                text = headline,
                                style = MaterialTheme.typography.titleSmall,
                                color = bannerAccent,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            val groupMinDelta = minDiffPerPerson * inputs.personCount
                            val detail = when {
                                isCheaperThanAll -> {
                                    "En düşük acente paketi (${cheapestOffer.agencyName} ${FormatUtils.formatUsd(cheapestOffer.minUsdPerPerson)}) ile kıyaslandığında ${inputs.personCount} kişilik grupta toplam en az ${FormatUtils.formatUsd(groupMinDelta)} (${FormatUtils.formatTry(groupMinDelta * inputs.usdToTry)}) avantaj."
                                }
                                isInsideRange -> {
                                    "Yüksek paketlere göre ${inputs.personCount} kişide ${FormatUtils.formatUsd(maxDiffPerPerson * inputs.personCount)} tasarruf sağlar. Araçta kişi sayısını artırarak maliyeti düşürebilirsiniz."
                                }
                                else -> {
                                    "1-2 kişi seyahatte araç sabit giderleri (sigorta, yakıt) kişi başı payı büyütür. Kişi sayısını artırarak veya konaklama gecesini ayarlayarak kıyaslayabilirsiniz."
                                }
                            }
                            Text(
                                text = detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = IvoryText.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }
        }

        // Individual Agency Offer Cards
        filteredOffers.forEach { offer ->
            TourAgencyOfferCard(
                offer = offer,
                carPerPersonUsd = carPerPersonUsd,
                usdToTry = inputs.usdToTry,
                onOpenUrl = { url ->
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    } catch (_: Exception) {
                    }
                },
                onDeleteAdmin = if (offer.isManualAdmin && onDeleteManualOffer != null) {
                    { onDeleteManualOffer(offer.id) }
                } else null
            )
        }

        // Transparent footnote
        Text(
            text = "Not: Acente fiyatları 4 kişilik oda esas alınarak kişi başı gösterilir. 2-3 kişilik oda, Ramazan/sömestr yoğunluğu, otel yıldızı ve uçuş şehrine göre fiyatlar değişiklik gösterebilir. Kesin tutar için ilgili kurumun resmi sitesinden teyit ediniz.",
            style = MaterialTheme.typography.labelSmall,
            color = SlateText,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }

    if (showAddAdminDialog && onAddManualOffer != null) {
        AdminManualOfferDialog(
            onDismiss = { showAddAdminDialog = false },
            onSave = { agency, pkg, duration, tier, minUsd, maxUsd, note, url ->
                onAddManualOffer(agency, pkg, duration, tier, minUsd, maxUsd, note, url)
                showAddAdminDialog = false
            }
        )
    }
}

@Composable
private fun MultiAgencyComparisonChart(
    carPerPersonUsd: Double,
    offers: List<TourAgencyOffer>
) {
    val maxScale = maxOf(
        carPerPersonUsd,
        offers.maxOfOrNull { it.maxUsdPerPerson } ?: 2000.0,
        1000.0
    ) * 1.10

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Highlighted User Car Umrah Bar
        ComparisonBarRow(
            label = "Arabanla Umre (Siz)",
            subLabel = "Hesaplanan maliyet",
            minValue = carPerPersonUsd,
            maxValue = carPerPersonUsd,
            maxScale = maxScale,
            barColor = MetallicGold,
            valueText = FormatUtils.formatUsd(carPerPersonUsd),
            highlight = true
        )

        offers.forEach { offer ->
            val shortAgency = offer.agencyName
                .replace("İşleri Başkanlığı", "")
                .replace("Turizm", "")
                .trim()
            val barColor = when {
                offer.minUsdPerPerson > carPerPersonUsd -> Color(0xFF5D8CE0)
                offer.maxUsdPerPerson >= carPerPersonUsd -> GoldBright.copy(alpha = 0.72f)
                else -> SoftCrimson
            }
            val valueLabel = if (offer.maxUsdPerPerson > offer.minUsdPerPerson + 1.0) {
                "${FormatUtils.formatUsd(offer.minUsdPerPerson)}–${FormatUtils.formatUsd(offer.maxUsdPerPerson)}"
            } else {
                FormatUtils.formatUsd(offer.minUsdPerPerson)
            }
            ComparisonBarRow(
                label = "$shortAgency • ${offer.durationLabel}",
                subLabel = offer.packageTitle,
                minValue = offer.minUsdPerPerson,
                maxValue = offer.maxUsdPerPerson,
                maxScale = maxScale,
                barColor = barColor,
                valueText = valueLabel,
                highlight = false
            )
        }
    }
}

@Composable
private fun ComparisonBarRow(
    label: String,
    subLabel: String,
    minValue: Double,
    maxValue: Double,
    maxScale: Double,
    barColor: Color,
    valueText: String,
    highlight: Boolean
) {
    val minFraction = (minValue / maxScale).toFloat().coerceIn(0.03f, 1f)
    val maxFraction = (maxValue / maxScale).toFloat().coerceIn(minFraction, 1f)

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (highlight) GoldBright else IvoryText,
                    fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!highlight) {
                    Text(
                        text = subLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                color = if (highlight) GoldBright else IvoryText,
                fontWeight = if (highlight) FontWeight.Bold else FontWeight.SemiBold
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (highlight) 14.dp else 11.dp)
        ) {
            val radius = CornerRadius(size.height / 2f, size.height / 2f)
            drawRoundRect(
                color = ChartPlannedTrack,
                topLeft = Offset.Zero,
                size = Size(size.width, size.height),
                cornerRadius = radius
            )
            if (maxFraction > minFraction) {
                drawRoundRect(
                    color = barColor.copy(alpha = 0.35f),
                    topLeft = Offset.Zero,
                    size = Size(size.width * maxFraction, size.height),
                    cornerRadius = radius
                )
            }
            drawRoundRect(
                color = barColor,
                topLeft = Offset.Zero,
                size = Size(size.width * minFraction, size.height),
                cornerRadius = radius
            )
        }
    }
}

@Composable
private fun TourAgencyOfferCard(
    offer: TourAgencyOffer,
    carPerPersonUsd: Double,
    usdToTry: Double,
    onOpenUrl: (String) -> Unit,
    onDeleteAdmin: (() -> Unit)? = null
) {
    val diffFromMin = offer.minUsdPerPerson - carPerPersonUsd
    val diffFromMax = offer.maxUsdPerPerson - carPerPersonUsd

    val (deltaText, deltaColor, deltaBg) = when {
        diffFromMin > 1.0 -> Triple(
            "+${FormatUtils.formatUsd(diffFromMin)} tasarruf",
            EmeraldSuccess,
            EmeraldContainer
        )
        diffFromMax >= 0.0 -> Triple(
            "Benzer bantta",
            GoldBright,
            GoldTintBg
        )
        else -> Triple(
            "${FormatUtils.formatUsd(-diffFromMin)} daha uygun",
            SoftCrimson,
            CrimsonContainer
        )
    }

    MetallicCard(
        contentPadding = PaddingValues(14.dp),
        borderColor = if (offer.isManualAdmin) MetallicGold.copy(alpha = 0.7f) else if (diffFromMin > 1.0) NavyOutline else NavyOutline.copy(alpha = 0.7f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = offer.agencyName,
                        style = MaterialTheme.typography.titleSmall,
                        color = IvoryText,
                        fontWeight = FontWeight.Bold
                    )
                    if (offer.isManualAdmin) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = GoldTintBg,
                            border = BorderStroke(1.dp, MetallicGold)
                        ) {
                            Text(
                                text = "ADMIN",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldBright,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
                Text(
                    text = offer.packageTitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateText
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MidnightNavy,
                    border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = offer.durationLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldBright,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                if (onDeleteAdmin != null) {
                    IconButton(
                        onClick = onDeleteAdmin,
                        modifier = Modifier.testTag("delete_admin_offer_${offer.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "Admin fiyatını sil",
                            tint = SoftCrimson,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                val rangeUsd = if (offer.maxUsdPerPerson > offer.minUsdPerPerson + 1.0) {
                    "${FormatUtils.formatUsd(offer.minUsdPerPerson)} – ${FormatUtils.formatUsd(offer.maxUsdPerPerson)}"
                } else {
                    FormatUtils.formatUsd(offer.minUsdPerPerson)
                }
                Text(
                    text = rangeUsd,
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                    color = GoldBright,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "≈ ${FormatUtils.formatTry(offer.minUsdPerPerson * usdToTry)} başlangıç",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                    color = SlateText
                )
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = deltaBg,
                border = BorderStroke(1.dp, deltaColor.copy(alpha = 0.45f))
            ) {
                Text(
                    text = deltaText,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                    color = deltaColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                )
            }
        }

        if (offer.note.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = offer.note,
                style = MaterialTheme.typography.bodySmall,
                color = IvoryText.copy(alpha = 0.85f)
            )
        }

        if (offer.sourceUrl.startsWith("https://")) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = { onOpenUrl(offer.sourceUrl) },
                    modifier = Modifier.testTag("open_agency_${offer.id}")
                ) {
                    Text(
                        text = "Resmi Site",
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldBright
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.OpenInNew,
                        contentDescription = "${offer.agencyName} resmi sitesini aç",
                        tint = GoldBright,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminManualOfferDialog(
    onDismiss: () -> Unit,
    onSave: (agency: String, pkg: String, duration: String, tier: String, minUsd: Double, maxUsd: Double, note: String, url: String) -> Unit
) {
    var agencyName by remember { mutableStateOf("") }
    var packageTitle by remember { mutableStateOf("") }
    var durationLabel by remember { mutableStateOf("14 Gün") }
    var tier by remember { mutableStateOf("ECONOMIC") }
    var minUsdText by remember { mutableStateOf("") }
    var maxUsdText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var sourceUrl by remember { mutableStateOf("") }

    val minVal = minUsdText.replace(',', '.').toDoubleOrNull()
    val maxVal = maxUsdText.replace(',', '.').toDoubleOrNull() ?: minVal
    val canSave = agencyName.isNotBlank() && minVal != null && minVal > 0.0

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MetallicGold,
        unfocusedBorderColor = NavyOutline,
        focusedLabelColor = GoldBright,
        unfocusedLabelColor = SlateText,
        focusedTextColor = IvoryText,
        unfocusedTextColor = IvoryText
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MidnightNavy,
        title = {
            Text(
                text = "Admin Manuel Tur Fiyatı",
                color = GoldBright,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = agencyName,
                    onValueChange = { agencyName = it },
                    label = { Text("Acente Adı *") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth().testTag("admin_offer_agency")
                )
                OutlinedTextField(
                    value = packageTitle,
                    onValueChange = { packageTitle = it },
                    label = { Text("Paket Adı") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth().testTag("admin_offer_package")
                )
                OutlinedTextField(
                    value = durationLabel,
                    onValueChange = { durationLabel = it },
                    label = { Text("Süre (ör. 14 Gün)") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "ECONOMIC" to "Ekonomik",
                        "NEAR" to "Yakın Otel",
                        "LONG" to "Uzun Süreli"
                    ).forEach { (id, label) ->
                        FilterChip(
                            selected = tier == id,
                            onClick = { tier = id },
                            label = { Text(label, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MetallicGold,
                                selectedLabelColor = ObsidianBlack,
                                containerColor = ObsidianBlack,
                                labelColor = SlateText
                            )
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = minUsdText,
                        onValueChange = { minUsdText = it },
                        label = { Text("Alt USD *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = fieldColors,
                        modifier = Modifier.weight(1f).testTag("admin_offer_min_usd")
                    )
                    OutlinedTextField(
                        value = maxUsdText,
                        onValueChange = { maxUsdText = it },
                        label = { Text("Üst USD") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = fieldColors,
                        modifier = Modifier.weight(1f).testTag("admin_offer_max_usd")
                    )
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Kısa Not (otel, uçuş vb.)") },
                    maxLines = 2,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = sourceUrl,
                    onValueChange = { sourceUrl = it },
                    label = { Text("Resmi URL (https://...)") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("İptal", color = SlateText)
            }
        },
        confirmButton = {
            TextButton(
                enabled = canSave,
                onClick = {
                    if (minVal != null && maxVal != null) {
                        onSave(agencyName, packageTitle, durationLabel, tier, minVal, maxVal, note, sourceUrl)
                    }
                },
                modifier = Modifier.testTag("admin_offer_save_button")
            ) {
                Text("Kaydet", color = if (canSave) GoldBright else SlateText, fontWeight = FontWeight.Bold)
            }
        }
    )
}
