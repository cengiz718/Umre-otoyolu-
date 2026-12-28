package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppSeedData
import com.example.data.CalculatorInputs
import com.example.data.CostBreakdown
import com.example.data.CostLineItem
import com.example.data.FormatUtils
import com.example.ui.components.GoldAccentCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.GoldStepper
import com.example.ui.components.MetallicCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldBright
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlateText
import com.example.viewmodel.TourComparisonViewModel
import kotlin.math.roundToInt

@Composable
fun CalculatorScreen(
    seedData: AppSeedData?,
    inputs: CalculatorInputs,
    breakdown: CostBreakdown?,
    isDeviceOnline: Boolean = true,
    onUpdateInputs: ((CalculatorInputs) -> CalculatorInputs) -> Unit,
    modifier: Modifier = Modifier,
    tourViewModel: TourComparisonViewModel = viewModel()
) {
    val context = LocalContext.current
    val tourUiState by tourViewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(isDeviceOnline) {
        tourViewModel.maybeAutoRefresh(
            isDeviceOnline = isDeviceOnline,
            durationDays = inputs.totalDays
        )
    }
    val originCities = seedData?.originCities.orEmpty()
    val selectedOrigin = originCities.firstOrNull { it.id == inputs.originCityId }
        ?: originCities.firstOrNull()

    var showOutbound by remember { mutableStateOf(true) }
    var showInbound by remember { mutableStateOf(false) }
    var showStay by remember { mutableStateOf(true) }
    var originMenuExpanded by remember { mutableStateOf(false) }

    var usdText by remember(inputs.usdToTry) { mutableStateOf(inputs.usdToTry.toString()) }
    var sarText by remember(inputs.sarToTry) { mutableStateOf(inputs.sarToTry.toString()) }
    var consumptionText by remember(inputs.fuelConsumptionPer100Km) { mutableStateOf(inputs.fuelConsumptionPer100Km.toString()) }
    var literPriceText by remember(inputs.fuelPricePerLiterTry) { mutableStateOf(inputs.fuelPricePerLiterTry.toString()) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Result Summary Card
        item {
            GoldAccentCard(modifier = Modifier.testTag("calculator_result_card")) {
                Text(
                    text = "ANLIK TOPLAM MALİYET",
                    style = MaterialTheme.typography.labelSmall,
                    color = MetallicGold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = breakdown?.let { FormatUtils.formatTry(it.totalTry) } ?: "—",
                    style = MaterialTheme.typography.displayLarge.copy(fontFamily = MonoFontFamily),
                    color = IvoryText
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CurrencyPill(
                        label = "USD",
                        value = breakdown?.let { FormatUtils.formatUsd(it.totalUsd) } ?: "—",
                        modifier = Modifier.weight(1f)
                    )
                    CurrencyPill(
                        label = "SAR",
                        value = breakdown?.let { FormatUtils.formatSar(it.totalSar) } ?: "—",
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MetallicGold.copy(alpha = 0.22f))
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Kişi Başı (${inputs.personCount} kişi)",
                        style = MaterialTheme.typography.labelLarge,
                        color = SlateText
                    )
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = breakdown?.let { FormatUtils.formatTry(it.perPersonTry) } ?: "—",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                            color = GoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = breakdown?.let {
                                "${FormatUtils.formatUsd(it.perPersonUsd)}  •  ${FormatUtils.formatSar(it.perPersonSar)}"
                            } ?: "",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                            color = SlateText
                        )
                    }
                }
            }
        }

        // Trip parameters
        item {
            MetallicCard {
                SectionHeader(title = "Yolculuk Parametreleri")
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GoldStepper(
                        label = "Araç Sayısı",
                        value = inputs.carCount,
                        unit = "araç",
                        min = 1,
                        max = 5,
                        onValueChange = { v -> onUpdateInputs { it.copy(carCount = v) } },
                        modifier = Modifier.weight(1f),
                        testTagPrefix = "cars"
                    )
                    GoldStepper(
                        label = "Kişi Sayısı",
                        value = inputs.personCount,
                        unit = "kişi",
                        min = 1,
                        max = 10,
                        onValueChange = { v -> onUpdateInputs { it.copy(personCount = v) } },
                        modifier = Modifier.weight(1f),
                        testTagPrefix = "persons"
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                GoldStepper(
                    label = "Toplam Kalış Süresi",
                    value = inputs.totalDays,
                    unit = "gün",
                    min = 3,
                    max = 45,
                    onValueChange = { v -> onUpdateInputs { it.copy(totalDays = v) } },
                    testTagPrefix = "days"
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GoldStepper(
                        label = "Mekke Gece",
                        value = inputs.makkahNights,
                        unit = "gece",
                        min = 0,
                        max = 30,
                        onValueChange = { v -> onUpdateInputs { it.copy(makkahNights = v) } },
                        modifier = Modifier.weight(1f),
                        testTagPrefix = "makkah"
                    )
                    GoldStepper(
                        label = "Medine Gece",
                        value = inputs.madinahNights,
                        unit = "gece",
                        min = 0,
                        max = 30,
                        onValueChange = { v -> onUpdateInputs { it.copy(madinahNights = v) } },
                        modifier = Modifier.weight(1f),
                        testTagPrefix = "madinah"
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Oda hesabı: 4 kişilik oda kapasitesi → ${breakdown?.roomCount ?: 1} oda otomatik hesaplanır.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateText
                )

                // Origin city selector for km
                Spacer(modifier = Modifier.height(12.dp))
                Box {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { originMenuExpanded = true }
                            .testTag("calc_origin_selector"),
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianBlack.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, NavyOutline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Başlangıç Şehri", style = MaterialTheme.typography.labelSmall, color = SlateText)
                                Text(
                                    text = selectedOrigin?.let { "${it.name} (+${it.extraKmToBorder} km)" } ?: "Cilvegözü (Hatay)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = IvoryText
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
                                        "${city.name} (+${city.extraKmToBorder} km)",
                                        color = if (city.id == inputs.originCityId) GoldBright else IvoryText
                                    )
                                },
                                onClick = {
                                    onUpdateInputs { it.copy(originCityId = city.id) }
                                    originMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // Exchange rates & Jordan Tax toggle
        item {
            MetallicCard {
                SectionHeader(title = "Döviz Kurları & Vergi Opsiyonları")
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    RateField(
                        label = "1 USD (TL)",
                        value = usdText,
                        onValueChange = { raw ->
                            usdText = raw
                            raw.replace(',', '.').toDoubleOrNull()?.takeIf { it > 0 }?.let { v ->
                                onUpdateInputs { it.copy(usdToTry = v) }
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    RateField(
                        label = "1 SAR (TL)",
                        value = sarText,
                        onValueChange = { raw ->
                            sarText = raw
                            raw.replace(',', '.').toDoubleOrNull()?.takeIf { it > 0 }?.let { v ->
                                onUpdateInputs { it.copy(sarToTry = v) }
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ürdün Giriş Vergisi: Kişi Başı Uygula",
                            style = MaterialTheme.typography.titleSmall,
                            color = IvoryText
                        )
                        Text(
                            text = "Kapalı: Araç başı 30 USD | Açık: Kişi başı 30 USD (gidiş+dönüş)",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateText
                        )
                    }
                    Switch(
                        checked = inputs.jordanTaxPerPerson,
                        onCheckedChange = { checked ->
                            onUpdateInputs { it.copy(jordanTaxPerPerson = checked) }
                        },
                        modifier = Modifier.testTag("jordan_tax_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianBlack,
                            checkedTrackColor = MetallicGold,
                            uncheckedTrackColor = MidnightNavy
                        )
                    )
                }
            }
        }

        // Madinah hotel & fuel sliders
        item {
            MetallicCard {
                SectionHeader(title = "Otel & Yakıt Ayarları")
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Medine Otel (4 kişilik oda / gece)", style = MaterialTheme.typography.bodyMedium, color = SlateText)
                    Text(
                        "${inputs.madinahRoomSarPerNight.roundToInt()} SAR",
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                        color = GoldBright
                    )
                }
                Slider(
                    value = inputs.madinahRoomSarPerNight.toFloat(),
                    onValueChange = { v ->
                        val snapped = (v / 10f).roundToInt() * 10.0
                        onUpdateInputs { it.copy(madinahRoomSarPerNight = snapped) }
                    },
                    valueRange = 250f..350f,
                    colors = SliderDefaults.colors(
                        thumbColor = MetallicGold,
                        activeTrackColor = MetallicGold,
                        inactiveTrackColor = NavyOutline
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Özel yakıt hesabı (tüketim + litre fiyatı)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = IvoryText,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = inputs.useCustomFuelCalc,
                        onCheckedChange = { checked ->
                            onUpdateInputs { it.copy(useCustomFuelCalc = checked) }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianBlack,
                            checkedTrackColor = MetallicGold
                        )
                    )
                }

                if (!inputs.useCustomFuelCalc) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Araç başı gidiş-dönüş yakıt", style = MaterialTheme.typography.bodyMedium, color = SlateText)
                        Text(
                            FormatUtils.formatTry(inputs.fuelSliderTryPerCar),
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                            color = GoldBright
                        )
                    }
                    Slider(
                        value = inputs.fuelSliderTryPerCar.toFloat(),
                        onValueChange = { v ->
                            val snapped = (v / 250f).roundToInt() * 250.0
                            onUpdateInputs { it.copy(fuelSliderTryPerCar = snapped) }
                        },
                        valueRange = 10000f..15000f,
                        colors = SliderDefaults.colors(
                            thumbColor = MetallicGold,
                            activeTrackColor = MetallicGold,
                            inactiveTrackColor = NavyOutline
                        )
                    )
                } else {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        RateField(
                            label = "Tüketim (L/100km)",
                            value = consumptionText,
                            onValueChange = { raw ->
                                consumptionText = raw
                                raw.replace(',', '.').toDoubleOrNull()?.takeIf { it > 0 }?.let { v ->
                                    onUpdateInputs { it.copy(fuelConsumptionPer100Km = v) }
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        RateField(
                            label = "Litre Fiyatı (TL)",
                            value = literPriceText,
                            onValueChange = { raw ->
                                literPriceText = raw
                                raw.replace(',', '.').toDoubleOrNull()?.takeIf { it > 0 }?.let { v ->
                                    onUpdateInputs { it.copy(fuelPricePerLiterTry = v) }
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Live Researched Tourism Agency Comparison
        if (breakdown != null) {
            item {
                TourComparisonSection(
                    inputs = inputs,
                    breakdown = breakdown,
                    uiState = tourUiState,
                    isDeviceOnline = isDeviceOnline,
                    onRefreshClick = {
                        tourViewModel.refreshTourPrices(durationDays = inputs.totalDays)
                    },
                    onAddManualOffer = { agency, pkg, duration, tier, minUsd, maxUsd, note, url ->
                        tourViewModel.addManualAdminOffer(agency, pkg, duration, tier, minUsd, maxUsd, note, url)
                    },
                    onDeleteManualOffer = { id ->
                        tourViewModel.deleteManualAdminOffer(id)
                    }
                )
            }
        }

        // Share WhatsApp Button
        if (breakdown != null) {
            item {
                GoldPrimaryButton(
                    text = "Teklif / Özeti WhatsApp ile Paylaş",
                    icon = Icons.Rounded.Share,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "share_whatsapp_button",
                    onClick = {
                        val summary = FormatUtils.buildCostSummaryText(
                            inputs = inputs,
                            breakdown = breakdown,
                            originCityName = selectedOrigin?.name ?: "Cilvegözü (Hatay)"
                        )
                        FormatUtils.shareToWhatsApp(context, summary)
                    }
                )
            }
        }

        // Breakdown sections
        if (breakdown != null) {
            item {
                BreakdownSectionCard(
                    title = "Gidiş Sınır & Vize Tarifeleri",
                    totalTry = breakdown.outboundTry,
                    items = breakdown.outboundItems,
                    expanded = showOutbound,
                    onToggle = { showOutbound = !showOutbound }
                )
            }
            item {
                BreakdownSectionCard(
                    title = "Dönüş Sınır Tarifeleri",
                    totalTry = breakdown.inboundTry,
                    items = breakdown.inboundItems,
                    expanded = showInbound,
                    onToggle = { showInbound = !showInbound }
                )
            }
            item {
                BreakdownSectionCard(
                    title = "Konaklama, Yemek & Yakıt",
                    totalTry = breakdown.hotelTry + breakdown.foodTry + breakdown.fuelTry,
                    items = breakdown.stayAndFuelItems,
                    expanded = showStay,
                    onToggle = { showStay = !showStay }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun CurrencyPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = ObsidianBlack.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = SlateText)
            Text(
                value,
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                color = GoldBright,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun RateField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = MonoFontFamily, color = IvoryText),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MetallicGold,
            unfocusedBorderColor = NavyOutline,
            focusedLabelColor = GoldBright,
            unfocusedLabelColor = SlateText,
            focusedContainerColor = ObsidianBlack.copy(alpha = 0.5f),
            unfocusedContainerColor = ObsidianBlack.copy(alpha = 0.4f)
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    )
}

@Composable
private fun BreakdownSectionCard(
    title: String,
    totalTry: Double,
    items: List<CostLineItem>,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    MetallicCard(onClick = onToggle, contentPadding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = IvoryText, fontWeight = FontWeight.Bold)
                Text(
                    FormatUtils.formatTry(totalTry),
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                    color = GoldBright
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = null,
                tint = MetallicGold
            )
        }
        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HorizontalDivider(color = NavyOutline.copy(alpha = 0.6f))
                items.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.label, style = MaterialTheme.typography.bodySmall, color = IvoryText)
                            Text(item.originalAmountText, style = MaterialTheme.typography.labelSmall, color = SlateText)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            FormatUtils.formatTry(item.amountTry),
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                            color = if (item.amountTry == 0.0) EmeraldSuccess else GoldBright,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
