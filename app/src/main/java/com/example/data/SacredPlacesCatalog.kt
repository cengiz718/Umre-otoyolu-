package com.example.data

import com.example.R

enum class SacredCity(val id: String, val label: String) {
    ALL("all", "Tümü (105)"),
    MAKKAH("makkah", "Mekke-i Mükerreme"),
    MADINAH("madinah", "Medine-i Münevvere"),
    BADR_UHUD("badr_uhud", "Uhud & Bedir"),
    HIJAZ("hijaz", "Hicaz & Mikat")
}

enum class SacredImageKey {
    KAABA,
    NABAWI,
    UHUD,
    BADR,
    HIRA_ARAFAT,
    MAKKAH_SKY,
    MADINAH_SKY;

    fun drawableRes(): Int = when (this) {
        KAABA -> R.drawable.img_sacred_kaaba_1798467095666
        NABAWI -> R.drawable.img_sacred_nabawi_1798467095827
        UHUD -> R.drawable.img_sacred_uhud_1798467096371
        BADR -> R.drawable.img_sacred_badr_1798467096102
        HIRA_ARAFAT -> R.drawable.img_sacred_hira_arafat_1798467097417
        MAKKAH_SKY -> R.drawable.img_guide_makkah
        MADINAH_SKY -> R.drawable.img_guide_madinah
    }
}

data class SacredPlace(
    val id: String,
    val index: Int,
    val name: String,
    val arabicName: String,
    val city: SacredCity,
    val category: String,
    val latitude: Double,
    val longitude: Double,
    val audioSummary: String,
    val detail: String,
    val visitingTip: String,
    val imageKey: SacredImageKey
)

object SacredPlacesCatalog {

    val allPlaces: List<SacredPlace> by lazy {
        val raw = makkahSacredPlaces + madinahAndHijazSacredPlaces
        raw.mapIndexed { idx, p -> p.copy(index = idx + 1) }
    }

    fun filter(city: SacredCity, query: String): List<SacredPlace> {
        val q = query.trim().lowercase()
        return allPlaces.filter { place ->
            val cityMatch = city == SacredCity.ALL || place.city == city
            val queryMatch = q.isEmpty() ||
                place.name.lowercase().contains(q) ||
                place.category.lowercase().contains(q) ||
                place.detail.lowercase().contains(q) ||
                place.arabicName.contains(q)
            cityMatch && queryMatch
        }
    }

    fun distanceMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6_371_000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
            Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
            Math.sin(dLon / 2) * Math.sin(dLon / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return r * c
    }

    fun formatDistance(meters: Double): String = when {
        meters < 1000 -> "${meters.toInt()} m"
        else -> "${"%.1f".format(meters / 1000.0)} km"
    }

    fun nearestTo(lat: Double, lng: Double): Pair<SacredPlace, Double>? {
        return allPlaces.minByOrNull { distanceMeters(lat, lng, it.latitude, it.longitude) }
            ?.let { it to distanceMeters(lat, lng, it.latitude, it.longitude) }
    }
}
