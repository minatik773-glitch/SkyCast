package com.example.data.model

import com.example.data.local.LocationEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class TemperatureUnit(val symbol: String) {
    CELSIUS("°C"),
    FAHRENHEIT("°F");

    fun toDisplay(celsius: Double): String {
        return when (this) {
            CELSIUS -> "${Math.round(celsius)}°"
            FAHRENHEIT -> "${Math.round(celsius * 9 / 5 + 32)}°"
        }
    }

    fun toDisplayWithUnit(celsius: Double): String {
        return when (this) {
            CELSIUS -> "${Math.round(celsius)}°C"
            FAHRENHEIT -> "${Math.round(celsius * 9 / 5 + 32)}°F"
        }
    }
}

enum class SpeedUnit(val label: String) {
    KMH("km/h"),
    MPH("mph");

    fun toDisplay(kmh: Double): String {
        return when (this) {
            KMH -> "${Math.round(kmh)} km/h"
            MPH -> "${Math.round(kmh * 0.621371)} mph"
        }
    }
}

data class CurrentWeather(
    val temperatureC: Double,
    val apparentTemperatureC: Double,
    val relativeHumidity: Int,
    val isDay: Boolean,
    val precipitationMm: Double,
    val condition: WeatherCondition,
    val cloudCover: Int,
    val pressureHpa: Double,
    val windSpeedKmh: Double,
    val windDirection: Double,
    val uvIndex: Double,
    val rawTime: String
) {
    val uvCategory: String
        get() = when {
            uvIndex < 3.0 -> "Low"
            uvIndex < 6.0 -> "Moderate"
            uvIndex < 8.0 -> "High"
            uvIndex < 11.0 -> "Very High"
            else -> "Extreme"
        }

    val windDirectionCompass: String
        get() {
            val directions = arrayOf("N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE", "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW")
            val index = Math.round((windDirection % 360) / 22.5).toInt() % 16
            return directions[index]
        }
}

data class HourlyForecast(
    val rawTime: String,
    val hourLabel: String,
    val temperatureC: Double,
    val precipitationProbability: Int,
    val condition: WeatherCondition,
    val windSpeedKmh: Double
)

data class DailyForecast(
    val rawDate: String,
    val dayName: String,
    val condition: WeatherCondition,
    val tempMaxC: Double,
    val tempMinC: Double,
    val sunrise: String,
    val sunset: String,
    val uvIndexMax: Double,
    val precipitationSumMm: Double,
    val precipitationProbabilityMax: Int,
    val windSpeedMaxKmh: Double
)

data class WeatherForecastData(
    val location: LocationEntity,
    val current: CurrentWeather,
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>,
    val highTempC: Double,
    val lowTempC: Double,
    val lastUpdated: Long = System.currentTimeMillis()
)

object WeatherDateUtils {
    fun formatHour(isoString: String): String {
        return try {
            // ISO format e.g. 2026-09-27T14:00
            val parts = isoString.split("T")
            if (parts.size >= 2) {
                val timePart = parts[1]
                val hourMinutes = timePart.split(":")
                val hour = hourMinutes[0].toIntOrNull() ?: return timePart
                when {
                    hour == 0 -> "12 AM"
                    hour < 12 -> "$hour AM"
                    hour == 12 -> "12 PM"
                    else -> "${hour - 12} PM"
                }
            } else {
                isoString
            }
        } catch (e: Exception) {
            isoString
        }
    }

    fun formatDayName(dateString: String, index: Int): String {
        if (index == 0) return "Today"
        if (index == 1) return "Tomorrow"
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = parser.parse(dateString) ?: return dateString
            val formatter = SimpleDateFormat("EEE", Locale.getDefault())
            formatter.format(date)
        } catch (e: Exception) {
            dateString
        }
    }

    fun formatTimeOnly(isoString: String): String {
        return try {
            val parts = isoString.split("T")
            if (parts.size >= 2) {
                val timePart = parts[1].take(5) // "07:15"
                timePart
            } else {
                isoString
            }
        } catch (e: Exception) {
            isoString
        }
    }
}
