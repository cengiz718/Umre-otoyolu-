package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppTab(val shortLabel: String, val fullTitle: String) {
    HOME("Ana Sayfa", "Arabanla Umre"),
    ROUTE("Güzergah", "Araç Güzergahı"),
    CALCULATOR("Hesap", "Maliyet Hesaplayıcı"),
    WALLET("Cüzdan", "Yolculuk Cüzdanı"),
    GUIDE("Rehber", "Konaklama & Yemek"),
    DOCUMENTS("Evraklar", "Evrak & Çevrimdışı")
}

// Secondary tools opened cleanly from top actions / Home hub / tab chips:
// - LIVE_TRANSLATE (Canlı Çeviri - Firebase AI Logic + TTS + Offline Phrasebook)
// - FORUM (Deneyim Forumu - Firestore + Google Sign-In via Credential Manager)

enum class CurrencyCode(val symbol: String, val label: String) {
    TRY("TL", "Türk Lirası"),
    USD("USD", "Amerikan Doları"),
    SAR("SAR", "Suudi Riyali")
}

enum class ExpenseCategory(val label: String) {
    FUEL("Yakıt"),
    HOTEL("Otel"),
    FOOD("Yemek"),
    BORDER("Sınır Masrafları")
}

data class TariffConfig(
    val defaultUsdToTry: Double,
    val defaultSarToTry: Double,
    val trExitFeeTryPerPerson: Double,
    val syriaVehicleEntryUsdPerCar: Double,
    val syriaTransitVisaUsdPerPerson: Double,
    val syriaVehicleExitUsdPerCar: Double,
    val jordanInsuranceUsdPerCar: Double,
    val jordanEntryTaxUsdPerUnit: Double,
    val saudiInsuranceSarPerCar: Double,
    val saudiVisaUsdPerPerson: Double,
    val returnJordanEntryTaxUsdPerUnit: Double,
    val returnSyriaVehicleEntryUsdPerCar: Double,
    val returnSyriaTransitVisaUsdPerPerson: Double,
    val returnSyriaVehicleExitUsdPerCar: Double,
    val makkahRoomSarPerNight: Double,
    val dailyFoodSarPerPerson: Double,
    val madinahRoomMinSar: Double,
    val madinahRoomMaxSar: Double,
    val madinahRoomDefaultSar: Double,
    val roomCapacity: Int,
    val fuelMinTryPerCar: Double,
    val fuelMaxTryPerCar: Double,
    val fuelDefaultTryPerCar: Double,
    val flightTourMinUsdPerPerson: Double,
    val flightTourMaxUsdPerPerson: Double
)

data class OriginCity(
    val id: String,
    val name: String,
    val extraKmToBorder: Int
)

data class RouteStop(
    val id: String,
    val order: Int,
    val name: String,
    val country: String,
    val countryCode: String,
    val legKmToNext: Int,
    val estimatedDriveHours: String,
    val legDriveHours: String,
    val roadCondition: String,
    val borderWarning: String,
    val fuelAndBreak: String,
    val lat: Double,
    val lng: Double,
    val isBorder: Boolean
)

data class GuideItem(
    val id: String,
    val city: String,
    val country: String,
    val category: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val priceRange: String,
    val parking: Boolean,
    val familyFriendly: Boolean,
    val haramAccess: String,
    val tip: String,
    val imageKey: String
)

data class ChecklistItem(
    val id: String,
    val category: String,
    val title: String,
    val detail: String,
    val critical: Boolean
)

data class EmergencyContact(
    val id: String,
    val country: String,
    val title: String,
    val number: String,
    val note: String
)

data class PhraseItem(
    val id: String,
    val category: String,
    val tr: String,
    val ar: String,
    val pronunciation: String,
    val en: String
)

data class AppSeedData(
    val tariffs: TariffConfig,
    val originCities: List<OriginCity>,
    val routeStops: List<RouteStop>,
    val guideItems: List<GuideItem>,
    val checklistItems: List<ChecklistItem>,
    val emergencyContacts: List<EmergencyContact>,
    val phrasebook: List<PhraseItem>
)

data class CalculatorInputs(
    val carCount: Int = 1,
    val personCount: Int = 4,
    val totalDays: Int = 10,
    val makkahNights: Int = 5,
    val madinahNights: Int = 3,
    val usdToTry: Double = 51.65,
    val sarToTry: Double = 13.75,
    val jordanTaxPerPerson: Boolean = false,
    val madinahRoomSarPerNight: Double = 300.0,
    val useCustomFuelCalc: Boolean = false,
    val fuelSliderTryPerCar: Double = 12500.0,
    val fuelConsumptionPer100Km: Double = 7.5,
    val fuelPricePerLiterTry: Double = 42.0,
    val originCityId: String = "cilvegozu"
)

data class CostLineItem(
    val label: String,
    val originalAmountText: String,
    val amountTry: Double,
    val group: String
)

data class CostBreakdown(
    val outboundItems: List<CostLineItem>,
    val inboundItems: List<CostLineItem>,
    val stayAndFuelItems: List<CostLineItem>,
    val outboundTry: Double,
    val inboundTry: Double,
    val hotelTry: Double,
    val foodTry: Double,
    val fuelTry: Double,
    val borderTotalTry: Double,
    val totalTry: Double,
    val totalUsd: Double,
    val totalSar: Double,
    val perPersonTry: Double,
    val perPersonUsd: Double,
    val perPersonSar: Double,
    val roomCount: Int,
    val oneWayKm: Int,
    val roundTripKm: Int,
    val flightTourMinUsdPerPerson: Double,
    val flightTourMaxUsdPerPerson: Double,
    val savingsUsdMin: Double,
    val savingsUsdMax: Double
)

data class WalletExpense(
    val id: String,
    val category: ExpenseCategory,
    val amount: Double,
    val currency: CurrencyCode,
    val note: String,
    val dateMillis: Long
)

data class OfflineCacheStatus(
    val isDeviceOnline: Boolean = true,
    val manualOfflinePreview: Boolean = false,
    val lastSyncedMillis: Long = 0L,
    val cachedStopsCount: Int = 0,
    val cachedDocsCount: Int = 0,
    val cachedContactsCount: Int = 0,
    val cachedGuidesCount: Int = 0,
    val cachedPhrasesCount: Int = 0,
    val cacheSizeKb: Int = 0
) {
    val isEffectiveOffline: Boolean
        get() = !isDeviceOnline || manualOfflinePreview
}

// Firestore Forum Models
@Keep
@IgnoreExtraProperties
data class ForumPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "Genel Tavsiye",
    val travelYear: String = "",
    val vehicleType: String = "",
    val visibility: String = "PUBLIC",
    val likesCount: Long = 0L,
    val commentsCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ForumComment(
    @DocumentId val id: String = "",
    val postId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val body: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LikedPostMarker(
    @DocumentId val id: String = "",
    val postId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

val ForumCategories = listOf(
    "Tümü",
    "Sınır Geçişi",
    "Araç & Yakıt",
    "Konaklama",
    "Mekke & Medine",
    "Genel Tavsiye"
)
