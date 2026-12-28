package com.example.viewmodel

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

private const val ANALYZER_TAG = "ExperienceAnalyzerVM"
private const val ANALYZER_PRIMARY_TIMEOUT_MS = 25_000L
private const val ANALYZER_FALLBACK_TIMEOUT_MS = 35_000L

sealed interface AnalyzerUiState {
    data object Idle : AnalyzerUiState
    data object Loading : AnalyzerUiState
    data class Streaming(val text: String) : AnalyzerUiState
    data class Success(val text: String) : AnalyzerUiState
    data class Error(val message: String) : AnalyzerUiState
}

class ExperienceAnalyzerViewModel : ViewModel() {

    private val systemPrompt = content {
        text(
            "Sen kendi aracıyla Umre'ye giden Türk yolcuların paylaştığı sosyal medya yorumlarını " +
                "ve seyahat deneyimlerini tarafsızca değerlendiren bir analistsin. " +
                "Kullanıcının yapıştırdığı metni Türkçe olarak şu başlıklar altında net ve kısa biçimde özetle:\n" +
                "1) GENEL ÖZET\n" +
                "2) OLUMLU DENEYİMLER\n" +
                "3) SORUNLAR & UYARILAR (sınır, vize, otel, otopark, araç)\n" +
                "4) PRATİK TAVSİYELER\n" +
                "Metinde geçmeyen hiçbir bilgiyi uydurma; sadece verilen yorumlardan çıkarım yap."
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
        createModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val _uiState = MutableStateFlow<AnalyzerUiState>(AnalyzerUiState.Idle)
    val uiState: StateFlow<AnalyzerUiState> = _uiState.asStateFlow()

    fun analyzeComments(rawText: String) {
        val cleaned = rawText.trim()
        if (cleaned.length < 15) {
            _uiState.value = AnalyzerUiState.Error("Lütfen değerlendirmek için en az birkaç cümlelik yorum veya deneyim metni yapıştırın.")
            return
        }
        viewModelScope.launch {
            _uiState.value = AnalyzerUiState.Loading
            try {
                val prompt = "Aşağıdaki yolcu yorumlarını ve deneyim paylaşımlarını tarafsızca değerlendir:\n\n$cleaned"
                val result = runWithFallback { model ->
                    val sb = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            sb.append(delta)
                            _uiState.value = AnalyzerUiState.Streaming(sb.toString())
                        }
                    }
                    sb.toString()
                }
                if (result.isNotBlank()) {
                    _uiState.value = AnalyzerUiState.Success(result)
                } else {
                    _uiState.value = AnalyzerUiState.Error("Analiz sonucu boş döndü. Lütfen tekrar deneyin.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(ANALYZER_TAG, "Analysis timed out", e)
                _uiState.value = AnalyzerUiState.Error("Değerlendirme zaman aşımına uğradı. Lütfen tekrar deneyin.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(ANALYZER_TAG, "Comment analysis failed", e)
                _uiState.value = AnalyzerUiState.Error(e.localizedMessage ?: "Değerlendirme sırasında hata oluştu.")
            }
        }
    }

    fun reset() {
        _uiState.value = AnalyzerUiState.Idle
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || Regex("\\b(?:400|401|403)\\b").containsMatchIn(msg)) return false
            return Regex("\\b(?:429|503|504)\\b").containsMatchIn(msg) ||
                listOf("unavailable", "overloaded", "high demand", "quota", "rate limit", "deadline exceeded").any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(ANALYZER_PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(ANALYZER_TAG, "Primary model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(ANALYZER_TAG, "Primary model transient error; falling back", e)
        }
        return withTimeout(ANALYZER_FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }
}
