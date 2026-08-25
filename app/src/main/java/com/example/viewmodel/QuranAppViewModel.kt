package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioPlayState
import com.example.audio.CurrentPlaybackInfo
import com.example.audio.QuranAudioPlayer
import com.example.data.*
import com.example.data.local.AppDatabase
import com.example.data.local.BookmarkEntity
import com.example.data.local.LastReadEntity
import com.example.data.local.TasbihRecordEntity
import com.example.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Date

data class QuranUiState(
    val currentSurahNumber: Int = 1,
    val currentSurah: Surah? = QuranData.surahList[0],
    val currentAyahs: List<Ayah> = QuranData.getAyahsForSurah(1),
    val surahSearchQuery: String = "",
    val globalSearchQuery: String = "",
    val selectedHadithCategory: String = "সব",
    val selectedDuaCategory: String = "সব",
    val selectedNamazCategory: String = "সব",
    val prayerTimes: PrayerTimesData = PrayerTimesCalculator.getPrayerTimes("ঢাকা"),
    val qiblaAngle: Float = QiblaCalculator.calculateQiblaAngle(23.8103, 90.4125),
    val currentTasbihPresetIndex: Int = 0,
    val currentTasbihCount: Int = 0,
    val totalTasbihCount: Int = 0,
    val settings: AppUserSettings = AppUserSettings(),
    val isTafsirOpenMap: Map<Int, Boolean> = emptyMap(),
    val activeTab: String = "home"
)

class QuranAppViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val bookmarkDao = db.bookmarkDao()
    val audioPlayer = QuranAudioPlayer(application)

    private val _uiState = MutableStateFlow(QuranUiState())
    val uiState: StateFlow<QuranUiState> = _uiState.asStateFlow()

    val allBookmarks: StateFlow<List<BookmarkEntity>> = bookmarkDao.getAllBookmarks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lastRead: StateFlow<LastReadEntity?> = bookmarkDao.getLastRead()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val playbackInfo: StateFlow<CurrentPlaybackInfo> = audioPlayer.playbackInfo

    val tasbihPresets = listOf(
        TasbihPreset("1", "সুবহানাল্লাহ", "سُبْحَانَ اللَّهِ", "সুবহানাল্লাহ", "আল্লাহ পরম পবিত্র ও মহিমান্বিত", 33),
        TasbihPreset("2", "আলহামদুলিল্লাহ", "الْحَمْدُ لِلَّهِ", "আলহামদুলিল্লাহ", "সমস্ত প্রশংসা মহান আল্লাহর জন্য", 33),
        TasbihPreset("3", "আল্লাহু আকবার", "اللَّهُ أَكْبَرُ", "আল্লাহু আকবার", "আল্লাহ সর্বশ্রেষ্ঠ", 34),
        TasbihPreset("4", "লা ইলাহা ইল্লাল্লাহ", "لَا إِلَهَ إِلَّا اللَّهُ", "লা ইলাহা ইল্লাল্লাহ", "আল্লাহ ছাড়া কোনো সত্য উপাস্য নেই", 100),
        TasbihPreset("5", "আস্তাগফিরুল্লাহ", "أَسْتَغْفِرُ اللَّهَ", "আস্তাগফিরুল্লাহ", "আমি আল্লাহর কাছে ক্ষমা প্রার্থনা করছি", 100),
        TasbihPreset("6", "দরুদ শরীফ", "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ", "আল্লাহুম্মা সাল্লি আলা মুহাম্মদ", "হে আল্লাহ, মুহাম্মদের ওপর শান্তি বর্ষণ করুন", 100)
    )

    init {
        updatePrayerTimes("ঢাকা")
    }

    fun openSurah(surahNumber: Int, targetAyahNumber: Int = 1) {
        val surah = QuranData.surahList.find { it.number == surahNumber } ?: QuranData.surahList[0]
        val ayahs = QuranData.getAyahsForSurah(surahNumber)
        _uiState.update {
            it.copy(
                currentSurahNumber = surahNumber,
                currentSurah = surah,
                currentAyahs = ayahs,
                isTafsirOpenMap = emptyMap()
            )
        }
        saveLastRead(surahNumber, targetAyahNumber, surah.nameBangla, surah.nameArabic)
    }

    fun saveLastRead(surahNumber: Int, ayahNumber: Int, surahNameBangla: String, surahNameArabic: String) {
        viewModelScope.launch {
            bookmarkDao.setLastRead(
                LastReadEntity(
                    id = 1,
                    surahNumber = surahNumber,
                    ayahNumber = ayahNumber,
                    surahNameBangla = surahNameBangla,
                    surahNameArabic = surahNameArabic,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    fun toggleTafsir(ayahNumber: Int) {
        _uiState.update {
            val currentMap = it.isTafsirOpenMap.toMutableMap()
            val isOpen = currentMap[ayahNumber] ?: false
            currentMap[ayahNumber] = !isOpen
            it.copy(isTafsirOpenMap = currentMap)
        }
    }

    fun toggleBookmarkAyah(ayah: Ayah, surahName: String) {
        viewModelScope.launch {
            val refId = "${ayah.surahNumber}:${ayah.ayahNumber}"
            val existing = allBookmarks.value.find { it.referenceId == refId && it.type == "QURAN_AYAH" }
            if (existing != null) {
                bookmarkDao.deleteBookmarkById(existing.id)
            } else {
                bookmarkDao.insertBookmark(
                    BookmarkEntity(
                        type = "QURAN_AYAH",
                        referenceId = refId,
                        title = "$surahName (আয়াত ${PrayerTimesCalculator.convertToBanglaDigits(ayah.ayahNumber.toString())})",
                        subtitle = "সূরা নং ${ayah.surahNumber}",
                        arabicText = ayah.textArabic,
                        banglaText = ayah.textBanglaTranslation,
                        category = "পবিত্র কুরআন"
                    )
                )
            }
        }
    }

    fun toggleBookmarkHadith(hadith: Hadith) {
        viewModelScope.launch {
            val existing = allBookmarks.value.find { it.referenceId == hadith.id && it.type == "HADITH" }
            if (existing != null) {
                bookmarkDao.deleteBookmarkById(existing.id)
            } else {
                bookmarkDao.insertBookmark(
                    BookmarkEntity(
                        type = "HADITH",
                        referenceId = hadith.id,
                        title = "${hadith.categoryBangla} - ${hadith.bookName}",
                        subtitle = "হাদিস নং: ${hadith.hadithNumber}",
                        arabicText = hadith.arabicText,
                        banglaText = hadith.banglaTranslation,
                        category = "সহীহ হাদিস"
                    )
                )
            }
        }
    }

    fun toggleBookmarkDua(dua: Dua) {
        viewModelScope.launch {
            val existing = allBookmarks.value.find { it.referenceId == dua.id && it.type == "DUA" }
            if (existing != null) {
                bookmarkDao.deleteBookmarkById(existing.id)
            } else {
                bookmarkDao.insertBookmark(
                    BookmarkEntity(
                        type = "DUA",
                        referenceId = dua.id,
                        title = dua.title,
                        subtitle = dua.reference,
                        arabicText = dua.arabicText,
                        banglaText = dua.banglaMeaning,
                        category = "দোয়া ভান্ডার"
                    )
                )
            }
        }
    }

    fun removeBookmark(id: Long) {
        viewModelScope.launch {
            bookmarkDao.deleteBookmarkById(id)
        }
    }

    fun updateBookmarkNote(id: Long, note: String) {
        viewModelScope.launch {
            bookmarkDao.updateBookmarkNote(id, note)
        }
    }

    fun isAyahBookmarked(surahNumber: Int, ayahNumber: Int): Boolean {
        val refId = "$surahNumber:$ayahNumber"
        return allBookmarks.value.any { it.referenceId == refId && it.type == "QURAN_AYAH" }
    }

    fun isHadithBookmarked(hadithId: String): Boolean {
        return allBookmarks.value.any { it.referenceId == hadithId && it.type == "HADITH" }
    }

    fun isDuaBookmarked(duaId: String): Boolean {
        return allBookmarks.value.any { it.referenceId == duaId && it.type == "DUA" }
    }

    // Audio methods
    fun playAyahAudio(surahNumber: Int, ayahNumber: Int) {
        audioPlayer.playAyah(surahNumber, ayahNumber, _uiState.value.settings.selectedReciterId)
    }

    fun toggleAudio() {
        audioPlayer.togglePlayPause()
    }

    fun nextAudioAyah() {
        audioPlayer.playNextAyah()
    }

    fun prevAudioAyah() {
        audioPlayer.playPreviousAyah()
    }

    fun stopAudio() {
        audioPlayer.stop()
    }

    // Tasbih methods
    fun incrementTasbih() {
        val currentCount = _uiState.value.currentTasbihCount + 1
        val totalCount = _uiState.value.totalTasbihCount + 1
        val preset = tasbihPresets[_uiState.value.currentTasbihPresetIndex]
        _uiState.update {
            it.copy(
                currentTasbihCount = currentCount,
                totalTasbihCount = totalCount
            )
        }
        triggerVibration()
        if (currentCount >= preset.targetCount) {
            triggerTargetVibration()
        }
    }

    fun resetTasbih() {
        _uiState.update { it.copy(currentTasbihCount = 0) }
    }

    fun selectTasbihPreset(index: Int) {
        _uiState.update {
            it.copy(
                currentTasbihPresetIndex = index,
                currentTasbihCount = 0
            )
        }
    }

    private fun triggerVibration() {
        try {
            val context = getApplication<Application>()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator?.vibrate(VibrationEffect.createOneShot(30, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                vibrator?.vibrate(30)
            }
        } catch (_: Exception) {}
    }

    private fun triggerTargetVibration() {
        try {
            val context = getApplication<Application>()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 80, 80, 120), -1))
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                vibrator?.vibrate(150)
            }
        } catch (_: Exception) {}
    }

    // Search and Filters
    fun setSurahSearchQuery(query: String) {
        _uiState.update { it.copy(surahSearchQuery = query) }
    }

    fun setGlobalSearchQuery(query: String) {
        _uiState.update { it.copy(globalSearchQuery = query) }
    }

    fun setSelectedHadithCategory(category: String) {
        _uiState.update { it.copy(selectedHadithCategory = category) }
    }

    fun setSelectedDuaCategory(category: String) {
        _uiState.update { it.copy(selectedDuaCategory = category) }
    }

    fun setSelectedNamazCategory(category: String) {
        _uiState.update { it.copy(selectedNamazCategory = category) }
    }

    fun updatePrayerTimes(district: String) {
        val pt = PrayerTimesCalculator.getPrayerTimes(district, Date())
        val distObj = PrayerTimesCalculator.districts.find { it.name == district } ?: PrayerTimesCalculator.districts[0]
        val qAngle = QiblaCalculator.calculateQiblaAngle(distObj.lat, distObj.lng)
        _uiState.update {
            it.copy(
                prayerTimes = pt,
                qiblaAngle = qAngle,
                settings = it.settings.copy(selectedDistrict = district)
            )
        }
    }

    // Settings
    fun updateArabicFontSize(size: Float) {
        _uiState.update { it.copy(settings = it.settings.copy(arabicFontSize = size)) }
    }

    fun updateBanglaFontSize(size: Float) {
        _uiState.update { it.copy(settings = it.settings.copy(banglaFontSize = size)) }
    }

    fun toggleShowPronunciation() {
        _uiState.update { it.copy(settings = it.settings.copy(showPronunciation = !it.settings.showPronunciation)) }
    }

    fun toggleShowTranslation() {
        _uiState.update { it.copy(settings = it.settings.copy(showTranslation = !it.settings.showTranslation)) }
    }

    fun toggleShowTafsir() {
        _uiState.update { it.copy(settings = it.settings.copy(showTafsir = !it.settings.showTafsir)) }
    }

    fun toggleShowArabic() {
        _uiState.update { it.copy(settings = it.settings.copy(showArabic = !it.settings.showArabic)) }
    }

    fun setReciter(reciterId: String) {
        _uiState.update { it.copy(settings = it.settings.copy(selectedReciterId = reciterId)) }
        audioPlayer.setReciter(reciterId)
    }

    fun toggleDarkMode() {
        _uiState.update { it.copy(settings = it.settings.copy(isDarkMode = !it.settings.isDarkMode)) }
    }
}
