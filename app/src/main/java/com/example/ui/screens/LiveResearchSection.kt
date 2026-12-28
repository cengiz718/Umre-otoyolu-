package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.FormatUtils
import com.example.data.VoiceGuideController
import com.example.ui.components.CrimsonAlertCard
import com.example.ui.components.GoldAccentCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.MetallicCard
import com.example.ui.components.SectionHeader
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
import com.example.viewmodel.GuideResearchReport
import com.example.viewmodel.ResearchTopic
import com.example.viewmodel.ResearchUiState

@Composable
fun LiveResearchSection(
    selectedTopic: ResearchTopic,
    uiState: ResearchUiState,
    lastUpdatedMs: Long,
    isDeviceOnline: Boolean,
    voice: VoiceGuideController,
    onSelectTopic: (ResearchTopic) -> Unit,
    onRefreshClick: (ResearchTopic) -> Unit
) {
    val context = LocalContext.current
    val activeReport: GuideResearchReport? = when (uiState) {
        is ResearchUiState.Success -> uiState.report
        is ResearchUiState.Error -> uiState.cachedReport
        else -> null
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Control & Auto-Update Status Card
        item {
            GoldAccentCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Otomatik Araştır & Güncelle",
                                style = MaterialTheme.typography.titleMedium,
                                color = GoldBright,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (lastUpdatedMs > 0L) {
                                    "Son güncelleme: ${FormatUtils.formatDateTime(lastUpdatedMs)}"
                                } else {
                                    "Henüz güncellenmedi • 24 saatte bir otomatik taranır"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateText
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isDeviceOnline) EmeraldContainer else MidnightNavy
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isDeviceOnline) Icons.Rounded.Public else Icons.Rounded.CloudDone,
                                contentDescription = null,
                                tint = if (isDeviceOnline) EmeraldSuccess else SlateText,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isDeviceOnline) "Çevrimiçi" else "Önbellek",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isDeviceOnline) EmeraldSuccess else SlateText
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Sınır ücretleri, vize şartları, gezi noktaları ve yapılacaklar listesini araştırıp cihazınıza çevrimdışı erişim için kaydeder.",
                    style = MaterialTheme.typography.bodySmall,
                    color = IvoryText.copy(alpha = 0.9f)
                )

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ResearchTopic.entries.forEach { topic ->
                        FilterChip(
                            selected = selectedTopic == topic,
                            onClick = { onSelectTopic(topic) },
                            label = { Text(topic.label, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MetallicGold,
                                selectedLabelColor = ObsidianBlack
                            ),
                            modifier = Modifier.testTag("research_topic_${topic.name}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                GoldPrimaryButton(
                    text = if (uiState is ResearchUiState.Loading) "Araştırılıyor..." else "${selectedTopic.label} Araştır & Güncelle",
                    icon = Icons.Rounded.Refresh,
                    enabled = uiState !is ResearchUiState.Loading && isDeviceOnline,
                    onClick = { onRefreshClick(selectedTopic) },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "research_run_button"
                )
            }
        }

        // Loading State
        if (uiState is ResearchUiState.Loading) {
            item {
                MetallicCard(borderColor = MetallicGold.copy(alpha = 0.45f)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            color = GoldBright,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = uiState.statusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = GoldBright
                        )
                    }
                }
            }
        }

        // Error State
        if (uiState is ResearchUiState.Error) {
            item {
                CrimsonAlertCard(
                    title = "Güncelleme Alınamadı",
                    message = uiState.message,
                    icon = Icons.Rounded.ErrorOutline
                )
            }
        }

        // Idle empty prompt
        if (activeReport == null && uiState !is ResearchUiState.Loading) {
            item {
                MetallicCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Explore,
                            contentDescription = null,
                            tint = MetallicGold,
                            modifier = Modifier.size(38.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Güncel Araştırma Hazır",
                            style = MaterialTheme.typography.titleSmall,
                            color = IvoryText,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isDeviceOnline) {
                                "Yukarıdaki butona dokunarak güncel ücretleri, vizeleri ve gezi önerilerini anında araştırabilirsiniz."
                            } else {
                                "İnternet bağlantısı sağlandığında veriler otomatik olarak araştırılıp buraya kaydedilecektir."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateText
                        )
                    }
                }
            }
        }

        // Render Report Content
        activeReport?.let { report ->
            // Summary + Voice button
            item {
                val speechText = buildString {
                    append("${report.topicLabel} güncel özeti. ${report.summary} ")
                    if (report.fees.isNotEmpty()) {
                        append("Öne çıkan ücretler: ")
                        report.fees.take(5).forEach { append("${it.title}: ${it.amountText}. ") }
                    }
                    if (report.alerts.isNotEmpty()) {
                        append("Önemli uyarılar: ")
                        report.alerts.forEach { append("$it. ") }
                    }
                }
                val isPlaying = voice.isSpeaking && voice.activeId == "research_summary"

                MetallicCard(borderColor = if (isPlaying) GoldBright else EmeraldSuccess.copy(alpha = 0.4f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = EmeraldSuccess,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${report.topicLabel} Özeti",
                                style = MaterialTheme.typography.titleSmall,
                                color = IvoryText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (report.isWebGrounded) EmeraldContainer else GoldTintBg
                        ) {
                            Text(
                                text = if (report.isWebGrounded) "Canlı Web Kaynaklı" else "AI Derlemesi",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (report.isWebGrounded) EmeraldSuccess else GoldBright,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = report.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = IvoryText.copy(alpha = 0.92f)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    VoiceListenButton(
                        label = "Raporu Sesli Dinle",
                        isActive = isPlaying,
                        onClick = { voice.toggleSpeak("research_summary", "Güncel Araştırma Özeti", speechText) },
                        testTag = "listen_research_summary"
                    )
                }
            }

            // Alerts
            if (report.alerts.isNotEmpty()) {
                item {
                    CrimsonAlertCard(
                        title = "Kritik Güncel Uyarılar",
                        message = report.alerts.joinToString("\n• ", prefix = "• "),
                        icon = Icons.Rounded.WarningAmber
                    )
                }
            }

            // Updated Fees & Tariffs
            if (report.fees.isNotEmpty()) {
                item {
                    SectionHeader(title = "Güncel Ücretler & Tarifeler (${report.fees.size})")
                }
                items(report.fees) { fee ->
                    MetallicCard(contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Rounded.Payments,
                                    contentDescription = null,
                                    tint = MetallicGold,
                                    modifier = Modifier.size(18.dp).padding(top = 2.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = fee.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = IvoryText,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (fee.note.isNotBlank()) {
                                        Text(
                                            text = fee.note,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SlateText
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MidnightNavy,
                                border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = fee.amountText,
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                                    color = EmeraldSuccess,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Places & To-Dos
            if (report.placesAndTodos.isNotEmpty()) {
                item {
                    SectionHeader(title = "Gezi Rehberi & Yapılacaklar (${report.placesAndTodos.size})")
                }
                items(report.placesAndTodos) { place ->
                    val speechId = "res_place_${place.title.hashCode()}"
                    val isPlaying = voice.isSpeaking && voice.activeId == speechId
                    MetallicCard(
                        borderColor = if (isPlaying) GoldBright else NavyOutline,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = GoldTintBg,
                                border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = place.city,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldBright,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MidnightNavy
                            ) {
                                Text(
                                    text = place.category,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SlateText,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = place.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = IvoryText,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = place.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = IvoryText.copy(alpha = 0.9f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        VoiceListenButton(
                            label = "Dinle",
                            isActive = isPlaying,
                            onClick = {
                                voice.toggleSpeak(
                                    id = speechId,
                                    title = place.title,
                                    text = "${place.city}. ${place.title}. ${place.description}"
                                )
                            },
                            testTag = "listen_$speechId"
                        )
                    }
                }
            }

            // Grounded Web Sources
            if (report.sources.isNotEmpty()) {
                item {
                    SectionHeader(title = "Web Kaynakları")
                }
                items(report.sources) { source ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                try {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(source.uri)))
                                } catch (_: Exception) {
                                }
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = MidnightNavy,
                        border = BorderStroke(1.dp, NavyOutline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = null,
                                tint = MetallicGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = source.title,
                                style = MaterialTheme.typography.labelMedium,
                                color = IvoryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Rounded.OpenInNew,
                                contentDescription = "Kaynağı aç",
                                tint = SlateText,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
