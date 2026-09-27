package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DailyForecast
import com.example.data.model.TemperatureUnit

@Composable
fun DailyForecastSection(
    dailyList: List<DailyForecast>,
    tempUnit: TemperatureUnit,
    modifier: Modifier = Modifier
) {
    if (dailyList.isEmpty()) return

    val minOfAll = dailyList.minOfOrNull { it.tempMinC } ?: 0.0
    val maxOfAll = dailyList.maxOfOrNull { it.tempMaxC } ?: 30.0
    val overallSpan = (maxOfAll - minOfAll).coerceAtLeast(1.0)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("daily_forecast_section")
    ) {
        // Section Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.CalendarMonth,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "7-DAY FORECAST",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        // Card Container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White.copy(alpha = 0.12f))
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Column {
                dailyList.forEachIndexed { index, item ->
                    DailyForecastRow(
                        item = item,
                        tempUnit = tempUnit,
                        overallMin = minOfAll,
                        overallSpan = overallSpan,
                        isFirst = index == 0
                    )
                    if (index < dailyList.size - 1) {
                        HorizontalDivider(
                            color = Color.White.copy(alpha = 0.08f),
                            thickness = 0.8.dp,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyForecastRow(
    item: DailyForecast,
    tempUnit: TemperatureUnit,
    overallMin: Double,
    overallSpan: Double,
    isFirst: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Day Label
        Text(
            text = item.dayName,
            color = if (isFirst) Color(0xFF00E5FF) else Color.White,
            fontWeight = if (isFirst) FontWeight.Bold else FontWeight.Medium,
            fontSize = 15.sp,
            modifier = Modifier.width(72.dp)
        )

        // Weather Icon + Rain probability
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.width(74.dp)
        ) {
            Icon(
                imageVector = item.condition.icon,
                contentDescription = item.condition.description,
                tint = item.condition.iconColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            if (item.precipitationProbabilityMax > 0) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.WaterDrop,
                        contentDescription = null,
                        tint = Color(0xFF80D8FF),
                        modifier = Modifier.size(10.dp)
                    )
                    Text(
                        text = "${item.precipitationProbabilityMax}%",
                        color = Color(0xFF80D8FF),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Low Temp
        Text(
            text = tempUnit.toDisplay(item.tempMinC),
            color = Color.White.copy(alpha = 0.7f),
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            textAlign = TextAlign.End,
            modifier = Modifier.width(36.dp)
        )

        Spacer(modifier = Modifier.width(8.dp))

        // Visual Temperature Range Bar
        Box(
            modifier = Modifier
                .weight(1f)
                .height(6.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.15f))
        ) {
            val leftRatio = ((item.tempMinC - overallMin) / overallSpan).toFloat().coerceIn(0f, 1f)
            val rightRatio = ((item.tempMaxC - overallMin) / overallSpan).toFloat().coerceIn(0f, 1f)
            val barWidth = (rightRatio - leftRatio).coerceAtLeast(0.08f)

            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(rightRatio)
                    .padding(start = (leftRatio * 100).coerceAtMost(90f).dp / 2f) // fallback padding
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF4FC3F7),
                                Color(0xFFFFD54F),
                                Color(0xFFFF8A80)
                            )
                        )
                    )
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // High Temp
        Text(
            text = tempUnit.toDisplay(item.tempMaxC),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            textAlign = TextAlign.End,
            modifier = Modifier.width(36.dp)
        )
    }
}
