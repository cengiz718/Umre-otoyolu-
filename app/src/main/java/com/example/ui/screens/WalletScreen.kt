package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CalculatorInputs
import com.example.data.CostBreakdown
import com.example.data.CostCalculatorEngine
import com.example.data.CurrencyCode
import com.example.data.ExpenseCategory
import com.example.data.FormatUtils
import com.example.data.WalletExpense
import com.example.ui.components.GoldAccentCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.MetallicCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.ChartBorder
import com.example.ui.theme.ChartFood
import com.example.ui.theme.ChartFuel
import com.example.ui.theme.ChartHotel
import com.example.ui.theme.ChartPlannedTrack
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
import com.example.ui.theme.SoftCrimson

@Composable
fun WalletScreen(
    inputs: CalculatorInputs,
    breakdown: CostBreakdown?,
    expenses: List<WalletExpense>,
    onAddExpense: (ExpenseCategory, Double, CurrencyCode, String) -> Unit,
    onDeleteExpense: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedFilter by remember { mutableStateOf<ExpenseCategory?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val plannedTotalTry = breakdown?.totalTry ?: 0.0
    val spentTotalTry = expenses.sumOf {
        CostCalculatorEngine.convertToTry(it.amount, it.currency, inputs.usdToTry, inputs.sarToTry)
    }
    val remainingTry = plannedTotalTry - spentTotalTry
    val ratio = if (plannedTotalTry > 0) (spentTotalTry / plannedTotalTry).toFloat() else 0f
    val isOverBudget = plannedTotalTry > 0 && spentTotalTry > plannedTotalTry

    val spentByCategory = ExpenseCategory.entries.associateWith { cat ->
        expenses.filter { it.category == cat }.sumOf {
            CostCalculatorEngine.convertToTry(it.amount, it.currency, inputs.usdToTry, inputs.sarToTry)
        }
    }
    val plannedByCategory = mapOf(
        ExpenseCategory.FUEL to (breakdown?.fuelTry ?: 0.0),
        ExpenseCategory.HOTEL to (breakdown?.hotelTry ?: 0.0),
        ExpenseCategory.FOOD to (breakdown?.foodTry ?: 0.0),
        ExpenseCategory.BORDER to (breakdown?.borderTotalTry ?: 0.0)
    )

    val filteredExpenses = if (selectedFilter == null) expenses else expenses.filter { it.category == selectedFilter }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Budget Donut Card
            item {
                GoldAccentCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(110.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokeWidth = 13.dp.toPx()
                                val inset = strokeWidth / 2f
                                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                                drawArc(
                                    color = ChartPlannedTrack,
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = arcSize,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = if (isOverBudget) SoftCrimson else MetallicGold,
                                    startAngle = -90f,
                                    sweepAngle = (ratio.coerceIn(0f, 1f)) * 360f,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = arcSize,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "%${(ratio * 100).toInt()}",
                                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
                                    color = if (isOverBudget) SoftCrimson else GoldBright,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "kullanıldı",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SlateText
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("YOLCULUK CÜZDANI", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
                            Text(
                                text = FormatUtils.formatTry(spentTotalTry),
                                style = MaterialTheme.typography.headlineMedium.copy(fontFamily = MonoFontFamily),
                                color = IvoryText
                            )
                            Text(
                                text = "Planlanan: ${FormatUtils.formatTry(plannedTotalTry)}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                                color = SlateText
                            )
                            Text(
                                text = if (isOverBudget) {
                                    "Bütçe aşımı: ${FormatUtils.formatTry(-remainingTry)}"
                                } else {
                                    "Kalan: ${FormatUtils.formatTry(remainingTry.coerceAtLeast(0.0))}"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                                color = if (isOverBudget) SoftCrimson else EmeraldSuccess
                            )
                            Text(
                                text = "${FormatUtils.formatUsd(spentTotalTry / inputs.usdToTry)}  •  ${FormatUtils.formatSar(spentTotalTry / inputs.sarToTry)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                color = SlateText
                            )
                        }
                    }
                }
            }

            // Add Expense CTA
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    GoldPrimaryButton(
                        text = "Yeni Harcama Ekle (TL / USD / SAR)",
                        icon = Icons.Rounded.Add,
                        onClick = { showAddDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "wallet_add_expense_button"
                    )
                    if (expenses.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                val text = buildString {
                                    appendLine("💰 *ARABANLA UMRE — CÜZDAN ÖZETİ*")
                                    appendLine("Toplam Harcanan: ${FormatUtils.formatTry(spentTotalTry)}")
                                    appendLine("Planlanan Bütçe: ${FormatUtils.formatTry(plannedTotalTry)}")
                                    appendLine("Kalan: ${FormatUtils.formatTry(remainingTry)}")
                                    appendLine("━━━━━━━━━━━━━━━━")
                                    expenses.take(15).forEach { e ->
                                        appendLine("• ${e.category.label}: ${String.format("%,.0f", e.amount).replace(',', '.')} ${e.currency.symbol} ${if (e.note.isNotBlank()) "(${e.note})" else ""}")
                                    }
                                }
                                FormatUtils.shareToWhatsApp(context, text)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("wallet_whatsapp_share_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldBright)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Harcama Özetini WhatsApp ile Paylaş", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            // Category Comparison Chart
            item {
                MetallicCard {
                    SectionHeader(
                        title = "Bütçe vs. Gerçekleşen Harcama",
                        subtitle = "Hesaplayıcı bütçesi ile yol harcamalarının karşılaştırması"
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    ExpenseCategory.entries.forEach { cat ->
                        val actual = spentByCategory[cat] ?: 0.0
                        val planned = plannedByCategory[cat] ?: 0.0
                        val maxRef = maxOf(actual, planned, 1.0)
                        val color = categoryColor(cat)

                        Column(modifier = Modifier.padding(bottom = 12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(cat.label, style = MaterialTheme.typography.bodySmall, color = IvoryText)
                                Text(
                                    text = "${FormatUtils.formatTry(actual)} / ${FormatUtils.formatTry(planned)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                    color = if (actual > planned && planned > 0) SoftCrimson else SlateText
                                )
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(16.dp)
                            ) {
                                // Planned bar (top thin track)
                                drawRoundRect(
                                    color = ChartPlannedTrack,
                                    topLeft = Offset.Zero,
                                    size = Size(size.width * (planned / maxRef).toFloat().coerceIn(0f, 1f), 6.dp.toPx()),
                                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                                )
                                // Actual bar (bottom thicker bar)
                                drawRoundRect(
                                    color = if (actual > planned && planned > 0) SoftCrimson else color,
                                    topLeft = Offset(0f, 8.dp.toPx()),
                                    size = Size(size.width * (actual / maxRef).toFloat().coerceIn(0f, 1f), 8.dp.toPx()),
                                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        LegendDot(color = ChartPlannedTrack, text = "Planlanan")
                        LegendDot(color = MetallicGold, text = "Gerçekleşen")
                        LegendDot(color = SoftCrimson, text = "Aşım")
                    }
                }
            }

            // Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedFilter == null,
                        onClick = { selectedFilter = null },
                        label = { Text("Tümü (${expenses.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MetallicGold,
                            selectedLabelColor = ObsidianBlack
                        )
                    )
                    ExpenseCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedFilter == cat,
                            onClick = { selectedFilter = if (selectedFilter == cat) null else cat },
                            label = { Text(cat.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = categoryColor(cat),
                                selectedLabelColor = ObsidianBlack
                            )
                        )
                    }
                }
            }

            if (filteredExpenses.isEmpty()) {
                item {
                    MetallicCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountBalanceWallet,
                                contentDescription = null,
                                tint = MetallicGold.copy(alpha = 0.6f),
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Henüz harcama eklenmedi",
                                style = MaterialTheme.typography.titleSmall,
                                color = IvoryText
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Yol boyunca yakıt, otel, yemek ve sınır ödemelerinizi TL, USD veya SAR olarak kaydedin.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateText
                            )
                        }
                    }
                }
            } else {
                items(filteredExpenses, key = { it.id }) { expense ->
                    val amountTry = CostCalculatorEngine.convertToTry(
                        expense.amount,
                        expense.currency,
                        inputs.usdToTry,
                        inputs.sarToTry
                    )
                    MetallicCard(contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(categoryColor(expense.category).copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = categoryIcon(expense.category),
                                    contentDescription = expense.category.label,
                                    tint = categoryColor(expense.category),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = expense.note.ifBlank { expense.category.label },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = IvoryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${expense.category.label} • ${FormatUtils.formatShortDate(expense.dateMillis)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SlateText
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${String.format("%,.0f", expense.amount).replace(',', '.')} ${expense.currency.symbol}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                                    color = GoldBright,
                                    fontWeight = FontWeight.Bold
                                )
                                if (expense.currency != CurrencyCode.TRY) {
                                    Text(
                                        text = "≈ ${FormatUtils.formatTry(amountTry)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                        color = SlateText
                                    )
                                }
                            }
                            IconButton(onClick = { onDeleteExpense(expense.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Harcamayı sil",
                                    tint = SoftCrimson,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }

    if (showAddDialog) {
        AddExpenseDialog(
            onDismiss = { showAddDialog = false },
            onSave = { cat, amt, cur, note ->
                onAddExpense(cat, amt, cur, note)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AddExpenseDialog(
    onDismiss: () -> Unit,
    onSave: (ExpenseCategory, Double, CurrencyCode, String) -> Unit
) {
    var category by remember { mutableStateOf(ExpenseCategory.FUEL) }
    var currency by remember { mutableStateOf(CurrencyCode.TRY) }
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavyElevated,
        title = { Text("Yeni Harcama Ekle", color = GoldBright, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Kategori", style = MaterialTheme.typography.labelMedium, color = SlateText)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ExpenseCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MetallicGold,
                                selectedLabelColor = ObsidianBlack
                            )
                        )
                    }
                }
                Text("Para Birimi", style = MaterialTheme.typography.labelMedium, color = SlateText)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CurrencyCode.entries.forEach { cur ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable { currency = cur },
                            shape = RoundedCornerShape(10.dp),
                            color = if (currency == cur) MetallicGold else MidnightNavy,
                            border = BorderStroke(1.dp, if (currency == cur) MetallicGold else NavyOutline)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    cur.symbol,
                                    color = if (currency == cur) ObsidianBlack else IvoryText,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Tutar (${currency.symbol})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MetallicGold,
                        unfocusedBorderColor = NavyOutline,
                        focusedLabelColor = GoldBright
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("expense_amount_input")
                )
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Açıklama (isteğe bağlı)") },
                    placeholder = { Text("Örn: Tebük SASCO yakıt") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MetallicGold,
                        unfocusedBorderColor = NavyOutline,
                        focusedLabelColor = GoldBright
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val amt = amountText.replace(',', '.').toDoubleOrNull() ?: 0.0
                    if (amt > 0) onSave(category, amt, currency, noteText)
                },
                modifier = Modifier.testTag("expense_save_button")
            ) {
                Text("Kaydet", color = GoldBright, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("İptal", color = SlateText)
            }
        }
    )
}

@Composable
private fun LegendDot(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text, style = MaterialTheme.typography.labelSmall, color = SlateText)
    }
}

private fun categoryColor(category: ExpenseCategory): Color = when (category) {
    ExpenseCategory.FUEL -> ChartFuel
    ExpenseCategory.HOTEL -> ChartHotel
    ExpenseCategory.FOOD -> ChartFood
    ExpenseCategory.BORDER -> ChartBorder
}

private fun categoryIcon(category: ExpenseCategory) = when (category) {
    ExpenseCategory.FUEL -> Icons.Rounded.LocalGasStation
    ExpenseCategory.HOTEL -> Icons.Rounded.Hotel
    ExpenseCategory.FOOD -> Icons.Rounded.Restaurant
    ExpenseCategory.BORDER -> Icons.Rounded.Policy
}
