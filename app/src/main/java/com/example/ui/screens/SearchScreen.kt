package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlayState
import com.example.data.*
import com.example.model.Dua
import com.example.model.Hadith
import com.example.model.NamazStep
import com.example.model.Surah
import com.example.ui.components.shareIslamicContent
import com.example.ui.theme.IslamicEmeraldPrimary
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.IslamicGoldLight
import com.example.viewmodel.QuranAppViewModel
import kotlinx.coroutines.launch

@Composable
fun SearchScreen(
    viewModel: QuranAppViewModel,
    onNavigateToSurah: (Int, Int) -> Unit,
    onNavigateToHadith: () -> Unit,
    onNavigateToDua: () -> Unit,
    onNavigateToNamaz: () -> Unit
) {
    var selectedSearchTab by remember { mutableStateOf(0) } // 0: কুরআন ও ইসলামিক সার্চ, 1: গুগল সার্চ ও অনলাইন জ্ঞান
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilterCategory by remember { mutableStateOf("সব") }
    val playbackInfo by viewModel.playbackInfo.collectAsState()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    // Online search state
    var onlineSearchQuery by remember { mutableStateOf("") }
    var isOnlineSearching by remember { mutableStateOf(false) }
    var onlineResponse by remember { mutableStateOf<OnlineSearchResponse?>(null) }

    // Quick suggestions
    val quickSuggestions = listOf(
        "আয়াতুল কুরসী",
        "সূরা ইয়াসীন",
        "তাহাজ্জুদ নামাজ",
        "ক্ষমা প্রার্থনার দোয়া",
        "সূরা আল-ফাতিহা",
        "নামাজের ফরজ কয়টি"
    )

    // Local Search Results
    val localQuranResults = remember(searchQuery) {
        if (searchQuery.isBlank() || searchQuery.length < 1) emptyList()
        else IslamicSearchService.searchQuran(searchQuery)
    }

    val localHadithResults = remember(searchQuery) {
        if (searchQuery.isBlank() || searchQuery.length < 2) emptyList()
        else {
            val q = searchQuery.trim().lowercase()
            HadithData.hadiths.filter {
                it.banglaTranslation.lowercase().contains(q) ||
                it.arabicText.contains(q) ||
                it.categoryBangla.lowercase().contains(q) ||
                it.bookName.lowercase().contains(q)
            }
        }
    }

    val localDuaResults = remember(searchQuery) {
        if (searchQuery.isBlank() || searchQuery.length < 2) emptyList()
        else {
            val q = searchQuery.trim().lowercase()
            DuaData.duas.filter {
                it.title.lowercase().contains(q) ||
                it.banglaMeaning.lowercase().contains(q) ||
                it.banglaPronunciation.lowercase().contains(q) ||
                it.arabicText.contains(q)
            }
        }
    }

    val localNamazResults = remember(searchQuery) {
        if (searchQuery.isBlank() || searchQuery.length < 2) emptyList()
        else {
            val q = searchQuery.trim().lowercase()
            NamazData.stepByStepSalah.filter {
                it.stepName.lowercase().contains(q) ||
                it.instructionBangla.lowercase().contains(q) ||
                it.banglaMeaning.lowercase().contains(q)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Tab Row: Local vs Online Search
        TabRow(
            selectedTabIndex = selectedSearchTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = selectedSearchTab == 0,
                onClick = { selectedSearchTab = 0 },
                text = { Text("কুরআন ও ইসলামিক সার্চ", fontWeight = if (selectedSearchTab == 0) FontWeight.Bold else FontWeight.Normal) }
            )
            Tab(
                selected = selectedSearchTab == 1,
                onClick = { selectedSearchTab = 1 },
                text = { Text("গুগল সার্চ ও AI জ্ঞান", fontWeight = if (selectedSearchTab == 1) FontWeight.Bold else FontWeight.Normal) }
            )
        }

        if (selectedSearchTab == 0) {
            // --- TAB 1: LOCAL QURAN & ISLAMIC SEARCH ---
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                placeholder = { Text("সূরা নাম, নম্বর, আয়াত নং বা অনুবাদ খুঁজুন...", fontSize = 14.sp) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "সার্চ",
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "পরিষ্কার করুন")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                )
            )

            // Category Chips
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(listOf("সব", "কুরআন আয়াত", "হাদিস", "দোয়া", "নামাজ")) { cat ->
                    FilterChip(
                        selected = selectedFilterCategory == cat,
                        onClick = { selectedFilterCategory = cat },
                        label = { Text(cat, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            if (searchQuery.isBlank()) {
                // Empty state with quick suggestions
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "💡 দ্রুত কুরআন ও ইসলামিক অনুসন্ধান",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "• সূরার নাম (যেমন: ইয়াসীন, বাকারা, মুলক)\n• সূরা ও আয়াত নম্বর (যেমন: 2:255, 36:1)\n• বাংলা অর্থ বা আরবির অংশ লিখে খুঁজুন",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 20.sp
                                )
                            }
                        }
                    }

                    item {
                        Text(
                            text = "জনপ্রিয় অনুসন্ধানসমূহ:",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    items(quickSuggestions) { suggestion ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { searchQuery = suggestion }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = suggestion,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            } else {
                val totalResults = (if (selectedFilterCategory == "সব" || selectedFilterCategory == "কুরআন আয়াত") localQuranResults.size else 0) +
                        (if (selectedFilterCategory == "সব" || selectedFilterCategory == "হাদিস") localHadithResults.size else 0) +
                        (if (selectedFilterCategory == "সব" || selectedFilterCategory == "দোয়া") localDuaResults.size else 0) +
                        (if (selectedFilterCategory == "সব" || selectedFilterCategory == "নামাজ") localNamazResults.size else 0)

                if (totalResults == 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 90.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "🔍", fontSize = 42.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "'$searchQuery' দিয়ে কোনো ফলাফল পাওয়া যায়নি",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "গুগল সার্চ ও AI ট্যাবে অনুসন্ধান করে দেখতে পারেন",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(onClick = {
                                selectedSearchTab = 1
                                onlineSearchQuery = searchQuery
                            }) {
                                Text("গুগল ও AI সার্চে দেখুন")
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 90.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // 1. Quran Ayahs Section
                        if (selectedFilterCategory == "সব" || selectedFilterCategory == "কুরআন আয়াত") {
                            items(localQuranResults, key = { "quran_${it.surah.number}_${it.ayah.ayahNumber}" }) { result ->
                                val isPlaying = playbackInfo.surahNumber == result.surah.number &&
                                        playbackInfo.ayahNumber == result.ayah.ayahNumber &&
                                        (playbackInfo.playState is AudioPlayState.Playing || playbackInfo.playState is AudioPlayState.Buffering)

                                QuranSearchResultCard(
                                    result = result,
                                    isPlaying = isPlaying,
                                    isBookmarked = viewModel.isAyahBookmarked(result.surah.number, result.ayah.ayahNumber),
                                    onPlayAudio = {
                                        if (isPlaying) viewModel.toggleAudio()
                                        else viewModel.playAyahAudio(result.surah.number, result.ayah.ayahNumber)
                                    },
                                    onBookmark = {
                                        viewModel.toggleBookmarkAyah(result.ayah, result.surah.nameBangla)
                                    },
                                    onOpenReader = {
                                        onNavigateToSurah(result.surah.number, result.ayah.ayahNumber)
                                    },
                                    onCopy = {
                                        val fullText = "${result.ayah.textArabic}\n${result.ayah.textBanglaTranslation}\n[সূরা ${result.surah.nameBangla}: ${result.ayah.ayahNumber}]"
                                        clipboardManager.setText(AnnotatedString(fullText))
                                    },
                                    onShare = {
                                        val fullText = "${result.ayah.textArabic}\n\n${result.ayah.textBanglaTranslation}\n\n[সূরা ${result.surah.nameBangla}: ${result.ayah.ayahNumber}]"
                                        shareIslamicContent(context, "পবিত্র কুরআন - ${result.surah.nameBangla}", fullText)
                                    }
                                )
                            }
                        }

                        // 2. Hadiths Section
                        if (selectedFilterCategory == "সব" || selectedFilterCategory == "হাদিস") {
                            items(localHadithResults, key = { "hadith_${it.id}" }) { hadith ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onNavigateToHadith() },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "${hadith.categoryBangla} • ${hadith.bookName}",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = "হাদিস ${PrayerTimesCalculator.convertToBanglaDigits(hadith.hadithNumber)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = hadith.banglaTranslation,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 3
                                        )
                                    }
                                }
                            }
                        }

                        // 3. Duas Section
                        if (selectedFilterCategory == "সব" || selectedFilterCategory == "দোয়া") {
                            items(localDuaResults, key = { "dua_${it.id}" }) { dua ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onNavigateToDua() },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = dua.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = dua.banglaMeaning,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                        }

                        // 4. Namaz Steps Section
                        if (selectedFilterCategory == "সব" || selectedFilterCategory == "নামাজ") {
                            items(localNamazResults, key = { "namaz_${it.id}" }) { step ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onNavigateToNamaz() },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = "${step.stepName} (${step.category})",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = step.instructionBangla,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // --- TAB 2: GOOGLE SEARCH & AI REAL-TIME ISLAMIC KNOWLEDGE ---
            Column(modifier = Modifier.fillMaxSize()) {
                OutlinedTextField(
                    value = onlineSearchQuery,
                    onValueChange = { onlineSearchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    placeholder = { Text("গুগল ডাটা ও AI দিয়ে ইসলামিক প্রশ্ন জিজ্ঞাসা করুন...", fontSize = 13.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "সার্চ",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    trailingIcon = {
                        if (onlineSearchQuery.isNotEmpty()) {
                            IconButton(onClick = {
                                isOnlineSearching = true
                                scope.launch {
                                    onlineResponse = IslamicSearchService.searchOnlineIslamicKnowledge(onlineSearchQuery)
                                    isOnlineSearching = false
                                }
                            }) {
                                Icon(
                                    imageVector = Icons.Default.ArrowForward,
                                    contentDescription = "খুঁজুন",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )

                // Quick Question Chips
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(listOf("সূরা ফাতিহার গুরুত্ব", "তাহাজ্জুদ নামাজের সময় ও নিয়ম", "রোজা ভঙ্গের কারণ", "সেজদায়ে সাহু কখন দিতে হয়")) { chipQ ->
                        SuggestionChip(
                            onClick = {
                                onlineSearchQuery = chipQ
                                isOnlineSearching = true
                                scope.launch {
                                    onlineResponse = IslamicSearchService.searchOnlineIslamicKnowledge(chipQ)
                                    isOnlineSearching = false
                                }
                            },
                            label = { Text(chipQ, fontSize = 12.sp) }
                        )
                    }
                }

                if (isOnlineSearching) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 90.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "গুগল সার্চ ও প্রামাণ্য ইসলামিক তথ্য অনুসন্ধান করা হচ্ছে...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else if (onlineResponse != null) {
                    val resp = onlineResponse!!
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 90.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(18.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "❓ অনুসন্ধান: \"${resp.query}\"",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )

                                        Row {
                                            IconButton(onClick = {
                                                clipboardManager.setText(AnnotatedString(resp.answer))
                                            }, modifier = Modifier.size(32.dp)) {
                                                Icon(
                                                    imageVector = Icons.Outlined.ContentCopy,
                                                    contentDescription = "কপি",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            IconButton(onClick = {
                                                shareIslamicContent(context, resp.query, resp.answer)
                                            }, modifier = Modifier.size(32.dp)) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Share,
                                                    contentDescription = "শেয়ার",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }

                                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                                    Text(
                                        text = resp.answer,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        lineHeight = 22.sp
                                    )

                                    if (resp.sources.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Text(
                                                    text = "🌐 গুগল সার্চ ও তথ্যসূত্র:",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                resp.sources.forEach { src ->
                                                    Text(
                                                        text = "• $src",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 90.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "🌐", fontSize = 48.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "গুগল সার্চ ও AI ইসলামিক নলেজ",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "যেকোনো ইসলামিক প্রশ্ন লিখুন বা উপরের সাজেশনে ট্যাপ করুন",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 32.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuranSearchResultCard(
    result: QuranSearchResult,
    isPlaying: Boolean,
    isBookmarked: Boolean,
    onPlayAudio: () -> Unit,
    onBookmark: () -> Unit,
    onOpenReader: () -> Unit,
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
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${result.surah.nameBangla} (${result.surah.nameArabic})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "সূরা নং ${result.surah.number} • আয়াত নং ${result.ayah.ayahNumber} • ${result.matchType}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onPlayAudio, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.PauseCircle else Icons.Default.PlayCircle,
                            contentDescription = "অডিও শুনুন",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    IconButton(onClick = onBookmark, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "বুকমার্ক",
                            tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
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

            Spacer(modifier = Modifier.height(10.dp))

            // Arabic text
            Text(
                text = result.ayah.textArabic,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Right,
                lineHeight = 32.sp,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Bangla Translation
            Text(
                text = result.ayah.textBanglaTranslation,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 21.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Jump to reader button
            FilledTonalButton(
                onClick = onOpenReader,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.MenuBook,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("কুরআন পাঠে এই আয়াতটি সম্পূর্ণ খুলুন", fontSize = 13.sp)
            }
        }
    }
}
