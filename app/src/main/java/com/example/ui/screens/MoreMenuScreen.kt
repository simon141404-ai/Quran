package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MoreMenuScreen(
    onNavigateToDua: () -> Unit,
    onNavigateToTasbih: () -> Unit,
    onNavigateToPrayerTimes: () -> Unit,
    onNavigateToQibla: () -> Unit,
    onNavigateToBookmarks: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToSearch: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "অন্যান্য ইসলামিক সেবা ও টুলস",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }

        val menuItems = listOf(
            MoreMenuItem("দোয়া ভাণ্ডার (Hisnul Muslim)", "প্রতিদিনের দোয়া, উচ্চারণ, অর্থ ও ফযিলত", Icons.Filled.Favorite, onNavigateToDua),
            MoreMenuItem("ডিজিটাল তাসবিহ কাউন্টার", "লক্ষ্য নির্ধারণ, ভাইব্রেশন ও জিকির তালিকা", Icons.Filled.TouchApp, onNavigateToTasbih),
            MoreMenuItem("নামাজের সঠিক সময়সূচি", "৬৪ জেলা, সাহরি ও ইফতারের সময়, কাউন্টডাউন", Icons.Filled.Schedule, onNavigateToPrayerTimes),
            MoreMenuItem("কিবলা কম্পাস", "পবিত্র কাবার সঠিক দিক নির্দেশনা", Icons.Filled.Explore, onNavigateToQibla),
            MoreMenuItem("বুকমার্ক ও ব্যক্তিগত নোট", "সংরক্ষিত আয়াত, হাদিস, দোয়া ও নোট", Icons.Filled.Bookmark, onNavigateToBookmarks),
            MoreMenuItem("সার্বজনীন অনুসন্ধান", "কুরআন, হাদিস, দোয়া ও নামাজের সকল বিষয়", Icons.Filled.Search, onNavigateToSearch),
            MoreMenuItem("অ্যাপ সেটিংস ও ফন্ট সাইজ", "আরবি-বাংলা ফন্ট, ক্বারী নির্বাচন, ডার্ক মোড", Icons.Filled.Settings, onNavigateToSettings)
        )

        items(menuItems.size) { idx ->
            val item = menuItems[idx]
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { item.onClick() },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.title,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = item.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "যান",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

data class MoreMenuItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)
