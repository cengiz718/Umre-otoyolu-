package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.LocalStorageManager
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Tool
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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private const val RESEARCH_TAG = "GuideResearchVM"
private const val RESEARCH_PRIMARY_TIMEOUT_MS = 25_000L
private const val RESEARCH_FALLBACK_TIMEOUT_MS = 35_000L
private const val AUTO_REFRESH_INTERVAL_MS = 24L * 60L * 60L * 1000L // 24 hours

enum class ResearchTopic(val label: String, val promptFocus: String) {
    ALL(
        "Tümü",
        "Suriye/Ürdün/Irak(Ar'ar)/Suudi sınır geçiş ücretleri ve vize şartları, Mekke ve Medine'de güncel gezi/ziyaret önerileri ve yapılacaklar, konaklama/yemek/yakıt bütçe ipuçları."
    ),
    FEES(
        "Sınır & Ücretler",
        "Türkiye yurt dışı çıkış harcı, Suriye araç giriş/transit vize/çıkış ücretleri, Ürdün sigorta/giriş vergisi (JOD), Irak (Habur-Ar'ar) geçiş ve vize şartları, Suudi Arabistan 90 günlük vize ve 3 aylık araç sigortası güncel tutarları."
    ),
    PLACES(
        "Gezi & Yapılacaklar",
        "Mekke ve Medine'de kendi aracıyla gelen umreciler için mutlaka görülmesi gereken yerler, Nusuk/Ravza randevu düzeni, yeni müze/kültür merkezleri, Kuba/Uhud/Hira/Sevr/Arafat gezi planı ve aile dostu aktiviteler."
    ),
    PRICES(
        "Otel, Yemek & Yakıt",
        "Mekke Aziziye ve Medine Merkeziye/ring hattı güncel 4 kişilik oda fiyatları (SAR), günlük yemek maliyeti, Al-Baik/yerel lokanta önerileri, Suudi Arabistan 91/95 oktan yakıt ve Amman/Tebük dinlenme önerileri."
    ),
    PRE_DEPARTURE(
        "Belgeler & Sorunlar",
        "Türkiye'den kendi aracıyla Umreye gitmeden önce gerekli belgeler (pasaport, vize, Menenjit ACWY aşısı, TTOK uluslararası ehliyet, Triptik/CPD, vekaletname, Manafith sigorta, Nusuk), kamyonet N1 ruhsat sorunları ve sınırda sık karşılaşılan problemlerin güncel çözümleri."
    )
}

data class ResearchedFeeItem(
    val title: String,
    val amountText: String,
    val note: String
)

data class ResearchedPlaceItem(
    val city: String,
    val title: String,
    val description: String,
    val category: String
)

data class ResearchSourceLink(
    val title: String,
    val uri: String
)

data class GuideResearchReport(
    val topicLabel: String,
    val summary: String,
    val fees: List<ResearchedFeeItem>,
    val placesAndTodos: List<ResearchedPlaceItem>,
    val alerts: List<String>,
    val sources: List<ResearchSourceLink>,
    val isWebGrounded: Boolean,
    val updatedAtMs: Long
) {
    fun toJsonString(): String = JSONObject().apply {
        put("topicLabel", topicLabel)
        put("summary", summary)
        put("isWebGrounded", isWebGrounded)
        put("updatedAtMs", updatedAtMs)
        put("fees", JSONArray().apply {
            fees.forEach {
                put(JSONObject().apply {
                    put("title", it.title)
                    put("amountText", it.amountText)
                    put("note", it.note)
                })
            }
        })
        put("placesAndTodos", JSONArray().apply {
            placesAndTodos.forEach {
                put(JSONObject().apply {
                    put("city", it.city)
                    put("title", it.title)
                    put("description", it.description)
                    put("category", it.category)
                })
            }
        })
        put("alerts", JSONArray().apply { alerts.forEach { put(it) } })
        put("sources", JSONArray().apply {
            sources.forEach {
                put(JSONObject().apply {
                    put("title", it.title)
                    put("uri", it.uri)
                })
            }
        })
    }.toString()

    companion object {
        fun fromJsonString(raw: String): GuideResearchReport? {
            if (raw.isBlank()) return null
            return try {
                val obj = JSONObject(raw)
                val feesArr = obj.optJSONArray("fees") ?: JSONArray()
                val fees = (0 until feesArr.length()).mapNotNull { i ->
                    val f = feesArr.optJSONObject(i) ?: return@mapNotNull null
                    ResearchedFeeItem(
                        title = f.optString("title"),
                        amountText = f.optString("amountText"),
                        note = f.optString("note")
                    )
                }
                val placesArr = obj.optJSONArray("placesAndTodos") ?: JSONArray()
                val places = (0 until placesArr.length()).mapNotNull { i ->
                    val p = placesArr.optJSONObject(i) ?: return@mapNotNull null
                    ResearchedPlaceItem(
                        city = p.optString("city"),
                        title = p.optString("title"),
                        description = p.optString("description"),
                        category = p.optString("category", "Gezi")
                    )
                }
                val alertsArr = obj.optJSONArray("alerts") ?: JSONArray()
                val alerts = (0 until alertsArr.length()).map { alertsArr.optString(it) }.filter { it.isNotBlank() }
                val srcArr = obj.optJSONArray("sources") ?: JSONArray()
                val sources = (0 until srcArr.length()).mapNotNull { i ->
                    val s = srcArr.optJSONObject(i) ?: return@mapNotNull null
                    val uri = s.optString("uri")
                    if (uri.isBlank()) null else ResearchSourceLink(s.optString("title", uri), uri)
                }
                GuideResearchReport(
                    topicLabel = obj.optString("topicLabel", "Tümü"),
                    summary = obj.optString("summary"),
                    fees = fees,
                    placesAndTodos = places,
                    alerts = alerts,
                    sources = sources,
                    isWebGrounded = obj.optBoolean("isWebGrounded", false),
                    updatedAtMs = obj.optLong("updatedAtMs", 0L)
                )
            } catch (_: Exception) {
                null
            }
        }
    }
}

sealed interface ResearchUiState {
    data object Idle : ResearchUiState
    data class Loading(val statusMessage: String) : ResearchUiState
    data class Success(val report: GuideResearchReport) : ResearchUiState
    data class Error(val message: String, val cachedReport: GuideResearchReport?) : ResearchUiState
}

class GuideResearchViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = LocalStorageManager(application)

    private val _selectedTopic = MutableStateFlow(ResearchTopic.ALL)
    val selectedTopic: StateFlow<ResearchTopic> = _selectedTopic.asStateFlow()

    private val _uiState = MutableStateFlow<ResearchUiState>(ResearchUiState.Idle)
    val uiState: StateFlow<ResearchUiState> = _uiState.asStateFlow()

    private val _lastUpdatedMs = MutableStateFlow(0L)
    val lastUpdatedMs: StateFlow<Long> = _lastUpdatedMs.asStateFlow()

    private var cachedReport: GuideResearchReport? = null
    private var autoCheckAttempted = false

    private val researchSchema = Schema.obj(
        properties = mapOf(
            "summary" to Schema.string(description = "Güncel durum özeti (2-3 cümle, Türkçe)"),
            "fees" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(description = "Ücret/vergi/vize kalemi adı"),
                        "amountText" to Schema.string(description = "Güncel tutar ve para birimi"),
                        "note" to Schema.string(description = "Kısa açıklama veya dikkat edilecek nokta")
                    )
                ),
                description = "Güncel sınır, vize, sigorta, konaklama ve yakıt ücretleri listesi"
            ),
            "placesAndTodos" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "city" to Schema.string(description = "Şehir adı (Mekke, Medine, Amman, Tebük vb.)"),
                        "title" to Schema.string(description = "Gezi noktası veya yapılacak aktivite"),
                        "description" to Schema.string(description = "Kısa pratik bilgi ve ziyaret ipucu"),
                        "category" to Schema.string(description = "Gezi, İbadet, Yemek veya Alışveriş")
                    )
                ),
                description = "Güncel gezi rehberi ve yapılacaklar listesi"
            ),
            "alerts" to Schema.array(
                items = Schema.string(description = "Kritik güncel sınır, vize, sağlık veya sürüş uyarısı")
            )
        )
    )

    private val systemInstruction = content {
        text(
            "Sen Türkiye'den kendi aracıyla Suudi Arabistan'a (Suriye-Ürdün veya Irak-Ar'ar üzerinden) " +
                "Umre'ye giden yolcular için çalışan bir araştırma ve güncelleme uzmanısın. " +
                "Her zaman güncel, doğru, pratik ve net Türkçe bilgiler ver. " +
                "Kesin bilmediğin güncel ücretleri 'tahmini / sınırda teyit ediniz' şeklinde dürüstçe belirt."
        )
    }

    private fun structuredModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemInstruction,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = researchSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryStructuredModel by lazy {
        structuredModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackStructuredModel by lazy {
        structuredModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val groundedSearchModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            systemInstruction = systemInstruction,
            tools = listOf(Tool.googleSearch()),
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            }
        )
    }

    init {
        viewModelScope.launch {
            val savedJson = storage.researchJsonFlow.first()
            val savedMs = storage.researchUpdatedMsFlow.first()
            _lastUpdatedMs.value = savedMs
            val parsed = GuideResearchReport.fromJsonString(savedJson)
            if (parsed != null) {
                cachedReport = parsed
                _uiState.value = ResearchUiState.Success(parsed)
            }
        }
    }

    fun selectTopic(topic: ResearchTopic) {
        _selectedTopic.value = topic
    }

    fun maybeAutoRefresh(isDeviceOnline: Boolean) {
        if (autoCheckAttempted || !isDeviceOnline) return
        autoCheckAttempted = true
        viewModelScope.launch {
            val savedMs = storage.researchUpdatedMsFlow.first()
            val ageMs = System.currentTimeMillis() - savedMs
            if (savedMs == 0L || ageMs > AUTO_REFRESH_INTERVAL_MS) {
                runResearch(ResearchTopic.ALL, isAutomatic = true)
            }
        }
    }

    fun runResearch(topic: ResearchTopic = _selectedTopic.value, isAutomatic: Boolean = false) {
        _selectedTopic.value = topic
        viewModelScope.launch {
            _uiState.value = ResearchUiState.Loading(
                if (isAutomatic) "Güncel rehber ve ücretler otomatik araştırılıyor..."
                else "${topic.label} için güncel bilgiler araştırılıyor..."
            )

            try {
                // Step 1: Attempt live Google Search grounded lookup to collect web facts + sources
                val groundedResult = tryGroundedWebSearch(topic)

                // Step 2: Produce strict structured JSON report using the grounded web findings (if any)
                val structuredPrompt = buildStructuredPrompt(topic, groundedResult?.first)
                val jsonText = runStructuredWithFallback { model ->
                    val buffer = StringBuilder()
                    model.generateContentStream(structuredPrompt).collect { chunk ->
                        buffer.append(chunk.text.orEmpty())
                    }
                    buffer.toString()
                }

                if (jsonText.isBlank()) {
                    _uiState.value = ResearchUiState.Error(
                        "Araştırma servisi boş yanıt döndürdü. Lütfen tekrar deneyin.",
                        cachedReport
                    )
                    return@launch
                }

                val parsed = parseStructuredReport(
                    jsonString = jsonText,
                    topic = topic,
                    sources = groundedResult?.second.orEmpty(),
                    isWebGrounded = groundedResult != null
                )

                cachedReport = parsed
                _lastUpdatedMs.value = parsed.updatedAtMs
                storage.saveResearchSnapshot(parsed.toJsonString(), parsed.updatedAtMs)
                _uiState.value = ResearchUiState.Success(parsed)
            } catch (e: TimeoutCancellationException) {
                Log.e(RESEARCH_TAG, "Research timed out", e)
                _uiState.value = ResearchUiState.Error(
                    "Araştırma zaman aşımına uğradı. İnternet bağlantınızı kontrol edip tekrar deneyin.",
                    cachedReport
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(RESEARCH_TAG, "Guide research failed", e)
                _uiState.value = ResearchUiState.Error(
                    e.localizedMessage ?: "Güncel bilgiler alınırken bir hata oluştu.",
                    cachedReport
                )
            }
        }
    }

    private suspend fun tryGroundedWebSearch(topic: ResearchTopic): Pair<String, List<ResearchSourceLink>>? {
        return try {
            val prompt = "Bugün itibarıyla kendi aracıyla Türkiye'den Suudi Arabistan'a (Mekke ve Medine) " +
                "karayolu Umre seyahati için şu konularda en güncel doğrulanmış bilgileri ve ücretleri ara: " +
                "${topic.promptFocus} Kısa maddeler halinde kaynaklarıyla özetle."
            val response = withTimeout(RESEARCH_PRIMARY_TIMEOUT_MS) {
                groundedSearchModel.generateContent(prompt)
            }
            val text = response.text.orEmpty()
            if (text.isBlank()) return null

            val chunks = response.candidates.firstOrNull()?.groundingMetadata?.groundingChunks.orEmpty()
            val sources = chunks.mapNotNull { chunk ->
                val web = chunk.web ?: return@mapNotNull null
                val uri = web.uri ?: return@mapNotNull null
                ResearchSourceLink(
                    title = web.title?.takeIf { it.isNotBlank() } ?: uri,
                    uri = uri
                )
            }.distinctBy { it.uri }.take(6)

            text to sources
        } catch (e: CancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(RESEARCH_TAG, "Grounded search timed out; continuing with structured AI synthesis", e)
            null
        } catch (e: Exception) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || "403" in msg && "permission" !in msg && "billing" !in msg && "grounding" !in msg) {
                throw e
            }
            Log.w(RESEARCH_TAG, "Google Search grounding unavailable; using structured Gemini knowledge", e)
            null
        }
    }

    private fun buildStructuredPrompt(topic: ResearchTopic, webBrief: String?): String = buildString {
        appendLine("Konu odağı: ${topic.label} — ${topic.promptFocus}")
        if (!webBrief.isNullOrBlank()) {
            appendLine()
            appendLine("Web aramasından elde edilen güncel özet:")
            appendLine(webBrief)
            appendLine()
            appendLine("Yukarıdaki güncel bulguları kullanarak yapılandırılmış Türkçe JSON raporu üret.")
        } else {
            appendLine("Türkiye'den karayoluyla Umre yapacak yolcular için en güncel bildiğin ücret, vize, gezi ve yapılacaklar bilgilerini yapılandırılmış Türkçe JSON olarak üret. Değişken ücretlerde 'sınırda teyit ediniz' notu düş.")
        }
        appendLine("En az 5 fees kalemi, 5 placesAndTodos maddesi ve 3 alerts uyarısı döndür.")
    }

    private fun parseStructuredReport(
        jsonString: String,
        topic: ResearchTopic,
        sources: List<ResearchSourceLink>,
        isWebGrounded: Boolean
    ): GuideResearchReport {
        val obj = JSONObject(jsonString)
        val summary = obj.optString("summary", "Güncel rehber ve ücret özeti hazırlandı.")
        val feesArr = obj.optJSONArray("fees") ?: JSONArray()
        val fees = (0 until feesArr.length()).mapNotNull { i ->
            val f = feesArr.optJSONObject(i) ?: return@mapNotNull null
            val title = f.optString("title")
            if (title.isBlank()) null else ResearchedFeeItem(
                title = title,
                amountText = f.optString("amountText"),
                note = f.optString("note")
            )
        }
        val placesArr = obj.optJSONArray("placesAndTodos") ?: JSONArray()
        val places = (0 until placesArr.length()).mapNotNull { i ->
            val p = placesArr.optJSONObject(i) ?: return@mapNotNull null
            val title = p.optString("title")
            if (title.isBlank()) null else ResearchedPlaceItem(
                city = p.optString("city"),
                title = title,
                description = p.optString("description"),
                category = p.optString("category", "Gezi")
            )
        }
        val alertsArr = obj.optJSONArray("alerts") ?: JSONArray()
        val alerts = (0 until alertsArr.length()).map { alertsArr.optString(it) }.filter { it.isNotBlank() }

        return GuideResearchReport(
            topicLabel = topic.label,
            summary = summary,
            fees = fees,
            placesAndTodos = places,
            alerts = alerts,
            sources = sources,
            isWebGrounded = isWebGrounded,
            updatedAtMs = System.currentTimeMillis()
        )
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || Regex("\\b(?:400|401|403)\\b").containsMatchIn(message)) {
                return false
            }
            return Regex("\\b(?:429|503|504)\\b").containsMatchIn(message) ||
                listOf("unavailable", "overloaded", "high demand", "quota", "rate limit", "deadline exceeded").any { it in message }
        }
        return false
    }

    private suspend fun <T> runStructuredWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(RESEARCH_PRIMARY_TIMEOUT_MS) { block(primaryStructuredModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(RESEARCH_TAG, "Primary structured model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(RESEARCH_TAG, "Primary structured model transient error; falling back", e)
        }
        return withTimeout(RESEARCH_FALLBACK_TIMEOUT_MS) { block(fallbackStructuredModel) }
    }
}
