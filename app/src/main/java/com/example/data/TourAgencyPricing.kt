package com.example.data

import org.json.JSONArray
import org.json.JSONObject

enum class TourTierFilter(val label: String) {
    ALL("Tümü"),
    ECONOMIC("Ekonomik"),
    NEAR("Yakın Mesafe"),
    LONG("14-20 Gün")
}

data class TourAgencyOffer(
    val id: String,
    val agencyName: String,
    val packageTitle: String,
    val durationLabel: String,
    val tier: String, // "ECONOMIC", "NEAR", "LONG"
    val minUsdPerPerson: Double,
    val maxUsdPerPerson: Double,
    val note: String,
    val sourceUrl: String = "",
    val isManualAdmin: Boolean = false
) {
    val avgUsdPerPerson: Double
        get() = (minUsdPerPerson + maxUsdPerPerson) / 2.0
}

data class TourComparisonSnapshot(
    val offers: List<TourAgencyOffer>,
    val summary: String,
    val updatedAtMs: Long,
    val isWebGrounded: Boolean,
    val isDefaultSeed: Boolean = false
) {
    fun toJsonString(): String = JSONObject().apply {
        put("summary", summary)
        put("updatedAtMs", updatedAtMs)
        put("isWebGrounded", isWebGrounded)
        put("isDefaultSeed", isDefaultSeed)
        put("offers", JSONArray().apply {
            offers.forEach { offer ->
                put(JSONObject().apply {
                    put("id", offer.id)
                    put("agencyName", offer.agencyName)
                    put("packageTitle", offer.packageTitle)
                    put("durationLabel", offer.durationLabel)
                    put("tier", offer.tier)
                    put("minUsdPerPerson", offer.minUsdPerPerson)
                    put("maxUsdPerPerson", offer.maxUsdPerPerson)
                    put("note", offer.note)
                    put("sourceUrl", offer.sourceUrl)
                    put("isManualAdmin", offer.isManualAdmin)
                })
            }
        })
    }.toString()

    companion object {
        fun fromJsonString(raw: String): TourComparisonSnapshot? {
            if (raw.isBlank()) return null
            return try {
                val obj = JSONObject(raw)
                val arr = obj.optJSONArray("offers") ?: return null
                val parsedOffers = (0 until arr.length()).mapNotNull { i ->
                    val item = arr.optJSONObject(i) ?: return@mapNotNull null
                    val agency = item.optString("agencyName").trim()
                    val title = item.optString("packageTitle").trim()
                    val minUsd = item.optDouble("minUsdPerPerson", 0.0)
                    val maxUsd = item.optDouble("maxUsdPerPerson", minUsd)
                    if (agency.isBlank() || title.isBlank() || minUsd <= 0.0) {
                        null
                    } else {
                        val safeMax = maxOf(minUsd, maxUsd)
                        TourAgencyOffer(
                            id = item.optString("id").ifBlank { "${agency.hashCode()}_$i" },
                            agencyName = agency,
                            packageTitle = title,
                            durationLabel = item.optString("durationLabel", "10-14 Gün"),
                            tier = item.optString("tier", "ECONOMIC").uppercase(),
                            minUsdPerPerson = minUsd,
                            maxUsdPerPerson = safeMax,
                            note = item.optString("note", ""),
                            sourceUrl = item.optString("sourceUrl", ""),
                            isManualAdmin = item.optBoolean("isManualAdmin", false)
                        )
                    }
                }
                if (parsedOffers.isEmpty()) return null
                TourComparisonSnapshot(
                    offers = parsedOffers,
                    summary = obj.optString("summary", ""),
                    updatedAtMs = obj.optLong("updatedAtMs", 0L),
                    isWebGrounded = obj.optBoolean("isWebGrounded", false),
                    isDefaultSeed = obj.optBoolean("isDefaultSeed", false)
                )
            } catch (_: Exception) {
                null
            }
        }
    }
}

object TourAgencyPricingRepository {

    // Araştırılmış 2026-2027 sezonu Türkiye Umre tur şirketleri baz fiyatları (4 kişilik oda / kişi başı USD)
    val defaultSnapshot2026 = TourComparisonSnapshot(
        summary = "2026-2027 sezonu için Diyanet İşleri Başkanlığı (hac.gov.tr) ve Türkiye'nin önde gelen umre acentelerinin araştırılmış baz fiyatları listelenmektedir. Kişi başı fiyatlar 4 kişilik oda esas alınarak gösterilmiştir.",
        updatedAtMs = 0L,
        isWebGrounded = true,
        isDefaultSeed = true,
        offers = listOf(
            TourAgencyOffer(
                id = "semersah_eko",
                agencyName = "Semerşah Turizm",
                packageTitle = "Kampanyalı Ekonomik (Servisli)",
                durationLabel = "10-14 Gün",
                tier = "ECONOMIC",
                minUsdPerPerson = 1280.0,
                maxUsdPerPerson = 1450.0,
                note = "Servisli otel, 4 kişilik oda başlangıç bandı. Ara tatil ve erken kayıt kampanyalarına göre değişir.",
                sourceUrl = "https://www.semersahturizm.com"
            ),
            TourAgencyOffer(
                id = "ikram_eko",
                agencyName = "İkram Turizm",
                packageTitle = "Ekonomik Paket (Servisli)",
                durationLabel = "10-14 Gün",
                tier = "ECONOMIC",
                minUsdPerPerson = 1400.0,
                maxUsdPerPerson = 1650.0,
                note = "Standart servisli konaklama, rehberlik ve gidiş-dönüş uçak bileti dahil tahmini sezon bandı.",
                sourceUrl = "https://www.ikramturizm.com.tr"
            ),
            TourAgencyOffer(
                id = "diyanet_11",
                agencyName = "Diyanet İşleri Başkanlığı",
                packageTitle = "Normal Konaklama (Servisli)",
                durationLabel = "11 Gün",
                tier = "ECONOMIC",
                minUsdPerPerson = 1450.0,
                maxUsdPerPerson = 1575.0,
                note = "Mekke Aziziye/Şişe servisli, Medine Merkeziye. 4'lü oda 1.450 USD'den başlayıp 2'li odada yükselir.",
                sourceUrl = "https://hac.gov.tr"
            ),
            TourAgencyOffer(
                id = "hisar_eko",
                agencyName = "Hisar Turizm",
                packageTitle = "Ekonomik / Servisli Paket",
                durationLabel = "10-14 Gün",
                tier = "ECONOMIC",
                minUsdPerPerson = 1450.0,
                maxUsdPerPerson = 1650.0,
                note = "Gidiş-dönüş uçuş, vize, rehberlik ve sabah-akşam yemekli standart servisli oteller.",
                sourceUrl = "https://www.hisarturizm.com.tr"
            ),
            TourAgencyOffer(
                id = "diyanet_14",
                agencyName = "Diyanet İşleri Başkanlığı",
                packageTitle = "Normal Konaklama (Servisli)",
                durationLabel = "14 Gün",
                tier = "LONG",
                minUsdPerPerson = 1525.0,
                maxUsdPerPerson = 1720.0,
                note = "2026-2027 sezonu 14 günlük standart program (oda tipine göre 1.525 - 1.720 USD).",
                sourceUrl = "https://hac.gov.tr"
            ),
            TourAgencyOffer(
                id = "diyanet_ramazan",
                agencyName = "Diyanet İşleri Başkanlığı",
                packageTitle = "Ramazan / Şevval Dönemi",
                durationLabel = "14 Gün",
                tier = "LONG",
                minUsdPerPerson = 1690.0,
                maxUsdPerPerson = 1980.0,
                note = "Yüksek talep dönemi; yakın veya normal konaklamaya göre değişiklik gösterir.",
                sourceUrl = "https://hac.gov.tr"
            ),
            TourAgencyOffer(
                id = "diyanet_20",
                agencyName = "Diyanet İşleri Başkanlığı",
                packageTitle = "Uzun Program (Servisli)",
                durationLabel = "20 Gün",
                tier = "LONG",
                minUsdPerPerson = 1675.0,
                maxUsdPerPerson = 1885.0,
                note = "20 günlük geniş program; kişi başı 4 kişilik ve 2 kişilik oda aralığı.",
                sourceUrl = "https://hac.gov.tr"
            ),
            TourAgencyOffer(
                id = "semersah_14",
                agencyName = "Semerşah Turizm",
                packageTitle = "Standart / Dönemsel (Regaip-Miraç)",
                durationLabel = "14 Gün",
                tier = "LONG",
                minUsdPerPerson = 1450.0,
                maxUsdPerPerson = 2000.0,
                note = "Kandil, sömestr ve dönemsel 14 günlük paketler. Bebek/çocuk (yataksız) ek ücretlidir.",
                sourceUrl = "https://www.semersahturizm.com"
            ),
            TourAgencyOffer(
                id = "diyanet_near",
                agencyName = "Diyanet İşleri Başkanlığı",
                packageTitle = "Yürüme / Yakın Mesafe",
                durationLabel = "11-14 Gün",
                tier = "NEAR",
                minUsdPerPerson = 1585.0,
                maxUsdPerPerson = 2350.0,
                note = "Harem'e yürüme mesafesindeki oteller; 3 ve 2 kişilik odalarda fiyat artar.",
                sourceUrl = "https://hac.gov.tr"
            ),
            TourAgencyOffer(
                id = "hisar_premium",
                agencyName = "Hisar Turizm",
                packageTitle = "Gümüş / Altın / Platin (Yakın)",
                durationLabel = "10-14 Gün",
                tier = "NEAR",
                minUsdPerPerson = 2000.0,
                maxUsdPerPerson = 4300.0,
                note = "Harem'e yürüme mesafesi 4-5 yıldızlı oteller; Platin serisinde fiyat 4.300 USD'ye ulaşır.",
                sourceUrl = "https://www.hisarturizm.com.tr"
            )
        )
    )
}
