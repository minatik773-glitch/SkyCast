package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.WeatherForecastData
import com.example.ui.components.CurrentWeatherHero
import com.example.ui.components.DailyForecastSection
import com.example.ui.components.HourlyForecastSection
import com.example.ui.components.LocationSearchSheet
import com.example.ui.components.SavedLocationsSheet
import com.example.ui.components.WeatherAtmosphereBackground
import com.example.ui.components.WeatherMetricsGrid
import com.example.ui.components.WeatherTopBar
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(
    viewModel: WeatherViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val weatherState by viewModel.weatherState.collectAsStateWithLifecycle()
    val currentLocation by viewModel.currentLocation.collectAsStateWithLifecycle()
    val savedLocations by viewModel.savedLocations.collectAsStateWithLifecycle()
    val tempUnit by viewModel.temperatureUnit.collectAsStateWithLifecycle()
    val speedUnit by viewModel.speedUnit.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val isSearching by viewModel.isSearching.collectAsStateWithLifecycle()
    val isSearchSheetOpen by viewModel.isSearchSheetOpen.collectAsStateWithLifecycle()
    val isLocationsSheetOpen by viewModel.isLocationsSheetOpen.collectAsStateWithLifecycle()

    val searchSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val locationsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Permission launcher for Location
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fineGranted || coarseGranted) {
            viewModel.requestGpsLocation(context)
            scope.launch {
                snackbarHostState.showSnackbar("Detecting your location...")
            }
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Location permission denied. You can search for your city instead.")
            }
        }
    }

    val onGpsClick: () -> Unit = {
        val fineCheck = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarseCheck = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        if (fineCheck == PackageManager.PERMISSION_GRANTED || coarseCheck == PackageManager.PERMISSION_GRANTED) {
            viewModel.requestGpsLocation(context)
            scope.launch {
                snackbarHostState.showSnackbar("Updating to your current location...")
            }
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    BackHandler(enabled = isSearchSheetOpen || isLocationsSheetOpen) {
        if (isSearchSheetOpen) viewModel.closeSearchSheet()
        if (isLocationsSheetOpen) viewModel.closeLocationsSheet()
    }

    val currentCondition = when (val state = weatherState) {
        is WeatherUiState.Success -> state.data.current.condition
        is WeatherUiState.Loading -> state.cachedData?.current?.condition
        is WeatherUiState.Error -> state.cachedData?.current?.condition
    }

    WeatherAtmosphereBackground(
        condition = currentCondition,
        modifier = modifier.fillMaxSize()
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                WeatherTopBar(
                    currentLocation = currentLocation,
                    savedLocationsCount = savedLocations.size,
                    tempUnit = tempUnit,
                    isRefreshing = isRefreshing,
                    onMenuClick = { viewModel.openLocationsSheet() },
                    onSearchClick = { viewModel.openSearchSheet() },
                    onGpsClick = onGpsClick,
                    onUnitToggle = { viewModel.toggleTemperatureUnit() },
                    onRefreshClick = { viewModel.refreshWeather() }
                )
            }
        ) { innerPadding ->
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = { viewModel.refreshWeather() },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (val state = weatherState) {
                    is WeatherUiState.Loading -> {
                        if (state.cachedData != null) {
                            WeatherContent(
                                data = state.cachedData,
                                tempUnit = tempUnit,
                                speedUnit = speedUnit
                            )
                        } else {
                            LoadingState(city = currentLocation?.name ?: "Forecast")
                        }
                    }

                    is WeatherUiState.Success -> {
                        WeatherContent(
                            data = state.data,
                            tempUnit = tempUnit,
                            speedUnit = speedUnit
                        )
                    }

                    is WeatherUiState.Error -> {
                        if (state.cachedData != null) {
                            WeatherContent(
                                data = state.cachedData,
                                tempUnit = tempUnit,
                                speedUnit = speedUnit
                            )
                        } else {
                            ErrorState(
                                message = state.message,
                                onRetry = { viewModel.refreshWeather() }
                            )
                        }
                    }
                }
            }
        }

        // Search Bottom Sheet
        if (isSearchSheetOpen) {
            LocationSearchSheet(
                sheetState = searchSheetState,
                query = searchQuery,
                searchResults = searchResults,
                isSearching = isSearching,
                onQueryChange = { viewModel.onSearchQueryChanged(it) },
                onSelectLocation = { viewModel.saveAndSelectLocation(it) },
                onDismiss = { viewModel.closeSearchSheet() }
            )
        }

        // Saved Locations Bottom Sheet
        if (isLocationsSheetOpen) {
            SavedLocationsSheet(
                sheetState = locationsSheetState,
                locations = savedLocations,
                selectedLocationId = currentLocation?.id ?: 0L,
                tempUnit = tempUnit,
                onSelectLocation = { viewModel.selectLocation(it) },
                onDeleteLocation = { viewModel.deleteLocation(it) },
                onAddNewLocationClick = {
                    viewModel.closeLocationsSheet()
                    viewModel.openSearchSheet()
                },
                onDismiss = { viewModel.closeLocationsSheet() }
            )
        }
    }
}

@Composable
private fun WeatherContent(
    data: WeatherForecastData,
    tempUnit: com.example.data.model.TemperatureUnit,
    speedUnit: com.example.data.model.SpeedUnit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // Hero Section
        item {
            CurrentWeatherHero(
                current = data.current,
                highTempC = data.highTempC,
                lowTempC = data.lowTempC,
                tempUnit = tempUnit
            )
        }

        // Hourly Forecast
        item {
            HourlyForecastSection(
                hourlyList = data.hourly,
                tempUnit = tempUnit,
                speedUnit = speedUnit
            )
        }

        // 7-Day Forecast
        item {
            DailyForecastSection(
                dailyList = data.daily,
                tempUnit = tempUnit
            )
        }

        // Conditions & Metrics Grid
        item {
            WeatherMetricsGrid(
                current = data.current,
                todayDaily = data.daily.firstOrNull(),
                speedUnit = speedUnit
            )
        }
    }
}

@Composable
private fun LoadingState(city: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(
                color = Color(0xFF00E5FF),
                strokeWidth = 3.dp,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Loading weather for $city...",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White.copy(alpha = 0.12f))
                .padding(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color(0x33FF5252)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CloudOff,
                    contentDescription = null,
                    tint = Color(0xFFFF5252),
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Weather Unavailable",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = message,
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF00E5FF),
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Try Again",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
