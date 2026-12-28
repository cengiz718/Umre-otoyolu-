package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.OfflineCacheStatus
import com.example.data.PhraseItem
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
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlateText
import com.example.viewmodel.LiveTranslateViewModel
import com.example.viewmodel.TranslateLang
import com.example.viewmodel.TranslateUiState
import java.util.Locale

@Composable
fun LiveTranslateScreen(
    phrasebook: List<PhraseItem>,
    offlineStatus: OfflineCacheStatus,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LiveTranslateViewModel = viewModel()
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val sourceLang by viewModel.sourceLang.collectAsStateWithLifecycle()
    val targetLang by viewModel.targetLang.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val autoSpeakEvent by viewModel.autoSpeakEvent.collectAsStateWithLifecycle()

    var inputText by remember { mutableStateOf("") }
    var autoSpeakEnabled by remember { mutableStateOf(true) }
    var lastPhotoPreview by remember { mutableStateOf<Bitmap?>(null) }
    var pendingSpeechPair by remember { mutableStateOf<Pair<TranslateLang, TranslateLang>?>(null) }

    // On-device TextToSpeech for speaking translations aloud
    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
        }
        engine
    }
    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    fun speakText(text: String, localeTag: String) {
        if (!ttsReady) return
        val clean = text.substringBefore("Okunuş:").replace("Çeviri:", "").trim()
        tts.language = Locale.forLanguageTag(localeTag)
        tts.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "umre_tts")
    }

    // Auto-speak result when voice or camera photo translation finishes
    LaunchedEffect(autoSpeakEvent, ttsReady) {
        val evt = autoSpeakEvent ?: return@LaunchedEffect
        val (_, payload) = evt
        val (text, lang) = payload
        if (autoSpeakEnabled && ttsReady) {
            speakText(text, lang.ttsLocaleTag)
        }
        viewModel.consumeAutoSpeak()
    }

    fun copyText(text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("Çeviri", text))
        Toast.makeText(context, "Kopyalandı", Toast.LENGTH_SHORT).show()
    }

    // Speech Recognizer launcher for automatic Arabic<->Turkish conversation
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull()?.trim().orEmpty()
            val pair = pendingSpeechPair ?: (sourceLang to targetLang)
            if (spoken.isNotEmpty()) {
                inputText = spoken
                viewModel.translateSpoken(
                    spokenText = spoken,
                    from = pair.first,
                    to = pair.second,
                    autoSpeak = autoSpeakEnabled
                )
            }
        }
        pendingSpeechPair = null
    }

    fun launchSpeech(from: TranslateLang, to: TranslateLang) {
        if (offlineStatus.isEffectiveOffline) {
            Toast.makeText(context, "Canlı sesli çeviri için internet bağlantısı gerekir.", Toast.LENGTH_SHORT).show()
            return
        }
        pendingSpeechPair = from to to
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, from.ttsLocaleTag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, from.ttsLocaleTag)
            putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                if (from == TranslateLang.AR) "Arapça konuşun (Türkçeye çevrilecek)..." else "Türkçe konuşun (Arapçaya çevrilecek)..."
            )
        }
        try {
            speechLauncher.launch(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Cihazda ses tanıma servisi bulunamadı.", Toast.LENGTH_SHORT).show()
        }
    }

    // Camera capture launcher (OCR + Auto-translate)
    val cameraPreviewLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            lastPhotoPreview = bitmap
            viewModel.translateImage(bitmap, autoSpeak = autoSpeakEnabled)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            cameraPreviewLauncher.launch(null)
        } else {
            Toast.makeText(context, "Fotoğraf yazısı çevirmek için kamera izni gereklidir.", Toast.LENGTH_SHORT).show()
        }
    }

    fun triggerCameraTranslate() {
        if (offlineStatus.isEffectiveOffline) {
            Toast.makeText(context, "Fotoğraf yazısı çevirisi için internet bağlantısı gerekir.", Toast.LENGTH_SHORT).show()
            return
        }
        val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            cameraPreviewLauncher.launch(null)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Zero-permission Photo Picker launcher for translating signs/menus from gallery
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            if (offlineStatus.isEffectiveOffline) {
                Toast.makeText(context, "Fotoğraf yazısı çevirisi için internet bağlantısı gerekir.", Toast.LENGTH_SHORT).show()
                return@rememberLauncherForActivityResult
            }
            val bitmap = decodeScaledBitmap(context, uri, maxSide = 1280)
            if (bitmap != null) {
                lastPhotoPreview = bitmap
                viewModel.translateImage(bitmap, autoSpeak = autoSpeakEnabled)
            } else {
                Toast.makeText(context, "Fotoğraf okunamadı.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("translate_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri", tint = GoldBright)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Canlı & Kamera Çeviri", style = MaterialTheme.typography.titleLarge, color = IvoryText, fontWeight = FontWeight.Bold)
                Text("Arapça↔Türkçe Sesli Dinle • Fotoğraf Yazı Çevirme", style = MaterialTheme.typography.labelSmall, color = SlateText)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (offlineStatus.isEffectiveOffline) {
                item {
                    CrimsonAlertCard(
                        title = "Çevrimdışı Moddasınız",
                        message = "Sesli ve kamera yapay zeka çevirisi için internet gerekir. İnternetsizken aşağıdaki kayıtlı sınır & yolculuk kalıplarını hemen kullanabilirsiniz."
                    )
                }
            }

            // Automatic Bidirectional Voice & Camera Photo Translation Hub
            item {
                GoldAccentCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Otomatik Konuşma & Fotoğraf Çevirisi",
                                style = MaterialTheme.typography.titleSmall,
                                color = GoldBright,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    // Two big automatic voice conversation buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        VoiceActionButton(
                            title = "Arapça Dinle",
                            subtitle = "→ Türkçeye Çevir",
                            accent = EmeraldSuccess,
                            bg = EmeraldContainer,
                            icon = Icons.Rounded.Mic,
                            onClick = { launchSpeech(TranslateLang.AR, TranslateLang.TR) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("voice_listen_ar_button")
                        )
                        VoiceActionButton(
                            title = "Türkçe Konuş",
                            subtitle = "→ Arapçaya Çevir",
                            accent = GoldBright,
                            bg = GoldTintBg,
                            icon = Icons.Rounded.Mic,
                            onClick = { launchSpeech(TranslateLang.TR, TranslateLang.AR) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("voice_speak_tr_button")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Camera & Gallery Photo OCR auto-translate buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { triggerCameraTranslate() },
                            border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("camera_translate_button")
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Kameradan Çevir", color = GoldBright, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = {
                                galleryLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            border = BorderStroke(1.dp, Color(0xFF6DA4F5).copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("gallery_translate_button")
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = Color(0xFF6DA4F5), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Fotoğraf Seç", color = Color(0xFF6DA4F5), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Çeviri sonucunu otomatik seslendir",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateText
                        )
                        Switch(
                            checked = autoSpeakEnabled,
                            onCheckedChange = { autoSpeakEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianBlack,
                                checkedTrackColor = MetallicGold
                            ),
                            modifier = Modifier.testTag("auto_speak_switch")
                        )
                    }
                }
            }

            // Optional photo preview when translating from camera/gallery
            lastPhotoPreview?.let { bmp ->
                item {
                    MetallicCard(contentPadding = PaddingValues(10.dp)) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Çevrilen fotoğraf",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            IconButton(
                                onClick = { lastPhotoPreview = null },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .clip(CircleShape)
                                    .background(ObsidianBlack.copy(alpha = 0.7f))
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Önizlemeyi kapat", tint = IvoryText)
                            }
                        }
                    }
                }
            }

            // Language Selector Row
            item {
                MetallicCard(contentPadding = PaddingValues(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        LanguageSelectorGroup(
                            label = "Kaynak",
                            selected = sourceLang,
                            onSelect = { viewModel.setSourceLang(it) },
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { viewModel.swapLanguages() },
                            modifier = Modifier.testTag("swap_lang_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MetallicGold),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.SwapHoriz, contentDescription = "Dilleri değiştir", tint = ObsidianBlack)
                            }
                        }
                        LanguageSelectorGroup(
                            label = "Hedef",
                            selected = targetLang,
                            onSelect = { viewModel.setTargetLang(it) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Input & Translate Button
            item {
                MetallicCard {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        label = { Text("${sourceLang.label} metin girin") },
                        placeholder = { Text("Örn: Araç sigortasını nerede yaptırabiliriz?") },
                        minLines = 3,
                        maxLines = 5,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MetallicGold,
                            unfocusedBorderColor = NavyOutline,
                            focusedLabelColor = GoldBright,
                            focusedContainerColor = ObsidianBlack.copy(alpha = 0.55f),
                            unfocusedContainerColor = ObsidianBlack.copy(alpha = 0.45f)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("translate_input")
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    GoldPrimaryButton(
                        text = if (uiState is TranslateUiState.Loading || uiState is TranslateUiState.Streaming) "Çevriliyor..." else "Canlı Çevir",
                        icon = Icons.Rounded.Translate,
                        enabled = uiState !is TranslateUiState.Loading && !offlineStatus.isEffectiveOffline,
                        onClick = { viewModel.translate(inputText) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "translate_submit_button"
                    )
                }
            }

            // Result Card
            when (val state = uiState) {
                is TranslateUiState.Loading -> {
                    item {
                        MetallicCard {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = GoldBright, strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Yazı / konuşma çevriliyor...", color = SlateText)
                            }
                        }
                    }
                }
                is TranslateUiState.Streaming, is TranslateUiState.Success -> {
                    val resultText = if (state is TranslateUiState.Streaming) state.text else (state as TranslateUiState.Success).text
                    item {
                        GoldAccentCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${targetLang.label.uppercase()} ÇEVİRİ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MetallicGold
                                )
                                Row {
                                    IconButton(onClick = { speakText(resultText, targetLang.ttsLocaleTag) }) {
                                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Sesli oku", tint = GoldBright)
                                    }
                                    IconButton(onClick = { copyText(resultText) }) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Kopyala", tint = IvoryText)
                                    }
                                }
                            }
                            Text(
                                text = resultText,
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryText
                            )
                        }
                    }
                }
                is TranslateUiState.Error -> {
                    item {
                        CrimsonAlertCard(title = "Çeviri Hatası", message = state.message)
                    }
                }
                TranslateUiState.Idle -> Unit
            }

            // Translation History
            if (history.isNotEmpty()) {
                item {
                    SectionHeader(title = "Son Çeviriler")
                }
                items(history) { item ->
                    MetallicCard(contentPadding = PaddingValues(12.dp)) {
                        Text(
                            text = "${item.from.code.uppercase()} → ${item.to.code.uppercase()} • ${item.sourceText}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(item.translatedText, style = MaterialTheme.typography.bodyMedium, color = IvoryText)
                    }
                }
            }

            // Offline Quick Phrasebook
            item {
                Spacer(modifier = Modifier.height(8.dp))
                SectionHeader(
                    title = "Çevrimdışı Hazır Sınır & Yol Kalıpları",
                    subtitle = "İnternet kesildiğinde bile dokunup sesli okutabilirsiniz"
                )
            }
            items(phrasebook, key = { it.id }) { phrase ->
                MetallicCard(contentPadding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MidnightNavy
                        ) {
                            Text(
                                text = phrase.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldSuccess,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        Row {
                            IconButton(onClick = { speakText(phrase.ar, "ar-SA") }) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Arapça sesli oku", tint = GoldBright, modifier = Modifier.size(20.dp))
                            }
                            IconButton(onClick = { copyText(phrase.ar) }) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Arapça kopyala", tint = SlateText, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    Text(phrase.tr, style = MaterialTheme.typography.titleSmall, color = IvoryText, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(phrase.ar, style = MaterialTheme.typography.titleMedium, color = GoldBright)
                    Text("Okunuş: ${phrase.pronunciation}", style = MaterialTheme.typography.bodySmall, color = SlateText)
                    Text("EN: ${phrase.en}", style = MaterialTheme.typography.labelSmall, color = SlateText.copy(alpha = 0.85f))
                }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}

@Composable
private fun VoiceActionButton(
    title: String,
    subtitle: String,
    accent: Color,
    bg: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(19.dp))
            }
            Column {
                Text(title, style = MaterialTheme.typography.labelLarge, color = IvoryText, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = accent, maxLines = 1)
            }
        }
    }
}

@Composable
private fun LanguageSelectorGroup(
    label: String,
    selected: TranslateLang,
    onSelect: (TranslateLang) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = SlateText)
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TranslateLang.entries.forEach { lang ->
                val active = lang == selected
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onSelect(lang) },
                    shape = RoundedCornerShape(8.dp),
                    color = if (active) MetallicGold else MidnightNavy,
                    border = BorderStroke(1.dp, if (active) MetallicGold else NavyOutline)
                ) {
                    Text(
                        text = lang.code.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) ObsidianBlack else IvoryText,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

private fun decodeScaledBitmap(context: Context, uri: Uri, maxSide: Int): Bitmap? = try {
    val raw = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
            decoder.isMutableRequired = false
        }
    } else {
        @Suppress("DEPRECATION")
        MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
    }
    val maxDim = maxOf(raw.width, raw.height)
    if (maxDim <= maxSide) {
        raw
    } else {
        val scale = maxSide.toFloat() / maxDim.toFloat()
        Bitmap.createScaledBitmap(raw, (raw.width * scale).toInt().coerceAtLeast(1), (raw.height * scale).toInt().coerceAtLeast(1), true)
    }
} catch (_: Exception) {
    null
}
