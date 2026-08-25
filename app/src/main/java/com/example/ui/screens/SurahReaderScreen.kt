package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlayState
import com.example.audio.CurrentPlaybackInfo
import com.example.data.PrayerTimesCalculator
import com.example.data.QuranData
import com.example.model.Ayah
import com.example.model.Reciter
import com.example.model.Surah
import com.example.ui.components.shareIslamicContent
import com.example.ui.theme.*
import com.example.viewmodel.QuranAppViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahReaderScreen(
    viewModel: QuranAppViewModel,
    surahNumber: Int,
    initialAyahNumber: Int = 1,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val playbackInfo by viewModel.playbackInfo.collectAsState()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var showSettingsSheet by remember { mutableStateOf(false) }
    var showReciterDialog by remember { mutableStateOf(false) }

    val currentSurah = uiState.currentSurah ?: QuranData.surahList.find { it.number == surahNumber } ?: QuranData.surahList[0]
    val ayahs = uiState.currentAyahs

    LaunchedEffect(surahNumber) {
        if (uiState.currentSurahNumber != surahNumber) {
            viewModel.openSurah(surahNumber, initialAyahNumber)
        }
    }

    LaunchedEffect(initialAyahNumber) {
        if (initialAyahNumber > 1 && ayahs.isNotEmpty()) {
            val targetIndex = (initialAyahNumber - 1).coerceIn(0, ayahs.size - 1)
            scope.launch {
                listState.animateScrollToItem(targetIndex + 1) // +1 for header card
            }
        }
    }

    // Auto-scroll to currently playing Ayah
    LaunchedEffect(playbackInfo.ayahNumber, playbackInfo.surahNumber) {
        if (playbackInfo.surahNumber == surahNumber && playbackInfo.playState is AudioPlayState.Playing) {
            val targetIndex = (playbackInfo.ayahNumber - 1).coerceIn(0, ayahs.size - 1)
            listState.animateScrollToItem(targetIndex + 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "${currentSurah.nameBangla} (${currentSurah.nameArabic})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${currentSurah.revelationPlace} • ${PrayerTimesCalculator.convertToBanglaDigits(currentSurah.totalAyahs.toString())} আয়াত • পারা ${PrayerTimesCalculator.convertToBanglaDigits(currentSurah.startJuz.toString())}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "ফিরে যান"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showReciterDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.RecordVoiceOver,
                            contentDescription = "ক্বারী নির্বাচন",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = { showSettingsSheet = true }) {
                        Icon(
                            imageVector = Icons.Default.FormatSize,
                            contentDescription = "ফন্ট ও প্রদর্শন সেটিংস",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            // Persistent / Sticky Audio Player Bar on Surah Reading screen
            if (playbackInfo.playState !is AudioPlayState.Idle) {
                SurahAudioPlayerBar(
                    playbackInfo = playbackInfo,
                    onTogglePlay = { viewModel.toggleAudio() },
                    onNextAyah = { viewModel.nextAudioAyah() },
                    onPrevAyah = { viewModel.prevAudioAyah() },
                    onToggleRepeat = {
                        val nextMode = when (playbackInfo.repeatMode) {
                            "NONE" -> "AYAH"
                            "AYAH" -> "SURAH"
                            else -> "NONE"
                        }
                        viewModel.audioPlayer.setRepeatMode(nextMode)
                    },
                    onOpenReciterSelection = { showReciterDialog = true },
                    onStop = { viewModel.stopAudio() }
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 40.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Surah Banner Header
                item {
                    SurahHeaderCard(
                        surah = currentSurah,
                        isPlayingSurah = playbackInfo.surahNumber == currentSurah.number && (playbackInfo.playState is AudioPlayState.Playing || playbackInfo.playState is AudioPlayState.Buffering),
                        onPlayFullSurah = {
                            viewModel.playAyahAudio(currentSurah.number, 1)
                        }
                    )
                }

                // 2. Ayahs List
                itemsIndexed(ayahs, key = { _, ayah -> "${ayah.surahNumber}:${ayah.ayahNumber}" }) { _, ayah ->
                    val isPlayingThisAyah = playbackInfo.surahNumber == ayah.surahNumber &&
                            playbackInfo.ayahNumber == ayah.ayahNumber &&
                            (playbackInfo.playState is AudioPlayState.Playing || playbackInfo.playState is AudioPlayState.Buffering)

                    AyahCard(
                        ayah = ayah,
                        surahName = currentSurah.nameBangla,
                        isPlaying = isPlayingThisAyah,
                        isBookmarked = viewModel.isAyahBookmarked(ayah.surahNumber, ayah.ayahNumber),
                        isTafsirOpen = uiState.isTafsirOpenMap[ayah.ayahNumber] ?: false,
                        settings = uiState.settings,
                        onPlayClick = {
                            if (isPlayingThisAyah) {
                                viewModel.toggleAudio()
                            } else {
                                viewModel.playAyahAudio(ayah.surahNumber, ayah.ayahNumber)
                            }
                        },
                        onBookmarkClick = {
                            viewModel.toggleBookmarkAyah(ayah, currentSurah.nameBangla)
                        },
                        onTafsirToggle = {
                            viewModel.toggleTafsir(ayah.ayahNumber)
                        },
                        onCopy = {
                            val fullText = "${ayah.textArabic}\n${ayah.textBanglaPronunciation}\n${ayah.textBanglaTranslation}\n[${currentSurah.nameBangla}: ${ayah.ayahNumber}]"
                            clipboardManager.setText(AnnotatedString(fullText))
                        },
                        onShare = {
                            val shareText = "${ayah.textArabic}\n\nউচ্চারণ: ${ayah.textBanglaPronunciation}\n\nঅনুবাদ: ${ayah.textBanglaTranslation}\n\n[সূরা ${currentSurah.nameBangla}: ${ayah.ayahNumber}]"
                            shareIslamicContent(context, "পবিত্র কুরআন - ${currentSurah.nameBangla}", shareText)
                        }
                    )
                }

                // 3. Navigation to Next/Prev Surah
                item {
                    SurahNavigationFooter(
                        currentSurahNumber = currentSurah.number,
                        onNavigate = { newSurah ->
                            viewModel.openSurah(newSurah, 1)
                        }
                    )
                }
            }
        }

        // Font & Display Bottom Sheet
        if (showSettingsSheet) {
            ModalBottomSheet(
                onDismissRequest = { showSettingsSheet = false }
            ) {
                QuranDisplaySettingsSheet(
                    settings = uiState.settings,
                    onArabicSizeChange = { viewModel.updateArabicFontSize(it) },
                    onBanglaSizeChange = { viewModel.updateBanglaFontSize(it) },
                    onTogglePronunciation = { viewModel.toggleShowPronunciation() },
                    onToggleTranslation = { viewModel.toggleShowTranslation() },
                    onToggleTafsir = { viewModel.toggleShowTafsir() },
                    onToggleArabic = { viewModel.toggleShowArabic() }
                )
            }
        }

        // Reciter Selection Dialog
        if (showReciterDialog) {
            ReciterSelectionDialog(
                currentReciterId = uiState.settings.selectedReciterId,
                onSelect = { reciterId ->
                    viewModel.setReciter(reciterId)
                    showReciterDialog = false
                },
                onDismiss = { showReciterDialog = false }
            )
        }
    }
}

@Composable
fun SurahAudioPlayerBar(
    playbackInfo: CurrentPlaybackInfo,
    onTogglePlay: () -> Unit,
    onNextAyah: () -> Unit,
    onPrevAyah: () -> Unit,
    onToggleRepeat: () -> Unit,
    onOpenReciterSelection: () -> Unit,
    onStop: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceColorAtElevation(3.dp),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        shadowElevation = 12.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            // Track Info Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🔊",
                            fontSize = 16.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "${playbackInfo.surahNameBangla} (${playbackInfo.surahNameArabic})",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "আয়াত ${PrayerTimesCalculator.convertToBanglaDigits(playbackInfo.ayahNumber.toString())} / ${PrayerTimesCalculator.convertToBanglaDigits(playbackInfo.totalAyahsInSurah.toString())} • ${QuranData.reciters.find { it.id == playbackInfo.reciterId }?.nameBangla ?: "ক্বারী"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Close / Stop button
                IconButton(onClick = onStop, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "অডিও বন্ধ",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Playback Controls Row: Repeat, Prev, Play/Pause, Next, Reciter
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Repeat Mode Button
                IconButton(onClick = onToggleRepeat) {
                    when (playbackInfo.repeatMode) {
                        "AYAH" -> Icon(
                            imageVector = Icons.Default.RepeatOne,
                            contentDescription = "একই আয়াত পুনরাবৃত্তি",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        "SURAH" -> Icon(
                            imageVector = Icons.Default.Repeat,
                            contentDescription = "সম্পূর্ণ সূরা পুনরাবৃত্তি",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        else -> Icon(
                            imageVector = Icons.Default.Repeat,
                            contentDescription = "একটানা পাঠ",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                    }
                }

                // Previous Ayah
                IconButton(onClick = onPrevAyah) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "পূর্ববর্তী আয়াত",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Play / Pause FAB
                FilledIconButton(
                    onClick = onTogglePlay,
                    modifier = Modifier.size(48.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    if (playbackInfo.playState is AudioPlayState.Buffering) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = if (playbackInfo.playState is AudioPlayState.Playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "প্লে/পজ",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                // Next Ayah
                IconButton(onClick = onNextAyah) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "পরবর্তী আয়াত",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Reciter Selection Button
                IconButton(onClick = onOpenReciterSelection) {
                    Icon(
                        imageVector = Icons.Default.RecordVoiceOver,
                        contentDescription = "ক্বারী পরিবর্তন",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun SurahHeaderCard(
    surah: Surah,
    isPlayingSurah: Boolean = false,
    onPlayFullSurah: () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary
                        )
                    )
                )
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = surah.nameArabic,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = IslamicGoldLight
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = surah.nameBangla,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Text(
                    text = "অর্থ: ${surah.nameMeaningBangla}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = "${surah.revelationPlace} • আয়াত ${PrayerTimesCalculator.convertToBanglaDigits(surah.totalAyahs.toString())}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = "পারা ${PrayerTimesCalculator.convertToBanglaDigits(surah.startJuz.toString())}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Play entire surah button
                Button(
                    onClick = onPlayFullSurah,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = IslamicGold, contentColor = PolishEmeraldDark)
                ) {
                    Icon(
                        imageVector = if (isPlayingSurah) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "তিলাওয়াত শুনুন",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isPlayingSurah) "তিলাওয়াত চলছে" else "সম্পূর্ণ সূরা তিলাওয়াত",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                if (surah.number != 9 && surah.number != 1) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = IslamicGoldLight
                    )
                }
            }
        }
    }
}

@Composable
fun AyahCard(
    ayah: Ayah,
    surahName: String,
    isPlaying: Boolean,
    isBookmarked: Boolean,
    isTafsirOpen: Boolean,
    settings: com.example.model.AppUserSettings,
    onPlayClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    onTafsirToggle: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isPlaying) Modifier.border(2.dp, IslamicEmeraldPrimary, RoundedCornerShape(16.dp))
                else Modifier
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isPlaying) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isPlaying) 4.dp else 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Ayah Badge & Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Ayah Number Pill
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isPlaying) IslamicEmeraldPrimary else MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "আয়াত ${PrayerTimesCalculator.convertToBanglaDigits(ayah.ayahNumber.toString())}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isPlaying) Color.White else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                // Action Buttons
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onPlayClick, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.PauseCircle else Icons.Default.PlayCircle,
                            contentDescription = "প্লে",
                            tint = if (isPlaying) IslamicEmeraldPrimary else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    IconButton(onClick = onBookmarkClick, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "বুকমার্ক",
                            tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    IconButton(onClick = onCopy, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = "কপি",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(onClick = onShare, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "শেয়ার",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 1. Arabic Text
            if (settings.showArabic) {
                Text(
                    text = ayah.textArabic,
                    fontSize = settings.arabicFontSize.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = (settings.arabicFontSize * 1.6f).sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            // 2. Bangla Pronunciation
            if (settings.showPronunciation && ayah.textBanglaPronunciation.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = ayah.textBanglaPronunciation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        lineHeight = 20.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // 3. Bangla Translation
            if (settings.showTranslation) {
                Text(
                    text = ayah.textBanglaTranslation,
                    fontSize = settings.banglaFontSize.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = (settings.banglaFontSize * 1.5f).sp
                )
            }

            // 4. Expandable Tafsir
            if (settings.showTafsir && ayah.tafsirBangla.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onTafsirToggle() }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isTafsirOpen) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "তাফসীর",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isTafsirOpen) "তাফসীর বন্ধ করুন" else "তাফসীর দেখুন (${ayah.tafsirSource})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                AnimatedVisibility(visible = isTafsirOpen) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "তাফসীর ও ব্যাখ্যা:",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = ayah.tafsirBangla,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 19.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SurahNavigationFooter(
    currentSurahNumber: Int,
    onNavigate: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        if (currentSurahNumber > 1) {
            OutlinedButton(
                onClick = { onNavigate(currentSurahNumber - 1) },
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "পূর্ববর্তী")
                Spacer(modifier = Modifier.width(6.dp))
                Text("পূর্ববর্তী সূরা")
            }
        } else {
            Spacer(modifier = Modifier.width(1.dp))
        }

        if (currentSurahNumber < 114) {
            Button(
                onClick = { onNavigate(currentSurahNumber + 1) },
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("পরবর্তী সূরা")
                Spacer(modifier = Modifier.width(6.dp))
                Icon(imageVector = Icons.Default.ArrowForward, contentDescription = "পরবর্তী")
            }
        }
    }
}

@Composable
fun QuranDisplaySettingsSheet(
    settings: com.example.model.AppUserSettings,
    onArabicSizeChange: (Float) -> Unit,
    onBanglaSizeChange: (Float) -> Unit,
    onTogglePronunciation: () -> Unit,
    onToggleTranslation: () -> Unit,
    onToggleTafsir: () -> Unit,
    onToggleArabic: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
    ) {
        Text(
            text = "কুরআন পাঠ ও ফন্ট সেটিংস",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Arabic Font Size
        Text(
            text = "আরবি ফন্ট সাইজ: ${settings.arabicFontSize.toInt()} pt",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
        Slider(
            value = settings.arabicFontSize,
            onValueChange = onArabicSizeChange,
            valueRange = 20f..40f,
            steps = 10,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary
            )
        )

        // Bangla Font Size
        Text(
            text = "বাংলা ফন্ট সাইজ: ${settings.banglaFontSize.toInt()} pt",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
        Slider(
            value = settings.banglaFontSize,
            onValueChange = onBanglaSizeChange,
            valueRange = 13f..24f,
            steps = 11,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary
            )
        )

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(10.dp))

        // Display Toggles
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("আরবি টেক্সট দেখান", style = MaterialTheme.typography.bodyMedium)
            Switch(checked = settings.showArabic, onCheckedChange = { onToggleArabic() })
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("বাংলা উচ্চারণ দেখান", style = MaterialTheme.typography.bodyMedium)
            Switch(checked = settings.showPronunciation, onCheckedChange = { onTogglePronunciation() })
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("বাংলা অনুবাদ দেখান", style = MaterialTheme.typography.bodyMedium)
            Switch(checked = settings.showTranslation, onCheckedChange = { onToggleTranslation() })
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("তাফসীর বাটন দেখান", style = MaterialTheme.typography.bodyMedium)
            Switch(checked = settings.showTafsir, onCheckedChange = { onToggleTafsir() })
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun ReciterSelectionDialog(
    currentReciterId: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "ক্বারী নির্বাচন করুন (Reciter)",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                QuranData.reciters.forEach { reciter ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelect(reciter.id) }
                            .padding(vertical = 10.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = reciter.id == currentReciterId,
                            onClick = { onSelect(reciter.id) }
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = reciter.nameBangla,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = reciter.nameArabic,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("ঠিক আছে")
            }
        }
    )
}
