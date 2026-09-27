package com.example.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class WeatherCategory {
    CLEAR,
    PARTLY_CLOUDY,
    CLOUDY,
    FOG,
    DRIZZLE,
    RAIN,
    SNOW,
    THUNDERSTORM
}

data class WeatherCondition(
    val code: Int,
    val description: String,
    val category: WeatherCategory,
    val isDay: Boolean = true
) {
    val icon: ImageVector
        get() = when (category) {
            WeatherCategory.CLEAR -> if (isDay) Icons.Rounded.WbSunny else Icons.Rounded.NightsStay
            WeatherCategory.PARTLY_CLOUDY -> Icons.Rounded.CloudQueue
            WeatherCategory.CLOUDY -> Icons.Rounded.Cloud
            WeatherCategory.FOG -> Icons.Rounded.Air
            WeatherCategory.DRIZZLE -> Icons.Rounded.Grain
            WeatherCategory.RAIN -> Icons.Rounded.WaterDrop
            WeatherCategory.SNOW -> Icons.Rounded.Grain
            WeatherCategory.THUNDERSTORM -> Icons.Rounded.Thunderstorm
        }

    val iconColor: Color
        get() = when (category) {
            WeatherCategory.CLEAR -> if (isDay) Color(0xFFFFB300) else Color(0xFFE0E0E0)
            WeatherCategory.PARTLY_CLOUDY -> if (isDay) Color(0xFFFFD54F) else Color(0xFFB0BEC5)
            WeatherCategory.CLOUDY -> Color(0xFF90A4AE)
            WeatherCategory.FOG -> Color(0xFFB0BEC5)
            WeatherCategory.DRIZZLE, WeatherCategory.RAIN -> Color(0xFF4FC3F7)
            WeatherCategory.SNOW -> Color(0xFFE1F5FE)
            WeatherCategory.THUNDERSTORM -> Color(0xFFFFCA28)
        }

    val backgroundGradient: List<Color>
        get() = if (isDay) {
            when (category) {
                WeatherCategory.CLEAR -> listOf(
                    Color(0xFF0277BD), // Deep sky blue
                    Color(0xFF039BE5),
                    Color(0xFF29B6F6)
                )
                WeatherCategory.PARTLY_CLOUDY -> listOf(
                    Color(0xFF1565C0),
                    Color(0xFF1E88E5),
                    Color(0xFF42A5F5)
                )
                WeatherCategory.CLOUDY -> listOf(
                    Color(0xFF37474F), // Slate cloudy
                    Color(0xFF455A64),
                    Color(0xFF607D8B)
                )
                WeatherCategory.FOG -> listOf(
                    Color(0xFF455A64),
                    Color(0xFF546E7A),
                    Color(0xFF78909C)
                )
                WeatherCategory.DRIZZLE, WeatherCategory.RAIN -> listOf(
                    Color(0xFF1A237E), // Deep rainy indigo
                    Color(0xFF283593),
                    Color(0xFF3949AB)
                )
                WeatherCategory.SNOW -> listOf(
                    Color(0xFF263238),
                    Color(0xFF37474F),
                    Color(0xFF546E7A)
                )
                WeatherCategory.THUNDERSTORM -> listOf(
                    Color(0xFF1A1A24), // Dark storm
                    Color(0xFF262338),
                    Color(0xFF372E54)
                )
            }
        } else {
            // Night themes
            when (category) {
                WeatherCategory.CLEAR -> listOf(
                    Color(0xFF060B19),
                    Color(0xFF0D1B2A),
                    Color(0xFF1B263B)
                )
                WeatherCategory.THUNDERSTORM -> listOf(
                    Color(0xFF0A0914),
                    Color(0xFF171328),
                    Color(0xFF241D3B)
                )
                else -> listOf(
                    Color(0xFF0E131F),
                    Color(0xFF1A2238),
                    Color(0xFF242F4D)
                )
            }
        }

    companion object {
        fun fromWmoCode(code: Int, isDay: Boolean = true): WeatherCondition {
            val (description, category) = when (code) {
                0 -> "Clear Sky" to WeatherCategory.CLEAR
                1 -> "Mainly Clear" to WeatherCategory.PARTLY_CLOUDY
                2 -> "Partly Cloudy" to WeatherCategory.PARTLY_CLOUDY
                3 -> "Overcast" to WeatherCategory.CLOUDY
                45 -> "Fog" to WeatherCategory.FOG
                48 -> "Freezing Fog" to WeatherCategory.FOG
                51 -> "Light Drizzle" to WeatherCategory.DRIZZLE
                53 -> "Moderate Drizzle" to WeatherCategory.DRIZZLE
                55 -> "Dense Drizzle" to WeatherCategory.DRIZZLE
                56, 57 -> "Freezing Drizzle" to WeatherCategory.DRIZZLE
                61 -> "Slight Rain" to WeatherCategory.RAIN
                63 -> "Moderate Rain" to WeatherCategory.RAIN
                65 -> "Heavy Rain" to WeatherCategory.RAIN
                66, 67 -> "Freezing Rain" to WeatherCategory.RAIN
                71 -> "Slight Snow" to WeatherCategory.SNOW
                73 -> "Moderate Snow" to WeatherCategory.SNOW
                75 -> "Heavy Snow" to WeatherCategory.SNOW
                77 -> "Snow Grains" to WeatherCategory.SNOW
                80 -> "Slight Rain Showers" to WeatherCategory.RAIN
                81 -> "Moderate Rain Showers" to WeatherCategory.RAIN
                82 -> "Violent Rain Showers" to WeatherCategory.RAIN
                85 -> "Slight Snow Showers" to WeatherCategory.SNOW
                86 -> "Heavy Snow Showers" to WeatherCategory.SNOW
                95 -> "Thunderstorm" to WeatherCategory.THUNDERSTORM
                96, 99 -> "Thunderstorm with Hail" to WeatherCategory.THUNDERSTORM
                else -> "Cloudy" to WeatherCategory.CLOUDY
            }
            return WeatherCondition(code, description, category, isDay)
        }
    }
}
