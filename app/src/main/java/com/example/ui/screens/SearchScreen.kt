package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DuaData
import com.example.data.HadithData
import com.example.data.NamazData
import com.example.data.QuranData
import com.example.model.Dua
import com.example.model.Hadith
import com.example.model.NamazStep
import com.example.model.Surah
import com.example.viewmodel.QuranAppViewModel

data class GlobalSearchResult(
    val type: String, // "সূরা", "হাদিস", "দোয়া", "নামাজ"
    val title: String,
    val subtitle: String,
    val content: String,
    val targetSurahNumber: Int? = null,
    val targetAyahNumber: Int? = null
)

@Composable
fun SearchScreen(
    viewModel: QuranAppViewModel,
    onNavigateToSurah: (Int, Int) -> Unit,
    onNavigateToHadith: () -> Unit,
    onNavigateToDua: () -> Unit,
    onNavigateToNamaz: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val searchResults = remember(searchQuery) {
        if (searchQuery.isBlank() || searchQuery.length < 2) {
            emptyList()
        } else {
            val q = searchQuery.trim().lowercase()
            val list = mutableListOf<GlobalSearchResult>()

            // 1. Search Surahs
            QuranData.surahList.filter {
                it.number.toString() == q ||
                it.nameBangla.lowercase().contains(q) ||
                it.nameEnglish.lowercase().contains(q) ||
                it.nameArabic.contains(q) ||
                it.nameMeaningBangla.lowercase().contains(q)
            }.forEach {
                list.add(
                    GlobalSearchResult(
                        type = "সূরা",
                        title = "${it.nameBangla} (${it.nameArabic})",
                        subtitle = "সূরা নং ${it.number} • ${it.revelationPlace} • ${it.totalAyahs} আয়াত",
                        content = "অর্থ: ${it.nameMeaningBangla}",
                        targetSurahNumber = it.number,
                        targetAyahNumber = 1
                    )
                )
            }

            // 2. Search Hadiths
            HadithData.hadiths.filter {
                it.banglaTranslation.lowercase().contains(q) ||
                it.arabicText.contains(q) ||
                it.categoryBangla.lowercase().contains(q) ||
                it.bookName.lowercase().contains(q)
            }.forEach {
                list.add(
                    GlobalSearchResult(
                        type = "হাদিস",
                        title = "${it.categoryBangla} - ${it.bookName}",
                        subtitle = "হাদিস নং ${it.hadithNumber} (${it.narrator})",
                        content = it.banglaTranslation
                    )
                )
            }

            // 3. Search Duas
            DuaData.duas.filter {
                it.title.lowercase().contains(q) ||
                it.banglaMeaning.lowercase().contains(q) ||
                it.banglaPronunciation.lowercase().contains(q) ||
                it.arabicText.contains(q)
            }.forEach {
                list.add(
                    GlobalSearchResult(
                        type = "দোয়া",
                        title = it.title,
                        subtitle = "${it.category} • ${it.reference}",
                        content = it.banglaMeaning
                    )
                )
            }

            // 4. Search Namaz steps
            NamazData.stepByStepSalah.filter {
                it.stepName.lowercase().contains(q) ||
                it.instructionBangla.lowercase().contains(q) ||
                it.banglaMeaning.lowercase().contains(q)
            }.forEach {
                list.add(
                    GlobalSearchResult(
                        type = "নামাজ",
                        title = it.stepName,
                        subtitle = it.category,
                        content = it.instructionBangla
                    )
                )
            }

            list
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            placeholder = { Text("কুরআন, হাদিস, দোয়া বা নামাজের যেকোনো বিষয় খুঁজুন...", fontSize = 14.sp) },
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

        if (searchQuery.isBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 90.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "🔍", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "সার্বজনীন অনুসন্ধান",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "যেকোনো সূরা, আয়াত, হাদিস, দোয়া অথবা নামাজের নিয়ম সহজে খুঁজুন",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else if (searchResults.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 90.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "'$searchQuery' দিয়ে কোনো ফলাফল পাওয়া যায়নি",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 90.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(searchResults) { res ->
                    SearchResultCard(
                        result = res,
                        onClick = {
                            when (res.type) {
                                "সূরা" -> {
                                    if (res.targetSurahNumber != null) {
                                        onNavigateToSurah(res.targetSurahNumber, res.targetAyahNumber ?: 1)
                                    }
                                }
                                "হাদিস" -> onNavigateToHadith()
                                "দোয়া" -> onNavigateToDua()
                                "নামাজ" -> onNavigateToNamaz()
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SearchResultCard(
    result: GlobalSearchResult,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = result.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = result.type,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Text(
                text = result.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = result.content,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2
            )
        }
    }
}
