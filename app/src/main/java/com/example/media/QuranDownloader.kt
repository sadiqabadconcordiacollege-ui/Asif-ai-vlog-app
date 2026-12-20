package com.example.media

import android.content.Context
import com.example.model.QuranAyah
import com.example.model.QuranSurah
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Downloads the full 114-Surah Quran text (Arabic Uthmani + Urdu Jalandhry + English Sahih International)
 * from api.alquran.cloud and saves one compact local JSON bundle for 100% offline reading.
 */
class QuranDownloader(context: Context) {

    private val quranDir = File(context.applicationContext.filesDir, "quran").apply { mkdirs() }
    private val bundleFile = File(quranDir, "full_quran_pack.json")

    private val client = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    fun isFullPackInstalled(): Boolean = bundleFile.exists() && bundleFile.length() > 50_000L

    fun fullPackSizeBytes(): Long = if (bundleFile.exists()) bundleFile.length() else 0L

    fun deleteFullPack(): Boolean = runCatching { bundleFile.delete() }.getOrDefault(false)

    suspend fun loadFullPack(): List<QuranSurah>? = withContext(Dispatchers.IO) {
        if (!isFullPackInstalled()) return@withContext null
        runCatching {
            val root = JSONArray(bundleFile.readText(Charsets.UTF_8))
            val list = ArrayList<QuranSurah>(root.length())
            for (i in 0 until root.length()) {
                val s = root.getJSONObject(i)
                val ayahsJson = s.getJSONArray("ayahs")
                val ayahs = ArrayList<QuranAyah>(ayahsJson.length())
                for (j in 0 until ayahsJson.length()) {
                    val a = ayahsJson.getJSONObject(j)
                    ayahs.add(
                        QuranAyah(
                            numberInSurah = a.getInt("n"),
                            arabic = a.getString("ar"),
                            urdu = a.optString("ur", ""),
                            english = a.optString("en", ""),
                        ),
                    )
                }
                list.add(
                    QuranSurah(
                        number = s.getInt("number"),
                        nameArabic = s.getString("nameAr"),
                        nameEnglish = s.getString("nameEn"),
                        meaningEnglish = s.optString("meaning", ""),
                        revelationType = s.optString("type", ""),
                        ayahs = ayahs,
                        isFromFullPack = true,
                    ),
                )
            }
            list
        }.getOrNull()
    }

    suspend fun downloadFullPack(
        onStatus: (String) -> Unit,
    ): Result<List<QuranSurah>> = withContext(Dispatchers.IO) {
        try {
            onStatus("Downloading Arabic Uthmani text (1/3)...")
            val arabicSurahs = fetchEdition("quran-uthmani")
            onStatus("Downloading Urdu translation (2/3)...")
            val urduSurahs = fetchEdition("ur.jalandhry")
            onStatus("Downloading English translation (3/3)...")
            val englishSurahs = fetchEdition("en.sahih")

            if (arabicSurahs.length() < 114) {
                return@withContext Result.failure(IllegalStateException("Incomplete Quran response from server."))
            }

            onStatus("Saving offline Quran bundle...")
            val mergedArray = JSONArray()
            val parsedList = ArrayList<QuranSurah>(arabicSurahs.length())

            for (i in 0 until arabicSurahs.length()) {
                val arS = arabicSurahs.getJSONObject(i)
                val urS = urduSurahs.optJSONObject(i)
                val enS = englishSurahs.optJSONObject(i)

                val arAyahs = arS.getJSONArray("ayahs")
                val urAyahs = urS?.optJSONArray("ayahs")
                val enAyahs = enS?.optJSONArray("ayahs")

                val mergedAyahsJson = JSONArray()
                val ayahsList = ArrayList<QuranAyah>(arAyahs.length())

                for (j in 0 until arAyahs.length()) {
                    val arA = arAyahs.getJSONObject(j)
                    val urText = urAyahs?.optJSONObject(j)?.optString("text", "") ?: ""
                    val enText = enAyahs?.optJSONObject(j)?.optString("text", "") ?: ""
                    val n = arA.getInt("numberInSurah")
                    val arText = arA.getString("text")

                    mergedAyahsJson.put(
                        JSONObject()
                            .put("n", n)
                            .put("ar", arText)
                            .put("ur", urText)
                            .put("en", enText),
                    )
                    ayahsList.add(QuranAyah(n, arText, urText, enText))
                }

                val number = arS.getInt("number")
                val nameAr = arS.getString("name")
                val nameEn = arS.getString("englishName")
                val meaning = arS.optString("englishNameTranslation", "")
                val revType = arS.optString("revelationType", "")

                mergedArray.put(
                    JSONObject()
                        .put("number", number)
                        .put("nameAr", nameAr)
                        .put("nameEn", nameEn)
                        .put("meaning", meaning)
                        .put("type", revType)
                        .put("ayahs", mergedAyahsJson),
                )
                parsedList.add(
                    QuranSurah(
                        number = number,
                        nameArabic = nameAr,
                        nameEnglish = nameEn,
                        meaningEnglish = meaning,
                        revelationType = revType,
                        ayahs = ayahsList,
                        isFromFullPack = true,
                    ),
                )
            }

            val tmp = File(quranDir, "full_quran_pack.tmp")
            tmp.writeText(mergedArray.toString(), Charsets.UTF_8)
            if (bundleFile.exists()) bundleFile.delete()
            tmp.renameTo(bundleFile)

            Result.success(parsedList)
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    private fun fetchEdition(edition: String): JSONArray {
        val url = "https://api.alquran.cloud/v1/quran/$edition"
        val request = Request.Builder().url(url).get().build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("Quran server error HTTP ${response.code} for $edition")
            }
            val body = response.body?.string() ?: throw IllegalStateException("Empty Quran response")
            val json = JSONObject(body)
            return json.getJSONObject("data").getJSONArray("surahs")
        }
    }
}
