package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.online.LiveWeatherDetail
import com.example.data.online.OnlineWeatherRepository
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.launch
import java.util.Locale

data class RegionMapPin(
    val name: String,
    val lat: Double,
    val lon: Double,
    val temp: String,
    val rain: String,
    val co2: String,
    val renew: String,
    val isAlert: Boolean
)

val defaultGlobalPins = listOf(
    RegionMapPin("India", 28.6139, 77.2090, "29.4°C", "0.2 mm", "2,650 Mt", "41.5%", false),
    RegionMapPin("United States", 38.9072, -77.0369, "21.2°C", "0.0 mm", "5,000 Mt", "22.0%", false),
    RegionMapPin("China", 39.9042, 116.4074, "24.0°C", "3.5 mm", "11,400 Mt", "31.2%", true),
    RegionMapPin("Germany", 52.5200, 13.4050, "18.5°C", "0.0 mm", "670 Mt", "50.3%", false),
    RegionMapPin("Brazil", -15.7975, -47.8919, "27.8°C", "1.8 mm", "480 Mt", "84.1%", false),
    RegionMapPin("Kenya", -1.2921, 36.8219, "23.1°C", "0.0 mm", "22 Mt", "89.7%", false),
    RegionMapPin("Australia", -35.2809, 149.1300, "20.6°C", "0.0 mm", "390 Mt", "35.8%", false),
    RegionMapPin("Japan", 35.6762, 139.6503, "22.3°C", "4.2 mm", "1,050 Mt", "22.4%", true),
    RegionMapPin("United Kingdom", 51.5074, -0.1278, "16.8°C", "0.5 mm", "330 Mt", "43.1%", false)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveMapCard(
    activeCountry: String,
    liveWeather: LiveWeatherDetail?,
    onSelectRegion: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val onlineWeatherRepository = remember { OnlineWeatherRepository() }
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    var searchQuery by remember { mutableStateOf("") }
    var isSearching by remember { mutableStateOf(false) }

    var selectedFilter by remember { mutableStateOf("All") }
    var currentPinLocation by remember {
        val initial = defaultGlobalPins.find { it.name.equals(activeCountry, ignoreCase = true) } ?: defaultGlobalPins.first()
        mutableStateOf(LatLng(initial.lat, initial.lon))
    }
    var currentPinName by remember { mutableStateOf(activeCountry) }
    var customPointWeather by remember { mutableStateOf<LiveWeatherDetail?>(liveWeather) }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(currentPinLocation, 3.5f)
    }

    // Sync camera if active country changes externally
    LaunchedEffect(activeCountry) {
        val pin = defaultGlobalPins.find { it.name.equals(activeCountry, ignoreCase = true) }
        val target = if (pin != null) LatLng(pin.lat, pin.lon) else {
            val coords = onlineWeatherRepository.worldwideCountriesMap[activeCountry]
            if (coords != null) LatLng(coords.first, coords.second) else currentPinLocation
        }
        currentPinLocation = target
        currentPinName = activeCountry
        cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(target, 4.0f))
    }

    fun searchAndNavigate(query: String) {
        if (query.isBlank()) return
        coroutineScope.launch {
            isSearching = true
            val results = onlineWeatherRepository.searchLocations(query)
            if (results.isNotEmpty()) {
                val best = results.first()
                val target = LatLng(best.latitude, best.longitude)
                val displayName = listOfNotNull(best.name, best.admin1, best.country).distinct().joinToString(", ")
                currentPinLocation = target
                currentPinName = displayName
                cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(target, 7.5f))
                customPointWeather = onlineWeatherRepository.fetchLiveWeatherByCoords(best.latitude, best.longitude, displayName)
                onSelectRegion(best.name ?: query)
            } else {
                // Try country lookup
                val cCoords = onlineWeatherRepository.worldwideCountriesMap[query]
                if (cCoords != null) {
                    val target = LatLng(cCoords.first, cCoords.second)
                    currentPinLocation = target
                    currentPinName = query
                    cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(target, 4.5f))
                    customPointWeather = onlineWeatherRepository.fetchLiveWeatherByCoords(cCoords.first, cCoords.second, query)
                    onSelectRegion(query)
                }
            }
            isSearching = false
            focusManager.clearFocus()
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Map,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "Global Live Climate Map",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "PINCH TO ZOOM 🔍",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 10.sp
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Map Search Input Box (Search any city, state, or country)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = "Search city, state, country (e.g. Mumbai, Tokyo, New York)...",
                        fontSize = 12.sp
                    )
                },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Search location", tint = MaterialTheme.colorScheme.primary)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search", modifier = Modifier.size(18.dp))
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { searchAndNavigate(searchQuery) }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Map Filter Row & Zoom Presets
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val filters = listOf("All", "🌡️ Temp", "🌧️ Rain Radar", "🏭 CO2", "⚡ Renewables")
                    items(filters) { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Quick Zoom Level Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Zoom:",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                AssistChip(
                    onClick = {
                        coroutineScope.launch {
                            cameraPositionState.animate(CameraUpdateFactory.zoomTo(2.2f))
                        }
                    },
                    label = { Text("🌍 World", fontSize = 10.sp) }
                )
                AssistChip(
                    onClick = {
                        coroutineScope.launch {
                            cameraPositionState.animate(CameraUpdateFactory.zoomTo(4.5f))
                        }
                    },
                    label = { Text("🗺️ Country", fontSize = 10.sp) }
                )
                AssistChip(
                    onClick = {
                        coroutineScope.launch {
                            cameraPositionState.animate(CameraUpdateFactory.zoomTo(8.0f))
                        }
                    },
                    label = { Text("🏙️ State/City", fontSize = 10.sp) }
                )
                AssistChip(
                    onClick = {
                        coroutineScope.launch {
                            cameraPositionState.animate(CameraUpdateFactory.zoomTo(12.5f))
                        }
                    },
                    label = { Text("📍 Local", fontSize = 10.sp) }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Google Map Compose View with tap-to-pin, pinch-to-zoom, and multi-level zoom
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState,
                    properties = MapProperties(isMyLocationEnabled = false),
                    uiSettings = MapUiSettings(
                        zoomControlsEnabled = true,
                        zoomGesturesEnabled = true,
                        scrollGesturesEnabled = true,
                        tiltGesturesEnabled = true,
                        rotationGesturesEnabled = true
                    ),
                    onMapClick = { latLng ->
                        currentPinLocation = latLng
                        currentPinName = String.format(Locale.US, "Location (%.2f°, %.2f°)", latLng.latitude, latLng.longitude)
                        coroutineScope.launch {
                            customPointWeather = onlineWeatherRepository.fetchLiveWeatherByCoords(
                                latLng.latitude,
                                latLng.longitude,
                                currentPinName
                            )
                        }
                    }
                ) {
                    // Default Major Pins
                    defaultGlobalPins.forEach { pin ->
                        val snippetText = when {
                            selectedFilter.contains("Rain") -> "Rain: ${pin.rain}"
                            selectedFilter.contains("CO2") -> "CO2: ${pin.co2}"
                            selectedFilter.contains("Renew") -> "Renewables: ${pin.renew}"
                            else -> "Temp: ${pin.temp} | Rain: ${pin.rain}"
                        }

                        Marker(
                            state = MarkerState(position = LatLng(pin.lat, pin.lon)),
                            title = "${pin.name} (${pin.temp})",
                            snippet = snippetText,
                            onClick = {
                                onSelectRegion(pin.name)
                                currentPinLocation = LatLng(pin.lat, pin.lon)
                                currentPinName = pin.name
                                coroutineScope.launch {
                                    customPointWeather = onlineWeatherRepository.fetchLiveWeatherByCoords(pin.lat, pin.lon, pin.name)
                                }
                                false
                            }
                        )
                    }

                    // Dynamically Pinned / Tapped Location Marker
                    Marker(
                        state = MarkerState(position = currentPinLocation),
                        title = "📍 $currentPinName",
                        snippet = customPointWeather?.let { "${String.format(Locale.US, "%.1f°C", it.temperature)} | Rain: ${String.format(Locale.US, "%.1f mm", it.precipitationMm)}" } ?: "Tapped Location"
                    )
                }

                // Small Tip Overlay
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.65f),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "💡 Tap anywhere on map to pin & inspect live weather",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Selected Region Map Inspector Box
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = currentPinName,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1
                            )
                        }

                        Text(
                            text = "Lat: ${String.format(Locale.US, "%.2f", currentPinLocation.latitude)}°, Lon: ${String.format(Locale.US, "%.2f", currentPinLocation.longitude)}°",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val activeWeather = customPointWeather ?: liveWeather

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        InspectorItem(label = "Temp", value = activeWeather?.let { "${String.format(Locale.US, "%.1f", it.temperature)}°C" } ?: "--")
                        InspectorItem(label = "Feels Like", value = activeWeather?.let { "${String.format(Locale.US, "%.1f", it.apparentTemperature)}°C" } ?: "--")
                        InspectorItem(label = "Rain", value = activeWeather?.let { "${String.format(Locale.US, "%.1f", it.precipitationMm)} mm" } ?: "--")
                        InspectorItem(label = "Humidity", value = activeWeather?.let { "${String.format(Locale.US, "%.0f", it.humidity)}%" } ?: "--")
                        InspectorItem(label = "Wind", value = activeWeather?.let { "${String.format(Locale.US, "%.1f", it.windSpeed)} km/h" } ?: "--")
                    }

                    if (activeWeather != null && (activeWeather.isHeavyRainAlert || activeWeather.precipitationMm > 0.0)) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = activeWeather.rainAlertDetail,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (activeWeather.isHeavyRainAlert) Color(0xFFC62828) else Color(0xFF0288D1),
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InspectorItem(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
            )
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
        )
    }
}
