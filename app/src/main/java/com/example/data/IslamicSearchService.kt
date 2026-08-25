package com.example.data

import com.example.BuildConfig
import com.example.model.Ayah
import com.example.model.Dua
import com.example.model.Hadith
import com.example.model.Surah
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class QuranSearchResult(
    val surah: Surah,
    val ayah: Ayah,
    val matchType: String
)

data class OnlineSearchResponse(
    val query: String,
    val answer: String,
    val sources: List<String> = emptyList(),
    val isSuccess: Boolean = true,
    val errorMessage: String? = null
)

object IslamicSearchService {

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    /**
     * Search Quran by Surah name, Surah number, Ayah number, or Ayah text
     */
    fun searchQuran(query: String): List<QuranSearchResult> {
        val q = query.trim().lowercase()
        if (q.isBlank()) return emptyList()

        val results = mutableListOf<QuranSearchResult>()

        // Check if query is in "surah:ayah" format, e.g. "2:255", "36:1"
        if (q.contains(":")) {
            val parts = q.split(":")
            val sNum = parts.getOrNull(0)?.trim()?.toIntOrNull()
            val aNum = parts.getOrNull(1)?.trim()?.toIntOrNull()
            if (sNum != null && aNum != null) {
                val surah = QuranData.surahList.find { it.number == sNum }
                if (surah != null) {
                    val ayahs = QuranData.getAyahsForSurah(sNum)
                    val ayah = ayahs.find { it.ayahNumber == aNum }
                    if (ayah != null) {
                        return listOf(QuranSearchResult(surah, ayah, "সঠিক রেফারেন্স ম্যাচ"))
                    }
                }
            }
        }

        // Check if query is just a single number (match Surah number or Ayah number in current/popular Surahs)
        val singleNumber = q.toIntOrNull()
        if (singleNumber != null) {
            val surah = QuranData.surahList.find { it.number == singleNumber }
            if (surah != null) {
                val ayahs = QuranData.getAyahsForSurah(surah.number)
                ayahs.take(5).forEach { ayah ->
                    results.add(QuranSearchResult(surah, ayah, "সূরা নং $singleNumber এর আয়াত"))
                }
            }
        }

        // Search across all surahs & their ayahs
        for (surah in QuranData.surahList) {
            val surahMatches = surah.nameBangla.lowercase().contains(q) ||
                    surah.nameEnglish.lowercase().contains(q) ||
                    surah.nameArabic.contains(q) ||
                    surah.nameMeaningBangla.lowercase().contains(q)

            val ayahs = QuranData.getAyahsForSurah(surah.number)
            for (ayah in ayahs) {
                val ayahMatchesNumber = singleNumber != null && ayah.ayahNumber == singleNumber
                val textMatches = ayah.textBanglaTranslation.lowercase().contains(q) ||
                        ayah.textBanglaPronunciation.lowercase().contains(q) ||
                        ayah.textArabic.contains(q) ||
                        ayah.tafsirBangla.lowercase().contains(q)

                if (ayahMatchesNumber || textMatches || (surahMatches && singleNumber != null)) {
                    val matchType = when {
                        ayahMatchesNumber -> "আয়াত নং ${ayah.ayahNumber}"
                        ayah.textArabic.contains(q) -> "আরবি টেক্সট"
                        ayah.textBanglaTranslation.lowercase().contains(q) -> "বাংলা অর্থ"
                        ayah.textBanglaPronunciation.lowercase().contains(q) -> "উচ্চারণ"
                        surahMatches -> "সূরা: ${surah.nameBangla}"
                        else -> "তাফসীর ও প্রাসঙ্গিক"
                    }
                    results.add(QuranSearchResult(surah, ayah, matchType))
                }
            }
        }

        return results
    }

    /**
     * Perform real-time Islamic Knowledge Search using Gemini with Google Search grounding
     */
    suspend fun searchOnlineIslamicKnowledge(query: String): OnlineSearchResponse = withContext(Dispatchers.IO) {
        val apiKey = try {
            val field = BuildConfig::class.java.getField("GEMINI_API_KEY")
            field.get(null) as? String ?: ""
        } catch (_: Exception) {
            ""
        }

        if (apiKey.isBlank() || apiKey == "YOUR_GEMINI_API_KEY") {
            // Provide a high-quality local fallback for common Islamic queries
            return@withContext provideLocalFallbackAnswer(query)
        }

        try {
            val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey"

            val jsonBody = JSONObject().apply {
                val contentsArr = JSONArray().apply {
                    val contentObj = JSONObject().apply {
                        val partsArr = JSONArray().apply {
                            val partObj = JSONObject().apply {
                                put("text", "ইসলামিক অনুসন্ধান: '$query' সংক্রান্ত প্রামাণ্য ইসলামিক ব্যাখ্যা, কুরআন আয়াত, সহীহ হাদিসের রেফারেন্স ও প্রাসঙ্গিক তথ্য বাংলায় সহজ ও স্পষ্ট ভাষায় প্রদান করুন।")
                            }
                            put(partObj)
                        }
                        put("parts", partsArr)
                    }
                    put(contentObj)
                }
                put("contents", contentsArr)

                // Google Search grounding tool
                val toolsArr = JSONArray().apply {
                    val toolObj = JSONObject().apply {
                        put("google_search", JSONObject())
                    }
                    put(toolObj)
                }
                put("tools", toolsArr)
            }

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = jsonBody.toString().toRequestBody(mediaType)

            val request = Request.Builder()
                .url(endpoint)
                .post(requestBody)
                .build()

            val response = okHttpClient.newCall(request).execute()
            val responseBody = response.body?.string()

            if (response.isSuccessful && !responseBody.isNullOrBlank()) {
                val json = JSONObject(responseBody)
                val candidates = json.optJSONArray("candidates")
                val firstCandidate = candidates?.optJSONObject(0)
                val content = firstCandidate?.optJSONObject("content")
                val parts = content?.optJSONArray("parts")

                val answerBuilder = StringBuilder()
                if (parts != null) {
                    for (i in 0 until parts.length()) {
                        val part = parts.getJSONObject(i)
                        val text = part.optString("text", "")
                        if (text.isNotBlank()) {
                            answerBuilder.append(text).append("\n")
                        }
                    }
                }

                // Extract citations / sources if available in grounding metadata
                val sourcesList = mutableListOf<String>()
                val groundingMetadata = firstCandidate?.optJSONObject("groundingMetadata")
                val webSearchQueries = groundingMetadata?.optJSONArray("webSearchQueries")
                if (webSearchQueries != null) {
                    for (i in 0 until webSearchQueries.length()) {
                        val qStr = webSearchQueries.optString(i)
                        if (qStr.isNotBlank()) sourcesList.add(qStr)
                    }
                }

                val finalAnswer = answerBuilder.toString().trim()
                if (finalAnswer.isNotBlank()) {
                    OnlineSearchResponse(
                        query = query,
                        answer = finalAnswer,
                        sources = sourcesList,
                        isSuccess = true
                    )
                } else {
                    provideLocalFallbackAnswer(query)
                }
            } else {
                provideLocalFallbackAnswer(query)
            }
        } catch (e: Exception) {
            provideLocalFallbackAnswer(query)
        }
    }

    private fun provideLocalFallbackAnswer(query: String): OnlineSearchResponse {
        val q = query.trim().lowercase()

        // Match local Islamic context
        val matchedHadith = HadithData.hadiths.find {
            it.banglaTranslation.lowercase().contains(q) || it.categoryBangla.lowercase().contains(q)
        }
        val matchedDua = DuaData.duas.find {
            it.title.lowercase().contains(q) || it.banglaMeaning.lowercase().contains(q)
        }
        val matchedNamaz = NamazData.stepByStepSalah.find {
            it.stepName.lowercase().contains(q) || it.instructionBangla.lowercase().contains(q)
        }

        val answer = buildString {
            append("🔍 **'$query' সম্পর্কিত ইসলামিক তথ্য:**\n\n")
            if (matchedNamaz != null) {
                append("📌 **নামাজের নিয়ম (${matchedNamaz.stepName}):**\n${matchedNamaz.instructionBangla}\n\n")
            }
            if (matchedHadith != null) {
                append("📖 **সহীহ হাদিস (${matchedHadith.bookName}):**\n\"${matchedHadith.banglaTranslation}\"\n(বর্ণনাকারী: ${matchedHadith.narrator})\n\n")
            }
            if (matchedDua != null) {
                append("🤲 **দোয়া (${matchedDua.title}):**\n${matchedDua.arabicText}\nউচ্চারণ: ${matchedDua.banglaPronunciation}\nঅর্থ: ${matchedDua.banglaMeaning}\n(রেফারেন্স: ${matchedDua.reference})\n\n")
            }
            if (matchedNamaz == null && matchedHadith == null && matchedDua == null) {
                append("পবিত্র কুরআন ও সুন্নাহ অনুসারে আপনার অনুসন্ধানকৃত বিষয়ে সঠিক জ্ঞানের জন্য সূরা, হাদিস ও দোয়া সেকশনে বিস্তারিত দেখুন। মহান আল্লাহ তা'আলা সর্বজ্ঞ।")
            }
        }

        return OnlineSearchResponse(
            query = query,
            answer = answer,
            sources = listOf("আল-কুরআন মাজীদ", "সহীহ বুখারী ও মুসলিম", "হিসনুল মুসলিম"),
            isSuccess = true
        )
    }
}
