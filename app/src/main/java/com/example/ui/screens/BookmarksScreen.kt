package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlayState
import com.example.data.local.BookmarkEntity
import com.example.ui.components.shareIslamicContent
import com.example.viewmodel.QuranAppViewModel

@Composable
fun BookmarksScreen(
    viewModel: QuranAppViewModel,
    onNavigateToSurah: (Int, Int) -> Unit
) {
    val bookmarks by viewModel.allBookmarks.collectAsState()
    val playbackInfo by viewModel.playbackInfo.collectAsState()
    var selectedFilter by remember { mutableStateOf("সব") }
    var editingBookmark by remember { mutableStateOf<BookmarkEntity?>(null) }
    var noteText by remember { mutableStateOf("") }
    val context = LocalContext.current

    val filteredList = remember(bookmarks, selectedFilter) {
        if (selectedFilter == "সব") bookmarks
        else if (selectedFilter == "কুরআন") bookmarks.filter { it.type == "QURAN_AYAH" }
        else if (selectedFilter == "হাদিস") bookmarks.filter { it.type == "HADITH" }
        else bookmarks.filter { it.type == "DUA" }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Tab Filter
        TabRow(
            selectedTabIndex = when (selectedFilter) {
                "কুরআন" -> 1
                "হাদিস" -> 2
                "দোয়া" -> 3
                else -> 0
            },
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            listOf("সব", "কুরআন", "হাদিস", "দোয়া").forEach { tab ->
                Tab(
                    selected = selectedFilter == tab,
                    onClick = { selectedFilter = tab },
                    text = { Text(tab, fontWeight = if (selectedFilter == tab) FontWeight.Bold else FontWeight.Normal) }
                )
            }
        }

        if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 90.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "🔖", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "কোনো বুকমার্ক সংরক্ষিত নেই",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "কুরআন, হাদিস বা দোয়া থেকে বুকমার্ক আইকনে ক্লিক করে সংরক্ষণ করুন",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 32.dp, vertical = 4.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 90.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredList, key = { it.id }) { bookmark ->
                    val isQuranAyah = bookmark.type == "QURAN_AYAH"
                    val parts = if (isQuranAyah) bookmark.referenceId.split(":") else emptyList()
                    val surahNum = if (parts.size == 2) parts[0].toIntOrNull() ?: 1 else 1
                    val ayahNum = if (parts.size == 2) parts[1].toIntOrNull() ?: 1 else 1
                    val isPlayingThisAyah = isQuranAyah && playbackInfo.surahNumber == surahNum && playbackInfo.ayahNumber == ayahNum &&
                            (playbackInfo.playState is AudioPlayState.Playing || playbackInfo.playState is AudioPlayState.Buffering)

                    BookmarkItemCard(
                        bookmark = bookmark,
                        isPlaying = isPlayingThisAyah,
                        onPlayAudio = {
                            if (isQuranAyah) {
                                if (isPlayingThisAyah) {
                                    viewModel.toggleAudio()
                                } else {
                                    viewModel.playAyahAudio(surahNum, ayahNum)
                                }
                            }
                        },
                        onClick = {
                            if (isQuranAyah) {
                                onNavigateToSurah(surahNum, ayahNum)
                            }
                        },
                        onDelete = { viewModel.removeBookmark(bookmark.id) },
                        onEditNote = {
                            editingBookmark = bookmark
                            noteText = bookmark.note
                        },
                        onShare = {
                            val txt = "${bookmark.title}\n\n${bookmark.arabicText}\n\n${bookmark.banglaText}"
                            shareIslamicContent(context, bookmark.title, txt)
                        }
                    )
                }
            }
        }

        // Note edit dialog
        if (editingBookmark != null) {
            AlertDialog(
                onDismissRequest = { editingBookmark = null },
                title = { Text("ব্যক্তিগত নোট যোগ করুন") },
                text = {
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("এই আয়াত বা দোয়ার উপর আপনার চিন্তা বা তাদাব্বুর লিখুন...") },
                        minLines = 3,
                        maxLines = 5
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            editingBookmark?.let {
                                viewModel.updateBookmarkNote(it.id, noteText)
                            }
                            editingBookmark = null
                        }
                    ) {
                        Text("সংরক্ষণ করুন")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { editingBookmark = null }) {
                        Text("বাতিল")
                    }
                }
            )
        }
    }
}

@Composable
fun BookmarkItemCard(
    bookmark: BookmarkEntity,
    isPlaying: Boolean,
    onPlayAudio: () -> Unit,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onEditNote: () -> Unit,
    onShare: () -> Unit
) {
    val isQuranAyah = bookmark.type == "QURAN_AYAH"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isPlaying) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = bookmark.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${bookmark.category} • ${bookmark.subtitle}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isQuranAyah) {
                        IconButton(onClick = onPlayAudio, modifier = Modifier.size(32.dp)) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.PauseCircle else Icons.Default.PlayCircle,
                                contentDescription = "তিলাওয়াত শুনুন",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    IconButton(onClick = onEditNote, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "নোট লিখুন",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onShare, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "শেয়ার",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "মুছে ফেলুন",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (bookmark.arabicText.isNotEmpty()) {
                Text(
                    text = bookmark.arabicText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Right,
                    lineHeight = 28.sp,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
            }

            Text(
                text = bookmark.banglaText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 20.sp
            )

            if (isQuranAyah) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onClick() }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = "কুরআন পাঠে যান",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "কুরআন পাঠে সম্পূর্ণ সূরা খুলুন",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (bookmark.note.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "📝 নোট: ${bookmark.note}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(8.dp),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
