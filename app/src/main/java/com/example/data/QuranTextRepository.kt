package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class QuranAyahText(
    val numberInSurah: Int,
    val arabicText: String,
    val turkishTranslation: String
)

data class QuranSurahContent(
    val surahNumber: Int,
    val nameTr: String,
    val arabicName: String,
    val ayahs: List<QuranAyahText>,
    val isOfflineBundled: Boolean = false
)

/**
 * Provides full Arabic + Turkish Diyanet Quran text for reading & tracking.
 * Essential short travel surahs are bundled 100% offline; longer surahs are
 * fetched once from the official free AlQuran Cloud API and cached locally.
 */
object QuranTextRepository {

    private val offlineBundledSurahs: Map<Int, QuranSurahContent> = mapOf(
        1 to QuranSurahContent(
            surahNumber = 1,
            nameTr = "Fatiha Suresi",
            arabicName = "الفاتحة",
            isOfflineBundled = true,
            ayahs = listOf(
                QuranAyahText(1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "Rahmân ve Rahîm olan Allah'ın adıyla."),
                QuranAyahText(2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "Hamd, âlemlerin Rabbi Allah'a mahsustur."),
                QuranAyahText(3, "الرَّحْمَٰنِ الرَّحِيمِ", "O, Rahmân ve Rahîm'dir."),
                QuranAyahText(4, "مَالِكِ يَوْمِ الدِّينِ", "Din (hesap) gününün sahibidir."),
                QuranAyahText(5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "Yalnız Sana kulluk eder, yalnız Senden yardım dileriz."),
                QuranAyahText(6, "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "Bizi dosdoğru yola ilet."),
                QuranAyahText(7, "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ", "Kendilerine nimet verdiklerinin yoluna; gazaba uğrayanların ve sapmışların yoluna değil.")
            )
        ),
        94 to QuranSurahContent(
            surahNumber = 94,
            nameTr = "İnşirah Suresi",
            arabicName = "الشرح",
            isOfflineBundled = true,
            ayahs = listOf(
                QuranAyahText(1, "أَلَمْ نَشْرَحْ لَكَ صَدْرَكَ", "Biz senin göğsünü açıp genişletmedik mi?"),
                QuranAyahText(2, "وَوَضَعْنَا عَنكَ وِزْرَكَ", "Belini büken yükünü üzerinden indirmedik mi?"),
                QuranAyahText(3, "الَّذِي أَنقَضَ ظَهْرَكَ", "Ki o yük senin sırtını ağırlaştırmıştı."),
                QuranAyahText(4, "وَرَفَعْنَا لَكَ ذِكْرَكَ", "Senin şanını ve ününü yüceltmedik mi?"),
                QuranAyahText(5, "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا", "Şüphesiz zorlukla beraber bir kolaylık vardır."),
                QuranAyahText(6, "إِنَّ مَعَ الْعُسْرِ يُسْرًا", "Gerçekten zorlukla beraber bir kolaylık vardır."),
                QuranAyahText(7, "فَإِذَا فَرَغْتَ فَانصَبْ", "Öyleyse bir işi bitirince diğerine koyul."),
                QuranAyahText(8, "وَإِلَىٰ رَبِّكَ فَارْغَب", "Ve yalnız Rabbine yönel.")
            )
        ),
        106 to QuranSurahContent(
            surahNumber = 106,
            nameTr = "Kureyş Suresi",
            arabicName = "قريش",
            isOfflineBundled = true,
            ayahs = listOf(
                QuranAyahText(1, "لِإِيلَافِ قُرَيْشٍ", "Kureyş'e kolaylaştırılıp alıştırıldığı için,"),
                QuranAyahText(2, "إِيلَافِهِمْ رِحْلَةَ الشِّتَاءِ وَالصَّيْفِ", "Kış ve yaz yolculuklarına alıştırıldıkları için,"),
                QuranAyahText(3, "فَلْيَعْبُدُوا رَبَّ هَٰذَا الْبَيْتِ", "Bu Ev'in (Kabe'nin) Rabbine kulluk etsinler."),
                QuranAyahText(4, "الَّذِي أَطْعَمَهُم مِّن جُوعٍ وَآمَنَهُم مِّنْ خَوْفٍ", "O, kendilerini açlıktan doyuran ve korkudan emin kılan Rab'dir.")
            )
        ),
        112 to QuranSurahContent(
            surahNumber = 112,
            nameTr = "İhlas Suresi",
            arabicName = "الإخلاص",
            isOfflineBundled = true,
            ayahs = listOf(
                QuranAyahText(1, "قُلْ هُوَ اللَّهُ أَحَدٌ", "De ki: O Allah birdir."),
                QuranAyahText(2, "اللَّهُ الصَّمَدُ", "Allah Samed'dir (her şey O'na muhtaçtır)."),
                QuranAyahText(3, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "Doğurmamıştır ve doğurulmamıştır."),
                QuranAyahText(4, "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", "Hiçbir şey O'na denk değildir.")
            )
        ),
        113 to QuranSurahContent(
            surahNumber = 113,
            nameTr = "Felak Suresi",
            arabicName = "الفلق",
            isOfflineBundled = true,
            ayahs = listOf(
                QuranAyahText(1, "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "De ki: Sabahın Rabbine sığınırım."),
                QuranAyahText(2, "مِن شَرِّ مَا خَلَقَ", "Yarattığı şeylerin şerrinden,"),
                QuranAyahText(3, "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", "Karanlığı çöktüğü zaman gecenin şerrinden,"),
                QuranAyahText(4, "وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ", "Düğümlere üfleyen büyücülerin şerrinden,"),
                QuranAyahText(5, "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", "Haset ettiği zaman hasetçinin şerrinden.")
            )
        ),
        114 to QuranSurahContent(
            surahNumber = 114,
            nameTr = "Nas Suresi",
            arabicName = "الناس",
            isOfflineBundled = true,
            ayahs = listOf(
                QuranAyahText(1, "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "De ki: İnsanların Rabbine sığınırım."),
                QuranAyahText(2, "مَلِكِ النَّاسِ", "İnsanların Meliki'ne (hükümdarına),"),
                QuranAyahText(3, "إِلَٰهِ النَّاسِ", "İnsanların İlâhına,"),
                QuranAyahText(4, "مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ", "Sinsi vesvesecinin şerrinden,"),
                QuranAyahText(5, "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ", "Ki o, insanların göğüslerine vesvese verir."),
                QuranAyahText(6, "مِنَ الْجِنَّةِ وَالنَّاسِ", "Gerek cinlerden gerek insanlardan.")
            )
        )
    )

    suspend fun loadSurah(context: Context, surahNumber: Int): Result<QuranSurahContent> =
        withContext(Dispatchers.IO) {
            offlineBundledSurahs[surahNumber]?.let {
                return@withContext Result.success(it)
            }

            val cacheDir = File(context.filesDir, "quran_cache").apply { mkdirs() }
            val cacheFile = File(cacheDir, "surah_$surahNumber.json")

            // Prefer cached copy if already downloaded for zero-signal desert reading
            if (cacheFile.exists() && cacheFile.length() > 100L) {
                parseCachedJson(cacheFile.readText())?.let {
                    return@withContext Result.success(it)
                }
            }

            // Otherwise fetch official AlQuran Cloud Arabic + Turkish Diyanet editions
            try {
                val url = URL("https://api.alquran.cloud/v1/surah/$surahNumber/editions/quran-uthmani,tr.diyanet")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 10_000
                    readTimeout = 12_000
                    requestMethod = "GET"
                }
                val code = conn.responseCode
                if (code !in 200..299) {
                    return@withContext Result.failure(Exception("Sure metni alınamadı (HTTP $code)."))
                }
                val raw = conn.inputStream.bufferedReader().use { it.readText() }
                conn.disconnect()

                val parsed = parseAlQuranCloudResponse(surahNumber, raw)
                    ?: return@withContext Result.failure(Exception("Sure verisi okunamadı."))

                cacheFile.writeText(serializeContent(parsed))
                Result.success(parsed)
            } catch (e: Exception) {
                Result.failure(
                    Exception("İnternet bağlantısı yok veya zaman aşımına uğradı. Çevrimdışı kısa sureleri (Fatiha, Kureyş, İnşirah, İhlas, Felak, Nas) hemen okuyabilirsiniz.")
                )
            }
        }

    private fun parseAlQuranCloudResponse(surahNumber: Int, raw: String): QuranSurahContent? {
        return try {
            val root = JSONObject(raw)
            val dataArr = root.optJSONArray("data") ?: return null
            if (dataArr.length() < 2) return null

            val arObj = dataArr.getJSONObject(0)
            val trObj = dataArr.getJSONObject(1)
            val arAyahs = arObj.getJSONArray("ayahs")
            val trAyahs = trObj.getJSONArray("ayahs")
            val count = minOf(arAyahs.length(), trAyahs.length())

            val list = (0 until count).map { i ->
                val a = arAyahs.getJSONObject(i)
                val t = trAyahs.getJSONObject(i)
                QuranAyahText(
                    numberInSurah = a.optInt("numberInSurah", i + 1),
                    arabicText = a.optString("text"),
                    turkishTranslation = t.optString("text")
                )
            }
            val meta = SpiritualAudioCatalog.findSurah(surahNumber)
            QuranSurahContent(
                surahNumber = surahNumber,
                nameTr = meta?.let { "${it.turkishName} Suresi" } ?: arObj.optString("englishName"),
                arabicName = arObj.optString("name", meta?.arabicName.orEmpty()),
                ayahs = list,
                isOfflineBundled = false
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun serializeContent(c: QuranSurahContent): String = JSONObject().apply {
        put("surahNumber", c.surahNumber)
        put("nameTr", c.nameTr)
        put("arabicName", c.arabicName)
        put("ayahs", JSONArray().apply {
            c.ayahs.forEach { a ->
                put(JSONObject().apply {
                    put("n", a.numberInSurah)
                    put("ar", a.arabicText)
                    put("tr", a.turkishTranslation)
                })
            }
        })
    }.toString()

    private fun parseCachedJson(raw: String): QuranSurahContent? {
        return try {
            val obj = JSONObject(raw)
            val arr = obj.getJSONArray("ayahs")
            val list = (0 until arr.length()).map { i ->
                val item = arr.getJSONObject(i)
                QuranAyahText(
                    numberInSurah = item.getInt("n"),
                    arabicText = item.getString("ar"),
                    turkishTranslation = item.getString("tr")
                )
            }
            QuranSurahContent(
                surahNumber = obj.getInt("surahNumber"),
                nameTr = obj.getString("nameTr"),
                arabicName = obj.getString("arabicName"),
                ayahs = list,
                isOfflineBundled = false
            )
        } catch (_: Exception) {
            null
        }
    }
}
