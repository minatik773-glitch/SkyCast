package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.GridGoldenratio
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CurrentWeather
import com.example.data.model.DailyForecast
import com.example.data.model.SpeedUnit

@Composable
fun WeatherMetricsGrid(
    current: CurrentWeather,
    todayDaily: DailyForecast?,
    speedUnit: SpeedUnit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("weather_metrics_grid")
    ) {
        // Section Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.GridGoldenratio,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "CONDITIONS & METRICS",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        // 2x2 Grid Row 1: UV Index & Wind
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // UV Index Card
            MetricCard(
                icon = Icons.Rounded.WbSunny,
                title = "UV INDEX",
                value = String.format("%.1f", current.uvIndex),
                subValue = current.uvCategory,
                extraContent = {
                    LinearProgressIndicator(
                        progress = { (current.uvIndex / 12f).toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = when {
                            current.uvIndex < 3.0 -> Color(0xFF4CAF50)
                            current.uvIndex < 6.0 -> Color(0xFFFFEB3B)
                            current.uvIndex < 8.0 -> Color(0xFFFF9800)
                            current.uvIndex < 11.0 -> Color(0xFFF44336)
                            else -> Color(0xFF9C27B0)
                        },
                        trackColor = Color.White.copy(alpha = 0.15f)
                    )
                },
                modifier = Modifier.weight(1f)
            )

            // Wind Card
            MetricCard(
                icon = Icons.Rounded.Air,
                title = "WIND",
                value = speedUnit.toDisplay(current.windSpeedKmh),
                subValue = "${current.windDirectionCompass} (${Math.round(current.windDirection)}°)",
                extraContent = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.NearMe,
                            contentDescription = "Wind Direction",
                            tint = Color(0xFF80D8FF),
                            modifier = Modifier
                                .size(16.dp)
                                .rotate(current.windDirection.toFloat() - 45f)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Gusts up to ${speedUnit.toDisplay(todayDaily?.windSpeedMaxKmh ?: current.windSpeedKmh)}",
                            color = Color.White.copy(alpha = 0.65f),
                            fontSize = 11.sp
                        )
                    }
                },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 2x2 Grid Row 2: Humidity & Pressure
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Humidity Card
            val humidityComfort = when {
                current.relativeHumidity < 30 -> "Dry"
                current.relativeHumidity < 60 -> "Comfortable"
                current.relativeHumidity < 80 -> "Humid"
                else -> "Very Humid"
            }
            MetricCard(
                icon = Icons.Rounded.WaterDrop,
                title = "HUMIDITY",
                value = "${current.relativeHumidity}%",
                subValue = humidityComfort,
                extraContent = {
                    LinearProgressIndicator(
                        progress = { (current.relativeHumidity / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = Color(0xFF00E5FF),
                        trackColor = Color.White.copy(alpha = 0.15f)
                    )
                },
                modifier = Modifier.weight(1f)
            )

            // Pressure Card
            val pressureStatus = when {
                current.pressureHpa > 1015 -> "High Pressure"
                current.pressureHpa < 1005 -> "Low Pressure"
                else -> "Normal Pressure"
            }
            MetricCard(
                icon = Icons.Rounded.Compress,
                title = "PRESSURE",
                value = "${Math.round(current.pressureHpa)} hPa",
                subValue = pressureStatus,
                extraContent = {
                    Text(
                        text = "Barometric pressure",
                        color = Color.White.copy(alpha = 0.65f),
                        fontSize = 11.sp
                    )
                },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 2x2 Grid Row 3: Sunrise & Sunset + Cloud Cover
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Sunrise / Sunset Card
            MetricCard(
                icon = Icons.Rounded.WbTwilight,
                title = "SUN & MOON",
                value = todayDaily?.sunset?.takeIf { it.isNotBlank() } ?: "7:15 PM",
                subValue = "Sunset",
                extraContent = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Rise: ${todayDaily?.sunrise?.takeIf { it.isNotBlank() } ?: "6:30 AM"}",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 11.sp
                        )
                        Text(
                            text = if (current.isDay) "Daytime" else "Nighttime",
                            color = Color(0xFFFFD54F),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                modifier = Modifier.weight(1f)
            )

            // Cloud Cover Card
            MetricCard(
                icon = Icons.Rounded.Cloud,
                title = "CLOUD COVER",
                value = "${current.cloudCover}%",
                subValue = when {
                    current.cloudCover < 20 -> "Clear Skies"
                    current.cloudCover < 60 -> "Partly Cloudy"
                    else -> "Overcast"
                },
                extraContent = {
                    LinearProgressIndicator(
                        progress = { (current.cloudCover / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = Color(0xFFB0BEC5),
                        trackColor = Color.White.copy(alpha = 0.15f)
                    )
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MetricCard(
    icon: ImageVector,
    title: String,
    value: String,
    subValue: String,
    modifier: Modifier = Modifier,
    extraContent: @Composable () -> Unit = {}
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
            .padding(14.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = value,
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = subValue,
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            extraContent()
        }
    }
}
