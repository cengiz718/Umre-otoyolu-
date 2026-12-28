package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.VerifiedUser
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.OfficialPortalItem
import com.example.data.PreDeparturePhase
import com.example.data.PreDepartureRepository
import com.example.data.TravelPitfallItem
import com.example.data.VoiceGuideController
import com.example.data.VoiceSegment
import com.example.ui.components.CrimsonAlertCard
import com.example.ui.components.MetallicCard
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.CrimsonContainer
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
import com.example.ui.theme.SoftCrimson

@Composable
fun PreDeparturePhasesSection(voice: VoiceGuideController) {
    val phases = PreDepartureRepository.phases
    val playlist = remember {
        phases.map { VoiceSegment(id = it.id, title = "${it.timeframe}: ${it.title}", text = it.spokenScript) }
    }
    val isPlaylistActive = voice.isSpeaking && voice.playlistSize > 0 && phases.any { it.id == voice.activeId }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            VoicePlayAllBanner(
                title = "Yolculuk Öncesi Adımları Dinle",
                subtitle = "6 aşamalık belge, vize, aşı ve araç hazırlık planını sırayla dinleyin",
                isPlaying = isPlaylistActive,
                onTogglePlayAll = {
                    if (isPlaylistActive) voice.stop() else voice.speakPlaylist(playlist)
                },
                testTag = "docs_play_all_phases"
            )
        }
        items(phases, key = { it.id }) { phase ->
            PhaseCard(phase = phase, voice = voice)
        }
    }
}

@Composable
private fun PhaseCard(
    phase: PreDeparturePhase,
    voice: VoiceGuideController
) {
    var expanded by remember { mutableStateOf(phase.id == "pd_1" || phase.id == "pd_2") }
    val isPlaying = voice.isSpeaking && voice.activeId == phase.id

    MetallicCard(
        borderColor = if (isPlaying) GoldBright else MetallicGold.copy(alpha = 0.28f),
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = GoldTintBg,
                    border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = phase.timeframe,
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldBright,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = phase.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = IvoryText,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = phase.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateText
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (expanded) "Daralt" else "Genişlet",
                tint = MetallicGold
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier.padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                phase.steps.forEach { step ->
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircleOutline,
                            contentDescription = null,
                            tint = EmeraldSuccess,
                            modifier = Modifier
                                .size(17.dp)
                                .padding(top = 2.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = step,
                            style = MaterialTheme.typography.bodySmall,
                            color = IvoryText.copy(alpha = 0.92f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        VoiceListenButton(
            label = "Aşamayı Dinle",
            isActive = isPlaying,
            onClick = { voice.toggleSpeak(phase.id, "${phase.timeframe}: ${phase.title}", phase.spokenScript) },
            testTag = "listen_${phase.id}"
        )
    }
}

@Composable
fun PitfallsSection(voice: VoiceGuideController) {
    val pitfalls = PreDepartureRepository.pitfalls
    val playlist = remember {
        pitfalls.map { VoiceSegment(id = it.id, title = it.title, text = it.spokenScript) }
    }
    val isPlaylistActive = voice.isSpeaking && voice.playlistSize > 0 && pitfalls.any { it.id == voice.activeId }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            VoicePlayAllBanner(
                title = "Olası Sorunlar & Çözümleri Dinle",
                subtitle = "N1 kamyonet, vekaletname, Triptik, Ar'ar kapısı ve ilaç denetimi brifingi",
                isPlaying = isPlaylistActive,
                onTogglePlayAll = {
                    if (isPlaylistActive) voice.stop() else voice.speakPlaylist(playlist)
                },
                testTag = "docs_play_all_pitfalls"
            )
        }
        items(pitfalls, key = { it.id }) { item ->
            PitfallCard(item = item, voice = voice)
        }
    }
}

@Composable
private fun PitfallCard(
    item: TravelPitfallItem,
    voice: VoiceGuideController
) {
    val isPlaying = voice.isSpeaking && voice.activeId == item.id
    val badgeColor = when (item.severity) {
        "KRİTİK" -> SoftCrimson
        "YÜKSEK" -> MetallicGold
        else -> EmeraldSuccess
    }
    val badgeBg = when (item.severity) {
        "KRİTİK" -> CrimsonContainer
        "YÜKSEK" -> GoldTintBg
        else -> EmeraldContainer
    }

    MetallicCard(
        borderColor = when {
            isPlaying -> GoldBright
            item.severity == "KRİTİK" -> CrimsonBorder
            else -> NavyOutline
        },
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.ReportProblem,
                    contentDescription = null,
                    tint = badgeColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = badgeBg
                ) {
                    Text(
                        text = item.severity,
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = IvoryText,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Sorun: ${item.problem}",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFFFC5C5)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = MidnightNavy,
            border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.35f))
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lightbulb,
                    contentDescription = null,
                    tint = EmeraldSuccess,
                    modifier = Modifier.size(16.dp).padding(top = 1.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Çözüm: ${item.solution}",
                    style = MaterialTheme.typography.bodySmall,
                    color = IvoryText
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        VoiceListenButton(
            label = "Sorunu & Çözümü Dinle",
            isActive = isPlaying,
            onClick = { voice.toggleSpeak(item.id, item.title, item.spokenScript) },
            testTag = "listen_${item.id}"
        )
    }
}

@Composable
fun OfficialPortalsSection() {
    val context = LocalContext.current
    val allPortals = PreDepartureRepository.officialPortals
    val countryFilters = listOf("Tümü", "Suudi Arabistan", "Ürdün", "Irak", "Türkiye")
    var selectedCountry by remember { mutableStateOf("Tümü") }

    val filtered = if (selectedCountry == "Tümü") allPortals else allPortals.filter { it.country == selectedCountry }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CrimsonAlertCard(
                title = "Aracı ve Komisyonlu Sitelere Dikkat!",
                message = "Yalnızca aşağıda listelenen resmi devlet, bakanlık ve yetkili kurum bağlantılarından vize ve harç işlemi yapın. Ödeme öncesi adres çubuğundaki alan adını mutlaka kontrol edin.",
                icon = Icons.Rounded.VerifiedUser
            )
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                countryFilters.forEach { country ->
                    FilterChip(
                        selected = selectedCountry == country,
                        onClick = { selectedCountry = country },
                        label = { Text(country, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MetallicGold,
                            selectedLabelColor = ObsidianBlack
                        )
                    )
                }
            }
        }
        items(filtered, key = { it.id }) { portal ->
            OfficialPortalCard(
                portal = portal,
                onOpen = {
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(portal.url)))
                    } catch (_: Exception) {
                        Toast.makeText(context, "Tarayıcı açılamadı: ${portal.domainLabel}", Toast.LENGTH_SHORT).show()
                    }
                },
                onCopy = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    clipboard?.setPrimaryClip(ClipData.newPlainText(portal.title, portal.url))
                    Toast.makeText(context, "Bağlantı kopyalandı", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
}

@Composable
private fun OfficialPortalCard(
    portal: OfficialPortalItem,
    onOpen: () -> Unit,
    onCopy: () -> Unit
) {
    MetallicCard(
        borderColor = if (portal.isPrimary) MetallicGold.copy(alpha = 0.55f) else NavyOutline,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = GoldTintBg,
                    border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = portal.country,
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldBright,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = EmeraldContainer
                ) {
                    Text(
                        text = portal.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldSuccess,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = portal.feeNote,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                color = GoldSoftTextColor()
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = portal.title,
            style = MaterialTheme.typography.titleMedium,
            color = IvoryText,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = portal.description,
            style = MaterialTheme.typography.bodySmall,
            color = IvoryText.copy(alpha = 0.9f)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            color = MidnightNavy
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Language, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = portal.domainLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                    color = GoldBright,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onOpen,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("open_${portal.id}"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MetallicGold),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (portal.isPrimary) MetallicGold else Color.Transparent,
                    contentColor = if (portal.isPrimary) ObsidianBlack else GoldBright
                )
            ) {
                Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Resmi Siteyi Aç", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
            IconButton(
                onClick = onCopy,
                modifier = Modifier.testTag("copy_${portal.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = "Bağlantıyı kopyala",
                    tint = SlateText
                )
            }
        }
    }
}

@Composable
private fun GoldSoftTextColor() = GoldBright.copy(alpha = 0.9f)
