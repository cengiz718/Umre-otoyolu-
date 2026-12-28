package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppSeedData
import com.example.data.ChecklistItem
import com.example.data.EmergencyContact
import com.example.data.FormatUtils
import com.example.data.OfflineCacheStatus
import com.example.data.rememberVoiceGuideController
import com.example.ui.components.CrimsonAlertCard
import com.example.ui.components.GoldAccentCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.MetallicCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldBright
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlateText
import com.example.ui.theme.SoftCrimson

@Composable
fun DocumentsScreen(
    seedData: AppSeedData?,
    checkedDocIds: Set<String>,
    offlineStatus: OfflineCacheStatus,
    isSyncingCache: Boolean,
    onToggleDoc: (String) -> Unit,
    onResetChecklist: () -> Unit,
    onRefreshCache: () -> Unit,
    onToggleManualOffline: (Boolean) -> Unit,
    onOpenTranslate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val voice = rememberVoiceGuideController()
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabTitles = listOf("Kontrol Listesi", "Vize Siteleri", "Hazırlık Adımları", "Olası Sorunlar")
    val tabIcons = listOf(Icons.Rounded.Checklist, Icons.Rounded.Language, Icons.Rounded.EventNote, Icons.Rounded.ReportProblem)

    val docs = seedData?.checklistItems.orEmpty()
    val emergencyContacts = seedData?.emergencyContacts.orEmpty()
    val completedCount = docs.count { checkedDocIds.contains(it.id) }
    val progress = if (docs.isNotEmpty()) completedCount.toFloat() / docs.size else 0f

    val groupedDocs = docs.groupBy { it.category }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = ObsidianBlack,
                contentColor = GoldBright,
                edgePadding = 12.dp,
                indicator = { tabPositions ->
                    if (selectedTab in tabPositions.indices) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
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
                tabTitles.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        modifier = Modifier.testTag("docs_tab_$idx"),
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = tabIcons[idx],
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (selectedTab == idx) GoldBright else SlateText
                                )
                                Text(
                                    text = title,
                                    maxLines = 1,
                                    color = if (selectedTab == idx) GoldBright else SlateText,
                                    fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    )
                }
            }

            when (selectedTab) {
                1 -> OfficialPortalsSection()
                2 -> PreDeparturePhasesSection(voice = voice)
                3 -> PitfallsSection(voice = voice)
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
        // Progress Card
        item {
            GoldAccentCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("EVRAK & ARAÇ HAZIRLIK", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$completedCount / ${docs.size} Tamamlandı",
                            style = MaterialTheme.typography.headlineMedium.copy(fontFamily = MonoFontFamily),
                            color = IvoryText
                        )
                    }
                    Text(
                        text = "%${(progress * 100).toInt()}",
                        style = MaterialTheme.typography.headlineLarge.copy(fontFamily = MonoFontFamily),
                        color = if (progress >= 1f) EmeraldSuccess else GoldBright
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = if (progress >= 1f) EmeraldSuccess else MetallicGold,
                    trackColor = NavyOutline
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (progress >= 1f) "Harika! Sınır geçişine hazırsınız." else "Kritik maddeleri mutlaka yola çıkmadan işaretleyin.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateText,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onResetChecklist) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp), tint = MetallicGold)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Sıfırla", color = MetallicGold)
                    }
                }
            }
        }

        // Critical Vehicle Registration Warning (N1 / Commercial)
        item {
            CrimsonAlertCard(
                title = "Araç Ruhsat Sınıfı Uyarısı (N1 / Kamyonet)",
                message = "Kamyonet (N1/Ticari) ruhsatlı araçlar için sınırda ek sigorta/prosedür veya otomobil (M1) dönüşümü kontrolü gerekebilir. Yola çıkmadan önce ruhsat sınıfınızı ve sigorta kapsamını teyit edin.",
                icon = Icons.Rounded.DirectionsCar
            )
        }

        // Green Passport Saudi Visa Warning
        item {
            CrimsonAlertCard(
                title = "Pasaport & Vize Uyarısı (Yeşil Pasaport Dahil)",
                message = "Yeşil (Hususi) pasaport sahipleri dahil Türkiye'den giden tüm yolcular için Suudi Arabistan 90 günlük vizesi (107 USD) zorunludur. Çıktılarını dosya halinde yanınızda bulundurun.",
                icon = Icons.Rounded.WarningAmber
            )
        }

        // Quick jump to Official Visa Portals
        item {
            GoldPrimaryButton(
                text = "Resmi Vize & Başvuru Siteleri (VisitSaudi, Nusuk...)",
                icon = Icons.Rounded.Language,
                onClick = { selectedTab = 1 },
                modifier = Modifier.fillMaxWidth(),
                testTag = "docs_open_visa_portals"
            )
        }

        // Quick jump to Live Translation for border crossing
        item {
            GoldPrimaryButton(
                text = "Sınırda Canlı Çeviri Aç (TR ↔ AR ↔ EN)",
                icon = Icons.Rounded.Translate,
                onClick = onOpenTranslate,
                modifier = Modifier.fillMaxWidth(),
                testTag = "docs_open_translate"
            )
        }

        // Offline Cache Panel
        item {
            MetallicCard(
                borderColor = if (offlineStatus.isEffectiveOffline) SoftCrimson.copy(alpha = 0.55f) else EmeraldSuccess.copy(alpha = 0.4f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (offlineStatus.isEffectiveOffline) Icons.Rounded.CloudOff else Icons.Rounded.CloudDone,
                        contentDescription = null,
                        tint = if (offlineStatus.isEffectiveOffline) SoftCrimson else EmeraldSuccess,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Çevrimdışı Önbellek Paketi", style = MaterialTheme.typography.titleSmall, color = IvoryText, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Son kayıt: ${FormatUtils.formatDateTime(offlineStatus.lastSyncedMillis)} (${offlineStatus.cacheSizeKb} KB)",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateText
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "• ${offlineStatus.cachedStopsCount} rota durağı  • ${offlineStatus.cachedDocsCount} evrak/kontrol\n• ${offlineStatus.cachedContactsCount} acil hat  • ${offlineStatus.cachedPhrasesCount} çevrimdışı Arapça kalıp",
                    style = MaterialTheme.typography.bodySmall,
                    color = IvoryText.copy(alpha = 0.88f)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Çevrimdışı Mod Önizleme",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateText
                    )
                    Switch(
                        checked = offlineStatus.manualOfflinePreview,
                        onCheckedChange = onToggleManualOffline,
                        modifier = Modifier.testTag("manual_offline_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianBlack,
                            checkedTrackColor = SoftCrimson
                        )
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clickable(enabled = !isSyncingCache) { onRefreshCache() }
                        .testTag("refresh_offline_cache_button"),
                    shape = RoundedCornerShape(12.dp),
                    color = MidnightNavy,
                    border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isSyncingCache) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = GoldBright, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.CloudSync, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Çevrimdışı Paketi Güncelle", style = MaterialTheme.typography.labelLarge, color = GoldBright)
                    }
                }
            }
        }

        // Grouped Interactive Checklist
        groupedDocs.forEach { (category, items) ->
            item(key = "cat_$category") {
                SectionHeader(
                    title = category,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            items(items, key = { it.id }) { doc ->
                val checked = checkedDocIds.contains(doc.id)
                ChecklistRowCard(
                    item = doc,
                    checked = checked,
                    onToggle = { onToggleDoc(doc.id) }
                )
            }
        }

        // Emergency Numbers & Consulates
        item {
            Spacer(modifier = Modifier.height(8.dp))
            SectionHeader(
                title = "Acil Telefonlar & Konsolosluklar",
                subtitle = "İnternet olmadan doğrudan arayabilirsiniz"
            )
        }
        items(emergencyContacts, key = { it.id }) { contact ->
            EmergencyContactCard(
                contact = contact,
                onCall = { FormatUtils.dialPhone(context, contact.number) }
            )
        }

                    item { Spacer(modifier = Modifier.height(20.dp)) }
                }
            }
        }

        VoiceMiniPlayerBar(
            controller = voice,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun ChecklistRowCard(
    item: ChecklistItem,
    checked: Boolean,
    onToggle: () -> Unit
) {
    MetallicCard(
        borderColor = when {
            checked -> EmeraldSuccess.copy(alpha = 0.45f)
            item.critical -> SoftCrimson.copy(alpha = 0.42f)
            else -> MetallicGold.copy(alpha = 0.2f)
        },
        onClick = onToggle,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
        modifier = Modifier.testTag("doc_${item.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = EmeraldSuccess,
                    uncheckedColor = if (item.critical) SoftCrimson else MetallicGold,
                    checkmarkColor = ObsidianBlack
                )
            )
            Column(modifier = Modifier.weight(1f).padding(top = 8.dp, end = 6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (checked) SlateText else IvoryText,
                        modifier = Modifier.weight(1f)
                    )
                    if (item.critical && !checked) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = SoftCrimson.copy(alpha = 0.22f)
                        ) {
                            Text(
                                text = "KRİTİK",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFFA8A8),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = item.detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateText
                )
            }
            Icon(
                imageVector = if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (checked) EmeraldSuccess else Color.Transparent,
                modifier = Modifier.padding(top = 12.dp, end = 4.dp).size(18.dp)
            )
        }
    }
}

@Composable
private fun EmergencyContactCard(
    contact: EmergencyContact,
    onCall: () -> Unit
) {
    MetallicCard(
        borderColor = SoftCrimson.copy(alpha = 0.35f),
        onClick = onCall,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(SoftCrimson.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Call,
                    contentDescription = "${contact.title} ara",
                    tint = Color(0xFFFFA5A5),
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(contact.country, style = MaterialTheme.typography.labelSmall, color = MetallicGold)
                Text(contact.title, style = MaterialTheme.typography.titleSmall, color = IvoryText)
                Text(contact.note, style = MaterialTheme.typography.bodySmall, color = SlateText)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = contact.number,
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                color = GoldBright,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
