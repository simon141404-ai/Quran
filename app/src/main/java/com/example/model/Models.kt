package com.example.model

data class Surah(
    val number: Int,
    val nameArabic: String,
    val nameBangla: String,
    val nameEnglish: String,
    val nameMeaningBangla: String,
    val totalAyahs: Int,
    val revelationPlace: String, // "মাক্কী" or "মাদানী"
    val revelationOrder: Int,
    val startJuz: Int,
    val pageNumber: Int
)

data class Ayah(
    val surahNumber: Int,
    val ayahNumber: Int,
    val textArabic: String,
    val textBanglaPronunciation: String,
    val textBanglaTranslation: String,
    val tafsirBangla: String,
    val tafsirSource: String = "তাফসীর আহসানুল বায়ান",
    val juzNumber: Int = 1,
    val rukuNumber: Int = 1,
    val sajda: Boolean = false
)

data class Juz(
    val number: Int,
    val nameArabic: String,
    val nameBangla: String,
    val startSurahNumber: Int,
    val startSurahName: String,
    val startAyah: Int,
    val endSurahNumber: Int,
    val endSurahName: String,
    val endAyah: Int
)

data class Hadith(
    val id: String,
    val category: String,
    val categoryBangla: String,
    val arabicText: String,
    val banglaTranslation: String,
    val bookName: String,
    val hadithNumber: String,
    val narrator: String,
    val grade: String = "সহীহ"
)

data class Dua(
    val id: String,
    val category: String,
    val title: String,
    val arabicText: String,
    val banglaPronunciation: String,
    val banglaMeaning: String,
    val reference: String,
    val virtueBangla: String = "",
    val audioFileName: String = ""
)

data class NamazStep(
    val id: Int,
    val stepName: String,
    val category: String, // "ওযুর নিয়ম", "নামাজের পদ্ধতি", "নামাজের রুকন", "প্রয়োজনীয় সূরা ও দোয়া"
    val instructionBangla: String,
    val arabicText: String = "",
    val banglaPronunciation: String = "",
    val banglaMeaning: String = "",
    val note: String = ""
)

data class PrayerTimesData(
    val district: String,
    val dateGregorian: String,
    val dateHijri: String,
    val fajr: String,
    val sunrise: String,
    val ishraq: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val tahajjud: String,
    val sehriEnd: String,
    val iftar: String,
    val nextPrayerName: String,
    val nextPrayerRemaining: String
)

data class TasbihPreset(
    val id: String,
    val nameBangla: String,
    val arabicText: String,
    val pronunciation: String,
    val meaning: String,
    val targetCount: Int = 33,
    val currentCount: Int = 0
)

data class Reciter(
    val id: String,
    val nameBangla: String,
    val nameArabic: String,
    val baseUrl: String,
    val subfolder: String
)

enum class BookmarkType {
    QURAN_AYAH,
    HADITH,
    DUA,
    NAMAZ_LESSON
}

data class AppUserSettings(
    val arabicFontSize: Float = 26f,
    val banglaFontSize: Float = 16f,
    val showPronunciation: Boolean = true,
    val showTranslation: Boolean = true,
    val showTafsir: Boolean = true,
    val showArabic: Boolean = true,
    val selectedReciterId: String = "alafasy",
    val autoPlayNext: Boolean = true,
    val repeatMode: String = "NONE", // NONE, AYAH, SURAH
    val selectedDistrict: String = "ঢাকা",
    val isDarkMode: Boolean = false
)
