package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HadithData
import com.example.data.PrayerTimesCalculator
import com.example.data.QuranData
import com.example.data.local.LastReadEntity
import com.example.model.Ayah
import com.example.ui.components.shareIslamicContent
import com.example.ui.theme.*
import com.example.viewmodel.QuranAppViewModel

@Composable
fun HomeScreen(
    viewModel: QuranAppViewModel,
    lastRead: LastReadEntity?,
    onNavigateToSurah: (Int, Int) -> Unit,
    onNavigateToQuran: () -> Unit,
    onNavigateToNamaz: () -> Unit,
    onNavigateToHadith: () -> Unit,
    onNavigateToDua: () -> Unit,
    onNavigateToTasbih: () -> Unit,
    onNavigateToPrayerTimes: () -> Unit,
    onNavigateToQibla: () -> Unit,
    onNavigateToBookmarks: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Daily Featured Ayah (Ayatul Kursi or Surah Al-Baqarah:255)
    val todayAyah = remember {
        QuranData.verifiedAyahsMap[2]?.find { it.ayahNumber == 255 }
            ?: QuranData.verifiedAyahsMap[1]?.get(0)
            ?: Ayah(1, 1, "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ", "বিসমিল্লাহির রাহমানির রাহিম", "শুরু করছি আল্লাহর নামে যিনি পরম করুণাময়, অতি দয়ালু।", "")
    }

    // Daily Featured Hadith
    val todayHadith = remember { HadithData.hadiths[0] }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Hero Card: "শেষ যেখানে পড়েছেন" (Professional Polish Dark Emerald & Amber CTA)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = PolishEmeraldDark),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    PolishEmeraldDark,
                                    Color(0xFF04241B)
                                )
                            )
                        )
                        .padding(22.dp)
                ) {
                    Column {
                        // Top row with "শেষ যেখানে পড়েছেন" pill badge
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF0E4A39),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1B6A53))
                            ) {
                                Text(
                                    text = "শেষ যেখানে পড়েছেন",
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.95f),
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }

                            // Quick District pill
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White.copy(alpha = 0.12f),
                                modifier = Modifier.clickable { onNavigateToPrayerTimes() }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = "জেলা",
                                        tint = PolishAmberAccent,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = uiState.settings.selectedDistrict,
                                        fontSize = 11.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Surah title
                        Text(
                            text = if (lastRead != null) "${lastRead.surahNameBangla} (${lastRead.surahNameArabic})" else "সূরা আল-বাকারাহ (البقرة)",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Ayah counter with golden star
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = PolishAmberAccent,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "আয়াত নং: ${PrayerTimesCalculator.convertToBanglaDigits(lastRead?.ayahNumber?.toString() ?: "২৫৫")}",
                                fontSize = 13.sp,
                                color = Color(0xFFB4E0CD)
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Amber Action Button (চালিয়ে যান →)
                        Button(
                            onClick = {
                                if (lastRead != null) {
                                    onNavigateToSurah(lastRead.surahNumber, lastRead.ayahNumber)
                                } else {
                                    onNavigateToSurah(2, 255)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PolishAmberAccent,
                                contentColor = PolishEmeraldDark
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "চালিয়ে যান",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Next Prayer Quick Bar
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, PolishBorderLight),
                shadowElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToPrayerTimes() }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(PolishEmeraldContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "🕌", fontSize = 16.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "পরবর্তী নামাজ: ${uiState.prayerTimes.nextPrayerName}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = uiState.prayerTimes.nextPrayerRemaining,
                                style = MaterialTheme.typography.bodySmall,
                                color = PolishEmeraldMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = PolishEmeraldContainer.copy(alpha = 0.6f)
                    ) {
                        Text(
                            text = "সময়সূচি >",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = PolishEmeraldPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // 3. Quick Access 8-Grid (Modern Squircles)
        item {
            val gridItems = listOf(
                Triple("কুরআন", "📖", onNavigateToQuran),
                Triple("নামাজ", "🕌", onNavigateToNamaz),
                Triple("সময়", "⏰", onNavigateToPrayerTimes),
                Triple("কি্বলা", "🧭", onNavigateToQibla),
                Triple("হাদিস", "📜", onNavigateToHadith),
                Triple("দোয়া", "🤲", onNavigateToDua),
                Triple("তাসবিহ", "📿", onNavigateToTasbih),
                Triple("বুকমার্ক", "🔖", onNavigateToBookmarks)
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for (row in gridItems.chunked(4)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        for (item in row) {
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { item.third() },
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, PolishBorderLight),
                                shadowElevation = 1.dp
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(text = item.second, fontSize = 24.sp)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = item.first,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PolishTextSecondaryLight,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Today's Inspiring Ayah (আজকের আয়াত) - Professional Polish Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, PolishBorderLight),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    // Header with amber tag & audio play button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "আজকের আয়াত",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PolishAmberDark,
                            letterSpacing = 1.5.sp
                        )

                        Surface(
                            shape = CircleShape,
                            color = PolishEmeraldContainer,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .clickable {
                                    viewModel.playAyahAudio(todayAyah.surahNumber, todayAyah.ayahNumber)
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.VolumeUp,
                                    contentDescription = "তিলাওয়াত শুনুন",
                                    tint = PolishEmeraldPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Arabic Text
                    Text(
                        text = todayAyah.textArabic,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Right,
                        lineHeight = 36.sp,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Bengali Translation
                    Text(
                        text = "\"${todayAyah.textBanglaTranslation}\"",
                        fontSize = 14.sp,
                        color = PolishTextSecondaryLight,
                        lineHeight = 22.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Footer with Surah info and Action buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "সূরা আল-বাকারা : ২৫৫",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PolishEmeraldPrimary
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            val isBookmarked = viewModel.isAyahBookmarked(todayAyah.surahNumber, todayAyah.ayahNumber)
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        viewModel.toggleBookmarkAyah(todayAyah, "সূরা আল-বাকারা")
                                    }
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = "সংরক্ষণ",
                                    tint = PolishEmeraldPrimary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isBookmarked) "সংরক্ষিত" else "সংরক্ষণ",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PolishEmeraldPrimary
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        val shareText = "${todayAyah.textArabic}\n\nঅনুবাদ: ${todayAyah.textBanglaTranslation}\n\n[সূরা আল-বাকারা: ২৫৫]"
                                        shareIslamicContent(context, "আজকের আয়াত", shareText)
                                    }
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "শেয়ার",
                                    tint = PolishEmeraldPrimary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "শেয়ার",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PolishEmeraldPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Today's Authentic Hadith (আজকের হাদিস) Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, PolishBorderLight),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "আজকের হাদিস (${todayHadith.categoryBangla})",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PolishEmeraldMedium,
                            letterSpacing = 1.sp
                        )

                        Surface(
                            shape = CircleShape,
                            color = PolishEmeraldContainer,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .clickable {
                                    val shareText = "${todayHadith.arabicText}\n\nঅনুবাদ: ${todayHadith.banglaTranslation}\n\n[${todayHadith.bookName}: ${todayHadith.hadithNumber}]"
                                    shareIslamicContent(context, "আজকের হাদিস", shareText)
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "শেয়ার",
                                    tint = PolishEmeraldPrimary,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = todayHadith.arabicText,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Right,
                        lineHeight = 28.sp,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "\"${todayHadith.banglaTranslation}\"",
                        fontSize = 14.sp,
                        color = PolishTextSecondaryLight,
                        lineHeight = 22.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${todayHadith.bookName} : ${todayHadith.hadithNumber}",
                            fontSize = 11.sp,
                            color = PolishEmeraldPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            shape = CircleShape,
                            color = PolishEmeraldContainer
                        ) {
                            Text(
                                text = "মান: ${todayHadith.grade}",
                                fontSize = 10.sp,
                                color = PolishEmeraldPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
