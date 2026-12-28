package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DiniInfoCategory
import com.example.data.UmrahDiniBilgilerRepository
import com.example.data.VoiceGuideController
import com.example.ui.components.CrimsonAlertCard
import com.example.ui.components.GoldAccentCard
import com.example.ui.components.MetallicCard
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldTintBg
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlateText

@Composable
fun UmrahDiniBilgilerSection(
    voice: VoiceGuideController
) {
    var selectedCategory by remember { mutableStateOf(DiniInfoCategory.ALL) }
    val filtered = remember(selectedCategory) {
        if (selectedCategory == DiniInfoCategory.ALL) {
            UmrahDiniBilgilerRepository.items
        } else {
            UmrahDiniBilgilerRepository.items.filter { it.category == selectedCategory }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GoldAccentCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = GoldBright, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Eksiksiz Umre Dini Rehberi",
                        style = MaterialTheme.typography.titleMedium,
                        color = GoldBright,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Farzlar, vacipler, sünnetler, ihram yasakları ve cezaları, 5 mikat sınırı, hanımlara özel hükümler, Medine adabı ve sık yapılan hatalar. Tüm maddeleri çevrimdışı sesli dinleyebilirsiniz.",
                    style = MaterialTheme.typography.bodySmall,
                    color = IvoryText.copy(alpha = 0.9f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DiniInfoCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.label, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MetallicGold,
                            selectedLabelColor = ObsidianBlack,
                            containerColor = MidnightNavy,
                            labelColor = SlateText
                        ),
                        modifier = Modifier.testTag("dini_cat_${cat.name}")
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { item ->
            val isPlaying = voice.isSpeaking && voice.activeId == item.id
            MetallicCard(borderColor = if (isPlaying) GoldBright else NavyOutline) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = GoldTintBg,
                        border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = item.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldBright,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = item.category.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateText
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = IvoryText,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateText
                )
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = NavyOutline.copy(alpha = 0.55f))
                Spacer(modifier = Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    item.details.forEach { bullet ->
                        Text(
                            text = "• $bullet",
                            style = MaterialTheme.typography.bodySmall,
                            color = IvoryText.copy(alpha = 0.92f)
                        )
                    }
                }

                item.criticalNote?.let { note ->
                    Spacer(modifier = Modifier.height(10.dp))
                    CrimsonAlertCard(
                        title = "Önemli Fıkhi Not",
                        message = note,
                        icon = Icons.Rounded.WarningAmber
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                VoiceListenButton(
                    label = "Sesli Dinle",
                    isActive = isPlaying,
                    onClick = {
                        val script = buildString {
                            append("${item.title}. ${item.summary} ")
                            item.details.forEach { append("$it ") }
                            item.criticalNote?.let { append("Önemli not: $it") }
                        }
                        voice.toggleSpeak(item.id, item.title, script)
                    },
                    testTag = "listen_${item.id}"
                )
            }
        }
    }
}
