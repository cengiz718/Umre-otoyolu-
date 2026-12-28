package com.example.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "LiveTranslateVM"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

enum class TranslateLang(val label: String, val code: String, val ttsLocaleTag: String) {
    TR("Türkçe", "tr", "tr-TR"),
    AR("Arapça", "ar", "ar-SA"),
    EN("İngilizce", "en", "en-US")
}

sealed interface TranslateUiState {
    data object Idle : TranslateUiState
    data object Loading : TranslateUiState
    data class Streaming(val text: String) : TranslateUiState
    data class Success(val text: String) : TranslateUiState
    data class Error(val message: String) : TranslateUiState
}

data class TranslationHistoryItem(
    val sourceText: String,
    val translatedText: String,
    val from: TranslateLang,
    val to: TranslateLang
)

class LiveTranslateViewModel : ViewModel() {

    private val systemPrompt = content {
        text(
            "Sen karayolu ile Türkiye'den Suudi Arabistan'a (Suriye, Ürdün, Mekke ve Medine) " +
                "Umre'ye giden Türk yolcular için uzman bir canlı çeviri asistanısın. " +
                "Kullanıcının verdiği metni istenen hedef dile doğal, kibar ve sınır/yolculuk " +
                "bağlamına uygun şekilde çevir. Hedef dil Arapça ise önce Arapça çeviriyi yaz, " +
                "alt satıra 'Okunuş:' etiketiyle Türkçe okunuşunu ekle. Gereksiz açıklama veya giriş cümlesi yazma."
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen requires ThinkingLevel.LOW (MINIMAL returns HTTP 400)
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val _sourceLang = MutableStateFlow(TranslateLang.TR)
    val sourceLang: StateFlow<TranslateLang> = _sourceLang.asStateFlow()

    private val _targetLang = MutableStateFlow(TranslateLang.AR)
    val targetLang: StateFlow<TranslateLang> = _targetLang.asStateFlow()

    private val _uiState = MutableStateFlow<TranslateUiState>(TranslateUiState.Idle)
    val uiState: StateFlow<TranslateUiState> = _uiState.asStateFlow()

    private val _history = MutableStateFlow<List<TranslationHistoryItem>>(emptyList())
    val history: StateFlow<List<TranslationHistoryItem>> = _history.asStateFlow()

    private val _autoSpeakEvent = MutableStateFlow<Pair<Long, Pair<String, TranslateLang>>?>(null)
    val autoSpeakEvent: StateFlow<Pair<Long, Pair<String, TranslateLang>>?> = _autoSpeakEvent.asStateFlow()

    fun consumeAutoSpeak() {
        _autoSpeakEvent.value = null
    }

    fun setSourceLang(lang: TranslateLang) {
        if (lang == _targetLang.value) {
            _targetLang.value = _sourceLang.value
        }
        _sourceLang.value = lang
    }

    fun setTargetLang(lang: TranslateLang) {
        if (lang == _sourceLang.value) {
            _sourceLang.value = _targetLang.value
        }
        _targetLang.value = lang
    }

    fun swapLanguages() {
        val prevSource = _sourceLang.value
        _sourceLang.value = _targetLang.value
        _targetLang.value = prevSource
    }

    fun clearResult() {
        _uiState.value = TranslateUiState.Idle
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; falling back to flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun translate(inputText: String) {
        val trimmed = inputText.trim()
        if (trimmed.isEmpty()) {
            _uiState.value = TranslateUiState.Error("Lütfen çevirmek istediğiniz metni yazın.")
            return
        }
        val from = _sourceLang.value
        val to = _targetLang.value
        val prompt = "Kaynak dil: ${from.label}\nHedef dil: ${to.label}\nMetin: $trimmed"

        viewModelScope.launch {
            _uiState.value = TranslateUiState.Loading
            try {
                val fullText = runWithFallback { model ->
                    val accumulated = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            accumulated.append(delta)
                            _uiState.value = TranslateUiState.Streaming(accumulated.toString())
                        }
                    }
                    accumulated.toString()
                }
                if (fullText.isNotBlank()) {
                    _uiState.value = TranslateUiState.Success(fullText.trim())
                    _history.value = (
                        listOf(TranslationHistoryItem(trimmed, fullText.trim(), from, to)) +
                            _history.value
                        ).take(12)
                } else {
                    _uiState.value = TranslateUiState.Error("Çeviri servisi boş yanıt döndürdü.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Translation timed out", e)
                _uiState.value = TranslateUiState.Error(
                    "Çeviri zaman aşımına uğradı. İnternet bağlantınızı kontrol edip tekrar deneyin."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Translation failed", e)
                _uiState.value = TranslateUiState.Error(
                    e.localizedMessage ?: "Çeviri sırasında bir hata oluştu."
                )
            }
        }
    }

    fun translateSpoken(spokenText: String, from: TranslateLang, to: TranslateLang, autoSpeak: Boolean = true) {
        val trimmed = spokenText.trim()
        if (trimmed.isEmpty()) return
        _sourceLang.value = from
        _targetLang.value = to
        val prompt = "Sesli konuşmadan otomatik algılandı.\nKaynak dil: ${from.label}\nHedef dil: ${to.label}\nMetin: $trimmed"

        viewModelScope.launch {
            _uiState.value = TranslateUiState.Loading
            try {
                val fullText = runWithFallback { model ->
                    val accumulated = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            accumulated.append(delta)
                            _uiState.value = TranslateUiState.Streaming(accumulated.toString())
                        }
                    }
                    accumulated.toString()
                }
                if (fullText.isNotBlank()) {
                    val result = fullText.trim()
                    _uiState.value = TranslateUiState.Success(result)
                    _history.value = (
                        listOf(TranslationHistoryItem(trimmed, result, from, to)) +
                            _history.value
                        ).take(12)
                    if (autoSpeak) {
                        _autoSpeakEvent.value = System.currentTimeMillis() to (result to to)
                    }
                } else {
                    _uiState.value = TranslateUiState.Error("Sesli çeviri boş yanıt döndürdü.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Voice translation failed", e)
                _uiState.value = TranslateUiState.Error(
                    e.localizedMessage ?: "Sesli çeviri sırasında bir hata oluştu."
                )
            }
        }
    }

    fun translateImage(bitmap: Bitmap, autoSpeak: Boolean = true) {
        val to = _targetLang.value
        val instruction = if (to == TranslateLang.AR) {
            "Bu fotoğraftaki tüm yazıları (tabela, menü, form, fiş veya el yazısı) otomatik olarak oku. " +
                "Önce 'Okunan Yazı:' başlığıyla gördüğün metni yaz. " +
                "Ardından 'Çeviri:' başlığıyla Arapçaya çevir ve alt satıra 'Okunuş:' etiketiyle Türkçe okunuşunu ekle."
        } else {
            "Bu fotoğraftaki tüm yazıları (özellikle Arapça veya İngilizce tabela, menü, otopark fişi, sınır belgesi) otomatik olarak oku. " +
                "Önce 'Okunan Yazı:' başlığıyla gördüğün metni yaz. " +
                "Ardından 'Çeviri:' başlığıyla doğal ${to.label} çevirisini yaz. Kısa ve net ol."
        }

        viewModelScope.launch {
            _uiState.value = TranslateUiState.Loading
            try {
                val inputContent = content {
                    image(bitmap)
                    text(instruction)
                }
                val fullText = runWithFallback { model ->
                    val accumulated = StringBuilder()
                    model.generateContentStream(inputContent).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            accumulated.append(delta)
                            _uiState.value = TranslateUiState.Streaming(accumulated.toString())
                        }
                    }
                    accumulated.toString()
                }
                if (fullText.isNotBlank()) {
                    val result = fullText.trim()
                    _uiState.value = TranslateUiState.Success(result)
                    _history.value = (
                        listOf(TranslationHistoryItem("[Fotoğraf Yazısı]", result, _sourceLang.value, to)) +
                            _history.value
                        ).take(12)
                    if (autoSpeak) {
                        val speakPart = result.substringAfter("Çeviri:", missingDelimiterValue = result).trim()
                        _autoSpeakEvent.value = System.currentTimeMillis() to (speakPart to to)
                    }
                } else {
                    _uiState.value = TranslateUiState.Error("Fotoğrafta okunabilir yazı bulunamadı. Daha net ve ışıklı çekmeyi deneyin.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Image OCR translation failed", e)
                _uiState.value = TranslateUiState.Error(
                    e.localizedMessage ?: "Fotoğraf yazısı çevrilirken bir hata oluştu."
                )
            }
        }
    }
}
