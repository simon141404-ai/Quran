package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.QuranData
import com.example.model.Reciter
import com.example.ui.theme.IslamicEmeraldPrimary
import com.example.ui.theme.IslamicGold
import com.example.viewmodel.QuranAppViewModel

@Composable
fun SettingsScreen(
    viewModel: QuranAppViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val settings = uiState.settings
    var showReciterDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Reading & Typography
        item {
            Text(
                text = "পাঠ ও ফন্ট সেটিংস",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "আরবি ফন্ট সাইজ (${settings.arabicFontSize.toInt()} pt)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Slider(
                        value = settings.arabicFontSize,
                        onValueChange = { viewModel.updateArabicFontSize(it) },
                        valueRange = 20f..40f,
                        steps = 10
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "বাংলা ফন্ট সাইজ (${settings.banglaFontSize.toInt()} pt)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Slider(
                        value = settings.banglaFontSize,
                        onValueChange = { viewModel.updateBanglaFontSize(it) },
                        valueRange = 13f..24f,
                        steps = 11
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("বাংলা উচ্চারণ প্রদর্শন")
                        Switch(checked = settings.showPronunciation, onCheckedChange = { viewModel.toggleShowPronunciation() })
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("বাংলা অনুবাদ প্রদর্শন")
                        Switch(checked = settings.showTranslation, onCheckedChange = { viewModel.toggleShowTranslation() })
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("তাফসীর বাটন প্রদর্শন")
                        Switch(checked = settings.showTafsir, onCheckedChange = { viewModel.toggleShowTafsir() })
                    }
                }
            }
        }

        // 2. Audio Reciter Settings
        item {
            Text(
                text = "অডিও ক্বারী ও তিলাওয়াত",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { showReciterDialog = true },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        val currentReciter = QuranData.reciters.find { it.id == settings.selectedReciterId } ?: QuranData.reciters[0]
                        Text(
                            text = "নির্বাচিত ক্বারী",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = currentReciter.nameBangla,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = currentReciter.nameArabic,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Button(onClick = { showReciterDialog = true }, shape = RoundedCornerShape(10.dp)) {
                        Text("পরিবর্তন")
                    }
                }
            }
        }

        // 3. Theme & Appearance
        item {
            Text(
                text = "থিম ও ডিসপ্লে",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("ডার্ক মোড (Dark Mode)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("রাতের বেলায় চোখের প্রশান্তির জন্য", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = settings.isDarkMode,
                        onCheckedChange = { viewModel.toggleDarkMode() }
                    )
                }
            }
        }

        // 4. Authentic References & About
        item {
            Text(
                text = "নির্ভরযোগ্য রেফারেন্স ও তথ্যসূত্র",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "অ্যাপের সকল ধর্মীয় কন্টেন্ট সম্পূর্ণ সহীহ ও প্রামাণ্য সূত্র থেকে সংগৃহীত:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• কুরআন আরবি টেক্সট: বাদশাহ ফাহাদ কুরআন কমপ্লেক্স, মদিনা মুনাওয়ারা", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("• বাংলা অনুবাদ ও তাফসীর: ইসলামিক ফাউন্ডেশন বাংলাদেশ ও তাফসীর আহসানুল বায়ান", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("• সহীহ হাদিস সম্ভার: সহীহ বুখারী, সহীহ মুসলিম, জামে তিরমিযী ও সুনানে আবু দাউদ", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("• নিত্যদিনের দোয়া: হিসনুল মুসলিম (মুসলিম দুর্গ)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("• অডিও তিলাওয়াত: EveryAyah অডিও সিডিএন প্রোভাইডার", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "ভার্সন: ১.০.০ (সর্বস্বত্ব সংরক্ষিত)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    if (showReciterDialog) {
        ReciterSelectionDialog(
            currentReciterId = settings.selectedReciterId,
            onSelect = {
                viewModel.setReciter(it)
                showReciterDialog = false
            },
            onDismiss = { showReciterDialog = false }
        )
    }
}
