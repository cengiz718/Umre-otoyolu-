package com.example.data

data class UmrahGuideStep(
    val id: String,
    val stepNumber: Int,
    val title: String,
    val badge: String,
    val summary: String,
    val details: String,
    val arabicText: String? = null,
    val pronunciation: String? = null,
    val meaning: String? = null,
    val practicalTip: String,
    val spokenScript: String
)

data class DuaGuideItem(
    val id: String,
    val category: String,
    val title: String,
    val arabicText: String,
    val pronunciation: String,
    val turkishMeaning: String,
    val contextNote: String
)

data class ZiyaratSite(
    val id: String,
    val city: String,
    val title: String,
    val subtitle: String,
    val distanceText: String,
    val bestTime: String,
    val description: String,
    val parkingAndAccess: String,
    val lat: Double,
    val lng: Double,
    val spokenScript: String
)

data class BorderGuideStep(
    val id: String,
    val order: Int,
    val countryLabel: String,
    val title: String,
    val feesSummary: String,
    val warning: String,
    val bullets: List<String>,
    val spokenScript: String
)

object GuideContentRepository {

    val umrahSteps: List<UmrahGuideStep> = listOf(
        UmrahGuideStep(
            id = "umr_1",
            stepNumber = 1,
            title = "Yolculuk & İhram Öncesi Hazırlık",
            badge = "Hazırlık",
            summary = "Gusül abdesti, temizlik ve araç içi ihram çantası düzeni",
            details = "Mikat sınırına gelmeden önce tırnak kesimi ve kişisel temizlik yapılır, imkan varsa gusül abdesti alınır. Erkekler dikişsiz iki parça ihram örtüsü (izar ve rida) ve açık üstlü terlik giyer. Kadınlar normal, bol ve tesettürlü kıyafetlerini giyebilir; yüzlerini örtmezler.",
            practicalTip = "Kendi aracınızla giderken ihram seti, yedek terlik ve kokusuz ıslak mendili valiz dibinde değil arka koltukta tutun.",
            spokenScript = "Birinci adım, yolculuk ve ihram öncesi hazırlık. Mikat sınırına ulaşmadan önce kişisel temizliğinizi yapın ve imkan varsa gusül abdesti alın. Erkekler dikişsiz iki parça ihram örtüsü ve açık terlik giyer. Kadınlar normal tesettürlü kıyafetlerini giyebilir. Kendi aracınızla giderken ihram setinizi ve kokusuz hijyen malzemelerinizi el altında bulundurun."
        ),
        UmrahGuideStep(
            id = "umr_2",
            stepNumber = 2,
            title = "Zülhuleyfe (Abyar Ali) Mikat & Niyet",
            badge = "Mikat",
            summary = "Medine'den Mekke'ye giderken ihrama girilen ana nokta",
            details = "Karayolu ile Medine üzerinden Mekke'ye geçenler Medine çıkışındaki Zülhuleyfe Mikat Camii'nde durur. Burada 2 rekat ihram namazı kılınır (kerahet vakti değilse), ardından Umre'ye niyet edilir. Niyet ve Telbiye ile birlikte ihram yasakları (koku sürmek, tırnak/saç kesmek, avlanmak, kavga etmek) başlar.",
            arabicText = "اللَّهُمَّ إِنِّي أُرِيدُ الْعُمْرَةَ فَيَسِّرْهَا لِي وَتَقَبَّلْهَا مِنِّي",
            pronunciation = "Allâhümme innî urîdül umrete feyessirhâ lî ve tekabbelhâ minnî.",
            meaning = "Allah'ım, Umre yapmak istiyorum; onu bana kolaylaştır ve benden kabul eyle.",
            practicalTip = "Mikat otoparkı geniştir; çıkışta aracın hangi blokta olduğunu fotoğraflayın ve Hicret Otoyolu boyunca sık sık Telbiye getirin.",
            spokenScript = "İkinci adım, Zülhuleyfe Mikat noktası ve niyet. Medine'den Mekke'ye giderken Abyar Ali Mikat camisinde durulur. İki rekat ihram namazı kıldıktan sonra: Allah'ım, Umre yapmak istiyorum, onu bana kolaylaştır ve benden kabul eyle, diyerek niyet edilir. Niyetten sonra ihram yasakları başlar."
        ),
        UmrahGuideStep(
            id = "umr_3",
            stepNumber = 3,
            title = "Telbiye Zikri",
            badge = "Zikir",
            summary = "Mikat'tan Kabe'yi görüp tavafa başlayana kadar okunur",
            details = "Erkekler sesli (çevreyi rahatsız etmeden), kadınlar ise sadece kendisinin duyacağı kadar kısık sesle Telbiye getirir. Her yokuş çıkışında, inişte ve namaz sonrasında tekrarlamak sünnettir.",
            arabicText = "لَبَّيْكَ اللَّهُمَّ لَبَّيْكَ، لَبَّيْكَ لَا شَرِيكَ لَكَ لَبَّيْكَ، إِنَّ الْحَمْدَ وَالنِّعْمَةَ لَكَ وَالْمُلْكَ، لَا شَرِيكَ لَكَ",
            pronunciation = "Lebbeyk Allâhümme lebbeyk. Lebbeyke lâ şerîke leke lebbeyk. İnnel hamde ven ni'mete leke vel mülk. Lâ şerîke lek.",
            meaning = "Buyur Allah'ım buyur! Emrine amadeyim. Senin hiçbir ortağın yoktur. Hamd, nimet ve mülk yalnız senindir.",
            practicalTip = "Mescid-i Haram'a ulaşıp tavafa başlayınca Telbiye sonlandırılır.",
            spokenScript = "Üçüncü adım, Telbiye zikri. Mikat'tan Kabe'yi görüp tavafa başlayana kadar okunur. Okunuşu: Lebbeyk Allahümme lebbeyk. Lebbeyke la şerike leke lebbeyk. İnnel hamde ven ni'mete leke vel mülk. La şerike lek."
        ),
        UmrahGuideStep(
            id = "umr_4",
            stepNumber = 4,
            title = "Mescid-i Haram'a Giriş & İlk Görüş",
            badge = "Harem",
            summary = "Aracı park edip sağ ayakla giriş ve dua vakti",
            details = "Aracınızı Kuday veya otel otoparkına bırakıp ring servisle Harem'e inin. Mescid-i Haram'a sağ ayakla, salevat ve giriş duasıyla girin. Kabe'yi ilk gördüğünüz an duaların kabul olduğuna inanılan çok kıymetli bir andır; ellerinizi kaldırıp gönülden dua edin.",
            arabicText = "اللَّهُمَّ زِدْ هَذَا الْبَيْتَ تَشْرِيفًا وَتَعْظِيمًا وَتَكْرِيمًا وَمَهَابَةً",
            pronunciation = "Allâhümme zid hâzel beyte teşrîfen ve ta'zîmen ve tekrîmen ve mehâbeh.",
            meaning = "Allah'ım, bu Beyt'in (Kabe'nin) şerefini, yüceliğini, ikramını ve heybetini artır.",
            practicalTip = "Girdiğiniz kapı numarasını (ör. 79 Kral Fahd Kapısı) telefonunuza not edin; dönüşte buluşmak çok kolaylaşır.",
            spokenScript = "Dördüncü adım, Mescid-i Haram'a giriş ve Kabe'yi ilk görüş. Aracınızı Kuday veya otel otoparkına bırakıp ring servisle Harem'e inin. Sağ ayakla girin. Kabe'yi ilk gördüğünüz anda durup gönlünüzden geçen hayırlı duaları edin ve girdiğiniz kapı numarasını mutlaka not alın."
        ),
        UmrahGuideStep(
            id = "umr_5",
            stepNumber = 5,
            title = "Tavaf (7 Şavt)",
            badge = "Rükün",
            summary = "Hacer-i Esved hizasından başlayarak Kabe'yi sola alıp 7 dönüş",
            details = "Erkekler ıztıba yapar (ihramın üst parçasını sağ omuz açık kalacak şekilde sol omuzdan geçirir). Yeşil ışık çizgisinden Hacer-i Esved'e dönüp 'Bismillâhi Allâhu Ekber' diyerek selam verilir ve Kabe sol tarafa alınarak yürünür. Rükni Yemani ile Hacer-i Esved arasında 'Rabbenâ âtinâ' duası okunur. Tam 7 dönüş bir tavaftır.",
            arabicText = "بِسْمِ اللَّهِ وَاللَّهُ أَكْبَرُ",
            pronunciation = "Bismillâhi vallâhu ekber.",
            meaning = "Allah'ın adıyla ve Allah en büyüktür.",
            practicalTip = "Sayısını şaşırmamak için uygulamadaki titreşimli Tavaf Sayacı'nı kullanabilirsiniz. Kalabalıkta Hacer-i Esved'e ulaşmak için itişmeyin; uzaktan selam vermek yeterlidir.",
            spokenScript = "Beşinci adım, tavaf. Hacer-i Esved hizasındaki yeşil ışık çizgisinde durulur, Bismillahi Allahu Ekber diyerek selam verilir ve Kabe sol tarafa alınarak yedi dönüş yapılır. Her dönüşte bu uygulamadaki titreşimli Tavaf Sayacı'nı kullanabilirsiniz. Kalabalıkta kimseyi incitmeden uzaktan selam verin."
        ),
        UmrahGuideStep(
            id = "umr_6",
            stepNumber = 6,
            title = "Tavaf Namazı & Zemzem",
            badge = "Sünnet",
            summary = "Makam-ı İbrahim arkasında 2 rekat namaz ve kana kana Zemzem",
            details = "Tavaf bitince erkekler sağ omuzunu kapatır. Makam-ı İbrahim arkasında veya Harem'in boş bir köşesinde 2 rekat vacip tavaf namazı kılınır (ilk rekatta Kafirun, ikincide İhlas suresi okunması efdaldir). Ardından kıbleye dönerek niyetle bol bol Zemzem içilir.",
            practicalTip = "Harem içindeki soğuk ve ılık Zemzem sebillerinden pet şişenize doldurup Sa'y alanına geçebilirsiniz.",
            spokenScript = "Altıncı adım, tavaf namazı ve Zemzem. Tavaf tamamlanınca erkekler sağ omuzunu kapatır. Makam-ı İbrahim arkasında veya uygun bir yerde iki rekat tavaf namazı kılınır. Ardından kıbleye dönerek hayırlı niyetlerle Zemzem içilir."
        ),
        UmrahGuideStep(
            id = "umr_7",
            stepNumber = 7,
            title = "Sa'y (Safa – Merve 7 Şavt)",
            badge = "Rükün",
            summary = "Safa'dan Merve'ye 4 gidiş, Merve'den Safa'ya 3 dönüş",
            details = "Safa tepesinde Kabe'ye dönüp dua edilerek başlanır. Merve'ye yürüyüş 1. şavt, dönüş 2. şavt olarak sayılır ve 7. şavt Merve'de tamamlanır. İki yeşil direk arasında erkekler kısa tempoda hafifçe koşar (hervele), kadınlar normal yürür.",
            practicalTip = "Merve tepesi bitişinde saç kesimi için berberler ve güvenli çıkış kapıları yakındadır. Yaşlı/çocuk varsa tekerlekli sandalye/elektrikli araç katını kullanabilirsiniz.",
            spokenScript = "Yedinci adım, Sa'y. Safa tepesinden başlayarak Merve tepesine yürümek bir şavt, Merve'den Safa'ya dönmek ikinci şavttır. Toplam yedi şavt Merve'de tamamlanır. İki yeşil direk arasında erkekler hafif hızlı yürür, kadınlar normal hızda devam eder."
        ),
        UmrahGuideStep(
            id = "umr_8",
            stepNumber = 8,
            title = "Tıraş / Taksir & İhramdan Çıkış",
            badge = "Tamamlandı",
            summary = "Umrenin tamamlanması ve günlük kıyafetlere geçiş",
            details = "Sa'y bittikten sonra erkekler saçlarını tamamen kazıtır (halk) veya kısaltır (taksir). Kadınlar saçlarının uçlarından bir parmak boğumu kadar keser. Böylece ihram yasakları kalkar ve Umre tamamlanmış olur. Allah kabul eylesin!",
            practicalTip = "Hijyenik ve tek kullanımlık jilet/makas kullanan ruhsatlı berberleri tercih edin; otele dönmeden Merve çıkışındaki saat kulesi çevresinde kolayca bulabilirsiniz.",
            spokenScript = "Sekizinci ve son adım, tıraş ve ihramdan çıkış. Erkekler saçını kazıtır veya kısaltır. Kadınlar saç uçlarından parmak boğumu kadar keser. Böylece ihram yasakları kalkar ve Umreniz tamamlanır. Allah kabul eylesin."
        )
    )

    val duas: List<DuaGuideItem> = listOf(
        DuaGuideItem(
            id = "dua_travel",
            category = "Yolculuk",
            title = "Araçla Sefere Çıkış Duası",
            arabicText = "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَى رَبِّنَا لَمُنْقَلِبُونَ",
            pronunciation = "Sübhânellezî sehhara lenâ hâzâ ve mâ künnâ lehû mukrinîn. Ve innâ ilâ Rabbinâ lemünkalibûn.",
            turkishMeaning = "Bunu bizim hizmetimize veren Allah'ı tenzih ederiz; yoksa bizim buna gücümüz yetmezdi. Şüphesiz biz Rabbimize döneceğiz.",
            contextNote = "Araca binip yolculuğa başlarken 3 kere Tekbir getirildikten sonra okunur."
        ),
        DuaGuideItem(
            id = "dua_talbiyah",
            category = "İhram",
            title = "Telbiye",
            arabicText = "لَبَّيْكَ اللَّهُمَّ لَبَّيْكَ، لَبَّيْكَ لَا شَرِيكَ لَكَ لَبَّيْكَ، إِنَّ الْحَمْدَ وَالنِّعْمَةَ لَكَ وَالْمُلْكَ، لَا شَرِيكَ لَكَ",
            pronunciation = "Lebbeyk Allâhümme lebbeyk. Lebbeyke lâ şerîke leke lebbeyk. İnnel hamde ven ni'mete leke vel mülk. Lâ şerîke lek.",
            turkishMeaning = "Buyur Allah'ım buyur! Senin ortağın yoktur. Hamd, nimet ve mülk yalnız sana aittir.",
            contextNote = "Mikat'tan Kabe'ye kadar sık sık tekrarlanır."
        ),
        DuaGuideItem(
            id = "dua_rabbena",
            category = "Tavaf",
            title = "Rükni Yemani – Hacer-i Esved Duası",
            arabicText = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            pronunciation = "Rabbenâ âtinâ fid dünyâ haseneten ve fil âhireti haseneten ve kınâ azâben nâr.",
            turkishMeaning = "Rabbimiz! Bize dünyada iyilik ve güzellik, ahirette de iyilik ve güzellik ver; bizi cehennem azabından koru.",
            contextNote = "Her şavtın son bölümünde okunması Peygamberimiz'in (s.a.v.) sünnetidir."
        ),
        DuaGuideItem(
            id = "dua_zamzam",
            category = "Harem",
            title = "Zemzem İçme Duası",
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا وَرِزْقًا وَاسِعًا وَشِفَاءً مِنْ كُلِّ دَاءٍ",
            pronunciation = "Allâhümme innî es'elüke ilmen nâfian ve rızkan vâsian ve şifâen min külli dâ'.",
            turkishMeaning = "Allah'ım! Senden faydalı ilim, bol rızık ve her türlü hastalığa şifa dilerim.",
            contextNote = "Kıbleye dönüp üç yudumda, besmele ile içilir."
        ),
        DuaGuideItem(
            id = "dua_say",
            category = "Sa'y",
            title = "Safa ve Merve Zikri",
            arabicText = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            pronunciation = "Lâ ilâhe illallâhu vahdehû lâ şerîke leh, lehül mülkü ve lehül hamdü ve hüve alâ külli şey'in kadîr.",
            turkishMeaning = "Allah'tan başka ilah yoktur, O tektir, ortağı yoktur. Mülk ve hamd O'na aittir; O her şeye kadirdir.",
            contextNote = "Safa ve Merve tepelerinde Kabe'ye dönülerek okunur."
        ),
        DuaGuideItem(
            id = "dua_medina",
            category = "Medine",
            title = "Mescid-i Nebevi Selamlama (Salat-u Selam)",
            arabicText = "السَّلَامُ عَلَيْكَ يَا رَسُولَ اللَّهِ، وَرَحْمَةُ اللَّهِ وَبَرَكَاتُهُ",
            pronunciation = "Esselâmü aleyke yâ Resûlallâh, ve rahmetullâhi ve berekâtüh.",
            turkishMeaning = "Selam sana olsun ey Allah'ın Resulü; Allah'ın rahmeti ve bereketi senin üzerine olsun.",
            contextNote = "Ravza-i Mutahhara ziyaretinde edeb ve sükunetle söylenir."
        )
    )

    val ziyaratSites: List<ZiyaratSite> = listOf(
        ZiyaratSite(
            id = "ziy_haram",
            city = "Mekke",
            title = "Mescid-i Haram & Kabe-i Muazzama",
            subtitle = "İslam'ın kıblesi, Hacer-i Esved & Makam-ı İbrahim",
            distanceText = "Merkez",
            bestTime = "Sabah namazı sonrası / Gece geç saat",
            description = "Kabe'nin etrafında tavaf, Altın Oluk (Mizab-ı Rahme), Hatim/Hicr-i İsmail ve Zemzem kuyusu bu mübarek alandadır.",
            parkingAndAccess = "Kuday (Kudai) Büyük Otoparkı'ndan 24 saat ücretsiz/uygun ring otobüsleri kalkar.",
            lat = 21.4225,
            lng = 39.8262,
            spokenScript = "Mescid-i Haram ve Kabe-i Muazzama. İslam'ın kıblesi olan Kabe, Hacer-i Esved, Makam-ı İbrahim ve Hicr-i İsmail buradadır. Aracınızı Kuday otoparkına bırakıp ring servisleriyle rahatça ulaşabilirsiniz."
        ),
        ZiyaratSite(
            id = "ziy_hira",
            city = "Mekke",
            title = "Nur Dağı & Hira Mağarası",
            subtitle = "İlk vahyin (Alak Suresi) indiği mübarek dağ",
            distanceText = "Harem'e ~6 km",
            bestTime = "İmsak / Sabah serinliğinde",
            description = "Peygamberimiz'in (s.a.v.) vahiy öncesi tefekküre çekildiği ve ilk ayetlerin indiği yerdir. Eteklerinde modern bir Hira Kültür Merkezi ve otopark bulunur.",
            parkingAndAccess = "Geniş araç otoparkı mevcut. Zirveye çıkış dik merdivenlidir; yaşlılar için etek kısmından ziyaret ve dua uygundur.",
            lat = 21.4574,
            lng = 39.8598,
            spokenScript = "Nur Dağı ve Hira Mağarası. Harem'e yaklaşık altı kilometre mesafededir. İlk vahiy olan Alak suresinin indiği mübarek mekandır. Sıcak bastırmadan sabah erken saatlerde ziyaret edilmesi tavsiye edilir."
        ),
        ZiyaratSite(
            id = "ziy_thawr",
            city = "Mekke",
            title = "Sevr Dağı & Mağarası",
            subtitle = "Hicret esnasında sığınılan tarihi mağara",
            distanceText = "Harem'e ~5 km (Güney)",
            bestTime = "Sabah erken",
            description = "Hz. Peygamber ve Hz. Ebubekir'in (r.a.) Medine'ye hicret ederken 3 gün kaldıkları mağaradır. Dağın eteğindeki alandan ziyaret ve dua edilir.",
            parkingAndAccess = "Kuday yönüne yakın olduğu için kendi aracınızla çok rahat ulaşılabilir.",
            lat = 21.3770,
            lng = 39.8495,
            spokenScript = "Sevr Dağı ve Mağarası. Hicret sırasında Peygamberimiz ve Hazreti Ebubekir'in üç gün sığındıkları tarihi mekandır. Harem'in güneyinde, araçla kolayca ulaşılabilen bir noktadadır."
        ),
        ZiyaratSite(
            id = "ziy_arafat",
            city = "Mekke",
            title = "Arafat & Cebel-i Rahme",
            subtitle = "Veda Hutbesi'nin okunduğu ve vakfenin yapıldığı yer",
            distanceText = "Harem'e ~20 km",
            bestTime = "Sabah veya ikindi sonrası",
            description = "Haccın en büyük rüknü olan vakfe burada yapılır. Rahmet Tepesi (Cebel-i Rahme) eteklerinde bol bol dua edilir ve Nemire Mescidi görülür.",
            parkingAndAccess = "Geniş otoyol ve araç park alanları vardır; kendi aracınızla Arafat-Müzdelife-Mina turunu tek seferde yapabilirsiniz.",
            lat = 21.3548,
            lng = 39.9838,
            spokenScript = "Arafat ve Rahmet Tepesi. Harem'e yaklaşık yirmi kilometre mesafededir. Veda Hutbesi'nin irad edildiği ve hac vakfesinin yapıldığı mübarek alandır. Kendi aracınızla Müzdelife ve Mina'yı da aynı turda gezebilirsiniz."
        ),
        ZiyaratSite(
            id = "ziy_mualla",
            city = "Mekke",
            title = "Cennetü'l-Mualla Kabristanı",
            subtitle = "Hz. Hatice (r.a.) ve pek çok sahabenin kabri",
            distanceText = "Harem'e ~1,5 km",
            bestTime = "Sabah / İkindi",
            description = "Mekke'nin en kadim mezarlığıdır. Başta müminlerin annesi Hz. Hatice (r.a.) olmak üzere pek çok sahabe ve alim burada medfundur.",
            parkingAndAccess = "Yakın çevrede kısa süreli park veya Harem'den yürüyüş/taksi ile ulaşım önerilir.",
            lat = 21.4342,
            lng = 39.8323,
            spokenScript = "Cennetü'l-Mualla Kabristanı. Harem'e bir buçuk kilometre uzaklıkta, başta Hazreti Hatice annemiz olmak üzere pek çok sahabenin medfun bulunduğu mübarek kabristandır."
        ),
        ZiyaratSite(
            id = "ziy_nabawi",
            city = "Medine",
            title = "Mescid-i Nebevi & Ravza-i Mutahhara",
            subtitle = "Yeşil Kubbe, Hücre-i Saadet & Cennet Bahçesi",
            distanceText = "Merkez",
            bestTime = "Nusuk randevu saatinde",
            description = "Peygamber Efendimiz'in (s.a.v.) mescidi ve kabr-i şeriflerinin bulunduğu nurani mekandır. Ravza-i Mutahhara ziyareti için Nusuk uygulamasından önceden randevu alınmalıdır.",
            parkingAndAccess = "Mescid-i Nebevi'nin altında çok katlı devasa kapalı otopark (24 saat açık) bulunur; tavan bagajı yüksekliğine dikkat edin.",
            lat = 24.4672,
            lng = 39.6112,
            spokenScript = "Mescid-i Nebevi ve Ravza-i Mutahhara. Yeşil Kubbe'nin altında Peygamber Efendimiz'in kabr-i şerifleri bulunur. Ravza ziyareti için mutlaka Nusuk uygulamasından önceden randevunuzu alın. Mescidin altında geniş kapalı otopark mevcuttur."
        ),
        ZiyaratSite(
            id = "ziy_quba",
            city = "Medine",
            title = "Kuba Mescidi",
            subtitle = "İslam tarihinde inşa edilen ilk mescit",
            distanceText = "Mescid-i Nebevi'ye ~4 km",
            bestTime = "Cumartesi sabahı (sünnet) veya herhangi bir gün",
            description = "Evde/otelde abdest alıp Kuba Mescidi'nde 2 rekat namaz kılmanın bir Umre sevabına denk olduğu hadis-i şerifle müjdelenmiştir.",
            parkingAndAccess = "Çok geniş ücretsiz otoparkı ve hurma bahçeleri çevresinde yürüyüş yolu vardır.",
            lat = 24.4392,
            lng = 39.6173,
            spokenScript = "Kuba Mescidi. İslam tarihinde inşa edilen ilk mescittir. Abdest alıp burada iki rekat namaz kılmanın bir Umre sevabına denk olduğu müjdelenmiştir. Kendi aracınız için geniş ücretsiz otoparkı vardır."
        ),
        ZiyaratSite(
            id = "ziy_uhud",
            city = "Medine",
            title = "Uhud Şehitliği & Okçular Tepesi",
            subtitle = "Hz. Hamza (r.a.) ve Uhud şehitleri",
            distanceText = "Mescid-i Nebevi'ye ~5 km",
            bestTime = "Sabah serinliği",
            description = "Uhud Savaşı'nın yaşandığı vadi, Okçular Tepesi (Cebel-i Rumat) ve başta Seyyidü'ş-Şüheda Hz. Hamza (r.a.) olmak üzere 70 şehidin kabri yer alır.",
            parkingAndAccess = "Doğrudan önünde büyük otopark ve hediyelik/hurma pazarı mevcuttur.",
            lat = 24.5033,
            lng = 39.6114,
            spokenScript = "Uhud Şehitliği ve Okçular Tepesi. Mescid-i Nebevi'ye beş kilometre mesafededir. Başta Hazreti Hamza olmak üzere yetmiş şehidimiz burada medfundur."
        ),
        ZiyaratSite(
            id = "ziy_qiblatayn",
            city = "Medine",
            title = "Kıbleteyn Mescidi (İki Kıbleli Mescit)",
            subtitle = "Kıblenin Kudüs'ten Kabe'ye çevrildiği mescit",
            distanceText = "Mescid-i Nebevi'ye ~5 km",
            bestTime = "Öğleden önce / İkindi",
            description = "Namaz esnasında vahiy gelerek kıblenin Mescid-i Aksa'dan Mescid-i Haram'a çevrildiği tarihi mescittir.",
            parkingAndAccess = "Çevresinde araç parkı kolaydır; Uhud ve Yedi Mescitler ile aynı rotada gezilebilir.",
            lat = 24.4841,
            lng = 39.5786,
            spokenScript = "Kıbleteyn Mescidi, yani İki Kıbleli Mescit. Namaz esnasında gelen vahiyle kıblenin Kudüs'ten Kabe'ye çevrildiği mübarek mekandır."
        ),
        ZiyaratSite(
            id = "ziy_umayyad",
            city = "Güzergah",
            title = "Şam Emeviye Camii",
            subtitle = "Yol üstü tarihi mola & ibadet mekanı",
            distanceText = "Şam Merkezi (M5 yakını)",
            bestTime = "Gündüz saatleri",
            description = "İslam mimarisinin en eski ve görkemli eserlerinden biridir. Güvenlik koşulları ve zamanlama elverirse gündüz saatlerinde kısa bir namaz molası için kıymetli bir duraktır.",
            parkingAndAccess = "Eski şehir çevresindeki güvenlikli otoparka bırakıp kısa yürüyüşle geçilmesi önerilir.",
            lat = 33.5119,
            lng = 36.3067,
            spokenScript = "Güzergah üzeri durak: Şam Emeviye Camii. İslam mimarisinin en köklü eserlerinden biridir. Yolculuk zamanlaması uygun olduğunda yalnızca gündüz saatlerinde kısa bir namaz molası olarak ziyaret edilebilir."
        ),
        ZiyaratSite(
            id = "ziy_mutah",
            city = "Güzergah",
            title = "Mute Şehitliği & Türbeleri (Ürdün)",
            subtitle = "Zeyd b. Harise, Cafer-i Tayyar & Abdullah b. Revaha",
            distanceText = "Kerek Bölgesi (Ürdün)",
            bestTime = "Gündüz",
            description = "Amman'dan Ma'an'a inerken Kraliyet Yolu üzerinde bulunan ve Mute Savaşı'nın üç büyük komutanının medfun olduğu manevi duraktır.",
            parkingAndAccess = "Çöl otoyoluna alternatif tarihi rota üzerindedir; yaklaşık 1,5 saat ekstra zaman ayırmak gerekir.",
            lat = 31.0642,
            lng = 35.7026,
            spokenScript = "Ürdün güzergahında Mute Şehitliği. Zeyd bin Harise, Cafer-i Tayyar ve Abdullah bin Revaha hazretlerinin medfun olduğu önemli bir manevi duraktır."
        )
    )

    val borderGuides: List<BorderGuideStep> = listOf(
        BorderGuideStep(
            id = "bg_1",
            order = 1,
            countryLabel = "TÜRKİYE ÇIKIŞ",
            title = "Cilvegözü Sınır Kapısı (Hatay)",
            feesSummary = "Yurt Dışı Çıkış Harcı: 1.250 TL / kişi",
            warning = "Kamyonet (N1/Ticari) ruhsatlı araçlarda ek sigorta/geçiş prosedürü uygulanabilir; yola çıkmadan M1 otomobil dönüşümü veya sınır onayını teyit edin.",
            bullets = listOf(
                "Çıkış harcını önceden Dijital Vergi Dairesi veya mobil bankacılıktan ödeyip dekontunu alın.",
                "Araç ruhsatı başkasının (şirket/eş/baba) üzerineyse noter onaylı ve yurt dışına çıkış yetkili vekaletname zorunludur.",
                "Reyhanlı'da deponuzu tam doldurun; nakit USD'leri yıpranmamış ve küçük banknot olarak hazırlayın."
            ),
            spokenScript = "Birinci etap: Türkiye çıkış, Cilvegözü Sınır Kapısı. Kişi başı bin iki yüz elli lira yurt dışı çıkış harcını önceden bankadan ödeyin. Araç başkasının üzerineyse noter onaylı vekaletname şarttır. Kamyonet ruhsatlı araçlar için sınırda ek prosedür olabileceğini unutmayın."
        ),
        BorderGuideStep(
            id = "bg_2",
            order = 2,
            countryLabel = "SURİYE GEÇİŞİ",
            title = "Babül Hawa → Şam → Nasib",
            feesSummary = "Giriş: 100 USD/araç • Vize: 25 USD/kişi • Çıkış: 5 USD/araç",
            warning = "Gündüz sürüşü şiddetle önerilir! Gece saatlerinde yolda ilerlemeyin ve tüm ödemeleri dönüş için de ayrı ayrı nakit USD olarak ayırın.",
            bullets = listOf(
                "Sınır kapısında geçiş evraklarını ve pasaport mühürlerini kaybetmeden şeffaf dosyada tutun.",
                "M5 otoyolu üzerinden ilerleyin; yalnızca büyük ve aydınlatmalı istasyonlardan yakıt alın.",
                "Dönüşte de aynı tutarlar (100 USD araç giriş, 25 USD kişi başı vize, 5 USD çıkış) tekrar ödenir."
            ),
            spokenScript = "İkinci etap: Suriye geçişi. Araç girişi yüz dolar, transit vize kişi başı yirmi beş dolar, araç çıkışı beş dolardır. Dönüşte de aynı ücretler ödenir. Güvenlik için kesinlikle gündüz sürüşü yapın ve ödemeler için yanınızda yeni seri nakit dolar bulundurun."
        ),
        BorderGuideStep(
            id = "bg_3",
            order = 3,
            countryLabel = "ÜRDÜN GEÇİŞİ",
            title = "Caber → Amman → Müdevvere",
            feesSummary = "Sigorta: 54 JOD (~80 USD/araç) • Vergi: 20 JOD (~30 USD)",
            warning = "Ürdün giriş vergisi uygulamaya göre araç veya kişi başı talep edilebilir; maliyet hesaplayıcıdaki anahtarla bütçenizi kontrol edin.",
            bullets = listOf(
                "Caber sınırında küçük bir miktar Ürdün Dinarı (JOD) bozdurmak işlemleri hızlandırır.",
                "Amman, kapalı otoparklı aile otelleri ve temiz lokantalarıyla en güvenli geceleme üssüdür.",
                "Amman - Ma'an - Müdevvere Çöl Otoyolu (Route 15) rahattır; hız tümseklerine ve yan rüzgara dikkat edin."
            ),
            spokenScript = "Üçüncü etap: Ürdün geçişi. Caber sınır kapısında araç sigortası elli dört Ürdün dinarı, yani yaklaşık seksen dolar; giriş vergisi ise yirmi dinar, yaklaşık otuz dolardır. Geceleme için en konforlu ve güvenli ara durak Amman'dır."
        ),
        BorderGuideStep(
            id = "bg_4",
            order = 4,
            countryLabel = "SUUDİ ARABİSTAN GİRİŞ",
            title = "Halat Ammar Kapısı → Tebük",
            feesSummary = "3 Aylık Sigorta: 460 SAR/araç • 90 Gün Vize: 107 USD/kişi",
            warning = "Yeşil (Hususi) pasaport sahipleri dahil herkes için Suudi Arabistan vizesi (107 USD) zorunludur! Reçeteli ilaçlar için İngilizce doktor raporu taşıyın.",
            bullets = listOf(
                "E-vize çıktılarınızı ve araç sigorta poliçenizi (Tebük çıkışı dahil) her kontrol noktasında hazır tutun.",
                "Suudi sınırında araç içi bagaj ve ilaç denetimi titizlikle yapılır.",
                "Tebük'e ulaşınca yerel SIM veya eSIM edinip nakit Suudi Riyali (SAR) çekebilirsiniz."
            ),
            spokenScript = "Dördüncü etap: Suudi Arabistan giriş, Halat Ammar kapısı. Üç aylık araç sigortası dört yüz altmış riyal, doksan günlük vize kişi başı yüz yedi dolardır. Yeşil pasaport dahil herkes vizeye tabidir. Reçeteli ilaçlarınız için İngilizce raporunuzu hazır tutun."
        ),
        BorderGuideStep(
            id = "bg_5",
            order = 5,
            countryLabel = "ÇÖL OTOYOLU SÜRÜŞÜ",
            title = "Tebük → Teyma → Hayber → Medine",
            feesSummary = "Yakıt oldukça ekonomik (91 veya 95 oktan)",
            warning = "Saher radar kameraları son derece aktiftir! Genellikle 120 km/s hız sınırına ve emniyet kemerine titizlikle uyun.",
            bullets = listOf(
                "Alacakaranlıkta ve gece çöl kenarlarında deve geçişi uyarı levhalarına ekstra dikkat edin.",
                "Her 100-120 km'de modern SASCO ve Aldrees istasyonlarında yakıt, mescit ve temiz lavabo bulunur.",
                "Yakıt deponuzu hiçbir zaman yarıdan aşağı düşürmeyin ve araçta en az 5 litre yedek su bulundurun."
            ),
            spokenScript = "Beşinci etap: Suudi Arabistan içi çöl otoyolu sürüşü. Asfalt kalitesi mükemmeldir ancak radar kameraları çok hassastır; yüz yirmi kilometre hız sınırını aşmayın. Deponuzu yarıdan aşağı düşürmeden SASCO veya Aldrees istasyonlarından ikmal yapın ve gece deve geçişlerine dikkat edin."
        ),
        BorderGuideStep(
            id = "bg_6",
            order = 6,
            countryLabel = "HAREM & DÖNÜŞ",
            title = "Medine & Mekke Park, Ring ve Nusuk",
            feesSummary = "Suudi Çıkış: Ücretsiz • Türkiye Giriş: Ücretsiz",
            warning = "Mekke girişinde vize kontrolü yapılır. Harem-i Şerif çevresi araç trafiğine kapalıdır; ceza yememek için Kuday veya otel otoparkını kullanın.",
            bullets = listOf(
                "Ravza-i Mutahhara ziyareti için Nusuk uygulamasından randevuyu yola çıkmadan alın.",
                "Mekke'de Aziziye bölgesinde geniş park ve 24 saat Harem'e ücretsiz ring servisi olan ekonomik otelleri (~80 SAR) seçin.",
                "Aracınızı park ettiğiniz kat ve kolon numarasının fotoğrafını mutlaka çekin."
            ),
            spokenScript = "Altıncı etap: Medine ve Mekke düzeni ile dönüş. Ravza ziyareti için Nusuk randevunuzu önceden alın. Mekke'de Harem çevresi trafiğe kapalı olduğundan aracınızı Kuday veya Aziziye'deki otoparklara bırakıp ring servisleri kullanın. Suudi Arabistan çıkışı ve Türkiye girişi ücretsizdir. Hayırlı yolculuklar ve kabul olmuş bir Umre dileriz."
        )
    )
}
