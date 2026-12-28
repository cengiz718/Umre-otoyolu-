package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.LocalStorageManager
import com.example.data.TourAgencyOffer
import com.example.data.TourAgencyPricingRepository
import com.example.data.TourComparisonSnapshot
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

private const val TOUR_VM_TAG = "TourComparisonVM"
private const val TOUR_PRIMARY_TIMEOUT_MS = 25_000L
private const val TOUR_FALLBACK_TIMEOUT_MS = 35_000L
private const val TOUR_AUTO_REFRESH_INTERVAL_MS = 24L * 60L * 60L * 1000L // 24 saat

sealed interface TourComparisonUiState {
    data class Ready(val snapshot: TourComparisonSnapshot) : TourComparisonUiState
    data class Loading(val message: String, val previous: TourComparisonSnapshot) : TourComparisonUiState
    data class Error(val message: String, val fallback: TourComparisonSnapshot) : TourComparisonUiState
}

class TourComparisonViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = LocalStorageManager(application)

    private var baseSnapshot: TourComparisonSnapshot = TourAgencyPricingRepository.defaultSnapshot2026
    private var adminOffers: List<TourAgencyOffer> = emptyList()
    private var autoCheckAttempted = false

    private val _uiState = MutableStateFlow<TourComparisonUiState>(
        TourComparisonUiState.Ready(mergedSnapshot())
    )
    val uiState: StateFlow<TourComparisonUiState> = _uiState.asStateFlow()

    private fun mergedSnapshot(): TourComparisonSnapshot {
        val combined = (adminOffers + baseSnapshot.offers).sortedBy { it.minUsdPerPerson }
        return baseSnapshot.copy(offers = combined)
    }

    private val tourSchema = Schema.obj(
        properties = mapOf(
            "summary" to Schema.string(description = "Güncel Türkiye umre tur fiyatları hakkında 2-3 cümlelik Türkçe özet"),
            "offers" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "agencyName" to Schema.string(description = "Turizm şirketi veya kurum adı (Diyanet, Semerşah Turizm, Hisar Turizm vb.)"),
                        "packageTitle" to Schema.string(description = "Paket adı (örn: Ekonomik Servisli, Yakın Mesafe, 14 Gün Standart)"),
                        "durationLabel" to Schema.string(description = "Gün süresi (örn: 10 Gün, 14 Gün, 20 Gün)"),
                        "tier" to Schema.string(description = "Sadece ECONOMIC, NEAR veya LONG değerlerinden biri"),
                        "minUsdPerPerson" to Schema.double(description = "4 kişilik odada kişi başı alt USD fiyatı"),
                        "maxUsdPerPerson" to Schema.double(description = "Oda tipi/döneme göre kişi başı üst USD fiyatı"),
                        "note" to Schema.string(description = "Kısa açıklama (oda tipi, servis/yürüme mesafesi vb.)"),
                        "sourceUrl" to Schema.string(description = "Varsa resmi web sitesi HTTPS bağlantısı, yoksa boş string")
                    )
                ),
                description = "Güncel Türkiye umre tur paketleri listesi (en az 6 adet)"
            )
        )
    )

    private val systemInstruction = content {
        text(
            "Sen Türkiye'deki umre turizm şirketlerinin (Diyanet İşleri Başkanlığı hac.gov.tr, " +
                "Semerşah Turizm, Hisar Turizm, İkram Turizm, Bera Turizm vb.) güncel dolar (USD) bazlı " +
                "umre fiyatlarını araştıran ve kıyaslayan bir veri asistanısın. " +
                "Fiyatları 4 kişilik oda kişi başı USD olarak dürüstçe ver; kesin olmayan aralıkları notta belirt. " +
                "Sadece doğrulanabilir resmi alan adları yaz (hac.gov.tr, semersahturizm.com, hisarturizm.com.tr, ikramturizm.com.tr vb.)."
        )
    }

    private fun structuredModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemInstruction,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = tourSchema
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
            val savedAdminJson = storage.adminTourOffersJsonFlow.first()
            adminOffers = TourComparisonSnapshot.fromJsonString(savedAdminJson)?.offers
                ?.map { it.copy(isManualAdmin = true) }
                .orEmpty()
            val savedJson = storage.tourPricesJsonFlow.first()
            val parsed = TourComparisonSnapshot.fromJsonString(savedJson)
            if (parsed != null) {
                baseSnapshot = parsed
            }
            _uiState.value = TourComparisonUiState.Ready(mergedSnapshot())
        }
    }

    fun addManualAdminOffer(
        agencyName: String,
        packageTitle: String,
        durationLabel: String,
        tier: String,
        minUsd: Double,
        maxUsd: Double,
        note: String,
        sourceUrl: String
    ) {
        val safeMax = maxOf(minUsd, maxUsd)
        val cleanUrl = sourceUrl.trim().takeIf { it.startsWith("https://") }.orEmpty()
        val offer = TourAgencyOffer(
            id = "admin_${System.currentTimeMillis()}",
            agencyName = agencyName.trim(),
            packageTitle = packageTitle.trim().ifBlank { "Özel Admin Paketi" },
            durationLabel = durationLabel.trim().ifBlank { "10-14 Gün" },
            tier = when (tier.uppercase()) {
                "NEAR" -> "NEAR"
                "LONG" -> "LONG"
                else -> "ECONOMIC"
            },
            minUsdPerPerson = minUsd,
            maxUsdPerPerson = safeMax,
            note = note.trim(),
            sourceUrl = cleanUrl,
            isManualAdmin = true
        )
        adminOffers = listOf(offer) + adminOffers
        viewModelScope.launch {
            val wrapper = TourComparisonSnapshot(
                offers = adminOffers,
                summary = "Admin manuel kayıtları",
                updatedAtMs = System.currentTimeMillis(),
                isWebGrounded = false,
                isDefaultSeed = false
            )
            storage.saveAdminTourOffersJson(wrapper.toJsonString())
        }
        _uiState.value = TourComparisonUiState.Ready(mergedSnapshot())
    }

    fun deleteManualAdminOffer(offerId: String) {
        adminOffers = adminOffers.filterNot { it.id == offerId }
        viewModelScope.launch {
            val wrapper = TourComparisonSnapshot(
                offers = adminOffers,
                summary = "Admin manuel kayıtları",
                updatedAtMs = System.currentTimeMillis(),
                isWebGrounded = false,
                isDefaultSeed = false
            )
            storage.saveAdminTourOffersJson(wrapper.toJsonString())
        }
        _uiState.value = TourComparisonUiState.Ready(mergedSnapshot())
    }

    fun maybeAutoRefresh(isDeviceOnline: Boolean, durationDays: Int) {
        if (autoCheckAttempted || !isDeviceOnline) return
        autoCheckAttempted = true
        viewModelScope.launch {
            val savedMs = storage.tourPricesUpdatedMsFlow.first()
            val ageMs = System.currentTimeMillis() - savedMs
            if (savedMs == 0L || ageMs > TOUR_AUTO_REFRESH_INTERVAL_MS) {
                refreshTourPrices(durationDays = durationDays, isAutomatic = true)
            }
        }
    }

    fun refreshTourPrices(durationDays: Int, isAutomatic: Boolean = false) {
        if (_uiState.value is TourComparisonUiState.Loading) return
        viewModelScope.launch {
            _uiState.value = TourComparisonUiState.Loading(
                message = if (isAutomatic) {
                    "Güncel tur şirketi fiyatları arka planda araştırılıyor..."
                } else {
                    "Diyanet, Semerşah, Hisar ve diğer acente fiyatları araştırılıyor..."
                },
                previous = mergedSnapshot()
            )

            try {
                val groundedBrief = tryGroundedSearch(durationDays)
                val prompt = buildStructuredPrompt(durationDays, groundedBrief)

                val jsonText = runStructuredWithFallback { model ->
                    val buffer = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        buffer.append(chunk.text.orEmpty())
                    }
                    buffer.toString()
                }

                if (jsonText.isBlank()) {
                    _uiState.value = TourComparisonUiState.Error(
                        "Fiyat araştırma servisi boş yanıt döndürdü. Mevcut veriler gösteriliyor.",
                        mergedSnapshot()
                    )
                    return@launch
                }

                val parsed = parseSnapshot(
                    jsonString = jsonText,
                    isWebGrounded = groundedBrief != null
                )

                if (parsed == null) {
                    _uiState.value = TourComparisonUiState.Error(
                        "Alınan fiyat verileri okunamadı. Mevcut baz fiyatlar gösteriliyor.",
                        mergedSnapshot()
                    )
                    return@launch
                }

                baseSnapshot = parsed
                storage.saveTourComparisonSnapshot(parsed.toJsonString(), parsed.updatedAtMs)
                _uiState.value = TourComparisonUiState.Ready(mergedSnapshot())
            } catch (e: TimeoutCancellationException) {
                Log.e(TOUR_VM_TAG, "Tour price research timed out", e)
                _uiState.value = TourComparisonUiState.Error(
                    "Araştırma zaman aşımına uğradı. Mevcut veriler gösteriliyor.",
                    mergedSnapshot()
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TOUR_VM_TAG, "Tour price research failed", e)
                _uiState.value = TourComparisonUiState.Error(
                    e.localizedMessage ?: "Güncel tur fiyatları alınırken bir hata oluştu.",
                    mergedSnapshot()
                )
            }
        }
    }

    private suspend fun tryGroundedSearch(durationDays: Int): String? {
        return try {
            val prompt = "Bugün itibarıyla Türkiye'deki umre tur şirketlerinin (Diyanet İşleri Başkanlığı hac.gov.tr, " +
                "Semerşah Turizm, Hisar Turizm, İkram Turizm, Bera Turizm vb.) güncel 2026-2027 sezonu USD " +
                "bazındaki kişi başı (4 kişilik oda) umre fiyatlarını araştır. Kullanıcının seçtiği süre yaklaşık " +
                "$durationDays gün. Ekonomik/servisli, 14-20 günlük uzun ve Harem'e yakın yürüme mesafeli paketleri " +
                "gerçek USD aralıklarıyla özetle."
            val response = withTimeout(TOUR_PRIMARY_TIMEOUT_MS) {
                groundedSearchModel.generateContent(prompt)
            }
            response.text?.takeIf { it.isNotBlank() }
        } catch (e: CancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TOUR_VM_TAG, "Grounded search timed out; using structured fallback", e)
            null
        } catch (e: Exception) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || ("403" in msg && "permission" !in msg && "billing" !in msg && "grounding" !in msg)) {
                throw e
            }
            Log.w(TOUR_VM_TAG, "Google Search grounding unavailable; using structured AI synthesis", e)
            null
        }
    }

    private fun buildStructuredPrompt(durationDays: Int, webBrief: String?): String = buildString {
        appendLine("Kullanıcının planladığı umre süresi: $durationDays gün.")
        if (!webBrief.isNullOrBlank()) {
            appendLine()
            appendLine("Web aramasından elde edilen güncel fiyat özeti:")
            appendLine(webBrief)
            appendLine()
            appendLine("Yukarıdaki güncel bulgulara dayanarak en az 7 gerçek tur paketi içeren Türkçe JSON üret.")
        } else {
            appendLine(
                "Türkiye'deki Diyanet İşleri Başkanlığı, Semerşah Turizm, Hisar Turizm, İkram Turizm ve " +
                    "diğer bilinen acentelerin güncel bildiğin USD kişi başı umre tur fiyat aralıklarını " +
                    "en az 7 paket içeren Türkçe JSON olarak üret. Tier alanı ECONOMIC, NEAR veya LONG olmalıdır."
            )
        }
        appendLine("Fiyatlarda gerçekçi USD değerleri kullan (örneğin 1250 - 4500 arası) ve maxUsdPerPerson >= minUsdPerPerson olsun.")
    }

    private fun parseSnapshot(jsonString: String, isWebGrounded: Boolean): TourComparisonSnapshot? {
        return try {
            val obj = JSONObject(jsonString)
            val summary = obj.optString(
                "summary",
                "Türkiye'deki umre tur şirketlerinin güncel fiyat aralıkları derlendi."
            )
            val arr = obj.optJSONArray("offers") ?: JSONArray()
            val offers = (0 until arr.length()).mapNotNull { i ->
                val item = arr.optJSONObject(i) ?: return@mapNotNull null
                val agency = item.optString("agencyName").trim()
                val title = item.optString("packageTitle").trim()
                val minUsd = item.optDouble("minUsdPerPerson", 0.0)
                val maxUsd = item.optDouble("maxUsdPerPerson", minUsd)
                if (agency.isBlank() || title.isBlank() || minUsd < 500.0) {
                    null
                } else {
                    val safeTier = when (item.optString("tier").uppercase()) {
                        "NEAR" -> "NEAR"
                        "LONG" -> "LONG"
                        else -> "ECONOMIC"
                    }
                    val safeUrl = item.optString("sourceUrl").trim()
                        .takeIf { it.startsWith("https://") }
                        .orEmpty()
                    TourAgencyOffer(
                        id = "live_${i}_${agency.hashCode()}",
                        agencyName = agency,
                        packageTitle = title,
                        durationLabel = item.optString("durationLabel", "10-14 Gün").ifBlank { "10-14 Gün" },
                        tier = safeTier,
                        minUsdPerPerson = minUsd,
                        maxUsdPerPerson = maxOf(minUsd, maxUsd),
                        note = item.optString("note", "").trim(),
                        sourceUrl = safeUrl
                    )
                }
            }.sortedBy { it.minUsdPerPerson }

            if (offers.isEmpty()) return null

            TourComparisonSnapshot(
                offers = offers,
                summary = summary,
                updatedAtMs = System.currentTimeMillis(),
                isWebGrounded = isWebGrounded,
                isDefaultSeed = false
            )
        } catch (e: Exception) {
            Log.e(TOUR_VM_TAG, "Failed parsing tour comparison JSON", e)
            null
        }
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
            return withTimeout(TOUR_PRIMARY_TIMEOUT_MS) { block(primaryStructuredModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TOUR_VM_TAG, "Primary structured model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TOUR_VM_TAG, "Primary structured model transient error; falling back", e)
        }
        return withTimeout(TOUR_FALLBACK_TIMEOUT_MS) { block(fallbackStructuredModel) }
    }
}
