package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.ui.graphics.vector.ImageVector

enum class PlaceCategory(
    val id: String,
    val label: String,
    val mapsKeyword: String,
    val icon: ImageVector
) {
    ALL("all", "Tümü", "umrah services", Icons.Rounded.Search),
    HOTEL("hotel", "Otel", "hotel", Icons.Rounded.Hotel),
    RESTAURANT("restaurant", "Restoran", "restaurant", Icons.Rounded.Restaurant),
    SHOPPING("shopping", "Alışveriş", "shopping mall supermarket", Icons.Rounded.ShoppingBag),
    FUEL("fuel", "Yakıt İstasyonu", "gas station", Icons.Rounded.LocalGasStation);

    companion object {
        fun fromId(id: String): PlaceCategory =
            entries.firstOrNull { it.id == id } ?: ALL
    }
}

data class SearchablePlace(
    val id: String,
    val name: String,
    val category: PlaceCategory,
    val city: String,
    val districtOrRoute: String,
    val priceHint: String,
    val ratingHint: String,
    val description: String,
    val tip: String,
    val mapsQuery: String,
    val tags: List<String> = emptyList(),
    val isAiResult: Boolean = false
)

object PlaceSearchRepository {

    val cityFilters = listOf(
        "Tümü",
        "Yakınımda",
        "Mekke",
        "Medine",
        "Tebük",
        "Amman",
        "Şam",
        "Yol Üzeri"
    )

    val curatedPlaces: List<SearchablePlace> = listOf(
        // ---------------- OTEL ----------------
        SearchablePlace(
            id = "hotel_elaf_sagryah",
            name = "Elaf Al Sagryah Hotel",
            category = PlaceCategory.HOTEL,
            city = "Mekke",
            districtOrRoute = "Aziziye / Harem Bağlantı Hattı",
            priceHint = "Ekonomik - Orta • ~160-280 SAR/gece",
            ratingHint = "Aile & Araçlı Umreci Tavsiyesi",
            description = "Kendi aracıyla gelen Türk umrecilerin sık tercih ettiği, Harem'e servis ve taksi ulaşımı kolay, temiz aile oteli.",
            tip = "Giriş öncesi ücretsiz/yakın otopark durumunu ve servis saatlerini resepsiyondan teyit edin.",
            mapsQuery = "Elaf Al Sagryah Hotel Makkah",
            tags = listOf("otopark", "servis", "aile", "türk", "aziziye", "ekonomik")
        ),
        SearchablePlace(
            id = "hotel_voco_makkah",
            name = "voco Makkah (IHG)",
            category = PlaceCategory.HOTEL,
            city = "Mekke",
            districtOrRoute = "İbrahim Al Khalil Cad.",
            priceHint = "Orta • ~250-450 SAR/gece",
            ratingHint = "Geniş Otopark & 7/24 Ring",
            description = "Modern odaları, düzenli 24 saat Harem ring servisi ve geniş yer altı otoparkıyla araçlı aileler için ideal.",
            tip = "Ramazan ve sömestr dışında erken rezervasyonda çok uygun fiyat yakalanır.",
            mapsQuery = "voco Makkah hotel",
            tags = listOf("otopark", "ring", "modern", "ihg", "aile")
        ),
        SearchablePlace(
            id = "hotel_clock_tower",
            name = "Makkah Clock Royal Tower (Abraj Al Bait)",
            category = PlaceCategory.HOTEL,
            city = "Mekke",
            districtOrRoute = "Harem-i Şerif Karşısı",
            priceHint = "Üst Segment • ~850+ SAR/gece",
            ratingHint = "Harem'e Sıfır Konum",
            description = "Doğrudan Mescid-i Haram avlusuna çıkan, alt katında dev AVM ve yemek katı bulunan simge tesis.",
            tip = "Harem çevresi araç trafiğine kapalıdır; aracınızı Kudai/Aziziye otoparkına bırakıp ring ile çıkın.",
            mapsQuery = "Makkah Clock Royal Tower A Fairmont Hotel",
            tags = listOf("harem sıfır", "lüks", "avm", "kabe manzaralı")
        ),
        SearchablePlace(
            id = "hotel_pullman_madinah",
            name = "Pullman Zamzam Madinah",
            category = PlaceCategory.HOTEL,
            city = "Medine",
            districtOrRoute = "Merkeziye (Bab Es-Selam Yakını)",
            priceHint = "Orta - Üst • ~480-780 SAR/gece",
            ratingHint = "Mescid-i Nebevi'ye 150 m",
            description = "Mescid-i Nebevi'ye yürüme mesafesinde, geniş aile odaları ve düzenli yer altı otopark girişine sahip.",
            tip = "Araçla gelirken Merkeziye tünel girişlerini ve otel otopark kartını check-in sırasında alın.",
            mapsQuery = "Pullman Zamzam Madinah",
            tags = listOf("yürüme", "merkeziye", "otopark", "aile", "nebevi")
        ),
        SearchablePlace(
            id = "hotel_emaar_madinah",
            name = "Emaar Royal Hotel Al Madinah",
            category = PlaceCategory.HOTEL,
            city = "Medine",
            districtOrRoute = "Kuzey Merkeziye",
            priceHint = "Ekonomik - Orta • ~320-520 SAR/gece",
            ratingHint = "Fiyat / Performans",
            description = "Kadınlar girişine yakın konumu, Türk kafilelerinin aşina olduğu kahvaltısı ve yürüyüş kolaylığıyla öne çıkar.",
            tip = "Cuma yoğunluğunda araç çıkışları yavaşlayabilir; otoparkı önceden planlayın.",
            mapsQuery = "Emaar Royal Hotel Al Madinah",
            tags = listOf("merkeziye", "uygun", "kahvaltı", "aile")
        ),
        SearchablePlace(
            id = "hotel_tabuk_hgi",
            name = "Hilton Garden Inn Tabuk",
            category = PlaceCategory.HOTEL,
            city = "Tebük",
            districtOrRoute = "Kral Fahd Bulvarı",
            priceHint = "Orta • ~280-420 SAR/gece",
            ratingHint = "Sınır Sonrası En İyi Mola",
            description = "Ürdün-Suudi sınırından (Halat Ammar) geçtikten sonra güvenli, geniş otoparklı ve dinlendirici konaklama.",
            tip = "Medine öncesi yorgunluğu atmak ve ertesi sabah dinç çıkmak için en ideal ara duraktır.",
            mapsQuery = "Hilton Garden Inn Tabuk",
            tags = listOf("mola", "güvenli", "otopark", "sınır sonrası")
        ),
        SearchablePlace(
            id = "hotel_amman_stop",
            name = "Amman Çevre Yolu Aile Otelleri",
            category = PlaceCategory.HOTEL,
            city = "Amman",
            districtOrRoute = "Ring Road / Airport Highway",
            priceHint = "Orta • ~45-85 JOD/gece",
            ratingHint = "Transit Konaklama",
            description = "Şehir içi trafiğe girmeden konaklanabilen, kapalı/güvenli otoparklı transit oteller bölgesi.",
            tip = "Suriye-Ürdün geçişinden sonra gece sürüşü yapmamak için Amman'da konaklamanız önerilir.",
            mapsQuery = "hotels near Airport Road Amman Jordan parking",
            tags = listOf("transit", "otopark", "ürdün", "mola")
        ),
        SearchablePlace(
            id = "hotel_damascus_center",
            name = "Şam Merkez / Güney Çıkış Otelleri",
            category = PlaceCategory.HOTEL,
            city = "Şam",
            districtOrRoute = "M5 Güney Aksı",
            priceHint = "Ekonomik • ~40-75 USD/gece",
            ratingHint = "İlk Gece Durağı",
            description = "Cilvegözü girişi sonrası Ürdün sınırına (Nasib) sabah erken devam etmek isteyenler için konaklama bölgesi.",
            tip = "Rezervasyon öncesi güncel güvenlik ve yol açık saatlerini konsolosluk duyurularından teyit edin.",
            mapsQuery = "hotels Damascus Syria",
            tags = listOf("suriye", "ilk durak", "otopark")
        ),

        // ---------------- RESTORAN ----------------
        SearchablePlace(
            id = "food_albaik_makkah",
            name = "Al-Baik (Mekke)",
            category = PlaceCategory.RESTAURANT,
            city = "Mekke",
            districtOrRoute = "Abraj Al Bait & Aziziye Şubeleri",
            priceHint = "Ekonomik • 18-32 SAR/kişi",
            ratingHint = "Suudi Arabistan Klasiği",
            description = "Hızlı, uygun fiyatlı, temiz ve ailece yenebilecek çıtır tavuk ve deniz ürünü menüleriyle ünlü.",
            tip = "Akşam namazı sonrası sıra uzayabilir; Aziziye araçlı şubelerini tercih etmek daha hızlıdır.",
            mapsQuery = "Al Baik Makkah",
            tags = listOf("ucuz", "hızlı", "tavuk", "aile", "albaik")
        ),
        SearchablePlace(
            id = "food_albaik_madinah",
            name = "Al-Baik (Medine)",
            category = PlaceCategory.RESTAURANT,
            city = "Medine",
            districtOrRoute = "Mescid-i Nebevi Çevresi & Al Noor Mall",
            priceHint = "Ekonomik • 18-32 SAR/kişi",
            ratingHint = "Hızlı & Doyurucu",
            description = "Merkeziye çevresinde ve ana yol üzerindeki şubeleriyle umrecilerin en çok tercih ettiği ekonomik lezzet.",
            tip = "Mobil uygulamadan önceden sipariş vermek bekleme süresini azaltır.",
            mapsQuery = "Al Baik Madinah",
            tags = listOf("ucuz", "hızlı", "albaik", "aile")
        ),
        SearchablePlace(
            id = "food_turkish_makkah",
            name = "Türk Mutfağı & Kebap Restoranları (Aziziye)",
            category = PlaceCategory.RESTAURANT,
            city = "Mekke",
            districtOrRoute = "Aziziye & Mahbesül Cin",
            priceHint = "Orta • 35-70 SAR/kişi",
            ratingHint = "Çorba, Pide & Türk Çayı",
            description = "Uzun yoldan sonra mercimek çorbası, ızgara, döner ve demli çay arayan aileler için Türk işletmeleri.",
            tip = "Yol üstü park imkanı sunan Aziziye caddesi şubeleri araçlı gruplara çok rahattır.",
            mapsQuery = "Turkish restaurant Aziziyah Makkah",
            tags = listOf("türk", "çorba", "kebap", "çay", "helal", "aile")
        ),
        SearchablePlace(
            id = "food_altazaj",
            name = "Al Tazaj (Izgara Tavuk & Pilav)",
            category = PlaceCategory.RESTAURANT,
            city = "Medine",
            districtOrRoute = "Kral Abdullah Çevre Yolu",
            priceHint = "Ekonomik - Orta • 28-48 SAR/kişi",
            ratingHint = "Sağlıklı & Hafif",
            description = "Kızartma yerine kömür ateşinde ızgara tavuk, kabsa pilav ve taze salata sunan Suudi zincir.",
            tip = "Çocuklu ve yaşlı yolcular için ağır olmayan iyi bir akşam yemeği seçeneğidir.",
            mapsQuery = "Al Tazaj Madinah",
            tags = listOf("ızgara", "pilav", "sağlıklı", "aile")
        ),
        SearchablePlace(
            id = "food_herfy_kudu",
            name = "Kudu & Herfy (Otoyol Şubeleri)",
            category = PlaceCategory.RESTAURANT,
            city = "Yol Üzeri",
            districtOrRoute = "Tebük – Medine – Mekke Otoyolları",
            priceHint = "Ekonomik • 22-40 SAR/kişi",
            ratingHint = "Drive-Thru & 24 Saat",
            description = "SASCO ve büyük akaryakıt istasyonlarının içinde yer alan, kahvaltı ve sandviç sunan temiz zincirler.",
            tip = "Uzun çöl sürüşünde arabadan inmeden hızlı kahve ve sıcak sandviç almak için idealdir.",
            mapsQuery = "Kudu restaurant Highway Saudi Arabia",
            tags = listOf("otoyol", "hızlı", "24 saat", "kahvaltı", "drive thru")
        ),
        SearchablePlace(
            id = "food_hashem_amman",
            name = "Hashem Restaurant & Amman Lokantaları",
            category = PlaceCategory.RESTAURANT,
            city = "Amman",
            districtOrRoute = "Amman Downtown / Ring Bağlantısı",
            priceHint = "Çok Ekonomik • 4-8 JOD/kişi",
            ratingHint = "Geleneksel Humus & Falafel",
            description = "Ürdün'ün en meşhur geleneksel humus, falafel ve taze ekmek sofrası; sıcak çayı da çok sevilir.",
            tip = "Nakit Ürdün Dinarı (JOD) bulundurmanız ödemeyi hızlandırır.",
            mapsQuery = "Hashem Restaurant Downtown Amman",
            tags = listOf("ürdün", "falafel", "humus", "geleneksel", "ekonomik")
        ),
        SearchablePlace(
            id = "food_tabuk_grill",
            name = "Tebük Izgara & Çorba Tesisleri",
            category = PlaceCategory.RESTAURANT,
            city = "Tebük",
            districtOrRoute = "Kral Fahd / Otoyol Girişi",
            priceHint = "Ekonomik - Orta • 25-50 SAR/kişi",
            ratingHint = "Dinlenme & Yemek",
            description = "Sınır geçişi yorgunluğu sonrası taze ekmek, kuzu ızgara, mandi ve çay bulabileceğiniz geniş mekanlar.",
            tip = "Mekke/Medine'ye devam etmeden önce sıcak yemek ve su stoğu yapın.",
            mapsQuery = "best family restaurant Tabuk Saudi Arabia",
            tags = listOf("tebük", "mandi", "ızgara", "aile", "mola")
        ),

        // ---------------- ALIŞVERİŞ ----------------
        SearchablePlace(
            id = "shop_bindawood",
            name = "Bin Dawood Hipermarket",
            category = PlaceCategory.SHOPPING,
            city = "Mekke",
            districtOrRoute = "Abraj Al Bait & Aziziye Şubeleri",
            priceHint = "Uygun Market Fiyatları",
            ratingHint = "İhram, Su & Gıda",
            description = "İhram seti, seccade, kişisel bakım, taze meyve, su, atıştırmalık ve dönüş hediyelikleri tek çatı altında.",
            tip = "Büyük şişe su ve yol atıştırmalıklarını Harem önü büfeleri yerine buradan almak ciddi tasarruf sağlar.",
            mapsQuery = "BinDawood Makkah",
            tags = listOf("market", "ihram", "su", "hediyelik", "gıda", "ucuz")
        ),
        SearchablePlace(
            id = "shop_abraj_mall",
            name = "Abraj Al Bait & Makkah Mall",
            category = PlaceCategory.SHOPPING,
            city = "Mekke",
            districtOrRoute = "Harem Çevresi / Al-Owali",
            priceHint = "Orta - Üst • Tüm Markalar",
            ratingHint = "Klimalı Modern AVM",
            description = "Giyim, elektronik, parfüm, misk, tesbih, takke ve geniş yemek katı bulunan büyük alışveriş merkezleri.",
            tip = "Otopark kolaylığı için Makkah Mall'u, Harem sonrası hızlı ihtiyaç için Abraj Al Bait'i seçin.",
            mapsQuery = "Makkah Mall",
            tags = listOf("avm", "giyim", "misk", "hediyelik", "otopark")
        ),
        SearchablePlace(
            id = "shop_madinah_dates",
            name = "Medine Merkez Hurma Pazarı (Suk et-Temr)",
            category = PlaceCategory.SHOPPING,
            city = "Medine",
            districtOrRoute = "Mescid-i Nebevi Güneyi / Kuba Yolu",
            priceHint = "Acve, Medjool, Sukkari • Pazarlığa Açık",
            ratingHint = "Orijinal Medine Hurması",
            description = "Doğrudan bahçe üreticilerinden taze Acve, Sukkari, Safavi ve Medjool hurması tadıp vakumlu paketletebilirsiniz.",
            tip = "Türkiye dönüşünde aracın bagajında bozulmaması için serin/klima alanına ve vakumlu kutuya koyun.",
            mapsQuery = "Central Date Market Madinah",
            tags = listOf("hurma", "acve", "hediyelik", "toptan", "ucuz", "pazar")
        ),
        SearchablePlace(
            id = "shop_alnoor_mall",
            name = "Al Noor Mall (Medine)",
            category = PlaceCategory.SHOPPING,
            city = "Medine",
            districtOrRoute = "Kral Abdullah Çevre Yolu",
            priceHint = "Tüm Bütçeler",
            ratingHint = "Geniş Otopark & Market",
            description = "Ailece rahat gezilebilen, içinde hipermarket, eczane, çocuk oyun alanı ve yemek katı bulunan en büyük AVM.",
            tip = "Merkeziye trafiğine girmeden arabanızla kolayca park edip tüm dönüş alışverişinizi yapabilirsiniz.",
            mapsQuery = "Al Noor Mall Madinah",
            tags = listOf("avm", "eczane", "hipermarket", "aile", "otopark")
        ),
        SearchablePlace(
            id = "shop_othaim",
            name = "Abdullah Al-Othaim Markets",
            category = PlaceCategory.SHOPPING,
            city = "Yol Üzeri",
            districtOrRoute = "Tebük, Medine, Cidde ve Otoyol Girişleri",
            priceHint = "Ekonomik Toptan Market",
            ratingHint = "Yol Erzağı İçin İdeal",
            description = "Suudi Arabistan genelinde uygun fiyatlı gıda, termos, buz kutusu, çocuk bezi ve içecek bulabileceğiniz zincir.",
            tip = "Türkiye'ye dönüş öncesi toplu hurma/kahve/çikolata alışverişinde en iyi fiyatları sunar.",
            mapsQuery = "Al Othaim Markets Saudi Arabia",
            tags = listOf("market", "ucuz", "erzak", "yol üzeri", "su")
        ),
        SearchablePlace(
            id = "shop_sim_points",
            name = "STC / Mobily / Zain Hat & İnternet Noktaları",
            category = PlaceCategory.SHOPPING,
            city = "Tebük",
            districtOrRoute = "Tebük Merkez & Sınır Sonrası AVM'ler",
            priceHint = "35-95 SAR (Data Paketleri)",
            ratingHint = "Navigasyon & Kur'an İçin",
            description = "Sınır girişinden sonra pasaportunuzla dakikalar içinde Suudi SIM/eSIM hattı ve internet paketi alabilirsiniz.",
            tip = "STC kırsal çöl yollarında en geniş kapsama alanına sahip operatör olarak bilinir.",
            mapsQuery = "STC store Tabuk Saudi Arabia",
            tags = listOf("sim", "esim", "internet", "stc", "zain", "mobily")
        ),

        // ---------------- YAKIT İSTASYONU ----------------
        SearchablePlace(
            id = "fuel_sasco",
            name = "SASCO Palm İstasyonları",
            category = PlaceCategory.FUEL,
            city = "Yol Üzeri",
            districtOrRoute = "Halat Ammar – Tebük – Medine – Mekke Otoyolu",
            priceHint = "91 Oktan: ~2,18 SAR/L • 95 Oktan: ~2,33 SAR/L",
            ratingHint = "En Temiz Otoyol Zinciri",
            description = "Geniş mescit, tertemiz tuvaletler, kahve zincirleri, ATM, lastik havası ve 24 saat açık süpermarket.",
            tip = "Mola ve gece dinlenmesi için sıradan istasyonlar yerine özellikle SASCO Palm tabelasını tercih edin.",
            mapsQuery = "SASCO Palm gas station Saudi Arabia",
            tags = listOf("91", "95", "dizel", "mescit", "wc", "temiz", "24 saat", "atm", "kahve")
        ),
        SearchablePlace(
            id = "fuel_aldrees",
            name = "Aldrees Petroleum",
            category = PlaceCategory.FUEL,
            city = "Yol Üzeri",
            districtOrRoute = "Tüm Suudi Arabistan Ana Yolları",
            priceHint = "Resmi Sabit Fiyat • Kart Geçerli",
            ratingHint = "Yaygın & Güvenilir",
            description = "Yüksek kaliteli yakıt, kartla/temassız ödeme kolaylığı ve düzenli market hizmetiyle öne çıkan köklü zincir.",
            tip = "Çöl etaplarında deponuzu yarıya düşmeden doldurmayı alışkanlık haline getirin.",
            mapsQuery = "Aldrees gas station Saudi Arabia",
            tags = listOf("91", "95", "dizel", "kart", "yaygın", "market")
        ),
        SearchablePlace(
            id = "fuel_naft",
            name = "Naft Services İstasyonları",
            category = PlaceCategory.FUEL,
            city = "Mekke",
            districtOrRoute = "Mekke – Cidde – Medine Hicret Otoyolu",
            priceHint = "Resmi Sabit Fiyat • ~2,18-2,33 SAR/L",
            ratingHint = "Hicret Otoyolu Durağı",
            description = "Medine ile Mekke arasındaki 450 km Hicret Otoyolu üzerinde hızlı servis, mescit ve dinlenme alanları.",
            tip = "Mekke girişinde ihrama girmek ve duş/abdest almak için uygun tesislerle donatılmış şubeleri vardır.",
            mapsQuery = "Naft gas station Makkah Madinah highway",
            tags = listOf("hicret", "mescit", "ihram", "abdest", "91", "95")
        ),
        SearchablePlace(
            id = "fuel_petromin",
            name = "Petromin Express (Yakıt & Araç Bakım)",
            category = PlaceCategory.FUEL,
            city = "Medine",
            districtOrRoute = "Çevre Yolu & Tebük – Mekke Hatları",
            priceHint = "Hızlı Yağ/Sıvı Bakımı + Yakıt",
            ratingHint = "Uzun Yol Kontrolü",
            description = "Uzun sürüşte motor yağı, soğutma suyu, akü ve klima gazı kontrolü yaptırabileceğiniz güvenilir zincir.",
            tip = "Dönüş yoluna çıkmadan önce mutlaka lastik basıncı ve fren balatası kontrolü yaptırın.",
            mapsQuery = "Petromin Express Madinah",
            tags = listOf("bakım", "yağ", "lastik", "klima", "tamir", "kontrol")
        ),
        SearchablePlace(
            id = "fuel_jordan_jopetrol",
            name = "JoPetrol & TotalEnergies (Ürdün)",
            category = PlaceCategory.FUEL,
            city = "Amman",
            districtOrRoute = "Desert Highway (Amman – Mudawwara)",
            priceHint = "Benzin: ~0,90-1,15 JOD/L",
            ratingHint = "Kart & JOD Nakit",
            description = "Ürdün çöl otoyolundaki resmi ve güvenilir istasyonlar; küçük kasaba pompalarına göre daha yüksek yakıt kalitesi.",
            tip = "Ürdün'de yakıt Suudi Arabistan'a göre daha pahalıdır; sınırdan geçtikten sonra depoyu Suudi tarafında tam doldurun.",
            mapsQuery = "JoPetrol TotalEnergies Desert Highway Jordan",
            tags = listOf("ürdün", "desert highway", "kart", "jod", "benzin", "dizel")
        ),
        SearchablePlace(
            id = "fuel_syria_transit",
            name = "Suriye M5 Otoyol Yakıt & Mola Noktaları",
            category = PlaceCategory.FUEL,
            city = "Şam",
            districtOrRoute = "Cilvegözü – Halep – Hama – Şam – Nasib",
            priceHint = "Güncel Serbest/Devlet Tarifesi (Nakit)",
            ratingHint = "Gündüz Sürüş Önerisi",
            description = "Ana transit koridordaki yakıt ve mola noktaları; kredi kartı geçmeyebilir, yanınızda nakit USD/SYP bulundurun.",
            tip = "Hatay/Cilvegözü çıkışında deponuzu Türkiye tarafında mutlaka tam doldurarak girin.",
            mapsQuery = "gas station M5 highway Damascus Syria",
            tags = listOf("suriye", "nakit", "m5", "cilvegözü", "mola")
        )
    )

    fun mergeWithGuideItems(guideItems: List<GuideItem>): List<SearchablePlace> {
        val baseIds = curatedPlaces.map { it.name.lowercase() }.toSet()
        val extras = guideItems
            .filter { it.title.lowercase() !in baseIds }
            .map { g ->
                val cat = when (g.category) {
                    "Konaklama" -> PlaceCategory.HOTEL
                    "Yemek" -> PlaceCategory.RESTAURANT
                    "Dinlenme Tesisi" -> PlaceCategory.FUEL
                    else -> PlaceCategory.SHOPPING
                }
                SearchablePlace(
                    id = "guide_${g.id}",
                    name = g.title,
                    category = cat,
                    city = g.city,
                    districtOrRoute = g.category,
                    priceHint = g.priceRange,
                    ratingHint = "Rehber Kaydı",
                    description = g.description,
                    tip = g.tip,
                    mapsQuery = "${g.title} ${g.city}",
                    tags = listOf(g.city.lowercase(), g.category.lowercase())
                )
            }
        return curatedPlaces + extras
    }
}
