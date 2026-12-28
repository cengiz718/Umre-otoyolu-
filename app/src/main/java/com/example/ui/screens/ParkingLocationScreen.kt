package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Looper
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.LocalParking
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Share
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.FormatUtils
import com.example.data.ParkingSpotRecord
import com.example.ui.components.GoldAccentCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.MetallicCard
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
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

@Composable
fun ParkingLocationScreen(
    savedSpot: ParkingSpotRecord?,
    onSaveSpot: (ParkingSpotRecord) -> Unit,
    onClearSpot: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val parkingTags = listOf("Mekke - Kudai", "Mekke - Otel", "Medine - Merkeziye", "Medine - Otel", "AVM", "Otoyol Mola")

    var selectedCityTag by remember(savedSpot?.cityTag) {
        mutableStateOf(savedSpot?.cityTag?.ifBlank { "Mekke - Kudai" } ?: "Mekke - Kudai")
    }
    var noteText by remember(savedSpot?.note) {
        mutableStateOf(savedSpot?.note.orEmpty())
    }
    var photoPath by remember(savedSpot?.photoPath) {
        mutableStateOf(savedSpot?.photoPath.orEmpty())
    }
    var currentPhotoBitmap by remember(photoPath) {
        mutableStateOf(loadParkingBitmap(photoPath))
    }

    var isLocating by remember { mutableStateOf(false) }
    var locatingMode by remember { mutableStateOf("save") } // "save" or "distance"
    var distanceMeters by remember { mutableStateOf<Float?>(null) }
    var showClearDialog by remember { mutableStateOf(false) }

    fun saveBitmapPrivately(bitmap: Bitmap): String {
        val file = File(context.filesDir, "parking_spot_photo.jpg")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 86, out)
        }
        return file.absolutePath
    }

    @SuppressLint("MissingPermission")
    fun fetchCurrentLocation(onFound: (Location) -> Unit, onFail: (String) -> Unit) {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            .filter { runCatching { lm.isProviderEnabled(it) }.getOrDefault(false) }

        if (providers.isEmpty()) {
            onFail("Konum servisi (GPS) kapalı görünüyor. Lütfen cihaz ayarlarından konumu açın.")
            return
        }

        // First try fast fresh location on API 30+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bestProvider = providers.first()
            var handled = false
            try {
                lm.getCurrentLocation(
                    bestProvider,
                    null,
                    ContextCompat.getMainExecutor(context)
                ) { loc ->
                    if (!handled) {
                        handled = true
                        if (loc != null) {
                            onFound(loc)
                        } else {
                            val fallback = providers.mapNotNull { runCatching { lm.getLastKnownLocation(it) }.getOrNull() }
                                .minByOrNull { it.accuracy }
                            if (fallback != null) onFound(fallback)
                            else onFail("GPS sinyali alınamadı. Açık havada tekrar deneyin.")
                        }
                    }
                }
            } catch (_: Exception) {
                val fallback = providers.mapNotNull { runCatching { lm.getLastKnownLocation(it) }.getOrNull() }
                    .minByOrNull { it.accuracy }
                if (fallback != null) onFound(fallback)
                else onFail("Konum bilgisi alınamadı.")
            }
        } else {
            // API < 30 single update with lastKnown fallback
            val fallback = providers.mapNotNull { runCatching { lm.getLastKnownLocation(it) }.getOrNull() }
                .minByOrNull { it.accuracy }
            if (fallback != null) {
                onFound(fallback)
            } else {
                try {
                    val listener = object : LocationListener {
                        override fun onLocationChanged(location: Location) {
                            lm.removeUpdates(this)
                            onFound(location)
                        }
                        @Deprecated("Deprecated in Java")
                        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
                    }
                    @Suppress("DEPRECATION")
                    lm.requestSingleUpdate(providers.first(), listener, Looper.getMainLooper())
                } catch (_: Exception) {
                    onFail("Konum bilgisi alınamadı.")
                }
            }
        }
    }

    fun executeLocationAction(mode: String) {
        isLocating = true
        fetchCurrentLocation(
            onFound = { loc ->
                isLocating = false
                if (mode == "save") {
                    onSaveSpot(
                        ParkingSpotRecord(
                            latitude = loc.latitude,
                            longitude = loc.longitude,
                            accuracyMeters = loc.accuracy,
                            savedAtMs = System.currentTimeMillis(),
                            cityTag = selectedCityTag,
                            note = noteText.trim(),
                            photoPath = photoPath
                        )
                    )
                    distanceMeters = 0f
                    Toast.makeText(context, "Park konumunuz kaydedildi!", Toast.LENGTH_SHORT).show()
                } else if (savedSpot != null) {
                    val target = Location("saved").apply {
                        latitude = savedSpot.latitude
                        longitude = savedSpot.longitude
                    }
                    distanceMeters = loc.distanceTo(target)
                }
            },
            onFail = { msg ->
                isLocating = false
                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            }
        )
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            executeLocationAction(locatingMode)
        } else {
            Toast.makeText(context, "Park yerini kaydetmek için konum izni gereklidir.", Toast.LENGTH_SHORT).show()
        }
    }

    fun requestLocationAndRun(mode: String) {
        locatingMode = mode
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (fine || coarse) {
            executeLocationAction(mode)
        } else {
            locationPermissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bmp ->
        if (bmp != null) {
            val savedPath = saveBitmapPrivately(bmp)
            photoPath = savedPath
            currentPhotoBitmap = bmp
            savedSpot?.let { existing ->
                onSaveSpot(existing.copy(photoPath = savedPath, note = noteText.trim(), cityTag = selectedCityTag))
            }
            Toast.makeText(context, "Park yeri fotoğrafı eklendi.", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) cameraLauncher.launch(null)
        else Toast.makeText(context, "Fotoğraf çekmek için kamera izni gereklidir.", Toast.LENGTH_SHORT).show()
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val bmp = BitmapFactory.decodeStream(stream)
                    if (bmp != null) {
                        val savedPath = saveBitmapPrivately(bmp)
                        photoPath = savedPath
                        currentPhotoBitmap = bmp
                        savedSpot?.let { existing ->
                            onSaveSpot(existing.copy(photoPath = savedPath, note = noteText.trim(), cityTag = selectedCityTag))
                        }
                    }
                }
            } catch (_: Exception) {
                Toast.makeText(context, "Fotoğraf kaydedilemedi.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(savedSpot?.savedAtMs) {
        if (savedSpot != null) {
            val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
            if (fine || coarse) {
                fetchCurrentLocation(
                    onFound = { loc ->
                        val target = Location("saved").apply {
                            latitude = savedSpot.latitude
                            longitude = savedSpot.longitude
                        }
                        distanceMeters = loc.distanceTo(target)
                    },
                    onFail = {}
                )
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Surface(color = MidnightNavy, shadowElevation = 6.dp) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("parking_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri", tint = GoldBright)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Arabamı Nerede Park Ettim?",
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "GPS Konum • Kat/Sütun Notu • Park Fotoğrafı",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateText
                        )
                    }
                }
                HorizontalDivider(color = MetallicGold.copy(alpha = 0.25f))
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Active Saved Car Status Card
            if (savedSpot != null) {
                item {
                    GoldAccentCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DirectionsCar,
                                        contentDescription = "Kayıtlı araç",
                                        tint = EmeraldSuccess,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Aracınız Kayıtlı!",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = EmeraldSuccess,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${savedSpot.cityTag} • ${FormatUtils.formatDateTime(savedSpot.savedAtMs)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SlateText
                                    )
                                }
                            }
                            IconButton(
                                onClick = { showClearDialog = true },
                                modifier = Modifier.testTag("parking_clear_button")
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Park kaydını sil", tint = SoftCrimson)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ObsidianBlack.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, NavyOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = String.format(Locale.US, "GPS: %.6f, %.6f", savedSpot.latitude, savedSpot.longitude),
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                                    color = GoldBright,
                                    fontWeight = FontWeight.Bold
                                )
                                if (savedSpot.accuracyMeters > 0f) {
                                    Text(
                                        text = "Doğruluk payı: ±${savedSpot.accuracyMeters.toInt()} metre",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SlateText
                                    )
                                }
                                distanceMeters?.let { dist ->
                                    val distText = if (dist >= 1000f) {
                                        String.format(Locale.US, "%.2f km uzaklıkta", dist / 1000f)
                                    } else {
                                        "${dist.toInt()} metre uzaklıkta"
                                    }
                                    Text(
                                        text = "Şu anki mesafe: $distText",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = EmeraldSuccess,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (savedSpot.note.isNotBlank()) {
                                    Text(
                                        text = "Not: ${savedSpot.note}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = IvoryText
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        GoldPrimaryButton(
                            text = "Arabama Yürü (Haritalar)",
                            icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                            onClick = {
                                val uri = Uri.parse("google.navigation:q=${savedSpot.latitude},${savedSpot.longitude}&mode=w")
                                val webUri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${savedSpot.latitude},${savedSpot.longitude}&travelmode=walking")
                                try {
                                    val navIntent = Intent(Intent.ACTION_VIEW, uri)
                                    if (navIntent.resolveActivity(context.packageManager) != null) {
                                        context.startActivity(navIntent)
                                    } else {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
                                    }
                                } catch (_: Exception) {
                                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, webUri)) }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "parking_walk_to_car_button"
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { requestLocationAndRun("distance") },
                                border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.65f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).testTag("parking_refresh_distance_button")
                            ) {
                                Icon(Icons.Rounded.MyLocation, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Mesafe Ölç", color = EmeraldSuccess, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    val mapsUrl = "https://www.google.com/maps/search/?api=1&query=${savedSpot.latitude},${savedSpot.longitude}"
                                    val msg = buildString {
                                        append("Park Yerim (${savedSpot.cityTag})\n")
                                        if (savedSpot.note.isNotBlank()) append("Not: ${savedSpot.note}\n")
                                        append("Konum: $mapsUrl")
                                    }
                                    FormatUtils.shareToWhatsApp(context, msg)
                                },
                                border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.65f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).testTag("parking_share_button")
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, tint = GoldBright, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Paylaş", color = GoldBright, maxLines = 1)
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        TextButton(
                            onClick = {
                                val uri = Uri.parse("geo:${savedSpot.latitude},${savedSpot.longitude}?q=${savedSpot.latitude},${savedSpot.longitude}(Arabam)")
                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                            },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Icon(Icons.Rounded.Map, contentDescription = null, tint = GoldBright, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Haritada Pini Göster", color = GoldBright)
                        }
                    }
                }
            } else {
                item {
                    MetallicCard(borderColor = MetallicGold.copy(alpha = 0.4f)) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalParking,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(38.dp)
                            )
                            Text(
                                text = "Henüz Park Konumu Kaydedilmedi",
                                style = MaterialTheme.typography.titleSmall,
                                color = IvoryText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Mescid-i Haram, Mescid-i Nebevi veya AVM otoparkından ayrılmadan önce tek tuşla GPS konumunu ve kat/sütun fotoğrafını kaydedin.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateText
                            )
                        }
                    }
                }
            }

            // Save / Update Parking Form
            item {
                MetallicCard(borderColor = NavyOutline) {
                    Text(
                        text = if (savedSpot == null) "Yeni Park Konumu Kaydet" else "Konumu / Notu Güncelle",
                        style = MaterialTheme.typography.titleSmall,
                        color = GoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        parkingTags.forEach { tag ->
                            val selected = selectedCityTag == tag
                            FilterChip(
                                selected = selected,
                                onClick = { selectedCityTag = tag },
                                label = { Text(tag, maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MetallicGold,
                                    selectedLabelColor = ObsidianBlack,
                                    containerColor = ObsidianBlack,
                                    labelColor = SlateText
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("Kat, Sütun, Kapı veya Renk Notu") },
                        placeholder = { Text("Örn: Kudai Otopark Kat 2, B-14 mavi direk") },
                        maxLines = 2,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MetallicGold,
                            unfocusedBorderColor = NavyOutline,
                            focusedTextColor = IvoryText,
                            unfocusedTextColor = IvoryText,
                            focusedLabelColor = GoldBright,
                            unfocusedLabelColor = SlateText
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("parking_note_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val hasCam = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                                if (hasCam) cameraLauncher.launch(null)
                                else cameraPermLauncher.launch(Manifest.permission.CAMERA)
                            },
                            border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("parking_camera_button")
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = GoldBright, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Fotoğraf Çek", color = GoldBright, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                galleryLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            border = BorderStroke(1.dp, Color(0xFF6DA4F5).copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("parking_gallery_button")
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = Color(0xFF6DA4F5), modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Galeriden", color = Color(0xFF6DA4F5), maxLines = 1)
                        }
                    }

                    currentPhotoBitmap?.let { bmp ->
                        Spacer(modifier = Modifier.height(10.dp))
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Kayıtlı park yeri fotoğrafı",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    if (isLocating) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(color = GoldBright, strokeWidth = 2.5.dp, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("GPS konumu alınıyor...", color = GoldBright)
                        }
                    } else {
                        GoldPrimaryButton(
                            text = if (savedSpot == null) "GPS Park Konumumu Kaydet" else "Konumu Şimdi Güncelle",
                            icon = Icons.Rounded.MyLocation,
                            onClick = { requestLocationAndRun("save") },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "parking_save_gps_button"
                        )
                    }

                    if (savedSpot != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        TextButton(
                            onClick = {
                                onSaveSpot(
                                    savedSpot.copy(
                                        cityTag = selectedCityTag,
                                        note = noteText.trim(),
                                        photoPath = photoPath
                                    )
                                )
                                Toast.makeText(context, "Not ve etiket kaydedildi.", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text("Sadece Notu Güncelle (GPS Değişmeden)", color = GoldBright)
                        }
                    }
                }
            }

            item {
                MetallicCard(borderColor = NavyOutline) {
                    Text(
                        text = "Otoparkta Unutmayı Önleme İpuçları",
                        style = MaterialTheme.typography.titleSmall,
                        color = GoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "• Kapalı katlı otoparklarda (Kudai, Merkeziye) GPS sinyali zayıflayabilir; mutlaka sütun numarasının fotoğrafını çekin.\n" +
                            "• Konumu Harem'den ayrılırken aile grubunuza WhatsApp'tan paylaşmanız ek güvence sağlar.\n" +
                            "• Çevrimdışı olduğunuzda bile kayıtlı koordinat ve fotoğrafınız telefonunuzda güvenle saklanır.",
                        style = MaterialTheme.typography.bodySmall,
                        color = IvoryText.copy(alpha = 0.88f)
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = MidnightNavy,
            title = { Text("Park Kaydı Silinsin mi?", color = GoldBright, fontWeight = FontWeight.Bold) },
            text = { Text("Kayıtlı GPS konumu ve otopark notunuz temizlenecektir.", color = IvoryText) },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("İptal", color = SlateText) }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearSpot()
                        distanceMeters = null
                        noteText = ""
                        photoPath = ""
                        currentPhotoBitmap = null
                    }
                ) {
                    Text("Sil", color = SoftCrimson, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

private fun loadParkingBitmap(path: String): Bitmap? {
    if (path.isBlank()) return null
    val file = File(path)
    if (!file.exists()) return null
    return runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
}
