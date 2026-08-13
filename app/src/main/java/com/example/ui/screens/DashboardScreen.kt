package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.ClimateRepository
import com.example.data.online.LiveDailyForecast
import com.example.data.online.LiveWeatherDetail
import com.example.data.online.OnlineWeatherRepository
import com.example.models.ClimateIndicator
import com.example.models.MetricSummary
import com.example.ui.components.ChartSeries
import com.example.ui.components.DataTable
import com.example.ui.components.FilterBar
import com.example.ui.components.InteractiveLineChart
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import java.util.Locale

enum class DashboardViewMode {
    LIVE_FORECAST,
    MULTI_YEAR_TRENDS
}

@Composable
fun DashboardScreen(
    repository: ClimateRepository,
    initialCountry: String = "Global"
) {
    val onlineWeatherRepository = remember { OnlineWeatherRepository() }
    val allWorldCountries = remember { onlineWeatherRepository.getAllCountryNames() }
    val availableHistoricalCountries = repository.getAvailableCountries()

    var selectedCountry by remember { mutableStateOf(initialCountry) }
    var selectedIndicator by remember { mutableStateOf(ClimateIndicator.TEMPERATURE) }
    var startYear by remember { mutableStateOf(2014) }
    var endYear by remember { mutableStateOf(2023) }

    var viewMode by remember { mutableStateOf(DashboardViewMode.LIVE_FORECAST) }

    var liveWeather by remember { mutableStateOf<LiveWeatherDetail?>(null) }
    var isWeatherLoading by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    // Fetch live weather & forecast whenever country changes or on initial load
    LaunchedEffect(selectedCountry) {
        isWeatherLoading = true
        liveWeather = onlineWeatherRepository.fetchLiveWeather(selectedCountry)
        isWeatherLoading = false
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Dashboard Title & Overview
        Text(
            text = "Climate Data Dashboard",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        )
        Text(
            text = "Real-time live satellite weather data & 7-day forecasts for every country, state, and city in the world.",
            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // View Mode Selector (Live Real-time vs Historical Multi-Year)
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier.fillMaxWidth()
        ) {
            SegmentedButton(
                selected = viewMode == DashboardViewMode.LIVE_FORECAST,
                onClick = { viewMode = DashboardViewMode.LIVE_FORECAST },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
            ) {
                Text(
                    text = "🟢 Live Satellite Data",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
            SegmentedButton(
                selected = viewMode == DashboardViewMode.MULTI_YEAR_TRENDS,
                onClick = { viewMode = DashboardViewMode.MULTI_YEAR_TRENDS },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
            ) {
                Text(
                    text = "📈 Multi-Year Trends",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (viewMode == DashboardViewMode.LIVE_FORECAST) {
            // Live Real-Time & 7-Day Forecast Section (With All-Country & City Support)
            LiveDashboardSection(
                selectedCountry = selectedCountry,
                allCountries = allWorldCountries,
                onLocationSelected = { selectedCountry = it },
                liveWeather = liveWeather,
                isLoading = isWeatherLoading,
                onRefresh = {
                    coroutineScope.launch {
                        isWeatherLoading = true
                        liveWeather = onlineWeatherRepository.fetchLiveWeather(selectedCountry)
                        isWeatherLoading = false
                    }
                }
            )
        } else {
            // Multi-Year Historical Climate Analysis Section
            HistoricalDashboardSection(
                repository = repository,
                availableCountries = availableHistoricalCountries,
                selectedCountry = selectedCountry,
                onCountrySelected = { selectedCountry = it },
                selectedIndicator = selectedIndicator,
                onIndicatorSelected = { selectedIndicator = it },
                startYear = startYear,
                endYear = endYear,
                onYearRangeChanged = { s, e ->
                    startYear = s
                    endYear = e
                }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveDashboardSection(
    selectedCountry: String,
    allCountries: List<String>,
    onLocationSelected: (String) -> Unit,
    liveWeather: LiveWeatherDetail?,
    isLoading: Boolean,
    onRefresh: () -> Unit
) {
    var showCountryDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    val popularCountries = listOf(
        "India", "United States", "China", "Germany", "Brazil",
        "Kenya", "Japan", "United Kingdom", "Australia", "France",
        "Canada", "United Arab Emirates", "Indonesia", "Egypt", "Russia"
    )

    // Country Search Dialog Modal
    if (showCountryDialog) {
        CountrySelectionDialog(
            allCountries = allCountries,
            currentSelection = selectedCountry,
            onSelect = { country ->
                onLocationSelected(country)
                showCountryDialog = false
            },
            onDismiss = { showCountryDialog = false }
        )
    }

    // Live Sync Status Header & Country Selector
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Status row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(
                                color = if (liveWeather?.isOnline == true) Color(0xFF2E7D32) else Color(0xFFE65100),
                                shape = CircleShape
                            )
                    )
                    Text(
                        text = if (liveWeather?.isOnline == true) "ONLINE SATELLITE FEED (WORLDWIDE)" else "OFFLINE CACHE",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (liveWeather?.isOnline == true) Color(0xFF2E7D32) else Color(0xFFE65100),
                            fontSize = 11.sp
                        )
                    )
                }

                IconButton(
                    onClick = onRefresh,
                    enabled = !isLoading,
                    modifier = Modifier.size(32.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh live climate feed",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Search Bar for Any City, State, or Country
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = "Search any City, State, or Country (e.g. Mumbai, Texas, Tokyo)...",
                        fontSize = 12.sp
                    )
                },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Search location", tint = MaterialTheme.colorScheme.primary)
                },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                            }
                        }
                        Button(
                            onClick = {
                                if (searchQuery.isNotBlank()) {
                                    onLocationSelected(searchQuery.trim())
                                    focusManager.clearFocus()
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .height(32.dp)
                                .padding(end = 4.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Go", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    if (searchQuery.isNotBlank()) {
                        onLocationSelected(searchQuery.trim())
                        focusManager.clearFocus()
                    }
                }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Active Country Display & "All Countries" Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Public,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Selected: $selectedCountry",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                FilledTonalButton(
                    onClick = { showCountryDialog = true },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text("🌍 All Countries (195+)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Quick Pick Country Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCountry == "Global",
                        onClick = { onLocationSelected("Global") },
                        label = { Text("🌐 Global", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        shape = RoundedCornerShape(12.dp)
                    )
                }
                items(popularCountries) { c ->
                    FilterChip(
                        selected = selectedCountry.equals(c, ignoreCase = true),
                        onClick = { onLocationSelected(c) },
                        label = { Text(c, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Last sync: ${liveWeather?.lastUpdatedText ?: "Updating..."}",
                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
            )
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Real-Time Satellite Metrics Overview (6 Grid Cards)
    Text(
        text = "Current Satellite Weather & Conditions",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
    )
    Spacer(modifier = Modifier.height(8.dp))

    val weather = liveWeather

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        LiveMetricBox(
            modifier = Modifier.weight(1f),
            label = "Surface Temp",
            value = weather?.let { String.format(Locale.US, "%.1f °C", it.temperature) } ?: "--",
            subtitle = weather?.let { "Feels like ${String.format(Locale.US, "%.1f °C", it.apparentTemperature)}" } ?: "Real-time 2m",
            icon = Icons.Default.Thermostat,
            iconTint = Color(0xFFE65100)
        )
        LiveMetricBox(
            modifier = Modifier.weight(1f),
            label = "Precipitation",
            value = weather?.let { String.format(Locale.US, "%.1f mm", it.precipitationMm) } ?: "--",
            subtitle = weather?.weatherDescription ?: "Satellite Radar",
            icon = Icons.Default.WaterDrop,
            iconTint = Color(0xFF0288D1)
        )
    }

    Spacer(modifier = Modifier.height(10.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        LiveMetricBox(
            modifier = Modifier.weight(1f),
            label = "Relative Humidity",
            value = weather?.let { String.format(Locale.US, "%.0f %%", it.humidity) } ?: "--",
            subtitle = "Atmospheric moisture",
            icon = Icons.Default.WaterDrop,
            iconTint = Color(0xFF00897B)
        )
        LiveMetricBox(
            modifier = Modifier.weight(1f),
            label = "Wind Velocity",
            value = weather?.let { String.format(Locale.US, "%.1f km/h", it.windSpeed) } ?: "--",
            subtitle = "10m surface winds",
            icon = Icons.Default.Air,
            iconTint = Color(0xFF5E35B1)
        )
    }

    Spacer(modifier = Modifier.height(10.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        LiveMetricBox(
            modifier = Modifier.weight(1f),
            label = "Barometric Pressure",
            value = weather?.let { String.format(Locale.US, "%.1f hPa", it.surfacePressure) } ?: "--",
            subtitle = "Sea-level normalized",
            icon = Icons.Default.Compress,
            iconTint = Color(0xFF455A64)
        )
        LiveMetricBox(
            modifier = Modifier.weight(1f),
            label = "UV Radiation Index",
            value = weather?.let { String.format(Locale.US, "%.1f", it.uvIndex) } ?: "--",
            subtitle = if ((weather?.uvIndex ?: 0.0) >= 6.0) "High UV (Wear Sunscreen)" else "Moderate / Safe",
            icon = Icons.Default.WbSunny,
            iconTint = Color(0xFFF57F17)
        )
    }

    // Heavy Rain & Extreme Weather Alerts Card
    if (weather != null) {
        Spacer(modifier = Modifier.height(16.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (weather.isHeavyRainAlert) Color(0xFFFFEBEE) else if (weather.precipitationMm > 0.0) Color(0xFFE1F5FE) else Color(0xFFE8F5E9)
            )
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (weather.isHeavyRainAlert) Icons.Default.Warning else Icons.Default.WaterDrop,
                    contentDescription = null,
                    tint = if (weather.isHeavyRainAlert) Color(0xFFC62828) else if (weather.precipitationMm > 0.0) Color(0xFF0288D1) else Color(0xFF2E7D32),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = if (weather.isHeavyRainAlert) "HEAVY PRECIPITATION ALERT" else "REGIONAL WEATHER STATUS",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = if (weather.isHeavyRainAlert) Color(0xFFC62828) else if (weather.precipitationMm > 0.0) Color(0xFF0288D1) else Color(0xFF2E7D32)
                        )
                    )
                    Text(
                        text = weather.rainAlertDetail,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Medium,
                            color = if (weather.isHeavyRainAlert) Color(0xFFB71C1C) else MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(20.dp))

    // 7-Day Weather & Climate Forecast Section
    Text(
        text = "7-Day Climate & Weather Forecast ($selectedCountry)",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
    )
    Text(
        text = "Temperature trajectories and daily precipitation probabilities from satellite models.",
        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
    )

    Spacer(modifier = Modifier.height(12.dp))

    val dailyForecasts = weather?.dailyForecasts ?: emptyList()

    if (dailyForecasts.isNotEmpty()) {
        // Line Chart for 7-Day Max & Min Temperatures
        val maxSeries = ChartSeries(
            name = "Max Temp (°C)",
            color = Color(0xFFE65100),
            dataPoints = dailyForecasts.mapIndexed { idx, it -> Pair(idx + 1, it.tempMax) }
        )
        val minSeries = ChartSeries(
            name = "Min Temp (°C)",
            color = Color(0xFF0288D1),
            dataPoints = dailyForecasts.mapIndexed { idx, it -> Pair(idx + 1, it.tempMin) }
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                InteractiveLineChart(
                    title = "7-Day Temperature Trend ($selectedCountry)",
                    seriesList = listOf(maxSeries, minSeries),
                    unit = "°C"
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 7-Day Forecast Data Table
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Detailed 7-Day Forecast Breakdown",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(10.dp))

                DataTable(
                    headers = listOf("Day", "Max / Min", "Rain", "Rain Prob"),
                    rows = dailyForecasts.map { d ->
                        listOf(
                            d.dayName,
                            "${String.format(Locale.US, "%.1f", d.tempMax)}° / ${String.format(Locale.US, "%.1f", d.tempMin)}°",
                            "${String.format(Locale.US, "%.1f", d.precipitationSum)} mm",
                            "${d.precipitationProb}%"
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun CountrySelectionDialog(
    allCountries: List<String>,
    currentSelection: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var searchFilter by remember { mutableStateOf("") }
    val filteredCountries = remember(searchFilter, allCountries) {
        if (searchFilter.isBlank()) {
            allCountries
        } else {
            allCountries.filter { it.contains(searchFilter.trim(), ignoreCase = true) }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.8f),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Choose Any Country (${allCountries.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Search Box inside Dialog
                OutlinedTextField(
                    value = searchFilter,
                    onValueChange = { searchFilter = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Filter country name...", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchFilter.isNotEmpty()) {
                            IconButton(onClick = { searchFilter = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Scrollable List of All Countries
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(filteredCountries) { country ->
                        val isSelected = country.equals(currentSelection, ignoreCase = true)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(country) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = country,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                    )
                                )
                                if (isSelected) {
                                    Text(
                                        text = "✓ Selected",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LiveMetricBox(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
fun HistoricalDashboardSection(
    repository: ClimateRepository,
    availableCountries: List<String>,
    selectedCountry: String,
    onCountrySelected: (String) -> Unit,
    selectedIndicator: ClimateIndicator,
    onIndicatorSelected: (ClimateIndicator) -> Unit,
    startYear: Int,
    endYear: Int,
    onYearRangeChanged: (Int, Int) -> Unit
) {
    // If selectedCountry is not in the historical 10 CSVs, default to Global for historical charts
    val effectiveCountry = if (availableCountries.contains(selectedCountry)) selectedCountry else "Global"

    // Multi-Year Climate Filters
    FilterBar(
        availableCountries = availableCountries,
        selectedCountry = effectiveCountry,
        onCountrySelected = onCountrySelected,
        selectedIndicator = selectedIndicator,
        onIndicatorSelected = onIndicatorSelected,
        startYear = startYear,
        endYear = endYear,
        onYearRangeChanged = onYearRangeChanged
    )

    if (selectedCountry != effectiveCountry && selectedCountry != "Global") {
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "ℹ️ Showing Global/Regional historical baseline for $selectedCountry. Switch to 'Live Satellite Data' for 100% pinpoint real-time metrics.",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontSize = 11.sp
                ),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Historical Summary Card
    val summary: MetricSummary = when (selectedIndicator) {
        ClimateIndicator.TEMPERATURE -> repository.getTemperatureSummary(effectiveCountry, startYear, endYear)
        ClimateIndicator.CO2 -> repository.getCo2Summary(effectiveCountry, startYear, endYear)
        ClimateIndicator.RENEWABLE_ENERGY -> repository.getRenewableSummary(effectiveCountry, startYear, endYear)
        ClimateIndicator.SEA_LEVEL -> repository.getSeaLevelSummary(startYear, endYear)
    }

    MetricSummaryCard(
        summary = summary,
        indicator = selectedIndicator,
        country = effectiveCountry
    )

    Spacer(modifier = Modifier.height(16.dp))

    // Chart Section
    val chartData = when (selectedIndicator) {
        ClimateIndicator.TEMPERATURE -> {
            val records = repository.getTemperatureRecords(effectiveCountry, startYear, endYear)
            listOf(
                ChartSeries(
                    name = "$effectiveCountry Avg Temp",
                    color = TemperatureOrange,
                    dataPoints = records.map { Pair(it.year, it.averageTemperature) }
                )
            )
        }
        ClimateIndicator.CO2 -> {
            val records = repository.getCo2Records(effectiveCountry, startYear, endYear)
            listOf(
                ChartSeries(
                    name = "$effectiveCountry CO2 Emissions",
                    color = Co2Grey,
                    dataPoints = records.map { Pair(it.year, it.co2Emissions) }
                )
            )
        }
        ClimateIndicator.RENEWABLE_ENERGY -> {
            val records = repository.getRenewableRecords(effectiveCountry, startYear, endYear)
            listOf(
                ChartSeries(
                    name = "$effectiveCountry Renewable %",
                    color = RenewableGreen,
                    dataPoints = records.map { Pair(it.year, it.totalRenewablePercentage) }
                )
            )
        }
        ClimateIndicator.SEA_LEVEL -> {
            val records = repository.getSeaLevelRecords(startYear, endYear)
            listOf(
                ChartSeries(
                    name = "Global Sea Level Rise",
                    color = SeaLevelBlue,
                    dataPoints = records.map { Pair(it.year, it.globalMeanSeaLevel) }
                )
            )
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            InteractiveLineChart(
                title = "${selectedIndicator.displayName} Trend ($startYear - $endYear)",
                seriesList = chartData,
                unit = selectedIndicator.unit
            )
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Historical Table View
    val tableRows: List<List<String>> = when (selectedIndicator) {
        ClimateIndicator.TEMPERATURE -> {
            repository.getTemperatureRecords(effectiveCountry, startYear, endYear).map {
                listOf(it.year.toString(), String.format(Locale.US, "%.2f", it.averageTemperature) + " °C")
            }
        }
        ClimateIndicator.CO2 -> {
            repository.getCo2Records(effectiveCountry, startYear, endYear).map {
                listOf(it.year.toString(), String.format(Locale.US, "%.1f", it.co2Emissions) + " Mt")
            }
        }
        ClimateIndicator.RENEWABLE_ENERGY -> {
            repository.getRenewableRecords(effectiveCountry, startYear, endYear).map {
                listOf(
                    it.year.toString(),
                    String.format(Locale.US, "%.1f", it.solar) + "%",
                    String.format(Locale.US, "%.1f", it.wind) + "%",
                    String.format(Locale.US, "%.1f", it.hydro) + "%",
                    String.format(Locale.US, "%.1f", it.totalRenewablePercentage) + "%"
                )
            }
        }
        ClimateIndicator.SEA_LEVEL -> {
            repository.getSeaLevelRecords(startYear, endYear).map {
                listOf(it.year.toString(), String.format(Locale.US, "%.1f", it.globalMeanSeaLevel) + " mm")
            }
        }
    }

    val tableHeaders = when (selectedIndicator) {
        ClimateIndicator.TEMPERATURE -> listOf("Year", "Avg Temp (°C)")
        ClimateIndicator.CO2 -> listOf("Year", "Emissions (Mt)")
        ClimateIndicator.RENEWABLE_ENERGY -> listOf("Year", "Solar %", "Wind %", "Hydro %", "Total %")
        ClimateIndicator.SEA_LEVEL -> listOf("Year", "Sea Level (mm)")
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Historical Observation Data Table",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(10.dp))
            DataTable(
                headers = tableHeaders,
                rows = tableRows
            )
        }
    }
}

@Composable
fun MetricSummaryCard(
    summary: MetricSummary,
    indicator: ClimateIndicator,
    country: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "$country - ${indicator.displayName} Summary",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Latest (${summary.endYear})", style = MaterialTheme.typography.labelSmall)
                    Text(
                        text = "${String.format(Locale.US, "%.1f", summary.latestValue)} ${summary.unit}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
                Column {
                    Text(text = "10-Yr Average", style = MaterialTheme.typography.labelSmall)
                    Text(
                        text = "${String.format(Locale.US, "%.1f", summary.average)} ${summary.unit}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
                Column {
                    Text(text = "10-Yr Change", style = MaterialTheme.typography.labelSmall)
                    val changePrefix = if (summary.periodChange > 0) "+" else ""
                    Text(
                        text = "$changePrefix${String.format(Locale.US, "%.1f", summary.periodChange)} ${summary.unit}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (indicator == ClimateIndicator.RENEWABLE_ENERGY) {
                                if (summary.periodChange >= 0) Color(0xFF2E7D32) else Color(0xFFC62828)
                            } else {
                                if (summary.periodChange <= 0) Color(0xFF2E7D32) else Color(0xFFC62828)
                            }
                        )
                    )
                }
            }
        }
    }
}
