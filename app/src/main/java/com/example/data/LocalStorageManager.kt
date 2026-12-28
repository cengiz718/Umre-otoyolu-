package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

private val Context.umreDataStore: DataStore<Preferences> by preferencesDataStore(name = "arabanla_umre_prefs")

class LocalStorageManager(private val context: Context) {

    private val offlineCacheFile = File(context.filesDir, "offline_cache_umre.json")

    private object Keys {
        val FAVORITES = stringSetPreferencesKey("favorite_guide_ids")
        val CHECKLIST = stringSetPreferencesKey("checked_doc_ids")
        val EXPENSES_JSON = stringPreferencesKey("wallet_expenses_json")
        val LAST_CACHE_SYNC_MS = longPreferencesKey("last_cache_sync_ms")
        val MANUAL_OFFLINE = booleanPreferencesKey("manual_offline_preview")

        // Calculator inputs persisted locally
        val CAR_COUNT = intPreferencesKey("calc_car_count")
        val PERSON_COUNT = intPreferencesKey("calc_person_count")
        val TOTAL_DAYS = intPreferencesKey("calc_total_days")
        val MAKKAH_NIGHTS = intPreferencesKey("calc_makkah_nights")
        val MADINAH_NIGHTS = intPreferencesKey("calc_madinah_nights")
        val USD_TO_TRY = doublePreferencesKey("calc_usd_try")
        val SAR_TO_TRY = doublePreferencesKey("calc_sar_try")
        val JORDAN_PER_PERSON = booleanPreferencesKey("calc_jordan_per_person")
        val MADINAH_ROOM_SAR = doublePreferencesKey("calc_madinah_room_sar")
        val USE_CUSTOM_FUEL = booleanPreferencesKey("calc_use_custom_fuel")
        val FUEL_SLIDER_TRY = doublePreferencesKey("calc_fuel_slider_try")
        val FUEL_CONSUMPTION = doublePreferencesKey("calc_fuel_consumption")
        val FUEL_LITER_PRICE = doublePreferencesKey("calc_fuel_liter_price")
        val ORIGIN_CITY_ID = stringPreferencesKey("origin_city_id")
        val TAWAF_COUNT = intPreferencesKey("tawaf_count")
        val SAY_COUNT = intPreferencesKey("say_count")
        val DEPARTURE_DATE_MS = longPreferencesKey("departure_date_ms")
        val JOD_TO_TRY = doublePreferencesKey("jod_to_try")
        val RESEARCH_JSON = stringPreferencesKey("guide_research_json")
        val RESEARCH_UPDATED_MS = longPreferencesKey("guide_research_updated_ms")
        val TOUR_PRICES_JSON = stringPreferencesKey("tour_prices_json")
        val TOUR_PRICES_UPDATED_MS = longPreferencesKey("tour_prices_updated_ms")
        val ADMIN_TOUR_OFFERS_JSON = stringPreferencesKey("admin_tour_offers_json")
        val APP_THEME_MODE = stringPreferencesKey("app_theme_mode")
        val AEROPACK_ENABLED = booleanPreferencesKey("aeropack_enabled")
        val SMOOTH_ANIMATIONS = booleanPreferencesKey("smooth_animations")
        val QURAN_RECITER_ID = stringPreferencesKey("quran_reciter_id")
        val QURAN_FONT_SIZE = intPreferencesKey("quran_font_size")
        val QURAN_BOOKMARK_SURAH = intPreferencesKey("quran_bookmark_surah")
        val QURAN_COMPLETED_SURAHS = stringSetPreferencesKey("quran_completed_surahs")
        val PARKING_SPOT_JSON = stringPreferencesKey("parking_spot_json")
        val QURAN_MUSHAF_STYLE = stringPreferencesKey("quran_mushaf_style")
        val QURAN_FONT_FAMILY = stringPreferencesKey("quran_font_family")
        val QURAN_COLORED_TAJWID = booleanPreferencesKey("quran_colored_tajwid")
        val APK_DOWNLOAD_URL = stringPreferencesKey("apk_download_url")
        val UPDATE_CHECK_URL = stringPreferencesKey("update_check_url")
    }

    val favoriteGuideIdsFlow: Flow<Set<String>> = context.umreDataStore.data.map { prefs ->
        prefs[Keys.FAVORITES] ?: emptySet()
    }

    val checkedDocIdsFlow: Flow<Set<String>> = context.umreDataStore.data.map { prefs ->
        prefs[Keys.CHECKLIST] ?: emptySet()
    }

    val manualOfflineFlow: Flow<Boolean> = context.umreDataStore.data.map { prefs ->
        prefs[Keys.MANUAL_OFFLINE] ?: false
    }

    val lastCacheSyncMsFlow: Flow<Long> = context.umreDataStore.data.map { prefs ->
        prefs[Keys.LAST_CACHE_SYNC_MS] ?: 0L
    }

    val calculatorInputsFlow: Flow<CalculatorInputs> = context.umreDataStore.data.map { prefs ->
        CalculatorInputs(
            carCount = prefs[Keys.CAR_COUNT] ?: 1,
            personCount = prefs[Keys.PERSON_COUNT] ?: 4,
            totalDays = prefs[Keys.TOTAL_DAYS] ?: 10,
            makkahNights = prefs[Keys.MAKKAH_NIGHTS] ?: 5,
            madinahNights = prefs[Keys.MADINAH_NIGHTS] ?: 3,
            usdToTry = prefs[Keys.USD_TO_TRY] ?: 51.65,
            sarToTry = prefs[Keys.SAR_TO_TRY] ?: 13.75,
            jordanTaxPerPerson = prefs[Keys.JORDAN_PER_PERSON] ?: false,
            madinahRoomSarPerNight = prefs[Keys.MADINAH_ROOM_SAR] ?: 300.0,
            useCustomFuelCalc = prefs[Keys.USE_CUSTOM_FUEL] ?: false,
            fuelSliderTryPerCar = prefs[Keys.FUEL_SLIDER_TRY] ?: 12500.0,
            fuelConsumptionPer100Km = prefs[Keys.FUEL_CONSUMPTION] ?: 7.5,
            fuelPricePerLiterTry = prefs[Keys.FUEL_LITER_PRICE] ?: 42.0,
            originCityId = prefs[Keys.ORIGIN_CITY_ID] ?: "cilvegozu"
        )
    }

    val expensesFlow: Flow<List<WalletExpense>> = context.umreDataStore.data.map { prefs ->
        val raw = prefs[Keys.EXPENSES_JSON] ?: "[]"
        parseExpenses(raw)
    }

    val tawafCountFlow: Flow<Int> = context.umreDataStore.data.map { prefs ->
        prefs[Keys.TAWAF_COUNT] ?: 0
    }

    val sayCountFlow: Flow<Int> = context.umreDataStore.data.map { prefs ->
        prefs[Keys.SAY_COUNT] ?: 0
    }

    val departureDateMsFlow: Flow<Long> = context.umreDataStore.data.map { prefs ->
        prefs[Keys.DEPARTURE_DATE_MS] ?: 0L
    }

    val jodToTryFlow: Flow<Double> = context.umreDataStore.data.map { prefs ->
        prefs[Keys.JOD_TO_TRY] ?: 72.80
    }

    val researchJsonFlow: Flow<String> = context.umreDataStore.data.map { prefs ->
        prefs[Keys.RESEARCH_JSON] ?: ""
    }

    val researchUpdatedMsFlow: Flow<Long> = context.umreDataStore.data.map { prefs ->
        prefs[Keys.RESEARCH_UPDATED_MS] ?: 0L
    }

    suspend fun saveResearchSnapshot(json: String, updatedMs: Long) {
        context.umreDataStore.edit { prefs ->
            prefs[Keys.RESEARCH_JSON] = json
            prefs[Keys.RESEARCH_UPDATED_MS] = updatedMs
        }
    }

    val tourPricesJsonFlow: Flow<String> = context.umreDataStore.data.map { prefs ->
        prefs[Keys.TOUR_PRICES_JSON] ?: ""
    }

    val tourPricesUpdatedMsFlow: Flow<Long> = context.umreDataStore.data.map { prefs ->
        prefs[Keys.TOUR_PRICES_UPDATED_MS] ?: 0L
    }

    suspend fun saveTourComparisonSnapshot(json: String, updatedMs: Long) {
        context.umreDataStore.edit { prefs ->
            prefs[Keys.TOUR_PRICES_JSON] = json
            prefs[Keys.TOUR_PRICES_UPDATED_MS] = updatedMs
        }
    }

    val adminTourOffersJsonFlow: Flow<String> = context.umreDataStore.data.map { prefs ->
        prefs[Keys.ADMIN_TOUR_OFFERS_JSON] ?: ""
    }

    suspend fun saveAdminTourOffersJson(json: String) {
        context.umreDataStore.edit { prefs ->
            prefs[Keys.ADMIN_TOUR_OFFERS_JSON] = json
        }
    }

    val appThemeModeFlow: Flow<String> = context.umreDataStore.data.map { prefs ->
        prefs[Keys.APP_THEME_MODE] ?: "obsidian_gold"
    }

    val aeropackEnabledFlow: Flow<Boolean> = context.umreDataStore.data.map { prefs ->
        prefs[Keys.AEROPACK_ENABLED] ?: true
    }

    val smoothAnimationsFlow: Flow<Boolean> = context.umreDataStore.data.map { prefs ->
        prefs[Keys.SMOOTH_ANIMATIONS] ?: true
    }

    val quranReciterIdFlow: Flow<String> = context.umreDataStore.data.map { prefs ->
        prefs[Keys.QURAN_RECITER_ID] ?: "alafasy"
    }

    val quranFontSizeFlow: Flow<Int> = context.umreDataStore.data.map { prefs ->
        prefs[Keys.QURAN_FONT_SIZE] ?: 26
    }

    val quranBookmarkSurahFlow: Flow<Int> = context.umreDataStore.data.map { prefs ->
        prefs[Keys.QURAN_BOOKMARK_SURAH] ?: 1
    }

    val quranCompletedSurahsFlow: Flow<Set<String>> = context.umreDataStore.data.map { prefs ->
        prefs[Keys.QURAN_COMPLETED_SURAHS] ?: emptySet()
    }

    suspend fun setAppThemeMode(modeId: String) {
        context.umreDataStore.edit { it[Keys.APP_THEME_MODE] = modeId }
    }

    suspend fun setAeropackEnabled(enabled: Boolean) {
        context.umreDataStore.edit { it[Keys.AEROPACK_ENABLED] = enabled }
    }

    suspend fun setSmoothAnimations(enabled: Boolean) {
        context.umreDataStore.edit { it[Keys.SMOOTH_ANIMATIONS] = enabled }
    }

    suspend fun setQuranReciterId(reciterId: String) {
        context.umreDataStore.edit { it[Keys.QURAN_RECITER_ID] = reciterId }
    }

    suspend fun setQuranFontSize(sizeSp: Int) {
        context.umreDataStore.edit { it[Keys.QURAN_FONT_SIZE] = sizeSp.coerceIn(20, 38) }
    }

    suspend fun setQuranBookmarkSurah(surahNumber: Int) {
        context.umreDataStore.edit { it[Keys.QURAN_BOOKMARK_SURAH] = surahNumber.coerceIn(1, 114) }
    }

    suspend fun toggleQuranSurahCompleted(surahNumber: Int) {
        val key = surahNumber.toString()
        context.umreDataStore.edit { prefs ->
            val current = (prefs[Keys.QURAN_COMPLETED_SURAHS] ?: emptySet()).toMutableSet()
            if (!current.add(key)) current.remove(key)
            prefs[Keys.QURAN_COMPLETED_SURAHS] = current
        }
    }

    suspend fun resetQuranProgress() {
        context.umreDataStore.edit { prefs ->
            prefs[Keys.QURAN_COMPLETED_SURAHS] = emptySet()
            prefs[Keys.QURAN_BOOKMARK_SURAH] = 1
        }
    }

    val quranMushafStyleFlow: Flow<String> = context.umreDataStore.data.map { prefs ->
        prefs[Keys.QURAN_MUSHAF_STYLE] ?: "diyanet"
    }

    val quranFontFamilyFlow: Flow<String> = context.umreDataStore.data.map { prefs ->
        prefs[Keys.QURAN_FONT_FAMILY] ?: "amiri"
    }

    val quranColoredTajwidFlow: Flow<Boolean> = context.umreDataStore.data.map { prefs ->
        prefs[Keys.QURAN_COLORED_TAJWID] ?: true
    }

    val apkDownloadUrlFlow: Flow<String> = context.umreDataStore.data.map { prefs ->
        prefs[Keys.APK_DOWNLOAD_URL] ?: DEFAULT_APK_DOWNLOAD_URL
    }

    val updateCheckUrlFlow: Flow<String> = context.umreDataStore.data.map { prefs ->
        prefs[Keys.UPDATE_CHECK_URL] ?: ""
    }

    suspend fun setQuranMushafStyle(style: String) {
        context.umreDataStore.edit { it[Keys.QURAN_MUSHAF_STYLE] = style }
    }

    suspend fun setQuranFontFamily(family: String) {
        context.umreDataStore.edit { it[Keys.QURAN_FONT_FAMILY] = family }
    }

    suspend fun setQuranColoredTajwid(enabled: Boolean) {
        context.umreDataStore.edit { it[Keys.QURAN_COLORED_TAJWID] = enabled }
    }

    suspend fun setApkDownloadUrl(url: String) {
        context.umreDataStore.edit { it[Keys.APK_DOWNLOAD_URL] = url.trim().ifBlank { DEFAULT_APK_DOWNLOAD_URL } }
    }

    suspend fun setUpdateCheckUrl(url: String) {
        context.umreDataStore.edit { it[Keys.UPDATE_CHECK_URL] = url.trim() }
    }

    companion object {
        const val DEFAULT_APK_DOWNLOAD_URL =
            "https://ais-pre-hwixzkueavuyaeyeftaa67-13286586836.europe-west2.run.app"
    }

    val parkingSpotFlow: Flow<ParkingSpotRecord?> = context.umreDataStore.data.map { prefs ->
        val raw = prefs[Keys.PARKING_SPOT_JSON] ?: return@map null
        ParkingSpotRecord.fromJson(raw)
    }

    suspend fun saveParkingSpot(record: ParkingSpotRecord) {
        context.umreDataStore.edit { prefs ->
            prefs[Keys.PARKING_SPOT_JSON] = record.toJson()
        }
    }

    suspend fun clearParkingSpot() {
        context.umreDataStore.edit { prefs ->
            prefs.remove(Keys.PARKING_SPOT_JSON)
        }
    }

    suspend fun setTawafCount(count: Int) {
        context.umreDataStore.edit { it[Keys.TAWAF_COUNT] = count.coerceIn(0, 7) }
    }

    suspend fun setSayCount(count: Int) {
        context.umreDataStore.edit { it[Keys.SAY_COUNT] = count.coerceIn(0, 7) }
    }

    suspend fun setDepartureDateMs(millis: Long) {
        context.umreDataStore.edit { it[Keys.DEPARTURE_DATE_MS] = millis }
    }

    suspend fun setJodToTry(rate: Double) {
        if (rate > 0) context.umreDataStore.edit { it[Keys.JOD_TO_TRY] = rate }
    }

    suspend fun toggleFavorite(id: String) {
        context.umreDataStore.edit { prefs ->
            val current = (prefs[Keys.FAVORITES] ?: emptySet()).toMutableSet()
            if (!current.add(id)) current.remove(id)
            prefs[Keys.FAVORITES] = current
        }
    }

    suspend fun toggleChecklistItem(id: String) {
        context.umreDataStore.edit { prefs ->
            val current = (prefs[Keys.CHECKLIST] ?: emptySet()).toMutableSet()
            if (!current.add(id)) current.remove(id)
            prefs[Keys.CHECKLIST] = current
        }
    }

    suspend fun resetChecklist() {
        context.umreDataStore.edit { prefs ->
            prefs[Keys.CHECKLIST] = emptySet()
        }
    }

    suspend fun setManualOffline(enabled: Boolean) {
        context.umreDataStore.edit { prefs ->
            prefs[Keys.MANUAL_OFFLINE] = enabled
        }
    }

    suspend fun saveCalculatorInputs(inputs: CalculatorInputs) {
        context.umreDataStore.edit { prefs ->
            prefs[Keys.CAR_COUNT] = inputs.carCount
            prefs[Keys.PERSON_COUNT] = inputs.personCount
            prefs[Keys.TOTAL_DAYS] = inputs.totalDays
            prefs[Keys.MAKKAH_NIGHTS] = inputs.makkahNights
            prefs[Keys.MADINAH_NIGHTS] = inputs.madinahNights
            prefs[Keys.USD_TO_TRY] = inputs.usdToTry
            prefs[Keys.SAR_TO_TRY] = inputs.sarToTry
            prefs[Keys.JORDAN_PER_PERSON] = inputs.jordanTaxPerPerson
            prefs[Keys.MADINAH_ROOM_SAR] = inputs.madinahRoomSarPerNight
            prefs[Keys.USE_CUSTOM_FUEL] = inputs.useCustomFuelCalc
            prefs[Keys.FUEL_SLIDER_TRY] = inputs.fuelSliderTryPerCar
            prefs[Keys.FUEL_CONSUMPTION] = inputs.fuelConsumptionPer100Km
            prefs[Keys.FUEL_LITER_PRICE] = inputs.fuelPricePerLiterTry
            prefs[Keys.ORIGIN_CITY_ID] = inputs.originCityId
        }
    }

    suspend fun saveExpenses(expenses: List<WalletExpense>) {
        val arr = JSONArray()
        expenses.forEach { e ->
            arr.put(JSONObject().apply {
                put("id", e.id)
                put("category", e.category.name)
                put("amount", e.amount)
                put("currency", e.currency.name)
                put("note", e.note)
                put("dateMillis", e.dateMillis)
            })
        }
        context.umreDataStore.edit { prefs ->
            prefs[Keys.EXPENSES_JSON] = arr.toString()
        }
    }

    suspend fun cacheSeedJsonOffline(): Pair<AppSeedData, Int> = withContext(Dispatchers.IO) {
        val rawJson = context.assets.open("umre_data.json").bufferedReader().use { it.readText() }
        offlineCacheFile.writeText(rawJson)
        val sizeKb = ((rawJson.toByteArray().size) / 1024).coerceAtLeast(1)
        val now = System.currentTimeMillis()
        context.umreDataStore.edit { prefs ->
            prefs[Keys.LAST_CACHE_SYNC_MS] = now
        }
        SeedDataParser.parse(rawJson) to sizeKb
    }

    suspend fun loadSeedDataPreferringCache(): Pair<AppSeedData, Int> = withContext(Dispatchers.IO) {
        if (offlineCacheFile.exists() && offlineCacheFile.length() > 100L) {
            val cached = offlineCacheFile.readText()
            val sizeKb = ((cached.toByteArray().size) / 1024).coerceAtLeast(1)
            return@withContext SeedDataParser.parse(cached) to sizeKb
        }
        cacheSeedJsonOffline()
    }

    private fun parseExpenses(raw: String): List<WalletExpense> {
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                val cat = ExpenseCategory.entries.firstOrNull { it.name == obj.optString("category") }
                    ?: ExpenseCategory.FUEL
                val cur = CurrencyCode.entries.firstOrNull { it.name == obj.optString("currency") }
                    ?: CurrencyCode.TRY
                WalletExpense(
                    id = obj.optString("id"),
                    category = cat,
                    amount = obj.optDouble("amount", 0.0),
                    currency = cur,
                    note = obj.optString("note", ""),
                    dateMillis = obj.optLong("dateMillis", System.currentTimeMillis())
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}

object SeedDataParser {
    fun parse(rawJson: String): AppSeedData {
        val root = JSONObject(rawJson)
        val t = root.getJSONObject("tariffs")
        val out = t.getJSONObject("outbound")
        val inb = t.getJSONObject("inbound")
        val stay = t.getJSONObject("stay")
        val cmp = t.getJSONObject("flightTourComparison")

        val tariffs = TariffConfig(
            defaultUsdToTry = t.getDouble("defaultUsdToTry"),
            defaultSarToTry = t.getDouble("defaultSarToTry"),
            trExitFeeTryPerPerson = out.getDouble("trExitFeeTryPerPerson"),
            syriaVehicleEntryUsdPerCar = out.getDouble("syriaVehicleEntryUsdPerCar"),
            syriaTransitVisaUsdPerPerson = out.getDouble("syriaTransitVisaUsdPerPerson"),
            syriaVehicleExitUsdPerCar = out.getDouble("syriaVehicleExitUsdPerCar"),
            jordanInsuranceUsdPerCar = out.getDouble("jordanInsuranceUsdPerCar"),
            jordanEntryTaxUsdPerUnit = out.getDouble("jordanEntryTaxUsdPerUnit"),
            saudiInsuranceSarPerCar = out.getDouble("saudiInsuranceSarPerCar"),
            saudiVisaUsdPerPerson = out.getDouble("saudiVisaUsdPerPerson"),
            returnJordanEntryTaxUsdPerUnit = inb.getDouble("jordanEntryTaxUsdPerUnit"),
            returnSyriaVehicleEntryUsdPerCar = inb.getDouble("syriaVehicleEntryUsdPerCar"),
            returnSyriaTransitVisaUsdPerPerson = inb.getDouble("syriaTransitVisaUsdPerPerson"),
            returnSyriaVehicleExitUsdPerCar = inb.getDouble("syriaVehicleExitUsdPerCar"),
            makkahRoomSarPerNight = stay.getDouble("makkahRoomSarPerNight"),
            dailyFoodSarPerPerson = stay.getDouble("dailyFoodSarPerPerson"),
            madinahRoomMinSar = stay.getDouble("madinahRoomMinSar"),
            madinahRoomMaxSar = stay.getDouble("madinahRoomMaxSar"),
            madinahRoomDefaultSar = stay.getDouble("madinahRoomDefaultSar"),
            roomCapacity = stay.getInt("roomCapacity"),
            fuelMinTryPerCar = stay.getDouble("fuelMinTryPerCar"),
            fuelMaxTryPerCar = stay.getDouble("fuelMaxTryPerCar"),
            fuelDefaultTryPerCar = stay.getDouble("fuelDefaultTryPerCar"),
            flightTourMinUsdPerPerson = cmp.getDouble("minUsdPerPerson"),
            flightTourMaxUsdPerPerson = cmp.getDouble("maxUsdPerPerson")
        )

        val originCities = root.getJSONArray("originCities").let { arr ->
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                OriginCity(o.getString("id"), o.getString("name"), o.getInt("extraKmToBorder"))
            }
        }

        val routeStops = root.getJSONArray("routeStops").let { arr ->
            (0 until arr.length()).map { i ->
                val s = arr.getJSONObject(i)
                RouteStop(
                    id = s.getString("id"),
                    order = s.getInt("order"),
                    name = s.getString("name"),
                    country = s.getString("country"),
                    countryCode = s.getString("countryCode"),
                    legKmToNext = s.getInt("legKmToNext"),
                    estimatedDriveHours = s.getString("estimatedDriveHours"),
                    legDriveHours = s.getString("legDriveHours"),
                    roadCondition = s.getString("roadCondition"),
                    borderWarning = s.getString("borderWarning"),
                    fuelAndBreak = s.getString("fuelAndBreak"),
                    lat = s.getDouble("lat"),
                    lng = s.getDouble("lng"),
                    isBorder = s.getBoolean("isBorder")
                )
            }
        }

        val guideItems = root.getJSONArray("guideItems").let { arr ->
            (0 until arr.length()).map { i ->
                val g = arr.getJSONObject(i)
                GuideItem(
                    id = g.getString("id"),
                    city = g.getString("city"),
                    country = g.getString("country"),
                    category = g.getString("category"),
                    title = g.getString("title"),
                    subtitle = g.getString("subtitle"),
                    description = g.getString("description"),
                    priceRange = g.getString("priceRange"),
                    parking = g.getBoolean("parking"),
                    familyFriendly = g.getBoolean("familyFriendly"),
                    haramAccess = g.getString("haramAccess"),
                    tip = g.getString("tip"),
                    imageKey = g.getString("imageKey")
                )
            }
        }

        val checklistItems = root.getJSONArray("checklistItems").let { arr ->
            (0 until arr.length()).map { i ->
                val c = arr.getJSONObject(i)
                ChecklistItem(
                    id = c.getString("id"),
                    category = c.getString("category"),
                    title = c.getString("title"),
                    detail = c.getString("detail"),
                    critical = c.getBoolean("critical")
                )
            }
        }

        val emergencyContacts = root.getJSONArray("emergencyContacts").let { arr ->
            (0 until arr.length()).map { i ->
                val e = arr.getJSONObject(i)
                EmergencyContact(
                    id = e.getString("id"),
                    country = e.getString("country"),
                    title = e.getString("title"),
                    number = e.getString("number"),
                    note = e.getString("note")
                )
            }
        }

        val phrasebook = root.optJSONArray("phrasebook")?.let { arr ->
            (0 until arr.length()).map { i ->
                val p = arr.getJSONObject(i)
                PhraseItem(
                    id = p.getString("id"),
                    category = p.getString("category"),
                    tr = p.getString("tr"),
                    ar = p.getString("ar"),
                    pronunciation = p.getString("pronunciation"),
                    en = p.getString("en")
                )
            }
        } ?: emptyList()

        return AppSeedData(
            tariffs = tariffs,
            originCities = originCities,
            routeStops = routeStops,
            guideItems = guideItems,
            checklistItems = checklistItems,
            emergencyContacts = emergencyContacts,
            phrasebook = phrasebook
        )
    }
}

data class ParkingSpotRecord(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float = 0f,
    val savedAtMs: Long = System.currentTimeMillis(),
    val cityTag: String = "Mekke",
    val note: String = "",
    val photoPath: String = ""
) {
    fun toJson(): String = JSONObject().apply {
        put("latitude", latitude)
        put("longitude", longitude)
        put("accuracyMeters", accuracyMeters.toDouble())
        put("savedAtMs", savedAtMs)
        put("cityTag", cityTag)
        put("note", note)
        put("photoPath", photoPath)
    }.toString()

    companion object {
        fun fromJson(raw: String): ParkingSpotRecord? = try {
            val o = JSONObject(raw)
            ParkingSpotRecord(
                latitude = o.getDouble("latitude"),
                longitude = o.getDouble("longitude"),
                accuracyMeters = o.optDouble("accuracyMeters", 0.0).toFloat(),
                savedAtMs = o.optLong("savedAtMs", 0L),
                cityTag = o.optString("cityTag", "Mekke"),
                note = o.optString("note", ""),
                photoPath = o.optString("photoPath", "")
            )
        } catch (_: Exception) {
            null
        }
    }
}
