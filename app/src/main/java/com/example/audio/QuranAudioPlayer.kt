package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import com.example.data.QuranData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AudioPlayState {
    object Idle : AudioPlayState()
    object Buffering : AudioPlayState()
    object Playing : AudioPlayState()
    object Paused : AudioPlayState()
    data class Error(val message: String) : AudioPlayState()
}

data class CurrentPlaybackInfo(
    val surahNumber: Int = 1,
    val ayahNumber: Int = 1,
    val surahNameBangla: String = "আল-ফাতিহা",
    val surahNameArabic: String = "الفاتحة",
    val totalAyahsInSurah: Int = 7,
    val reciterId: String = "alafasy",
    val playState: AudioPlayState = AudioPlayState.Idle,
    val repeatMode: String = "NONE", // NONE, AYAH, SURAH
    val autoPlayNext: Boolean = true
)

class QuranAudioPlayer(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null
    private val scope = CoroutineScope(Dispatchers.Main)

    private val _playbackInfo = MutableStateFlow(CurrentPlaybackInfo())
    val playbackInfo: StateFlow<CurrentPlaybackInfo> = _playbackInfo.asStateFlow()

    fun playAyah(surahNumber: Int, ayahNumber: Int, reciterId: String? = null) {
        val currentReciter = reciterId ?: _playbackInfo.value.reciterId
        val surah = QuranData.surahList.find { it.number == surahNumber }

        _playbackInfo.value = _playbackInfo.value.copy(
            surahNumber = surahNumber,
            ayahNumber = ayahNumber,
            surahNameBangla = surah?.nameBangla ?: "সূরা $surahNumber",
            surahNameArabic = surah?.nameArabic ?: "",
            totalAyahsInSurah = surah?.totalAyahs ?: 7,
            reciterId = currentReciter,
            playState = AudioPlayState.Buffering
        )

        stopAndReleasePlayer()

        scope.launch(Dispatchers.IO) {
            try {
                val url = QuranData.getAudioUrl(currentReciter, surahNumber, ayahNumber)
                val player = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .build()
                    )
                    setDataSource(url)
                    setOnPreparedListener { mp ->
                        mp.start()
                        _playbackInfo.value = _playbackInfo.value.copy(playState = AudioPlayState.Playing)
                    }
                    setOnCompletionListener {
                        handlePlaybackCompletion()
                    }
                    setOnErrorListener { _, what, extra ->
                        Log.e("QuranAudioPlayer", "Playback error what=$what extra=$extra")
                        _playbackInfo.value = _playbackInfo.value.copy(
                            playState = AudioPlayState.Error("অডিও লোড করতে সমস্যা হয়েছে। ইন্টারনেট কানেকশন চেক করুন।")
                        )
                        true
                    }
                    prepareAsync()
                }
                mediaPlayer = player
            } catch (e: Exception) {
                Log.e("QuranAudioPlayer", "Exception in playAyah", e)
                _playbackInfo.value = _playbackInfo.value.copy(
                    playState = AudioPlayState.Error("অডিও প্লে করতে ত্রুটি ঘটেছে")
                )
            }
        }
    }

    private fun handlePlaybackCompletion() {
        val info = _playbackInfo.value
        when (info.repeatMode) {
            "AYAH" -> {
                playAyah(info.surahNumber, info.ayahNumber, info.reciterId)
            }
            "SURAH" -> {
                if (info.ayahNumber < info.totalAyahsInSurah) {
                    playNextAyah()
                } else {
                    playAyah(info.surahNumber, 1, info.reciterId)
                }
            }
            else -> {
                if (info.autoPlayNext && info.ayahNumber < info.totalAyahsInSurah) {
                    playNextAyah()
                } else {
                    _playbackInfo.value = _playbackInfo.value.copy(playState = AudioPlayState.Idle)
                }
            }
        }
    }

    fun togglePlayPause() {
        val player = mediaPlayer
        if (player != null) {
            if (player.isPlaying) {
                player.pause()
                _playbackInfo.value = _playbackInfo.value.copy(playState = AudioPlayState.Paused)
            } else {
                player.start()
                _playbackInfo.value = _playbackInfo.value.copy(playState = AudioPlayState.Playing)
            }
        } else {
            val info = _playbackInfo.value
            playAyah(info.surahNumber, info.ayahNumber, info.reciterId)
        }
    }

    fun playNextAyah() {
        val info = _playbackInfo.value
        if (info.ayahNumber < info.totalAyahsInSurah) {
            playAyah(info.surahNumber, info.ayahNumber + 1, info.reciterId)
        } else if (info.surahNumber < 114) {
            playAyah(info.surahNumber + 1, 1, info.reciterId)
        }
    }

    fun playPreviousAyah() {
        val info = _playbackInfo.value
        if (info.ayahNumber > 1) {
            playAyah(info.surahNumber, info.ayahNumber - 1, info.reciterId)
        } else if (info.surahNumber > 1) {
            val prevSurah = QuranData.surahList.find { it.number == info.surahNumber - 1 }
            playAyah(info.surahNumber - 1, prevSurah?.totalAyahs ?: 1, info.reciterId)
        }
    }

    fun setRepeatMode(mode: String) {
        _playbackInfo.value = _playbackInfo.value.copy(repeatMode = mode)
    }

    fun setAutoPlayNext(auto: Boolean) {
        _playbackInfo.value = _playbackInfo.value.copy(autoPlayNext = auto)
    }

    fun setReciter(reciterId: String) {
        val info = _playbackInfo.value
        _playbackInfo.value = info.copy(reciterId = reciterId)
        if (info.playState is AudioPlayState.Playing || info.playState is AudioPlayState.Buffering) {
            playAyah(info.surahNumber, info.ayahNumber, reciterId)
        }
    }

    fun stop() {
        stopAndReleasePlayer()
        _playbackInfo.value = _playbackInfo.value.copy(playState = AudioPlayState.Idle)
    }

    private fun stopAndReleasePlayer() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (e: Exception) {
            Log.e("QuranAudioPlayer", "Error releasing player", e)
        } finally {
            mediaPlayer = null
        }
    }
}
