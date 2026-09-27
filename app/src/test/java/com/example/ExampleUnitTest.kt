package com.example

import com.example.data.model.CurrentWeather
import com.example.data.model.TemperatureUnit
import com.example.data.model.WeatherCategory
import com.example.data.model.WeatherCondition
import com.example.data.model.WeatherDateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun testWeatherConditionFromWmoCode() {
        val clear = WeatherCondition.fromWmoCode(0, isDay = true)
        assertEquals(WeatherCategory.CLEAR, clear.category)
        assertEquals("Clear Sky", clear.description)

        val rain = WeatherCondition.fromWmoCode(63, isDay = true)
        assertEquals(WeatherCategory.RAIN, rain.category)

        val thunder = WeatherCondition.fromWmoCode(95, isDay = false)
        assertEquals(WeatherCategory.THUNDERSTORM, thunder.category)
    }

    @Test
    fun testTemperatureConversion() {
        assertEquals("20°", TemperatureUnit.CELSIUS.toDisplay(20.0))
        assertEquals("68°", TemperatureUnit.FAHRENHEIT.toDisplay(20.0))
        assertEquals("0°", TemperatureUnit.CELSIUS.toDisplay(0.0))
        assertEquals("32°", TemperatureUnit.FAHRENHEIT.toDisplay(0.0))
    }

    @Test
    fun testDateUtils() {
        val hourFormatted = WeatherDateUtils.formatHour("2026-09-27T14:00")
        assertEquals("2 PM", hourFormatted)

        val midnightFormatted = WeatherDateUtils.formatHour("2026-09-27T00:00")
        assertEquals("12 AM", midnightFormatted)

        assertEquals("Today", WeatherDateUtils.formatDayName("2026-09-27", 0))
        assertEquals("Tomorrow", WeatherDateUtils.formatDayName("2026-09-28", 1))
    }

    @Test
    fun testWindCompassDirection() {
        val weather = CurrentWeather(
            temperatureC = 22.0,
            apparentTemperatureC = 23.0,
            relativeHumidity = 55,
            isDay = true,
            precipitationMm = 0.0,
            condition = WeatherCondition.fromWmoCode(0, true),
            cloudCover = 10,
            pressureHpa = 1013.25,
            windSpeedKmh = 15.0,
            windDirection = 180.0,
            uvIndex = 5.0,
            rawTime = "2026-09-27T12:00"
        )
        assertEquals("S", weather.windDirectionCompass)
        assertEquals("Moderate", weather.uvCategory)
    }
}

