package com.example.data.repository

import android.content.Context
import com.example.data.local.LocationDao
import com.example.data.local.LocationEntity
import com.example.data.local.WeatherDatabase
import com.example.data.model.CurrentWeather
import com.example.data.model.DailyForecast
import com.example.data.model.HourlyForecast
import com.example.data.model.WeatherCondition
import com.example.data.model.WeatherDateUtils
import com.example.data.model.WeatherForecastData
import com.example.data.remote.ApiClient
import com.example.data.remote.OpenMeteoGeocodingService
import com.example.data.remote.OpenMeteoWeatherService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.Calendar

class WeatherRepository(
    private val locationDao: LocationDao,
    private val weatherService: OpenMeteoWeatherService = ApiClient.weatherService,
    private val geocodingService: OpenMeteoGeocodingService = ApiClient.geocodingService
) {

    val savedLocations: Flow<List<LocationEntity>> = locationDao.getAllLocations()
    val selectedLocationFlow: Flow<LocationEntity?> = locationDao.getSelectedLocationFlow()

    suspend fun initializeDefaultLocationsIfNeeded() = withContext(Dispatchers.IO) {
        val count = locationDao.getCount()
        if (count == 0) {
            val defaults = listOf(
                LocationEntity(
                    name = "New York",
                    region = "New York",
                    country = "United States",
                    countryCode = "US",
                    latitude = 40.7128,
                    longitude = -74.0060,
                    timezone = "America/New_York",
                    isSelected = true
                ),
                LocationEntity(
                    name = "London",
                    region = "England",
                    country = "United Kingdom",
                    countryCode = "GB",
                    latitude = 51.5074,
                    longitude = -0.1278,
                    timezone = "Europe/London"
                ),
                LocationEntity(
                    name = "Tokyo",
                    region = "Tokyo",
                    country = "Japan",
                    countryCode = "JP",
                    latitude = 35.6762,
                    longitude = 139.6503,
                    timezone = "Asia/Tokyo"
                ),
                LocationEntity(
                    name = "Paris",
                    region = "Île-de-France",
                    country = "France",
                    countryCode = "FR",
                    latitude = 48.8566,
                    longitude = 2.3522,
                    timezone = "Europe/Paris"
                ),
                LocationEntity(
                    name = "San Francisco",
                    region = "California",
                    country = "United States",
                    countryCode = "US",
                    latitude = 37.7749,
                    longitude = -122.4194,
                    timezone = "America/Los_Angeles"
                )
            )
            for (loc in defaults) {
                locationDao.insertLocation(loc)
            }
        }
    }

    suspend fun getSelectedLocation(): LocationEntity? = withContext(Dispatchers.IO) {
        locationDao.getSelectedLocation()
    }

    suspend fun selectLocation(id: Long) = withContext(Dispatchers.IO) {
        locationDao.clearSelection()
        locationDao.setSelected(id)
    }

    suspend fun saveLocation(location: LocationEntity): Long = withContext(Dispatchers.IO) {
        val existing = locationDao.findByCoordinates(location.latitude, location.longitude)
        if (existing != null) {
            selectLocation(existing.id)
            existing.id
        } else {
            locationDao.clearSelection()
            val insertedId = locationDao.insertLocation(location.copy(isSelected = true))
            insertedId
        }
    }

    suspend fun deleteLocation(id: Long) = withContext(Dispatchers.IO) {
        locationDao.deleteById(id)
        val selected = locationDao.getSelectedLocation()
        if (selected == null) {
            // Select first remaining
            val remaining = locationDao.getAllLocations()
            // If none, initialize defaults
        }
    }

    suspend fun addOrUpdateGpsLocation(
        cityName: String,
        region: String,
        country: String,
        latitude: Double,
        longitude: Double
    ): LocationEntity = withContext(Dispatchers.IO) {
        val all = locationDao.getAllLocations()
        // Check if there is an existing GPS location
        val existingGps = locationDao.findByCoordinates(latitude, longitude)
        val target = if (existingGps != null) {
            existingGps.copy(
                name = cityName,
                region = region,
                country = country,
                isCurrentGps = true,
                isSelected = true
            )
        } else {
            LocationEntity(
                name = cityName,
                region = region,
                country = country,
                latitude = latitude,
                longitude = longitude,
                isCurrentGps = true,
                isSelected = true
            )
        }
        locationDao.clearSelection()
        val id = locationDao.insertLocation(target)
        target.copy(id = id)
    }

    suspend fun searchLocations(query: String): Result<List<LocationEntity>> = withContext(Dispatchers.IO) {
        try {
            if (query.trim().length < 2) {
                return@withContext Result.success(emptyList())
            }
            val response = geocodingService.searchLocations(query.trim())
            val results = response.results?.map { dto ->
                LocationEntity(
                    id = dto.id ?: 0,
                    name = dto.name,
                    region = dto.admin1 ?: "",
                    country = dto.country ?: "",
                    countryCode = dto.countryCode ?: "",
                    latitude = dto.latitude,
                    longitude = dto.longitude,
                    timezone = dto.timezone ?: "auto"
                )
            } ?: emptyList()
            Result.success(results)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchWeatherForecast(location: LocationEntity): Result<WeatherForecastData> =
        withContext(Dispatchers.IO) {
            try {
                val response = weatherService.getForecast(
                    latitude = location.latitude,
                    longitude = location.longitude
                )

                val currentDto = response.current
                    ?: return@withContext Result.failure(IllegalStateException("No current weather data"))

                val isDay = (currentDto.isDay ?: 1) == 1
                val condition = WeatherCondition.fromWmoCode(currentDto.weatherCode ?: 0, isDay)

                val currentWeather = CurrentWeather(
                    temperatureC = currentDto.temperature2m ?: 20.0,
                    apparentTemperatureC = currentDto.apparentTemperature ?: (currentDto.temperature2m ?: 20.0),
                    relativeHumidity = currentDto.relativeHumidity2m ?: 50,
                    isDay = isDay,
                    precipitationMm = currentDto.precipitation ?: 0.0,
                    condition = condition,
                    cloudCover = currentDto.cloudCover ?: 0,
                    pressureHpa = currentDto.pressureMsl ?: 1013.25,
                    windSpeedKmh = currentDto.windSpeed10m ?: 5.0,
                    windDirection = currentDto.windDirection10m ?: 0.0,
                    uvIndex = currentDto.uvIndex ?: 0.0,
                    rawTime = currentDto.time ?: ""
                )

                // Process Hourly (find current hour index and take next 24 hours)
                val hourlyList = mutableListOf<HourlyForecast>()
                val hourlyDto = response.hourly
                if (hourlyDto?.time != null) {
                    val count = hourlyDto.time.size
                    // Find start index matching current hour or start from 0
                    val currentHourPrefix = currentDto.time?.take(13) // "2026-09-27T14"
                    var startIndex = 0
                    if (currentHourPrefix != null) {
                        val foundIndex = hourlyDto.time.indexOfFirst { it.startsWith(currentHourPrefix) }
                        if (foundIndex != -1) startIndex = foundIndex
                    }

                    val endIndex = minOf(startIndex + 24, count)
                    for (i in startIndex until endIndex) {
                        val timeStr = hourlyDto.time[i]
                        val temp = hourlyDto.temperature2m?.getOrNull(i) ?: 20.0
                        val prob = hourlyDto.precipitationProbability?.getOrNull(i) ?: 0
                        val code = hourlyDto.weatherCode?.getOrNull(i) ?: 0
                        val wind = hourlyDto.windSpeed10m?.getOrNull(i) ?: 0.0

                        // Determine if hourly is daytime
                        val hourVal = timeStr.substringAfter("T").take(2).toIntOrNull() ?: 12
                        val hourIsDay = hourVal in 6..20

                        hourlyList.add(
                            HourlyForecast(
                                rawTime = timeStr,
                                hourLabel = if (i == startIndex) "Now" else WeatherDateUtils.formatHour(timeStr),
                                temperatureC = temp,
                                precipitationProbability = prob,
                                condition = WeatherCondition.fromWmoCode(code, hourIsDay),
                                windSpeedKmh = wind
                            )
                        )
                    }
                }

                // Process Daily (up to 7 days)
                val dailyList = mutableListOf<DailyForecast>()
                val dailyDto = response.daily
                var highTemp = currentDto.temperature2m ?: 20.0
                var lowTemp = currentDto.temperature2m ?: 20.0

                if (dailyDto?.time != null) {
                    val daysCount = dailyDto.time.size
                    for (i in 0 until minOf(daysCount, 7)) {
                        val dateStr = dailyDto.time[i]
                        val code = dailyDto.weatherCode?.getOrNull(i) ?: 0
                        val maxT = dailyDto.temperature2mMax?.getOrNull(i) ?: 20.0
                        val minT = dailyDto.temperature2mMin?.getOrNull(i) ?: 15.0
                        val sunrise = dailyDto.sunrise?.getOrNull(i) ?: ""
                        val sunset = dailyDto.sunset?.getOrNull(i) ?: ""
                        val uvMax = dailyDto.uvIndexMax?.getOrNull(i) ?: 0.0
                        val precipSum = dailyDto.precipitationSum?.getOrNull(i) ?: 0.0
                        val precipProb = dailyDto.precipitationProbabilityMax?.getOrNull(i) ?: 0
                        val windMax = dailyDto.windSpeed10mMax?.getOrNull(i) ?: 0.0

                        if (i == 0) {
                            highTemp = maxT
                            lowTemp = minT
                        }

                        dailyList.add(
                            DailyForecast(
                                rawDate = dateStr,
                                dayName = WeatherDateUtils.formatDayName(dateStr, i),
                                condition = WeatherCondition.fromWmoCode(code, true),
                                tempMaxC = maxT,
                                tempMinC = minT,
                                sunrise = WeatherDateUtils.formatTimeOnly(sunrise),
                                sunset = WeatherDateUtils.formatTimeOnly(sunset),
                                uvIndexMax = uvMax,
                                precipitationSumMm = precipSum,
                                precipitationProbabilityMax = precipProb,
                                windSpeedMaxKmh = windMax
                            )
                        )
                    }
                }

                // Update cache in database
                if (location.id != 0L) {
                    locationDao.updateLocation(
                        location.copy(
                            cachedTemp = currentDto.temperature2m,
                            cachedConditionCode = currentDto.weatherCode,
                            cachedConditionText = condition.description,
                            cachedHigh = highTemp,
                            cachedLow = lowTemp,
                            lastUpdated = System.currentTimeMillis()
                        )
                    )
                }

                Result.success(
                    WeatherForecastData(
                        location = location,
                        current = currentWeather,
                        hourly = hourlyList,
                        daily = dailyList,
                        highTempC = highTemp,
                        lowTempC = lowTemp
                    )
                )
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    companion object {
        @Volatile
        private var INSTANCE: WeatherRepository? = null

        fun getInstance(context: Context): WeatherRepository {
            return INSTANCE ?: synchronized(this) {
                val db = WeatherDatabase.getInstance(context)
                val repo = WeatherRepository(db.locationDao())
                INSTANCE = repo
                repo
            }
        }
    }
}
