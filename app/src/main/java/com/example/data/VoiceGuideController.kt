package com.example.data

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

data class VoiceSegment(
    val id: String,
    val title: String,
    val text: String,
    val languageTag: String = "tr-TR",
    val fallbackText: String? = null
)

class VoiceGuideController(context: Context) {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var activePlaylist: List<VoiceSegment> = emptyList()
    private var pendingStart: VoiceSegment? = null

    var isReady by mutableStateOf(false)
        private set
    var activeId by mutableStateOf<String?>(null)
        private set
    var activeTitle by mutableStateOf("")
        private set
    var isSpeaking by mutableStateOf(false)
        private set
    var speechRate by mutableFloatStateOf(1.0f)
        private set
    var playlistIndex by mutableIntStateOf(-1)
        private set
    var playlistSize by mutableIntStateOf(0)
        private set
    var statusNote by mutableStateOf<String?>(null)
        private set

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            mainHandler.post {
                if (status == TextToSpeech.SUCCESS) {
                    val engine = tts
                    engine?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            mainHandler.post {
                                isSpeaking = true
                            }
                        }

                        override fun onDone(utteranceId: String?) {
                            mainHandler.post {
                                if (activePlaylist.isNotEmpty() && playlistIndex in activePlaylist.indices) {
                                    val expectedId = activePlaylist[playlistIndex].id
                                    if (utteranceId == expectedId || utteranceId?.startsWith("${expectedId}_") == true) {
                                        if (utteranceId.endsWith("_last") || utteranceId == expectedId) {
                                            advancePlaylistOrStop()
                                        }
                                    }
                                } else {
                                    if (utteranceId == activeId || utteranceId?.endsWith("_last") == true) {
                                        clearPlaybackState()
                                    }
                                }
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            mainHandler.post {
                                statusNote = "Sesli okuma sırasında bir sorun oluştu. Cihazınızın metin-okuma ayarlarını kontrol edin."
                                clearPlaybackState()
                            }
                        }
                    })
                    engine?.language = Locale.forLanguageTag("tr-TR")
                    engine?.setSpeechRate(speechRate)
                    isReady = true
                    pendingStart?.let { pending ->
                        pendingStart = null
                        speakSingleInternal(pending)
                    }
                } else {
                    isReady = false
                    statusNote = "Bu cihazda sesli okuma motoru (TTS) kullanılamıyor."
                }
            }
        }
    }

    fun toggleSpeak(
        id: String,
        title: String,
        text: String,
        languageTag: String = "tr-TR",
        fallbackText: String? = null
    ) {
        statusNote = null
        if (activeId == id && isSpeaking && activePlaylist.isEmpty()) {
            stop()
            return
        }
        activePlaylist = emptyList()
        playlistIndex = -1
        playlistSize = 0
        val seg = VoiceSegment(id = id, title = title, text = text, languageTag = languageTag, fallbackText = fallbackText)
        if (!isReady) {
            pendingStart = seg
            statusNote = "Ses motoru hazırlanıyor..."
            return
        }
        speakSingleInternal(seg)
    }

    fun speakPlaylist(segments: List<VoiceSegment>) {
        if (segments.isEmpty()) return
        statusNote = null
        activePlaylist = segments
        playlistSize = segments.size
        playlistIndex = 0
        if (!isReady) {
            pendingStart = segments.first()
            statusNote = "Ses motoru hazırlanıyor..."
            return
        }
        speakSingleInternal(segments.first())
    }

    fun next() {
        if (activePlaylist.isEmpty()) return
        if (playlistIndex + 1 < activePlaylist.size) {
            playlistIndex += 1
            speakSingleInternal(activePlaylist[playlistIndex])
        } else {
            stop()
        }
    }

    fun previous() {
        if (activePlaylist.isEmpty()) return
        val target = (playlistIndex - 1).coerceAtLeast(0)
        playlistIndex = target
        speakSingleInternal(activePlaylist[target])
    }

    fun cycleSpeed() {
        speechRate = when {
            speechRate < 0.95f -> 1.0f
            speechRate < 1.1f -> 1.15f
            else -> 0.85f
        }
        tts?.setSpeechRate(speechRate)
        // Re-speak current segment at the new speed smoothly
        if (isSpeaking && activeId != null) {
            val currentSeg = if (activePlaylist.isNotEmpty() && playlistIndex in activePlaylist.indices) {
                activePlaylist[playlistIndex]
            } else null
            if (currentSeg != null) {
                speakSingleInternal(currentSeg)
            }
        }
    }

    fun stop() {
        pendingStart = null
        activePlaylist = emptyList()
        playlistIndex = -1
        playlistSize = 0
        tts?.stop()
        clearPlaybackState()
    }

    fun clearStatusNote() {
        statusNote = null
    }

    fun shutdown() {
        pendingStart = null
        tts?.stop()
        tts?.shutdown()
        tts = null
    }

    private fun advancePlaylistOrStop() {
        if (playlistIndex + 1 < activePlaylist.size) {
            playlistIndex += 1
            speakSingleInternal(activePlaylist[playlistIndex])
        } else {
            stop()
        }
    }

    private fun clearPlaybackState() {
        isSpeaking = false
        activeId = null
        activeTitle = ""
    }

    private fun speakSingleInternal(segment: VoiceSegment) {
        val engine = tts ?: return
        engine.stop()

        val desiredLocale = Locale.forLanguageTag(segment.languageTag)
        var textToRead = segment.text
        var chosenLocale = desiredLocale

        val support = engine.isLanguageAvailable(desiredLocale)
        if (segment.languageTag.startsWith("ar") &&
            support != TextToSpeech.LANG_AVAILABLE &&
            support != TextToSpeech.LANG_COUNTRY_AVAILABLE &&
            support != TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE
        ) {
            val genericAr = Locale.forLanguageTag("ar")
            val arSupport = engine.isLanguageAvailable(genericAr)
            if (arSupport == TextToSpeech.LANG_AVAILABLE ||
                arSupport == TextToSpeech.LANG_COUNTRY_AVAILABLE ||
                arSupport == TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE
            ) {
                chosenLocale = genericAr
            } else if (!segment.fallbackText.isNullOrBlank()) {
                chosenLocale = Locale.forLanguageTag("tr-TR")
                textToRead = segment.fallbackText
                statusNote = "Cihazda Arapça ses paketi bulunamadı; Türkçe okunuşu seslendiriliyor."
            } else {
                statusNote = "Arapça ses paketi cihazda yüklü değil. Ayarlardan Arapça TTS verisi indirebilirsiniz."
                clearPlaybackState()
                return
            }
        } else if (support == TextToSpeech.LANG_MISSING_DATA || support == TextToSpeech.LANG_NOT_SUPPORTED) {
            val fallback = Locale.getDefault()
            chosenLocale = fallback
            if (segment.languageTag.startsWith("tr")) {
                statusNote = "Türkçe ses paketi eksik olabilir; varsayılan ses kullanılıyor."
            }
        }

        engine.language = chosenLocale
        engine.setSpeechRate(speechRate)
        activeId = segment.id
        activeTitle = segment.title
        isSpeaking = true

        val maxLen = TextToSpeech.getMaxSpeechInputLength().coerceAtLeast(1000) - 200
        if (textToRead.length <= maxLen) {
            engine.speak(textToRead, TextToSpeech.QUEUE_FLUSH, null, segment.id)
        } else {
            val chunks = textToRead.chunked(maxLen)
            chunks.forEachIndexed { idx, chunk ->
                val queueMode = if (idx == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                val uttId = if (idx == chunks.lastIndex) "${segment.id}_last" else "${segment.id}_$idx"
                engine.speak(chunk, queueMode, null, uttId)
            }
        }
    }
}

@Composable
fun rememberVoiceGuideController(): VoiceGuideController {
    val context = LocalContext.current
    val controller = remember { VoiceGuideController(context) }
    DisposableEffect(Unit) {
        onDispose { controller.shutdown() }
    }
    return controller
}
