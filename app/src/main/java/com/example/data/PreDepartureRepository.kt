package com.example.data

data class PreDeparturePhase(
    val id: String,
    val timeframe: String,
    val title: String,
    val summary: String,
    val steps: List<String>,
    val spokenScript: String
)

data class TravelPitfallItem(
    val id: String,
    val severity: String, // "KRİTİK" | "YÜKSEK" | "ORTA"
    val title: String,
    val problem: String,
    val solution: String,
    val spokenScript: String
)

data class OfficialPortalItem(
    val id: String,
    val country: String,
    val category: String,
    val title: String,
    val domainLabel: String,
    val url: String,
    val feeNote: String,
    val description: String,
    val isPrimary: Boolean = false
)

object PreDepartureRepository {

    val officialPortals: List<OfficialPortalItem> = listOf(
        OfficialPortalItem(
            id = "portal_visitsaudi",
            country = "Suudi Arabistan",
            category = "e-Vize",
            title = "Visit Saudi — Resmi e-Vize Portalı",
            domainLabel = "visa.visitsaudi.com",
            url = "https://visa.visitsaudi.com/",
            feeNote = "~107 USD / kişi (90 gün)",
            description = "Suudi Arabistan Turizm Bakanlığı'nın resmi 90 günlük e-vize başvuru ve takip sitesidir. Yeşil pasaport dahil herkes buradan veya KSA Visa'dan başvuru yapabilir.",
            isPrimary = true
        ),
        OfficialPortalItem(
            id = "portal_ksavisa",
            country = "Suudi Arabistan",
            category = "Ulusal Vize",
            title = "KSA Visa — Birleşik Vize Platformu",
            domainLabel = "ksavisa.sa",
            url = "https://ksavisa.sa/",
            feeNote = "Vize türüne göre değişir",
            description = "Suudi Arabistan Dışişleri Bakanlığı'nın Umre, transit ve çok girişli vizeleri tek ekrandan sorgulayıp başvurduğunuz resmi platformudur.",
            isPrimary = true
        ),
        OfficialPortalItem(
            id = "portal_nusuk",
            country = "Suudi Arabistan",
            category = "İbadet İzni",
            title = "Nusuk — Umre & Ravza Randevu",
            domainLabel = "www.nusuk.sa",
            url = "https://www.nusuk.sa/",
            feeNote = "Ücretsiz randevu",
            description = "Vize onayından sonra Umre izni ve Medine Ravza-i Mutahhara ziyaret randevusu almak için kullanılan resmi Hac ve Umre Bakanlığı platformudur.",
            isPrimary = true
        ),
        OfficialPortalItem(
            id = "portal_jordan",
            country = "Ürdün",
            category = "e-Vize",
            title = "Ürdün İçişleri e-Vize Portalı",
            domainLabel = "eservices.moi.gov.jo",
            url = "https://eservices.moi.gov.jo/",
            feeNote = "Transit / giriş tipine göre",
            description = "Ürdün'ün resmi elektronik vize ve sınır öncesi başvuru hizmetleri portalıdır. Suriye-Ürdün veya Irak-Ürdün hattı için güncel şartları buradan kontrol edebilirsiniz."
        ),
        OfficialPortalItem(
            id = "portal_iraq",
            country = "Irak",
            category = "e-Vize",
            title = "Irak Resmi e-Vize Portalı",
            domainLabel = "evisa.iq",
            url = "https://evisa.iq/",
            feeNote = "Vize tipine göre değişir",
            description = "Habur – Bağdat – Ar'ar veya Trebil alternatif rotasını kullanacak yolcular için Irak İçişleri Bakanlığı resmi elektronik vize sistemidir."
        ),
        OfficialPortalItem(
            id = "portal_gib",
            country = "Türkiye",
            category = "Çıkış Harcı",
            title = "Dijital Vergi Dairesi (Çıkış Harcı)",
            domainLabel = "dijital.gib.gov.tr",
            url = "https://dijital.gib.gov.tr/",
            feeNote = "1.250 TL / kişi",
            description = "Sınır kapısında sıra beklemeden yurt dışı çıkış harcınızı online yatırıp barkodlu dekontunuzu alabileceğiniz resmi GİB portalıdır."
        ),
        OfficialPortalItem(
            id = "portal_turing",
            country = "Türkiye",
            category = "Araç & Ehliyet",
            title = "Türkiye Turing (Uluslararası Ehliyet & Triptik)",
            domainLabel = "turing.tr",
            url = "https://turing.tr/",
            feeNote = "Belge türüne göre",
            description = "Uluslararası Sürücü Belgesi (IDP) ve seçtiğiniz koridora göre gerekebilecek Triptik (Carnet de Passages en Douane) belgesi için tek yetkili kurumdur."
        ),
        OfficialPortalItem(
            id = "portal_konsolosluk",
            country = "Türkiye",
            category = "Konsolosluk",
            title = "T.C. Dışişleri Konsolosluk Portalı",
            domainLabel = "www.konsolosluk.gov.tr",
            url = "https://www.konsolosluk.gov.tr/",
            feeNote = "Resmi duyuru & destek",
            description = "Yurt dışı seyahat uyarıları, büyükelçilik/konsolosluk randevuları ve kayıp pasaport işlemlerine ulaşabileceğiniz resmi portaldır."
        )
    )

    val phases: List<PreDeparturePhase> = listOf(
        PreDeparturePhase(
            id = "pd_1",
            timeframe = "4 - 6 HAFTA ÖNCE",
            title = "Pasaport, Ruhsat Sınıfı & Rota Teyidi",
            summary = "Temel yasal engelleri yola çıkmadan çözün",
            steps = listOf(
                "Tüm yolcuların pasaportlarında dönüş tarihinden itibaren en az 6 ay geçerlilik ve 2 boş sayfa olduğundan emin olun.",
                "Araç ruhsatındaki sınıfı kontrol edin: M1 (Otomobil) en sorunsuz sınıftır; N1 (Kamyonet/Ticari) araçlarda ek sigorta, tır peronu ve yüksek ücret çıkabilir.",
                "Araç eş, baba veya şirket üzerineyse yurt dışı çıkış yetkili, İngilizce/Arapça tercümeli noter vekaletnamesini (şirketse imza sirküleri ile) hazırlayın.",
                "Seçtiğiniz rotanın (Suriye–Ürdün veya Irak–Ar'ar/Ürdün) güncel sınır açıklığını T.C. Dışişleri ve ilgili büyükelçilik duyurularından teyit edin."
            ),
            spokenScript = "Dört ila altı hafta önce yapılacaklar. Tüm pasaportlarda en az altı ay geçerlilik kontrolü yapın. Araç ruhsatının M1 otomobil mi yoksa N1 kamyonet mi olduğunu inceleyin. Araç başkasına veya şirkete aitse noter onaylı uluslararası vekaletnameyi hazırlayın ve seçtiğiniz rotanın güncel sınır durumunu teyit edin."
        ),
        PreDeparturePhase(
            id = "pd_2",
            timeframe = "2 - 3 HAFTA ÖNCE",
            title = "Vize, Sağlık Aşısı & Uluslararası Belgeler",
            summary = "Resmi izinleri ve sağlık sertifikalarını tamamlayın",
            steps = listOf(
                "Yeşil pasaport dahil herkes için Suudi Arabistan 90 günlük e-vize / Umre vizesine (107 USD) başvurun ve çıktısını dosyalayın.",
                "Irak hattını kullanacaksanız güncel federal Irak vize/geçiş kurallarını ve Triptik (Carnet de Passages / CPD) gereksinimini Türkiye Turing ve Otomobil Kurumu'ndan (TTOK) sorgulayın.",
                "TTOK'tan Uluslararası Sürücü Belgesi (Touring ehliyeti) alın; asıl Türk ehliyetinizle birlikte taşıyın.",
                "Seyahat Sağlığı Merkezlerinde Menenjit (ACWY) aşısı yaptırıp aşı kartını pasaport dosyanıza ekleyin.",
                "Düzenli ilaç kullanan yolcular için İngilizce doktor raporu ve e-reçete çıktısı temin edin."
            ),
            spokenScript = "İki ila üç hafta önce yapılacaklar. Yeşil pasaport dahil herkes için Suudi Arabistan doksan günlük vize alın. Turing kurumundan uluslararası ehliyet ve gerekiyorsa Triptik belgesi için bilgi alın. Menenjit aşısı kartınızı ve düzenli ilaçlarınız için İngilizce doktor raporunuzu hazırlayın."
        ),
        PreDeparturePhase(
            id = "pd_3",
            timeframe = "1 HAFTA ÖNCE",
            title = "Nusuk, Araç Bakımı & Döviz Hazırlığı",
            summary = "Yol üstü arıza ve ödeme sürprizlerini önleyin",
            steps = listOf(
                "Telefonlara Nusuk uygulamasını kurun, pasaport ve vize numaranızla Umre ve Medine Ravza-i Mutahhara randevularınızı alıp QR kodlarını çevrimdışı kaydedin.",
                "Yetkili serviste 4.324 - 6.000 km çöl sürüşü için motor yağı, filtreler, fren balataları, antifriz, klima gazı, akü ve 4 lastik + stepne kontrolü yaptırın.",
                "Suriye/Ürdün ödemeleri için yıpranmamış, katlanmamış, 2021 ve sonrası seri küçük banknot nakit USD; ayrıca başlangıç için bir miktar JOD ve SAR hazırlayın.",
                "Yedek ihram, kokusuz sabun/mendil, çekme halatı, takviye kablosu, kompresör, reflektör ve yangın tüpünü araca yerleştirin."
            ),
            spokenScript = "Bir hafta önce yapılacaklar. Nusuk uygulamasından Umre ve Ravza randevularınızı alıp QR kodlarını kaydedin. Aracınızın yağ, fren, klima, akü ve lastik bakımını tamamlayın. Ödemeler için yıpranmamış küçük banknot dolar ile bir miktar dinar ve riyal hazırlayın."
        ),
        PreDeparturePhase(
            id = "pd_4",
            timeframe = "SON 48 SAAT",
            title = "Çıkış Harcı, Çevrimdışı Paket & Dosya Düzeni",
            summary = "Sınırda vakit kaybetmeden hızlı geçiş hazırlığı",
            steps = listOf(
                "Kişi başı 1.250 TL Türkiye Yurt Dışı Çıkış Harcını Dijital Vergi Dairesi veya mobil bankacılıktan ödeyip dekontunu yazdırın.",
                "Bu uygulamadaki 'Çevrimdışı Paketi Güncelle' butonuna basın ve Google Maps çevrimdışı bölge haritalarını (Suriye, Ürdün / Irak, Suudi Arabistan) indirin.",
                "Tüm evrakları (Pasaport, Vize, Ruhsat, Vekaletname, Ehliyet, Aşı Kartı, İlaç Raporu, Harç Dekontu) 1 asıl + 2 fotokopi halinde şeffaf dosyalara koyun.",
                "Konsolosluk ve acil hatları (Cidde, Riyad, Amman, Bağdat) kağıda da not edip torpidoya bırakın."
            ),
            spokenScript = "Son kırk sekiz saat. Yurt dışı çıkış harcını önceden ödeyin. Uygulamanın çevrimdışı paketini ve çevrimdışı haritaları güncelleyin. Tüm evrakların fotokopisini şeffaf dosyalara koyun ve konsolosluk numaralarını torpidoda bulundurun."
        ),
        PreDeparturePhase(
            id = "pd_5",
            timeframe = "SINIR KAPISI GÜNÜ",
            title = "Gümrük, Sigorta & Çöl Geçiş Kuralları",
            summary = "Evrak ve nakit düzeniyle hızlı işlem",
            steps = listOf(
                "Türkiye sınırından çıkmadan önce son ilçede (Reyhanlı veya Silopi) deponuzu tam doldurun.",
                "Her sınır kapısında alınan geçiş fişi, sigorta poliçesi (Ürdün 54 JOD / Suudi Manafith 460 SAR) ve gümrük mührünü dönüş çıkışına kadar asla atmayın.",
                "Suriye ve Irak çöllerinde mutlaka gündüz sürüşü yapın; Suudi otoyollarında 120 km/s hız sınırına (Saher radarları) uyun."
            ),
            spokenScript = "Sınır kapısı günü. Çıkıştan önce deponuzu tam doldurun. Ürdün ve Suudi araç sigorta poliçelerini dönüş çıkışına kadar saklayın. Transit çöl etaplarını gündüz geçin ve Suudi Arabistan radar hız sınırlarına dikkat edin."
        ),
        PreDeparturePhase(
            id = "pd_6",
            timeframe = "KUTSAL TOPRAKLARDA",
            title = "Park, Ring & İbadet Düzeni",
            summary = "Cezasız ve huzurlu Mekke–Medine deneyimi",
            steps = listOf(
                "Medine'de Mescid-i Nebevi altındaki kapalı otoparka girerken tavan bagajı yükseklik sınırına dikkat edin.",
                "Medine'den Mekke'ye çıkarken Zülhuleyfe (Abyar Ali) Mikat camisinde ihrama girip niyet ve Telbiye getirin.",
                "Mekke'de Harem çevresi trafiğe kapalıdır; aracınızı Kuday (Kudai) veya Aziziye'deki otel otoparkına bırakıp ring servisleri kullanın.",
                "Park ettiğiniz kat ve kolon numarasının fotoğrafını mutlaka çekin."
            ),
            spokenScript = "Kutsal topraklarda park ve ibadet düzeni. Medine'de yeraltı otoparkında tavan bagajına dikkat edin. Mekke'ye giderken Zülhuleyfe mikatında ihrama girin. Mekke'de aracınızı Kuday veya Aziziye otoparklarına bırakıp ring servislerini kullanın ve park yerinizin fotoğrafını çekin."
        )
    )

    val pitfalls: List<TravelPitfallItem> = listOf(
        TravelPitfallItem(
            id = "pit_n1",
            severity = "KRİTİK",
            title = "Kamyonet (N1 / Ticari) Ruhsatlı Araç Sorunu",
            problem = "Doblo, Courier, Fiorino, pick-up gibi ruhsatta N1 yazan araçlar bazı sınır kapılarında 'ticari' statüde değerlendirilip tır peronuna yönlendirilebilir, ek sigorta veya çok daha yüksek geçiş ücreti çıkarabilir.",
            solution = "Yola çıkmadan önce ruhsatınızın 'Araç Sınıfı' hanesini kontrol edin. Mümkünse M1 (Hususi Otomobil) proje dönüşümü yaptırın veya çıkacağınız kapı ve sigorta şirketinden N1 için yazılı teyit alın.",
            spokenScript = "Kritik sorun: Kamyonet N1 ruhsatlı araçlar. Bazı sınır kapılarında ticari araç statüsünde işlem görerek ek sigorta ve uzun kuyruk riski doğurabilir. Yola çıkmadan ruhsat sınıfınızı kontrol edin ve gerekirse M1 otomobil dönüşümü veya sınır teyidi alın."
        ),
        TravelPitfallItem(
            id = "pit_green_passport",
            severity = "KRİTİK",
            title = "Yeşil Pasaportta Vizesiz Geçiş Zannı",
            problem = "Türkiye'den giden yeşil (hususi) pasaport sahiplerinin bir kısmı Suudi Arabistan'a vizesiz girebileceğini sanarak sınırda geri dönebilmektedir.",
            solution = "Yeşil pasaport sahipleri dahil Türkiye Cumhuriyeti vatandaşlarının tamamı için Suudi Arabistan 90 günlük vizesi (107 USD) zorunludur. Başvuruyu yola çıkmadan tamamlayıp çıktı alın.",
            spokenScript = "Kritik sorun: Yeşil pasaportta vizesiz geçiş zannı. Yeşil pasaport sahipleri dahil herkes için Suudi Arabistan doksan günlük vizesi zorunludur. Çıktısını dosyanızda taşıyın."
        ),
        TravelPitfallItem(
            id = "pit_poa",
            severity = "KRİTİK",
            title = "Eksik veya Hatalı Araç Vekaletnamesi",
            problem = "Araç sürücü üzerine kayıtlı değilse (şirket, eş, anne-baba vb.) 'yurt dışına çıkış yetkisi' ibaresi olmayan vekaletnameler sınır kapısından kesinlikle geçmez.",
            solution = "Noterden açıkça 'aracı yurt dışına çıkarmaya ve tüm ülkelerde kullanmaya yetkilidir' ibareli vekaletname düzenletin. Şirket araçlarında güncel imza sirküleri ekleyin ve İngilizce/Arapça tercüme bulundurun.",
            spokenScript = "Kritik sorun: Eksik araç vekaletnamesi. Araç sürücünün üzerine değilse yurt dışına çıkış yetkili noter vekaletnamesi şarttır. Şirket araçlarında imza sirküleri ve tercihen İngilizce veya Arapça tercüme ekleyin."
        ),
        TravelPitfallItem(
            id = "pit_cpd",
            severity = "YÜKSEK",
            title = "Triptik (CPD) Teminatı & Sınır Kuralları",
            problem = "Bazı rota ve dönemlerde yabancı hususi araçlar için Carnet de Passages en Douane (Triptik) istenebilir; bu belge araç değerine göre yüksek nakit/banka teminatı gerektirir.",
            solution = "Yola çıkmadan önce TTOK (Türkiye Turing ve Otomobil Kurumu) üzerinden seçtiğiniz koridor (Suriye/Ürdün vs. Irak/Kuveyt/Suudi) için güncel Triptik zorunluluğunu ve teminat iade şartlarını teyit edin.",
            spokenScript = "Yüksek risk: Triptik belgesi ve teminat. Bazı güzergahlarda araç için geçici ithalat karnesi istenebilir. Yola çıkmadan Turing kurumundan güncel zorunluluğu ve iade şartlarını öğrenin."
        ),
        TravelPitfallItem(
            id = "pit_arar",
            severity = "YÜKSEK",
            title = "Irak – Ar'ar Kapısı & Federal Vize Kısıtlamaları",
            problem = "Irak güzergahında yabancı plakalı hususi araçlar için Ar'ar (Jedeidet Ar'ar) kapısında dönemsel kısıtlamalar veya IKBY–Federal Irak arası ayrı vize gereksinimleri ortaya çıkabilir.",
            solution = "Irak rotasına çıkmadan önce T.C. Bağdat Büyükelçiliği ve Suudi makamlarının güncel kapı duyurusunu kontrol edin; kapalıysa B planı olarak Kuveyt veya Ürdün (Trebil) hattını planlayın.",
            spokenScript = "Yüksek risk: Irak Ar'ar kapısı kısıtlamaları. Dönemsel olarak yabancı özel araç geçişleri değişebilir. Yola çıkmadan Bağdat Büyükelçiliğinden güncel durumu teyit edip alternatif Ürdün geçiş planını hazır tutun."
        ),
        TravelPitfallItem(
            id = "pit_usd_notes",
            severity = "YÜKSEK",
            title = "Yıpranmış veya Eski Seri Dolar Reddi",
            problem = "Suriye ve Ürdün sınır gişelerinde katlanmış, damgalı, yırtık veya eski seri USD banknotları kabul edilmeyebilir.",
            solution = "Döviz bürosundan özellikle 2021 ve sonrası yeni seri, düz, lekesiz 5, 10, 20 ve 50 USD banknotlar talep edip şeffaf zarf içinde muhafaza edin.",
            spokenScript = "Yüksek risk: Eski veya yıpranmış dolar banknotları sınır gişelerinde reddedilebilir. Yeni seri, lekesiz ve küçük banknot dolar bulundurun."
        ),
        TravelPitfallItem(
            id = "pit_meds",
            severity = "YÜKSEK",
            title = "Kontrollü İlaçlar & Bagaj Denetimi",
            problem = "Ağrı kesici, sakinleştirici, kodin veya psikiyatrik içerikli bazı reçeteli ilaçlar Suudi Arabistan sınırında yasaklı/kontrollü madde kapsamına girebilir.",
            solution = "Tüm düzenli ilaçları orijinal kutusunda, İngilizce doktor raporu ve e-Nabız/e-reçete çıktısıyla birlikte taşıyın. Raporsuz güçlü ağrı kesici almayın.",
            spokenScript = "Yüksek risk: Kontrollü ilaç denetimi. Düzenli kullandığınız ilaçları orijinal kutusunda, İngilizce doktor raporu ve reçete çıktısıyla birlikte bulundurun."
        ),
        TravelPitfallItem(
            id = "pit_nusuk",
            severity = "ORTA",
            title = "Nusuk Randevusuz Ravza & Mekke Otopark Cezası",
            problem = "Turistik/90 günlük vizeyle gidilse bile Ravza-i Mutahhara girişi Nusuk randevusu olmadan yapılmaz. Mekke'de Harem çevresine araçla girmek ceza ve çekilmeye yol açar.",
            solution = "Nusuk randevularınızı erken alın ve QR kodlarının ekran görüntüsünü saklayın. Mekke'de yalnızca Kuday veya otel otoparkını kullanın.",
            spokenScript = "Orta seviye uyarı: Nusuk randevusu ve Mekke otopark cezaları. Ravza ziyareti için Nusuk randevunuzu önceden alın ve ekran görüntüsünü saklayın. Mekke'de Harem çevresine araçla girmeyin."
        )
    )
}
