package com.example.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CalculatorInputs
import com.example.data.FormatUtils
import com.example.data.RouteStop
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
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlateText
import com.example.ui.theme.SoftCrimson
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

private const val KAABA_LAT = 21.4225
private const val KAABA_LNG = 39.8262

@Composable
fun CompanionToolsScreen(
    initialTab: Int,
    routeStops: List<RouteStop>,
    inputs: CalculatorInputs,
    jodToTry: Double,
    tawafCount: Int,
    sayCount: Int,
    onTawafChange: (Int) -> Unit,
    onSayChange: (Int) -> Unit,
    onJodRateChange: (Double) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    val tabs = listOf("Tavaf & Sa'y", "Kıble", "Döviz (JOD)")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("tools_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri", tint = GoldBright)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Yolcu Asistanı", style = MaterialTheme.typography.titleLarge, color = IvoryText, fontWeight = FontWeight.Bold)
                Text("Tavaf sayacı, gerçek kıble pusulası ve 4'lü döviz çevirici", style = MaterialTheme.typography.labelSmall, color = SlateText)
            }
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MidnightNavy,
            contentColor = GoldBright,
            indicator = { tabPositions ->
                SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = MetallicGold
                )
            }
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = {
                        Text(
                            title,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selectedTab == idx) GoldBright else SlateText,
                            maxLines = 1
                        )
                    }
                )
            }
        }

        when (selectedTab) {
            0 -> TawafSayAndGuideTab(
                tawafCount = tawafCount,
                sayCount = sayCount,
                onTawafChange = onTawafChange,
                onSayChange = onSayChange
            )
            1 -> QiblaCompassTab(routeStops = routeStops)
            2 -> MultiCurrencyConverterTab(
                usdToTry = inputs.usdToTry,
                sarToTry = inputs.sarToTry,
                jodToTry = jodToTry,
                onJodRateChange = onJodRateChange
            )
        }
    }
}

@Composable
private fun TawafSayAndGuideTab(
    tawafCount: Int,
    sayCount: Int,
    onTawafChange: (Int) -> Unit,
    onSayChange: (Int) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val umrahSteps = listOf(
        "1. İhram & Niyet (Mikat)" to "Karayolunda Medine'den gelenler Zülhuleyfe (Abyar Ali) Mikat camisinde ihrama girer, 2 rekat ihram namazı kılar ve niyet edip telbiye getirir.",
        "2. Tavaf (7 Şavt)" to "Hacer-i Esved hizasından başlayarak Kabe'yi solunuza alıp 7 dönüş yapın. Her şavtta aşağıdan sayacı titreşimli olarak işaretleyebilirsiniz.",
        "3. Tavaf Namazı & Zemzem" to "Makam-ı İbrahim arkasında veya Harem'in uygun yerinde 2 rekat tavaf namazı kılın, ardından bol bol Zemzem için.",
        "4. Sa'y (Safa - Merve)" to "Safa tepesinden başlayıp Merve'ye gidiş (1), dönüş (2) olmak üzere toplam 7 şavt yürüyün.",
        "5. Tıraş / Taksir (İhramdan Çıkış)" to "Erkekler saçını kısaltır veya kazıtır; kadınlar saç uçlarından parmak boğumu kadar keser. Umreniz kabul olsun!"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Tawaf Counter
        item {
            CounterCard(
                title = "TAVAF SAYACI (Hacer-i Esved)",
                subtitle = if (tawafCount >= 7) "7 şavt tamamlandı! Tavaf namazı kılabilirsiniz." else "Her dönüşte +1 butonuna dokunun",
                count = tawafCount,
                onIncrement = {
                    if (tawafCount < 7) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onTawafChange(tawafCount + 1)
                    }
                },
                onReset = { onTawafChange(0) },
                testTag = "tawaf_plus_button"
            )
        }

        // Sa'y Counter
        item {
            CounterCard(
                title = "SA'Y SAYACI (Safa ↔ Merve)",
                subtitle = if (sayCount >= 7) "7 şavt tamamlandı! İhramdan çıkabilirsiniz." else "Safa→Merve tek, Merve→Safa çift şavttır",
                count = sayCount,
                onIncrement = {
                    if (sayCount < 7) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSayChange(sayCount + 1)
                    }
                },
                onReset = { onSayChange(0) },
                testTag = "say_plus_button"
            )
        }

        // Short Duas Card
        item {
            GoldAccentCard {
                Text("Tavaf & Telbiye Kısa Zikirleri", style = MaterialTheme.typography.titleSmall, color = GoldBright, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "لَبَّيْكَ اللَّهُمَّ لَبَّيْك، لَبَّيْكَ لاَ شَرِيكَ لَكَ لَبَّيْك",
                    style = MaterialTheme.typography.titleMedium,
                    color = IvoryText
                )
                Text(
                    text = "Lebbeyk Allâhümme lebbeyk, lebbeyke lâ şerîke leke lebbeyk...",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateText
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Rükn-i Yemânî ile Hacer-i Esved arası: \"Rabbenâ âtinâ fi'd-dünyâ haseneten ve fi'l-âhirati haseneten ve kınâ azâbe'n-nâr.\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = IvoryText.copy(alpha = 0.9f)
                )
            }
        }

        item {
            SectionHeader(title = "Adım Adım Umre Rehberi")
        }

        umrahSteps.forEach { (title, desc) ->
            item {
                MetallicCard(contentPadding = PaddingValues(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Mosque, contentDescription = null, tint = MetallicGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(title, style = MaterialTheme.typography.titleSmall, color = IvoryText, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(desc, style = MaterialTheme.typography.bodySmall, color = SlateText)
                }
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
    }
}

@Composable
private fun CounterCard(
    title: String,
    subtitle: String,
    count: Int,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    testTag: String
) {
    MetallicCard(borderColor = if (count >= 7) EmeraldSuccess.copy(alpha = 0.6f) else MetallicGold.copy(alpha = 0.35f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.labelSmall, color = if (count >= 7) EmeraldSuccess else MetallicGold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = SlateText)
            }
            TextButton(onClick = onReset) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Sıfırla", tint = SlateText, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Sıfırla", color = SlateText)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$count / 7",
                style = MaterialTheme.typography.displayLarge.copy(fontFamily = MonoFontFamily),
                color = if (count >= 7) EmeraldSuccess else GoldBright
            )
            GoldPrimaryButton(
                text = if (count >= 7) "Tamamlandı" else "+1 Şavt",
                icon = Icons.Rounded.Add,
                enabled = count < 7,
                onClick = onIncrement,
                testTag = testTag
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            (1..7).forEach { step ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            when {
                                count >= 7 -> EmeraldSuccess
                                step <= count -> MetallicGold
                                else -> NavyOutline
                            }
                        )
                )
            }
        }
    }
}

@Composable
private fun QiblaCompassTab(routeStops: List<RouteStop>) {
    val context = LocalContext.current
    val selectableStops = routeStops.filter { it.id != "stop_makkah" }.ifEmpty { routeStops }
    var selectedStop by remember(selectableStops) {
        mutableStateOf(selectableStops.firstOrNull { it.id == "stop_amman" } ?: selectableStops.firstOrNull())
    }
    var menuExpanded by remember { mutableStateOf(false) }

    val qiblaBearing = remember(selectedStop) {
        val stop = selectedStop ?: return@remember 154.0
        computeQiblaBearing(stop.lat, stop.lng)
    }

    var azimuthDeg by remember { mutableFloatStateOf(0f) }
    var sensorAvailable by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnet = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (accel == null || magnet == null) {
            sensorAvailable = false
            onDispose { }
        } else {
            sensorAvailable = true
            val gravity = FloatArray(3)
            val geomagnetic = FloatArray(3)
            val r = FloatArray(9)
            val remappedR = FloatArray(9)
            val orientation = FloatArray(3)

            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val alpha = 0.85f
                    when (event.sensor.type) {
                        Sensor.TYPE_ACCELEROMETER -> {
                            for (i in 0..2) gravity[i] = alpha * gravity[i] + (1 - alpha) * event.values[i]
                        }
                        Sensor.TYPE_MAGNETIC_FIELD -> {
                            for (i in 0..2) geomagnetic[i] = alpha * geomagnetic[i] + (1 - alpha) * event.values[i]
                        }
                    }
                    if (SensorManager.getRotationMatrix(r, null, gravity, geomagnetic)) {
                        val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
                        val axisX: Int
                        val axisY: Int
                        when (rotation) {
                            Surface.ROTATION_90 -> {
                                axisX = SensorManager.AXIS_Y
                                axisY = SensorManager.AXIS_MINUS_X
                            }
                            Surface.ROTATION_180 -> {
                                axisX = SensorManager.AXIS_MINUS_X
                                axisY = SensorManager.AXIS_MINUS_Y
                            }
                            Surface.ROTATION_270 -> {
                                axisX = SensorManager.AXIS_MINUS_Y
                                axisY = SensorManager.AXIS_X
                            }
                            else -> {
                                axisX = SensorManager.AXIS_X
                                axisY = SensorManager.AXIS_Y
                            }
                        }
                        SensorManager.remapCoordinateSystem(r, axisX, axisY, remappedR)
                        SensorManager.getOrientation(remappedR, orientation)
                        val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                        azimuthDeg = deg
                    }
                }
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }

            sensorManager.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
            sensorManager.registerListener(listener, magnet, SensorManager.SENSOR_DELAY_UI)
            onDispose {
                sensorManager.unregisterListener(listener)
            }
        }
    }

    val needleRotation = if (sensorAvailable) (qiblaBearing.toFloat() - azimuthDeg) else qiblaBearing.toFloat()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            MetallicCard {
                Text("Bulunduğunuz Durak / Bölge", style = MaterialTheme.typography.labelSmall, color = SlateText)
                Spacer(modifier = Modifier.height(6.dp))
                Box {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { menuExpanded = true },
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianBlack.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, NavyOutline)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(selectedStop?.name ?: "Amman", style = MaterialTheme.typography.titleSmall, color = IvoryText)
                            Text("Kıble: ${qiblaBearing.toInt()}°", style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily), color = GoldBright)
                        }
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        modifier = Modifier.background(NavyElevated)
                    ) {
                        selectableStops.forEach { stop ->
                            DropdownMenuItem(
                                text = { Text("${stop.name} (${stop.country})", color = IvoryText) },
                                onClick = {
                                    selectedStop = stop
                                    menuExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        if (!sensorAvailable) {
            item {
                CrimsonAlertCard(
                    title = "Manyetik Pusula Sensörü Bulunamadı",
                    message = "Bu cihazda canlı pusula sensörü yok. Aşağıdaki ibre, seçili duraktan Kabe'ye (${qiblaBearing.toInt()}° kuzeyden saat yönünde) olan gerçek coğrafi açıyı gösterir."
                )
            }
        }

        item {
            GoldAccentCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (sensorAvailable) "CANLI KIBLE PUSULASI" else "COĞRAFİ KIBLE AÇISI",
                        style = MaterialTheme.typography.labelSmall,
                        color = MetallicGold
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(modifier = Modifier.size(220.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val r = size.minDimension / 2f
                            drawCircle(
                                color = ObsidianBlack.copy(alpha = 0.7f),
                                radius = r
                            )
                            drawCircle(
                                color = MetallicGold.copy(alpha = 0.5f),
                                radius = r - 4.dp.toPx(),
                                style = Stroke(width = 2.dp.toPx())
                            )
                            // Tick marks
                            for (i in 0 until 36) {
                                rotate(i * 10f) {
                                    val len = if (i % 9 == 0) 14.dp.toPx() else 6.dp.toPx()
                                    val col = if (i == 0) SoftCrimson else NavyOutline
                                    drawLine(col, Offset(center.x, 10.dp.toPx()), Offset(center.x, 10.dp.toPx() + len), 2.dp.toPx())
                                }
                            }
                            // Qibla needle
                            rotate(needleRotation) {
                                val arrow = Path().apply {
                                    moveTo(center.x, center.y - r + 28.dp.toPx())
                                    lineTo(center.x - 14.dp.toPx(), center.y + 10.dp.toPx())
                                    lineTo(center.x, center.y)
                                    lineTo(center.x + 14.dp.toPx(), center.y + 10.dp.toPx())
                                    close()
                                }
                                drawPath(arrow, color = MetallicGold)
                            }
                            drawCircle(color = GoldBright, radius = 7.dp.toPx(), center = center)
                        }
                        Icon(
                            imageVector = Icons.Rounded.Explore,
                            contentDescription = null,
                            tint = Color.Transparent,
                            modifier = Modifier.size(1.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "${qiblaBearing.toInt()}° Kabe Yönü",
                        style = MaterialTheme.typography.headlineMedium.copy(fontFamily = MonoFontFamily),
                        color = GoldBright
                    )
                    if (sensorAvailable) {
                        Text(
                            text = "Cihaz yönü: ${azimuthDeg.toInt()}° • Telefonu düz tutarak 8 çizin",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateText
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MultiCurrencyConverterTab(
    usdToTry: Double,
    sarToTry: Double,
    jodToTry: Double,
    onJodRateChange: (Double) -> Unit
) {
    var amountText by remember { mutableStateOf("100") }
    var baseCurrency by remember { mutableStateOf("USD") }
    var jodRateText by remember(jodToTry) { mutableStateOf(jodToTry.toString()) }

    val currencies = listOf("TRY", "USD", "SAR", "JOD")
    val amount = amountText.replace(',', '.').toDoubleOrNull() ?: 0.0
    val amountInTry = when (baseCurrency) {
        "TRY" -> amount
        "USD" -> amount * usdToTry
        "SAR" -> amount * sarToTry
        else -> amount * jodToTry
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            MetallicCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CurrencyExchange, contentDescription = null, tint = MetallicGold, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("4'lü Sınır Döviz Çevirici (TL / USD / SAR / JOD)", style = MaterialTheme.typography.titleSmall, color = IvoryText, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    currencies.forEach { cur ->
                        val active = cur == baseCurrency
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable { baseCurrency = cur },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) MetallicGold else MidnightNavy,
                            border = BorderStroke(1.dp, if (active) MetallicGold else NavyOutline)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(cur, color = if (active) ObsidianBlack else IvoryText, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Tutar ($baseCurrency)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily, color = IvoryText),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MetallicGold,
                        unfocusedBorderColor = NavyOutline
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            GoldAccentCard {
                Text("ANLIK KARŞILIKLARI", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
                Spacer(modifier = Modifier.height(10.dp))
                ConversionRow("Türk Lirası (TL)", FormatUtils.formatTry(amountInTry))
                ConversionRow("Amerikan Doları (USD)", "$${String.format("%,.2f", amountInTry / usdToTry).replace(',', '.')}")
                ConversionRow("Suudi Riyali (SAR)", "${String.format("%,.2f", amountInTry / sarToTry).replace(',', '.')} SAR")
                ConversionRow("Ürdün Dinarı (JOD)", "${String.format("%,.2f", amountInTry / jodToTry).replace(',', '.')} JOD")
            }
        }

        item {
            MetallicCard {
                Text("Ürdün Dinarı (JOD) Kur Ayarı", style = MaterialTheme.typography.titleSmall, color = IvoryText)
                Text("Ürdün sınırında 54 JOD sigorta ve 20 JOD giriş vergisi için hızlı referans.", style = MaterialTheme.typography.bodySmall, color = SlateText)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = jodRateText,
                    onValueChange = { raw ->
                        jodRateText = raw
                        raw.replace(',', '.').toDoubleOrNull()?.takeIf { it > 0 }?.let(onJodRateChange)
                    },
                    label = { Text("1 JOD (TL)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MetallicGold,
                        unfocusedBorderColor = NavyOutline
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "• 54 JOD Sigorta ≈ ${FormatUtils.formatTry(54 * jodToTry)}\n• 20 JOD Giriş Vergisi ≈ ${FormatUtils.formatTry(20 * jodToTry)}",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                    color = GoldBright
                )
            }
        }
    }
}

@Composable
private fun ConversionRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = SlateText)
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily), color = IvoryText, fontWeight = FontWeight.Bold)
    }
}

private fun computeQiblaBearing(latDeg: Double, lngDeg: Double): Double {
    val lat1 = latDeg * PI / 180.0
    val lat2 = KAABA_LAT * PI / 180.0
    val dLng = (KAABA_LNG - lngDeg) * PI / 180.0
    val y = sin(dLng) * cos(lat2)
    val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLng)
    val deg = atan2(y, x) * 180.0 / PI
    return (deg + 360.0) % 360.0
}
