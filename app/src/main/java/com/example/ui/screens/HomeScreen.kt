package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.LocalParking
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppSeedData
import com.example.data.AppTab
import com.example.data.CostBreakdown
import com.example.data.CostCalculatorEngine
import com.example.data.FormatUtils
import com.example.data.OfflineCacheStatus
import com.example.data.WalletExpense
import com.example.data.CalculatorInputs
import com.example.ui.components.AsyncAssetBanner
import com.example.ui.components.CrimsonAlertCard
import com.example.ui.components.GoldAccentCard
import com.example.ui.components.MetallicCard
import com.example.ui.components.SectionHeader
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
import com.example.viewmodel.SecondaryScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    seedData: AppSeedData?,
    inputs: CalculatorInputs,
    breakdown: CostBreakdown?,
    expenses: List<WalletExpense>,
    checkedDocIds: Set<String>,
    offlineStatus: OfflineCacheStatus,
    departureDateMs: Long,
    onDepartureDateSelected: (Long) -> Unit,
    onNavigateTab: (AppTab) -> Unit,
    onOpenSecondary: (SecondaryScreen) -> Unit,
    aeropackEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val isWideCarDisplay = LocalConfiguration.current.screenWidthDp >= 720
    if (isWideCarDisplay) {
        CarDisplayHomeScreen(
            onNavigateTab = onNavigateTab,
            onOpenSecondary = onOpenSecondary,
            modifier = modifier
        )
        return
    }

    var showDatePicker by remember { mutableStateOf(false) }
    val daysRemaining = if (departureDateMs > 0L) {
        ((departureDateMs - System.currentTimeMillis()) / (1000L * 60 * 60 * 24)).toInt()
    } else null
    val totalDocs = seedData?.checklistItems?.size ?: 0
    val completedDocs = checkedDocIds.size.coerceAtMost(totalDocs)
    val docProgress = if (totalDocs > 0) completedDocs.toFloat() / totalDocs else 0f

    val spentTry = expenses.sumOf {
        CostCalculatorEngine.convertToTry(it.amount, it.currency, inputs.usdToTry, inputs.sarToTry)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                AsyncAssetBanner(
                    drawableRes = R.drawable.img_hero_journey,
                    contentDescription = stringResource(R.string.cd_hero_banner),
                    aspectRatioValue = 16f / 10f
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ObsidianBlack.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "TÜRKİYE  •  SURİYE  •  ÜRDÜN  •  SUUDİ ARABİSTAN",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldBright,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Arabanla Umre",
                        style = MaterialTheme.typography.displayLarge,
                        color = IvoryText
                    )
                    Text(
                        text = "Kendi aracınızla kutsal topraklara güvenli yolculuk planlayıcınız",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateText
                    )
                }
            }
        }

        // Dynamic AeroPack Quick Dock
        if (aeropackEnabled) {
            item {
                AeroPackQuickDock(
                    onNavigateTab = onNavigateTab,
                    onOpenSecondary = onOpenSecondary
                )
            }
        }

        // Featured Metric Summary Card
        item {
            GoldAccentCard(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("home_cost_summary_card"),
                onClick = { onNavigateTab(AppTab.CALCULATOR) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "TAHMİNİ KİŞİ BAŞI MALİYET",
                            style = MaterialTheme.typography.labelSmall,
                            color = MetallicGold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = breakdown?.let { FormatUtils.formatUsd(it.perPersonUsd) } ?: "—",
                            style = MaterialTheme.typography.displayLarge.copy(fontFamily = MonoFontFamily),
                            color = IvoryText
                        )
                        Text(
                            text = breakdown?.let {
                                "${FormatUtils.formatTry(it.perPersonTry)}  •  ${FormatUtils.formatSar(it.perPersonSar)}"
                            } ?: "Hesaplanıyor...",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                            color = SlateText
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = GoldTintBg,
                        border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = breakdown?.let { FormatUtils.formatKm(it.roundTripKm) } ?: "4.324 km",
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                                color = GoldBright,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Gidiş-Dönüş",
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateText
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${inputs.carCount} Araç • ${inputs.personCount} Kişi • ${inputs.totalDays} Gün",
                        style = MaterialTheme.typography.labelMedium,
                        color = SlateText
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Detaylı Hesapla",
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldBright
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Featured Tools Row: LIVE TRANSLATION & EXPERIENCE FORUM
        item {
            Spacer(modifier = Modifier.height(14.dp))
            SectionHeader(
                title = "Yolcu Araçları",
                subtitle = "Yapay zeka canlı çeviri ve topluluk deneyimleri",
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FeatureSpotlightCard(
                    title = "Canlı Çeviri",
                    subtitle = "TR ↔ AR ↔ EN + Sesli",
                    badge = "AI CANLI",
                    icon = Icons.Rounded.Translate,
                    accent = MetallicGold,
                    onClick = { onOpenSecondary(SecondaryScreen.LiveTranslate) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_open_translate")
                )
                FeatureSpotlightCard(
                    title = "Deneyim Forumu",
                    subtitle = "Yolcu paylaşımları",
                    badge = "TOPLULUK",
                    icon = Icons.Rounded.Forum,
                    accent = Color(0xFF6DA4F5),
                    onClick = { onOpenSecondary(SecondaryScreen.Forum) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_open_forum")
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FeatureSpotlightCard(
                    title = "Tavaf & Kıble",
                    subtitle = "Sayaç & pusula",
                    badge = "İBADET",
                    icon = Icons.Rounded.Explore,
                    accent = EmeraldSuccess,
                    onClick = { onOpenSecondary(SecondaryScreen.CompanionTools(0)) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_open_tawaf_qibla")
                )
                FeatureSpotlightCard(
                    title = "Döviz (JOD)",
                    subtitle = "TL / USD / SAR / JOD",
                    badge = "SINIR",
                    icon = Icons.Rounded.CurrencyExchange,
                    accent = Color(0xFFE0B45A),
                    onClick = { onOpenSecondary(SecondaryScreen.CompanionTools(2)) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_open_jod")
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            FeatureSpotlightCard(
                title = "Kur'an, İlahi & Dualar",
                subtitle = "Tilavet, çevrimdışı ney ilahileri & Android Auto (USB / BT)",
                badge = "ANDROID AUTO",
                icon = Icons.Rounded.Headphones,
                accent = Color(0xFF00E5FF),
                onClick = { onOpenSecondary(SecondaryScreen.SpiritualAudio) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("home_open_spiritual_audio")
            )
            Spacer(modifier = Modifier.height(10.dp))
            FeatureSpotlightCard(
                title = "Mekan & Hizmet Arama",
                subtitle = "Otel, restoran, alışveriş, AVM & yakıt istasyonları (Harita + Çevrimdışı)",
                badge = "OTEL • YAKIT",
                icon = Icons.Rounded.Search,
                accent = Color(0xFFFF9F43),
                onClick = { onOpenSecondary(SecondaryScreen.PlaceSearch("all")) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("home_open_place_search")
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FeatureSpotlightCard(
                    title = "Park Yerim",
                    subtitle = "GPS & fotoğraf kaydet",
                    badge = "OTOPARK",
                    icon = Icons.Rounded.LocalParking,
                    accent = EmeraldSuccess,
                    onClick = { onOpenSecondary(SecondaryScreen.ParkingSpot) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_open_parking")
                )
                FeatureSpotlightCard(
                    title = "Grup Takip",
                    subtitle = "Arkadaşım nerede?",
                    badge = "GÜVENLİ",
                    icon = Icons.Rounded.Group,
                    accent = Color(0xFF00E5FF),
                    onClick = { onOpenSecondary(SecondaryScreen.GroupSafety) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_open_group_safety")
                )
            }
        }

        // Departure Countdown Card
        item {
            Spacer(modifier = Modifier.height(14.dp))
            MetallicCard(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .testTag("home_countdown_card"),
                borderColor = MetallicGold.copy(alpha = 0.35f),
                onClick = { showDatePicker = true },
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(GoldTintBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = GoldBright, modifier = Modifier.size(22.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when {
                                daysRemaining == null -> "Yolculuk Geri Sayımı"
                                daysRemaining > 0 -> "Yola Çıkışa $daysRemaining Gün Kaldı!"
                                daysRemaining == 0 -> "Bugün Kutlu Yolculuk Günü!"
                                else -> "Yolculuğunuz Başladı"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = IvoryText,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (departureDateMs > 0L) FormatUtils.formatDateTime(departureDateMs) else "Kalkış tarihinizi seçmek için dokunun",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateText
                        )
                    }
                    Icon(Icons.Rounded.Mosque, contentDescription = null, tint = MetallicGold.copy(alpha = 0.7f), modifier = Modifier.size(20.dp))
                }
            }
        }

        // Wallet & Docs Progress Row
        item {
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetallicCard(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_wallet_card"),
                    onClick = { onNavigateTab(AppTab.WALLET) },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalanceWallet,
                            contentDescription = null,
                            tint = MetallicGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Cüzdan",
                            style = MaterialTheme.typography.titleSmall,
                            color = IvoryText
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = FormatUtils.formatTry(spentTry),
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                        color = GoldBright,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${expenses.size} harcama kaydı",
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateText
                    )
                }

                MetallicCard(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_docs_card"),
                    onClick = { onNavigateTab(AppTab.DOCUMENTS) },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Checklist,
                            contentDescription = null,
                            tint = EmeraldSuccess,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Evraklar",
                            style = MaterialTheme.typography.titleSmall,
                            color = IvoryText
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "$completedDocs / $totalDocs Hazır",
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                        color = IvoryText
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { docProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = EmeraldSuccess,
                        trackColor = NavyOutline
                    )
                }
            }
        }

        // Quick Modules Grid
        item {
            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader(
                title = "Hızlı Erişim",
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickNavRow(
                    title = "105 Kutsal Yer & Sesli Rehber",
                    subtitle = "Kabe, Mescid-i Nebevi, Uhud, Bedir • HD görsel & GPS anlatım",
                    icon = Icons.Rounded.Mosque,
                    onClick = { onOpenSecondary(SecondaryScreen.SacredPlaces) }
                )
                QuickNavRow(
                    title = "İnteraktif Güzergah",
                    subtitle = "9 durak • Cilvegözü → Şam → Amman → Medine → Mekke",
                    icon = Icons.Rounded.Map,
                    onClick = { onNavigateTab(AppTab.ROUTE) }
                )
                QuickNavRow(
                    title = "Maliyet Hesaplayıcı",
                    subtitle = "Kesin sınır tarifeleri, oda hesabı ve uçak kıyaslaması",
                    icon = Icons.Rounded.Calculate,
                    onClick = { onNavigateTab(AppTab.CALCULATOR) }
                )
                QuickNavRow(
                    title = "Nerede Ne Yenir & Konaklama",
                    subtitle = "Otoparklı aile otelleri ve 40 SAR bütçe dostu lokantalar",
                    icon = Icons.Rounded.Hotel,
                    onClick = { onNavigateTab(AppTab.GUIDE) }
                )
            }
        }

        // Critical Border Warning
        item {
            Spacer(modifier = Modifier.height(16.dp))
            CrimsonAlertCard(
                title = "Kritik Sınır & Ruhsat Uyarısı",
                message = "Yeşil pasaport sahipleri dahil herkes için Suudi Arabistan 90 günlük vizesi (107 USD) zorunludur. Kamyonet (N1/Ticari) ruhsatlı araçlarda sınırda ek sigorta/prosedür kontrolü yaptırın.",
                icon = Icons.Rounded.WarningAmber,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Offline Cache Info Card
        item {
            Spacer(modifier = Modifier.height(12.dp))
            MetallicCard(
                modifier = Modifier.padding(horizontal = 16.dp),
                borderColor = if (offlineStatus.isEffectiveOffline) SoftCrimson.copy(alpha = 0.55f) else EmeraldSuccess.copy(alpha = 0.35f),
                onClick = { onNavigateTab(AppTab.DOCUMENTS) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (offlineStatus.isEffectiveOffline) SoftCrimson.copy(alpha = 0.18f)
                                else EmeraldSuccess.copy(alpha = 0.16f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (offlineStatus.isEffectiveOffline) Icons.Rounded.CloudOff else Icons.Rounded.CloudDone,
                            contentDescription = null,
                            tint = if (offlineStatus.isEffectiveOffline) SoftCrimson else EmeraldSuccess,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (offlineStatus.isEffectiveOffline) "Çevrimdışı Erişim Hazır" else "Çevrimdışı Paket Güncel",
                            style = MaterialTheme.typography.titleSmall,
                            color = IvoryText
                        )
                        Text(
                            text = "${offlineStatus.cachedStopsCount} durak • ${offlineStatus.cachedDocsCount} evrak • ${offlineStatus.cachedContactsCount} acil hat • ${offlineStatus.cacheSizeKb} KB",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateText
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = SlateText,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = if (departureDateMs > 0L) departureDateMs else System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { onDepartureDateSelected(it) }
                        showDatePicker = false
                    }
                ) {
                    Text("Kaydet", color = GoldBright, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("İptal", color = SlateText)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun CarDisplayHomeScreen(
    onNavigateTab: (AppTab) -> Unit,
    onOpenSecondary: (SecondaryScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .padding(horizontal = 24.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "UMRE OTOYOLU",
            style = MaterialTheme.typography.headlineMedium,
            color = GoldBright,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Araç ekranı • Büyük ve sade kontroller",
            style = MaterialTheme.typography.titleMedium,
            color = IvoryText
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CarDisplayAction(
                title = "Güzergâh",
                subtitle = "Navigasyonu aç",
                icon = Icons.Rounded.Map,
                modifier = Modifier.weight(1f),
                onClick = { onNavigateTab(AppTab.ROUTE) }
            )
            CarDisplayAction(
                title = "Kur'an & Radyo",
                subtitle = "Sesli içerikler",
                icon = Icons.Rounded.Headphones,
                modifier = Modifier.weight(1f),
                onClick = { onOpenSecondary(SecondaryScreen.SpiritualAudio) }
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CarDisplayAction(
                title = "Kutsal Yerler",
                subtitle = "Mekke • Medine",
                icon = Icons.Rounded.Mosque,
                modifier = Modifier.weight(1f),
                onClick = { onOpenSecondary(SecondaryScreen.SacredPlaces) }
            )
            CarDisplayAction(
                title = "Yolcu Araçları",
                subtitle = "Çeviri ve hizmetler",
                icon = Icons.Rounded.Explore,
                modifier = Modifier.weight(1f),
                onClick = { onOpenSecondary(SecondaryScreen.PlaceSearch("all")) }
            )
        }
        Surface(
            color = MidnightNavy,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.35f))
        ) {
            Text(
                text = "Güvenli sürüş için işlemleri araç durduğunda yapın. Android Auto ekranındaki medya kontrolleri araç sistemi tarafından ayrıca sunulur.",
                modifier = Modifier.padding(16.dp),
                color = SlateText,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun CarDisplayAction(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(132.dp),
        shape = RoundedCornerShape(20.dp),
        color = MidnightNavy,
        border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.5f)),
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = GoldBright,
                modifier = Modifier.size(38.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    color = IvoryText,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    color = SlateText,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun FeatureSpotlightCard(
    title: String,
    subtitle: String,
    badge: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    MetallicCard(
        modifier = modifier,
        borderColor = accent.copy(alpha = 0.45f),
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(accent.copy(alpha = 0.28f), accent.copy(alpha = 0.10f))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = accent.copy(alpha = 0.18f)
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = IvoryText,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = SlateText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickNavRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    MetallicCard(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MidnightNavy),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MetallicGold,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = IvoryText
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = MetallicGold.copy(alpha = 0.7f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun AeroPackQuickDock(
    onNavigateTab: (AppTab) -> Unit,
    onOpenSecondary: (SecondaryScreen) -> Unit
) {
    val actions = listOf(
        Triple("105 Kutsal Yer", Icons.Rounded.Mosque) { onOpenSecondary(SecondaryScreen.SacredPlaces) },
        Triple("Mekan Ara", Icons.Rounded.Search) { onOpenSecondary(SecondaryScreen.PlaceSearch("all")) },
        Triple("Park Yerim", Icons.Rounded.LocalParking) { onOpenSecondary(SecondaryScreen.ParkingSpot) },
        Triple("Grup Takip", Icons.Rounded.Group) { onOpenSecondary(SecondaryScreen.GroupSafety) },
        Triple("Rota", Icons.Rounded.Map) { onNavigateTab(AppTab.ROUTE) },
        Triple("Hesap", Icons.Rounded.Calculate) { onNavigateTab(AppTab.CALCULATOR) },
        Triple("Kur'an", Icons.Rounded.Headphones) { onOpenSecondary(SecondaryScreen.SpiritualAudio) },
        Triple("Tavaf", Icons.Rounded.Explore) { onOpenSecondary(SecondaryScreen.CompanionTools(0)) },
        Triple("Ayarlar", Icons.Rounded.Settings) { onOpenSecondary(SecondaryScreen.Settings) }
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        actions.forEachIndexed { idx, (label, icon, action) ->
            val accent = when (idx) {
                0 -> Color(0xFFFF9F43)
                1 -> EmeraldSuccess
                2 -> Color(0xFF00E5FF)
                5 -> EmeraldSuccess
                7 -> Color(0xFF6DA4F5)
                else -> GoldBright
            }
            Surface(
                onClick = action,
                shape = RoundedCornerShape(50),
                color = MidnightNavy.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                shadowElevation = 4.dp,
                modifier = Modifier.testTag("aeropack_dock_$idx")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = accent,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = IvoryText,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
