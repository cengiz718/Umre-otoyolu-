package com.example.data

enum class DiniInfoCategory(val label: String) {
    ALL("Tümü"),
    RUKUN("Farz & Vacip"),
    IHRAM("İhram & Yasaklar"),
    MIKAT("Mikat Sınırları"),
    KADIN("Kadınlara Özel"),
    ADAB("Hata & Adab")
}

data class UmrahReligiousItem(
    val id: String,
    val category: DiniInfoCategory,
    val badge: String,
    val title: String,
    val summary: String,
    val details: List<String>,
    val criticalNote: String? = null
)

object UmrahDiniBilgilerRepository {

    val items: List<UmrahReligiousItem> = listOf(
        UmrahReligiousItem(
            id = "dini_farz",
            category = DiniInfoCategory.RUKUN,
            badge = "Farz (Rükün)",
            title = "Umre'nin Farzları (2 Temel Rükün)",
            summary = "Hanefi mezhebine göre bu iki şarttan biri eksikse Umre geçerli olmaz.",
            details = listOf(
                "1. İhram: Mikat sınırını geçmeden önce kalben niyet edip Telbiye getirerek ihrama girmek.",
                "2. Tavaf: İhramlı olarak Kabe-i Muazzama'nın etrafında en az 4 şavt (tamamı 7 şavt) dönmek."
            ),
            criticalNote = "Şafii, Maliki ve Hanbeli mezheplerinde Sa'y ve tıraş/taksir de farz (rükün) kabul edilir."
        ),
        UmrahReligiousItem(
            id = "dini_vacip",
            category = DiniInfoCategory.RUKUN,
            badge = "Vacip",
            title = "Umre'nin Vacibleri",
            summary = "Özürsüz terk edilmesi halinde ceza (dem/kurban) gerektiren şartlar.",
            details = listOf(
                "1. Tavafın son 3 şavtını tamamlayarak 7 şavta ulaştırmak.",
                "2. Tavafı abdestli ve setri avretli (tesettürlü) olarak yapmak.",
                "3. Safa ile Merve arasında 7 şavt Sa'y yapmak.",
                "4. Sa'y sonrası saçları kazıtmak (halk) veya en az parmak ucu kadar kısaltmak (taksir).",
                "5. Tavaftan sonra Makam-ı İbrahim civarında 2 rekat tavaf namazı kılmak."
            )
        ),
        UmrahReligiousItem(
            id = "dini_sunnet",
            category = DiniInfoCategory.RUKUN,
            badge = "Sünnet",
            title = "Umre'nin Başlıca Sünnetleri",
            summary = "İbadeti kâmil ve feyizli kılan Peygamberî uygulamalar.",
            details = listOf(
                "İhram öncesi gusül abdesti almak, tırnak kesmek ve güzel koku sürünmek (niyetten önce).",
                "Mikat'ta kerahet vakti değilse 2 rekat ihram namazı kılmak.",
                "Mikat'tan tavafa başlayana kadar sık sık Telbiye getirmek.",
                "Erkeklerin tavafta sağ omuzu açması (ıztıba) ve ilk 3 şavtta hafif adımlarla hızlı yürümesi (remel).",
                "Tavaf sonrası kana kana Zemzem içip kıbleye dönerek dua etmek."
            )
        ),
        UmrahReligiousItem(
            id = "dini_ihram_yasak",
            category = DiniInfoCategory.IHRAM,
            badge = "Yasaklar",
            title = "İhram Yasakları ve Cezaları",
            summary = "Niyet ve Telbiye ile başlayan, tıraş/taksirle biten hassas yasaklar.",
            details = listOf(
                "Erkekler için: Dikişli elbise, iç çamaşırı, başı ve yüzü örtmek, topukları/üzerini kapatan ayakkabı giymek.",
                "Genel yasaklar: Parfüm, kokulu sabun/şampuan kullanmak, tırnak kesmek, saç-sakal-tüy koparmak.",
                "Ahlaki yasaklar: Kavga etmek, tartışmak (cidal), kötü söz söylemek, eşlerle yaklaşmak.",
                "Çevre yasakları: Harem bölgesinde avlanmak, canlı ağaç ve bitkileri koparmak."
            ),
            criticalNote = "Kasten tam bir yasak işlemek 'dem' (kurban), küçük ihlaller ise 'sadaka/fitre' gerektirir. Şüpheli durumda Diyanet fetva hattından veya Harem'deki irşad bürolarından bilgi alın."
        ),
        UmrahReligiousItem(
            id = "dini_mikat",
            category = DiniInfoCategory.MIKAT,
            badge = "5 Mikat",
            title = "Mikat Sınırları (Karayolu İçin Kritik)",
            summary = "İhramsız geçilmesi caiz olmayan coğrafi sınırlar.",
            details = listOf(
                "Zülhuleyfe (Abyar Ali): Medine'den gelenlerin mikatı (Mekke'ye ~450 km). Kendi aracıyla Medine üzerinden gelen Türk umreciler buradan ihrama girer.",
                "Cuhfe (Rabig): Mısır, Suriye ve kuzeybatı yönünden doğrudan Mekke'ye inenlerin mikatı.",
                "Yelemlem: Yemen ve güney yönünden gelenlerin mikatı.",
                "Karnülmenazil (Seylül-Kebir): Necd ve doğu yönünden gelenlerin mikatı.",
                "Zatıırk: Irak yönünden doğrudan Mekke'ye inenlerin mikatı."
            ),
            criticalNote = "Mikat'ı ihramsız geçen kişi geri dönüp mikattan ihrama girmezse ceza (dem) kurbanı gerekir."
        ),
        UmrahReligiousItem(
            id = "dini_kadin",
            category = DiniInfoCategory.KADIN,
            badge = "Hanımlar",
            title = "Kadınlara Özel Umre Hükümleri",
            summary = "Özel hallerde ve tesettür konusunda dikkat edilecek fıkhi ölçüler.",
            details = listOf(
                "Kadınlar dikişli normal bol kıyafetlerini giyebilir, çorap ve ayakkabı kullanabilir; yüzlerini peçeyle örtmezler.",
                "Telbiye'yi ve duaları yalnız kendilerinin duyacağı kadar kısık sesle okurlar.",
                "Remel (koşar adım) ve ıztıba (omuz açma) yapmazlar; saçlarını tamamen kazıtmaz, uçlarından 1-2 cm kısaltırlar.",
                "Hayız/nifas halinde olan hanımlar mikatta ihrama girip Telbiye getirebilir, ancak temizlenmeden Mescid-i Haram'a girip tavaf yapamazlar."
            )
        ),
        UmrahReligiousItem(
            id = "dini_medine",
            category = DiniInfoCategory.ADAB,
            badge = "Medine",
            title = "Medine-i Münevvere & Ravza Adabı",
            summary = "Peygamber Efendimiz'i (s.a.v.) ziyaret edebilmenin incelikleri.",
            details = listOf(
                "Mescid-i Nebevi'ye abdestli, temiz kıyafetlerle, vakarla ve bol salevat getirerek girilir.",
                "Ravza-i Mutahhara ziyareti için Nusuk uygulamasından randevu alınır ve görevli yönlendirmelerine uyulur.",
                "Hz. Peygamber'in, Hz. Ebubekir'in ve Hz. Ömer'in kabirleri önünde ses yükseltilmez, sadece edeple selam verilir.",
                "Mescid-i Kuba'da 2 rekat namaz kılmak hadis-i şeriflerde bir umre sevabıyla müjdelenmiştir."
            )
        ),
        UmrahReligiousItem(
            id = "dini_hatalar",
            category = DiniInfoCategory.ADAB,
            badge = "Dikkat",
            title = "Sık Yapılan Hatalar & Doğrusu",
            summary = "Umre sırasında farkında olmadan yapılan yaygın hatalar.",
            details = listOf(
                "Hacer-i Esved'e dokunmak için kalabalığı itip kul hakkına girmek: Uzaktan el kaldırıp 'Bismillâhi Allâhu Ekber' demek sünnettir.",
                "Tavafta Kabe'ye yönelip yürümek (göğsü Kabe'ye çevirmek): Yürürken omuz Kabe'ye dönük kalmalıdır.",
                "Şavt sayısında şüpheye düşmek: Şüphede daima az olan sayıyı esas alın ve uygulamadaki Tavaf Sayacı'nı kullanın.",
                "İhramlıyken fotoğraf çekimi sırasında tavafın huşusunu kaybetmek ve diğer ibadet edenleri engellemek."
            )
        )
    )
}
