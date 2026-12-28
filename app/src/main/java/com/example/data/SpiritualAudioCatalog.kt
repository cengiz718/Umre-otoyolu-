package com.example.data

enum class QuranReciter(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val baseUrl: String
) {
    ALAFASY(
        id = "alafasy",
        displayName = "Mişari Raşid el-Afasi",
        subtitle = "Net & Huzurlu Tilavet • Kuveyt",
        baseUrl = "https://server8.mp3quran.net/afs"
    ),
    SUDAIS(
        id = "sudais",
        displayName = "Abdurrahman es-Sudeys",
        subtitle = "Mescid-i Haram • Kabe İmamı",
        baseUrl = "https://server11.mp3quran.net/sds"
    ),
    MAHER(
        id = "maher",
        displayName = "Mahir el-Muaykili",
        subtitle = "Mescid-i Haram • Duygusal Kıraat",
        baseUrl = "https://server12.mp3quran.net/maher"
    ),
    SHURAIM(
        id = "shuraim",
        displayName = "Suud eş-Şureym",
        subtitle = "Kabe-i Muazzama • Klasik Üslup",
        baseUrl = "https://server7.mp3quran.net/shur"
    ),
    ABDULBASIT(
        id = "abdulbasit",
        displayName = "Abdülbasit Abdüssamed",
        subtitle = "Efsanevi Mısır Okulu • Murattel",
        baseUrl = "https://server7.mp3quran.net/abdulsamad"
    ),
    HUSARY(
        id = "husary",
        displayName = "Mahmud Halil el-Husari",
        subtitle = "Tecvid & Talim Referansı",
        baseUrl = "https://server13.mp3quran.net/husr"
    ),
    MINSHAWI(
        id = "minshawi",
        displayName = "Muhammed Sıddık el-Minşavi",
        subtitle = "Derin Huzur & Huşu • Mısır",
        baseUrl = "https://server11.mp3quran.net/minsh"
    ),
    DOSSARI(
        id = "dossari",
        displayName = "Yasir ed-Devseri",
        subtitle = "Mescid-i Haram • Etkileyici Ton",
        baseUrl = "https://server11.mp3quran.net/yasser"
    );

    fun surahUrl(surahNumber: Int): String {
        val padded = surahNumber.toString().padStart(3, '0')
        return "$baseUrl/$padded.mp3"
    }
}

data class LiveRadioStation(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val streamUrl: String,
    val fallbackUrl: String? = null,
    val isHls: Boolean = false
)

data class QuranSurahAudio(
    val number: Int,
    val turkishName: String,
    val arabicName: String,
    val ayahCount: Int,
    val note: String
) {
    fun mediaId(reciter: QuranReciter): String = "quran_${reciter.id}_$number"
}

data class JourneyDuaAudio(
    val id: String,
    val title: String,
    val category: String,
    val arabicText: String,
    val pronunciationTr: String,
    val meaningTr: String
)

object SpiritualAudioCatalog {

    const val ROOT_ID = "umre_audio_root"
    const val QURAN_ROOT_ID = "umre_quran_root"
    const val RADIO_ROOT_ID = "umre_radio_root"
    const val ILAHI_ROOT_ID = "umre_ilahi_root"
    const val DUA_ROOT_ID = "umre_dua_root"

    val liveRadios: List<LiveRadioStation> = listOf(
        LiveRadioStation(
            id = "radio_vav",
            name = "Vav Radyo",
            category = "Kur'an • Meal • Sohbet",
            description = "Kesintisiz Kur'an-ı Kerim, tefsir, hadis ve maneviyat programları",
            streamUrl = "https://trkvz-radyolar.ercdn.net/radyovav/playlist.m3u8",
            isHls = true
        ),
        LiveRadioStation(
            id = "radio_diyanet_kuran",
            name = "Diyanet Kur'an Radyo",
            category = "7/24 Hatim & Tilavet",
            description = "Diyanet İşleri Başkanlığı resmi Kur'an-ı Kerim ve meali yayını",
            streamUrl = "https://eustr73.mediatriple.net/videoonlylive/mtikoimxnztxlive/broadcast_5e3c14192aa92.smil/playlist.m3u8",
            fallbackUrl = "https://content.nocvp.com/asset/7LzphJom/playlist.m3u8",
            isHls = true
        ),
        LiveRadioStation(
            id = "radio_diyanet",
            name = "Diyanet Radyo",
            category = "Dini Yayın • İlahi • Bilgi",
            description = "Diyanet İşleri Başkanlığı kültür, aile, ilahi ve dini bilgi radyosu",
            streamUrl = "https://eustr73.mediatriple.net/videoonlylive/mtikoimxnztxlive/broadcast_5e3c1171d7d2a.smil/playlist.m3u8",
            fallbackUrl = "https://content.nocvp.com/asset/7Lzp89e5/playlist.m3u8",
            isHls = true
        ),
        LiveRadioStation(
            id = "radio_risalet",
            name = "Diyanet Risalet Radyo",
            category = "Siyer • Hadis • Tefsir",
            description = "Peygamber Efendimizin hayatı, siyer ve risalet temalı yayınlar",
            streamUrl = "https://eustr73.mediatriple.net/videoonlylive/mtikoimxnztxlive/broadcast_5e3c1520b2626.smil/playlist.m3u8",
            isHls = true
        ),
        LiveRadioStation(
            id = "radio_akra",
            name = "Akra FM",
            category = "İlahi • Tasavvuf • Sohbet",
            description = "Tasavvuf musikisi, seçkin ilahiler ve gönül dünyası sohbetleri",
            streamUrl = "https://cdn3.akradyo.net/akracanli2/_definst_/livestream_aac/playlist.m3u8",
            isHls = true
        ),
        LiveRadioStation(
            id = "radio_lalegul",
            name = "Lalegül FM",
            category = "İlahi • Kaside • Sohbet",
            description = "Günün her saati huzur veren ilahiler, kasideler ve ilmi sohbetler",
            streamUrl = "https://icecast.netmedya.net/lalegulfm",
            isHls = false
        ),
        LiveRadioStation(
            id = "radio_erkam",
            name = "Erkam Radyo",
            category = "İlahi • Kur'an • Gönül",
            description = "Seçkin ilahiler, ezgiler, Kur'an tilaveti ve yol arkadaşlığı",
            streamUrl = "https://live.raddyo.com/radio/8010/radio.mp3",
            fallbackUrl = "https://yayin2.canliyayin.org:10910/stream",
            isHls = false
        )
    )

    val quranSurahs: List<QuranSurahAudio> = listOf(
        QuranSurahAudio(1, "Fatiha", "الفاتحة", 7, "Yolculuğun ve her hayrın açılışı"),
        QuranSurahAudio(18, "Kehf", "الكهف", 110, "Cuma ve uzun yolculuk nuru"),
        QuranSurahAudio(36, "Yasin", "يس", 83, "Kur'an'ın kalbi, huzur ve bereket"),
        QuranSurahAudio(48, "Fetih", "الفتح", 29, "Kutsal topraklara yöneliş ve müjde"),
        QuranSurahAudio(55, "Rahman", "الرحمن", 78, "Rabbimizin nimetlerini tefekkür"),
        QuranSurahAudio(56, "Vakıa", "الواقعة", 96, "Bereket ve rızık duası niyetiyle"),
        QuranSurahAudio(67, "Mülk", "الملك", 30, "Gece konaklamasında koruma"),
        QuranSurahAudio(78, "Nebe (Amme)", "النبأ", 40, "Kısa ama derin tefekkür suresi"),
        QuranSurahAudio(93, "Duha", "الضحى", 11, "Sabah yola çıkarken ferahlık"),
        QuranSurahAudio(94, "İnşirah", "الشرح", 8, "Sınır ve yol yorgunluğunda gönül genişliği"),
        QuranSurahAudio(106, "Kureyş", "قريش", 4, "Kabe ve yolculuk emniyeti duası"),
        QuranSurahAudio(112, "İhlas", "الإخلاص", 4, "Tevhid ve korunma"),
        QuranSurahAudio(113, "Felak", "الفلق", 5, "Yolculukta şerlerden sığınma"),
        QuranSurahAudio(114, "Nas", "الناس", 6, "Vesvese ve kötülüklerden muhafaza")
    )

    val journeyDuas: List<JourneyDuaAudio> = listOf(
        JourneyDuaAudio(
            id = "dua_sefer",
            title = "Sefer (Araca Biniş) Duası",
            category = "Yola Çıkış",
            arabicText = "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَٰذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَىٰ رَبِّنَا لَمُنقَلِبُونَ",
            pronunciationTr = "Sübhanellezi sahhara lena haza ve ma künna lehu mukrinin ve inna ila rabbina le münkalibun.",
            meaningTr = "Bunu bizim hizmetimize veren Allah'ı tenzih ederiz; yoksa bizim buna gücümüz yetmezdi. Şüphesiz biz Rabbimize döneceğiz."
        ),
        JourneyDuaAudio(
            id = "dua_telbiye",
            title = "Telbiye (Umre Niyeti)",
            category = "Mikat & İhram",
            arabicText = "لَبَّيْكَ اللَّهُمَّ لَبَّيْكَ، لَبَّيْكَ لَا شَرِيكَ لَكَ لَبَّيْكَ، إِنَّ الْحَمْدَ وَالنِّعْمَةَ لَكَ وَالْمُلْكَ لَا شَرِيكَ لَكَ",
            pronunciationTr = "Lebbeyk Allahümme lebbeyk. Lebbeyke la şerike leke lebbeyk. İnnel hamde ven-ni'mete leke vel-mülk, la şerike lek.",
            meaningTr = "Buyur Allah'ım buyur! Emrine amadeyim, Senin hiçbir ortağın yoktur. Hamd, nimet ve mülk yalnız Sana aittir."
        ),
        JourneyDuaAudio(
            id = "dua_kabe_ilk",
            title = "Kabe'yi İlk Görüş Duası",
            category = "Mekke-i Mükerreme",
            arabicText = "اللَّهُمَّ زِدْ هَٰذَا الْبَيْتَ تَشْرِيفًا وَتَعْظِيمًا وَتَكْرِيمًا وَمَهَابَةً",
            pronunciationTr = "Allahümme zid hazelbetye teşrifen ve ta'zimen ve tekrimen ve mehabeten.",
            meaningTr = "Allah'ım! Bu Beyt'in (Kabe'nin) şerefini, azametini, ikramını ve heybetini artır."
        ),
        JourneyDuaAudio(
            id = "dua_rabbene",
            title = "Tavaf & Hayır Duası (Rabbena)",
            category = "Tavaf",
            arabicText = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            pronunciationTr = "Rabbena atina fid-dünya haseneten ve fil-ahireti haseneten ve kına azaben-nar.",
            meaningTr = "Rabbimiz! Bize dünyada da iyilik ver, ahirette de iyilik ver ve bizi ateş azabından koru."
        ),
        JourneyDuaAudio(
            id = "dua_nebevi",
            title = "Mescid-i Nebevi Selamlaması",
            category = "Medine-i Münevvere",
            arabicText = "السَّلَامُ عَلَيْكَ يَا رَسُولَ اللَّهِ، السَّلَامُ عَلَيْكَ يَا نَبِيَّ اللَّهِ",
            pronunciationTr = "Es-selamu aleyke ya Resulallah. Es-selamu aleyke ya Nebiyyallah.",
            meaningTr = "Selam Sana olsun ey Allah'ın Resulü! Selam Sana olsun ey Allah'ın Peygamberi!"
        ),
        JourneyDuaAudio(
            id = "dua_donus",
            title = "Sağ Salim Dönüş & Şükür",
            category = "Dönüş",
            arabicText = "آيِبُونَ تَائِبُونَ عَابِدُونَ لِرَبِّنَا حَامِدُونَ",
            pronunciationTr = "Ayibune taibune abidune li-rabbina hamidun.",
            meaningTr = "Yurdumuza dönenler, tövbe edenler, ibadet edenler ve Rabbimize hamd edenleriz."
        )
    )

    fun findSurah(number: Int): QuranSurahAudio? = quranSurahs.firstOrNull { it.number == number }

    fun findRadio(id: String): LiveRadioStation? = liveRadios.firstOrNull { it.id == id }

    fun findIlahi(id: String): IlahiTrack? =
        IlahiTrack.entries.firstOrNull { "ilahi_${it.name.lowercase()}" == id }
}
