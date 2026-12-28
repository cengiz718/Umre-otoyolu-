package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.FormatUtils
import com.example.ui.components.CrimsonAlertCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.MetallicCard
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldBright
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.SlateText
import com.example.viewmodel.AnalyzerUiState
import com.example.viewmodel.ExperienceAnalyzerViewModel

private const val SAVED_FB_EXPERIENCE_URL = "https://www.facebook.com/share/p/1CuSUzuCF2/"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExperienceAnalyzerSheet(
    onDismiss: () -> Unit,
    analyzerViewModel: ExperienceAnalyzerViewModel = viewModel()
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val uiState by analyzerViewModel.uiState.collectAsStateWithLifecycle()
    var inputText by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = NavyElevated,
        contentColor = IvoryText
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GoldBright, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Yorum & Deneyim Değerlendirici",
                    style = MaterialTheme.typography.titleMedium,
                    color = GoldBright,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "Facebook paylaşımındaki yorumlara doğrudan otomatik erişim kısıtlı olduğundan, bağlantıyı açıp ilgilendiğiniz yorumları buraya yapıştırabilirsiniz. Yapay zeka yalnızca verdiğiniz metni olumlu, olumsuz, uyarı ve tavsiyeler olarak özetler.",
                style = MaterialTheme.typography.bodySmall,
                color = SlateText
            )

            OutlinedButton(
                onClick = {
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(SAVED_FB_EXPERIENCE_URL)))
                    } catch (_: Exception) {
                        Toast.makeText(context, "Bağlantı açılamadı", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("open_fb_experience_link"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.6f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldBright)
            ) {
                Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Paylaşılan Facebook Gönderisini Aç", style = MaterialTheme.typography.labelLarge)
            }

            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                label = { Text("Yorumları / Deneyim Metnini Yapıştırın") },
                placeholder = { Text("Örn: Cilvegözü'nde 2 saat sürdü, Elaf Al Sagryah otoparkı rahattı...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp)
                    .testTag("analyzer_input_field"),
                maxLines = 8,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MetallicGold,
                    unfocusedBorderColor = NavyOutline,
                    focusedTextColor = IvoryText,
                    unfocusedTextColor = IvoryText,
                    focusedLabelColor = GoldBright,
                    unfocusedLabelColor = SlateText,
                    focusedContainerColor = MidnightNavy,
                    unfocusedContainerColor = MidnightNavy
                )
            )

            GoldPrimaryButton(
                text = if (uiState is AnalyzerUiState.Loading) "Değerlendiriliyor..." else "Deneyimleri Değerlendir",
                icon = Icons.Rounded.AutoAwesome,
                enabled = uiState !is AnalyzerUiState.Loading,
                onClick = { analyzerViewModel.analyzeComments(inputText) },
                modifier = Modifier.fillMaxWidth(),
                testTag = "analyzer_run_button"
            )

            when (val state = uiState) {
                is AnalyzerUiState.Loading -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(color = GoldBright, strokeWidth = 2.5.dp, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Yorumlar analiz ediliyor...", style = MaterialTheme.typography.bodySmall, color = GoldBright)
                    }
                }
                is AnalyzerUiState.Error -> {
                    CrimsonAlertCard(
                        title = "Değerlendirme Yapılamadı",
                        message = state.message,
                        icon = Icons.Rounded.ErrorOutline
                    )
                }
                is AnalyzerUiState.Streaming, is AnalyzerUiState.Success -> {
                    val text = if (state is AnalyzerUiState.Streaming) state.text else (state as AnalyzerUiState.Success).text
                    MetallicCard(borderColor = EmeraldSuccess.copy(alpha = 0.45f)) {
                        Text(
                            text = if (state is AnalyzerUiState.Streaming) "Analiz Hazırlanıyor..." else "Değerlendirme Özeti",
                            style = MaterialTheme.typography.titleSmall,
                            color = EmeraldSuccess,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = text, style = MaterialTheme.typography.bodySmall, color = IvoryText)
                        if (state is AnalyzerUiState.Success) {
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = { FormatUtils.shareToWhatsApp(context, "📋 *Yolcu Deneyimi Değerlendirmesi*\n\n$text") },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.5f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldBright)
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Özeti WhatsApp ile Paylaş", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
                AnalyzerUiState.Idle -> Unit
            }
        }
    }
}
