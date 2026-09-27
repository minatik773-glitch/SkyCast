package com.example.ui

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.location.Geocoder
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.LocationEntity
import com.example.data.model.SpeedUnit
import com.example.data.model.TemperatureUnit
import com.example.data.model.WeatherForecastData
import com.example.data.repository.WeatherRepository
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale

sealed interface WeatherUiState {
    data class Loading(val cachedData: WeatherForecastData? = null) : WeatherUiState
    data class Success(val data: WeatherForecastData) : WeatherUiState
    data class Error(val message: String, val cachedData: WeatherForecastData? = null) : WeatherUiState
}

class WeatherViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = WeatherRepository.getInstance(application)

    val savedLocations: StateFlow<List<LocationEntity>> = repository.savedLocations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _weatherState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading())
    val weatherState: StateFlow<WeatherUiState> = _weatherState.asStateFlow()

    private val _currentLocation = MutableStateFlow<LocationEntity?>(null)
    val currentLocation: StateFlow<LocationEntity?> = _currentLocation.asStateFlow()

    private val _temperatureUnit = MutableStateFlow(TemperatureUnit.CELSIUS)
    val temperatureUnit: StateFlow<TemperatureUnit> = _temperatureUnit.asStateFlow()

    private val _speedUnit = MutableStateFlow(SpeedUnit.KMH)
    val speedUnit: StateFlow<SpeedUnit> = _speedUnit.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<LocationEntity>>(emptyList())
    val searchResults: StateFlow<List<LocationEntity>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _isSearchSheetOpen = MutableStateFlow(false)
    val isSearchSheetOpen: StateFlow<Boolean> = _isSearchSheetOpen.asStateFlow()

    private val _isLocationsSheetOpen = MutableStateFlow(false)
    val isLocationsSheetOpen: StateFlow<Boolean> = _isLocationsSheetOpen.asStateFlow()

    private var searchJob: Job? = null
    private var weatherFetchJob: Job? = null

    init {
        viewModelScope.launch {
            repository.initializeDefaultLocationsIfNeeded()
            repository.selectedLocationFlow.collect { selected ->
                if (selected != null) {
                    _currentLocation.value = selected
                    loadWeatherForLocation(selected)
                } else {
                    val first = repository.getSelectedLocation()
                    if (first != null) {
                        _currentLocation.value = first
                        loadWeatherForLocation(first)
                    }
                }
            }
        }
    }

    fun loadWeatherForLocation(location: LocationEntity, isRefresh: Boolean = false) {
        weatherFetchJob?.cancel()
        weatherFetchJob = viewModelScope.launch {
            if (isRefresh) {
                _isRefreshing.value = true
            } else {
                val currentData = (_weatherState.value as? WeatherUiState.Success)?.data
                _weatherState.value = WeatherUiState.Loading(cachedData = currentData)
            }

            val result = repository.fetchWeatherForecast(location)
            result.onSuccess { data ->
                _weatherState.value = WeatherUiState.Success(data)
                _isRefreshing.value = false
            }.onFailure { error ->
                val fallbackData = (_weatherState.value as? WeatherUiState.Loading)?.cachedData
                _weatherState.value = WeatherUiState.Error(
                    message = error.localizedMessage ?: "Unable to fetch weather data. Check your internet connection.",
                    cachedData = fallbackData
                )
                _isRefreshing.value = false
            }
        }
    }

    fun refreshWeather() {
        val current = _currentLocation.value ?: return
        loadWeatherForLocation(current, isRefresh = true)
    }

    fun selectLocation(location: LocationEntity) {
        viewModelScope.launch {
            repository.selectLocation(location.id)
            _currentLocation.value = location
            loadWeatherForLocation(location)
            _isLocationsSheetOpen.value = false
            _isSearchSheetOpen.value = false
        }
    }

    fun saveAndSelectLocation(location: LocationEntity) {
        viewModelScope.launch {
            val id = repository.saveLocation(location)
            val updated = location.copy(id = id, isSelected = true)
            _currentLocation.value = updated
            loadWeatherForLocation(updated)
            _isSearchSheetOpen.value = false
            _searchQuery.value = ""
            _searchResults.value = emptyList()
        }
    }

    fun deleteLocation(id: Long) {
        viewModelScope.launch {
            repository.deleteLocation(id)
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        if (query.trim().length < 2) {
            _searchResults.value = emptyList()
            _isSearching.value = false
            return
        }

        searchJob = viewModelScope.launch {
            _isSearching.value = true
            delay(300) // Debounce
            val result = repository.searchLocations(query)
            result.onSuccess { list ->
                _searchResults.value = list
            }.onFailure {
                _searchResults.value = emptyList()
            }
            _isSearching.value = false
        }
    }

    fun openSearchSheet() {
        _isSearchSheetOpen.value = true
    }

    fun closeSearchSheet() {
        _isSearchSheetOpen.value = false
        _searchQuery.value = ""
        _searchResults.value = emptyList()
    }

    fun openLocationsSheet() {
        _isLocationsSheetOpen.value = true
    }

    fun closeLocationsSheet() {
        _isLocationsSheetOpen.value = false
    }

    fun toggleTemperatureUnit() {
        _temperatureUnit.value = if (_temperatureUnit.value == TemperatureUnit.CELSIUS) {
            TemperatureUnit.FAHRENHEIT
        } else {
            TemperatureUnit.CELSIUS
        }
    }

    fun toggleSpeedUnit() {
        _speedUnit.value = if (_speedUnit.value == SpeedUnit.KMH) {
            SpeedUnit.MPH
        } else {
            SpeedUnit.KMH
        }
    }

    @SuppressLint("MissingPermission")
    fun requestGpsLocation(context: Context) {
        viewModelScope.launch {
            try {
                val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
                fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                    if (location != null) {
                        viewModelScope.launch {
                            var cityName = "Current Location"
                            var admin = ""
                            var country = ""
                            try {
                                val geocoder = Geocoder(context, Locale.getDefault())
                                val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                                if (!addresses.isNullOrEmpty()) {
                                    val address = addresses[0]
                                    cityName = address.locality ?: address.subAdminArea ?: "Current Location"
                                    admin = address.adminArea ?: ""
                                    country = address.countryName ?: ""
                                }
                            } catch (e: Exception) {
                                // Keep fallback
                            }

                            val gpsEntity = repository.addOrUpdateGpsLocation(
                                cityName = cityName,
                                region = admin,
                                country = country,
                                latitude = location.latitude,
                                longitude = location.longitude
                            )
                            _currentLocation.value = gpsEntity
                            loadWeatherForLocation(gpsEntity)
                        }
                    }
                }
            } catch (e: Exception) {
                // Ignore or log
            }
        }
    }
}
