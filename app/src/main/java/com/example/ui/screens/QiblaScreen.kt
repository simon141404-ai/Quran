package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PrayerTimesCalculator
import com.example.ui.theme.IslamicEmeraldDark
import com.example.ui.theme.IslamicEmeraldPrimary
import com.example.ui.theme.IslamicGold
import com.example.viewmodel.QuranAppViewModel
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun QiblaScreen(
    viewModel: QuranAppViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val qiblaAngle = uiState.qiblaAngle // Approximate ~268-272° from True North for BD

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "পবিত্র কাবা শরীফের দিক (কিবলা)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "বর্তমান অবস্থান: ${uiState.settings.selectedDistrict}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "কিবলার কোণ: ${PrayerTimesCalculator.convertToBanglaDigits(String.format("%.1f", qiblaAngle))}° (উত্তর দিক থেকে পশ্চিম)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Compass Dial
        Box(
            modifier = Modifier
                .size(280.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2, size.height / 2)
                val radius = size.width / 2 - 20

                // Draw outer ring
                drawCircle(
                    color = IslamicEmeraldPrimary,
                    radius = radius,
                    center = center,
                    style = Stroke(width = 4.dp.toPx())
                )

                // Compass ticks (every 30 deg)
                for (i in 0 until 12) {
                    val angle = Math.toRadians((i * 30).toDouble())
                    val start = Offset(
                        (center.x + (radius - 15) * sin(angle)).toFloat(),
                        (center.y - (radius - 15) * cos(angle)).toFloat()
                    )
                    val end = Offset(
                        (center.x + radius * sin(angle)).toFloat(),
                        (center.y - radius * cos(angle)).toFloat()
                    )
                    drawLine(
                        color = Color.Gray,
                        start = start,
                        end = end,
                        strokeWidth = 2.dp.toPx()
                    )
                }
            }

            // Direction Markers
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "N (উত্তর)", fontWeight = FontWeight.Bold, color = Color.Red, modifier = Modifier.padding(top = 8.dp), fontSize = 12.sp)
                Text(text = "S (দক্ষিণ)", fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.padding(bottom = 8.dp), fontSize = 12.sp)
            }

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "W (পশ্চিম)", fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.padding(start = 8.dp), fontSize = 12.sp)
                Text(text = "E (পূর্ব)", fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.padding(end = 8.dp), fontSize = 12.sp)
            }

            // Kaaba Pointer Arrow rotated to Qibla
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .rotate(qiblaAngle),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 28.dp)
                            .size(36.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🕋", fontSize = 20.sp)
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Box(
                        modifier = Modifier
                            .width(6.dp)
                            .height(60.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(IslamicEmeraldPrimary)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "নির্দেশিকা: মোবাইলটিকে সমতল স্থানে রাখুন। ডিভাইসের কাঁটাটি কাবা চিহ্নের সাথে মিলিয়ে কিবলামুখী হয়ে নামাজ আদায় করুন।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(14.dp),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(90.dp))
    }
}
