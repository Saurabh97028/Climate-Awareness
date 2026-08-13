package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ClimateRepository
import com.example.data.online.LiveWeatherDetail
import com.example.data.online.OnlineWeatherRepository
import com.example.models.ClimateFact
import com.example.models.ClimateIndicator
import com.example.models.GreenTip
import com.example.ui.components.FactCard
import com.example.ui.components.LiveMapCard
import com.example.ui.components.MetricCard
import com.example.ui.components.OnlineWeatherCard
import com.example.ui.components.TipCard
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    repository: ClimateRepository,
    selectedCountry: String,
    onCountryChanged: (String) -> Unit,
    onNavigateToMetricDetail: (ClimateIndicator) -> Unit,
    onNavigateToTab: (Int) -> Unit,
    onNavigateToNotifications: () -> Unit
) {
    val countries = repository.getAvailableCountries()
    var countryMenuExpanded by remember { mutableStateOf(false) }

    val tempSummary = repository.getTemperatureSummary(selectedCountry)
    val co2Summary = repository.getCo2Summary(selectedCountry)
    val renewSummary = repository.getRenewableSummary(selectedCountry)
    val seaSummary = repository.getSeaLevelSummary()

    val onlineWeatherRepository = remember { OnlineWeatherRepository() }
    var liveWeather by remember { mutableStateOf<LiveWeatherDetail?>(null) }
    var isWeatherLoading by remember { mutableStateOf(false) }

    var currentFact by remember { mutableStateOf(repository.getRandomFact()) }
    var currentTip by remember { mutableStateOf(repository.getRandomTip()) }

    val coroutineScope = rememberCoroutineScope()

    // Fetch Live Weather & Room DB Facts/Tips on load or country change
    LaunchedEffect(selectedCountry) {
        isWeatherLoading = true
        liveWeather = onlineWeatherRepository.fetchLiveWeather(selectedCountry)
        isWeatherLoading = false

        coroutineScope.launch {
            currentFact = repository.getRandomFactFromRoom()
            currentTip = repository.getRandomTipFromRoom()
        }
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Top App Heading & Country Selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Climate Awareness",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
                Text(
                    text = "Live Weather & Offline Room DB",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }

            // Country Chip Dropdown
            Box {
                FilterChip(
                    selected = true,
                    onClick = { countryMenuExpanded = true },
                    label = { Text(selectedCountry, fontWeight = FontWeight.Bold) },
                    leadingIcon = { Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) },
                    shape = RoundedCornerShape(12.dp)
                )

                DropdownMenu(
                    expanded = countryMenuExpanded,
                    onDismissRequest = { countryMenuExpanded = false }
                ) {
                    countries.forEach { c ->
                        DropdownMenuItem(
                            text = { Text(c) },
                            onClick = {
                                onCountryChanged(c)
                                countryMenuExpanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Live Online Mode Weather & Rain Alert Card
        OnlineWeatherCard(
            weatherDetail = liveWeather,
            isLoading = isWeatherLoading,
            onRefresh = {
                coroutineScope.launch {
                    isWeatherLoading = true
                    liveWeather = onlineWeatherRepository.fetchLiveWeather(selectedCountry)
                    isWeatherLoading = false
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Live Interactive Radar Map Card
        LiveMapCard(
            activeCountry = selectedCountry,
            liveWeather = liveWeather,
            onSelectRegion = { newRegion ->
                onCountryChanged(newRegion)
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Four Primary Metric Cards
        Text(
            text = "Key Indicators ($selectedCountry)",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )

        Spacer(modifier = Modifier.height(12.dp))

        MetricCard(
            indicator = ClimateIndicator.TEMPERATURE,
            valueString = String.format(Locale.US, "%.2f", tempSummary.latestValue),
            subtitle = "Latest in ${tempSummary.endYear} (Avg ${tempSummary.startYear}-${tempSummary.endYear}: ${String.format(Locale.US, "%.2f", tempSummary.average)}°C)",
            onClick = { onNavigateToMetricDetail(ClimateIndicator.TEMPERATURE) }
        )

        Spacer(modifier = Modifier.height(10.dp))

        MetricCard(
            indicator = ClimateIndicator.CO2,
            valueString = String.format(Locale.US, "%.1f", co2Summary.latestValue),
            subtitle = "Annual Mt in ${co2Summary.endYear} (Change: ${String.format(Locale.US, "%+.1f", co2Summary.periodChange)} Mt)",
            onClick = { onNavigateToMetricDetail(ClimateIndicator.CO2) }
        )

        Spacer(modifier = Modifier.height(10.dp))

        MetricCard(
            indicator = ClimateIndicator.RENEWABLE_ENERGY,
            valueString = String.format(Locale.US, "%.1f", renewSummary.latestValue),
            subtitle = "Share in ${renewSummary.endYear} (Change: ${String.format(Locale.US, "%+.1f", renewSummary.periodChange)}%)",
            onClick = { onNavigateToMetricDetail(ClimateIndicator.RENEWABLE_ENERGY) }
        )

        Spacer(modifier = Modifier.height(10.dp))

        MetricCard(
            indicator = ClimateIndicator.SEA_LEVEL,
            valueString = String.format(Locale.US, "%.1f", seaSummary.latestValue),
            subtitle = "Global Mean in ${seaSummary.endYear} (Change: ${String.format(Locale.US, "%+.1f", seaSummary.periodChange)} mm)",
            onClick = { onNavigateToMetricDetail(ClimateIndicator.SEA_LEVEL) }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Today's Climate Fact (Room DB)
        Text(
            text = "Today's Climate Fact (Room Database)",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )
        Spacer(modifier = Modifier.height(8.dp))
        FactCard(
            fact = currentFact,
            onRefresh = {
                coroutineScope.launch {
                    currentFact = repository.getRandomFactFromRoom()
                }
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Today's Green Tip (Room DB)
        Text(
            text = "Today's Green Tip (Room Database)",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )
        Spacer(modifier = Modifier.height(8.dp))
        TipCard(
            tip = currentTip,
            onRefresh = {
                coroutineScope.launch {
                    currentTip = repository.getRandomTipFromRoom()
                }
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Quick Action Buttons
        Text(
            text = "Quick Actions",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickActionButton(
                label = "Explore Dashboard",
                icon = Icons.Default.Analytics,
                modifier = Modifier.weight(1f),
                onClick = { onNavigateToTab(1) }
            )
            QuickActionButton(
                label = "Compare Countries",
                icon = Icons.Default.Compare,
                modifier = Modifier.weight(1f),
                onClick = { onNavigateToTab(2) }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickActionButton(
                label = "Learn Climate",
                icon = Icons.Default.MenuBook,
                modifier = Modifier.weight(1f),
                onClick = { onNavigateToTab(3) }
            )
            QuickActionButton(
                label = "Notifications",
                icon = Icons.Default.Notifications,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToNotifications
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Admin Emergency Broadcaster Quick Action
        Card(
            onClick = onNavigateToNotifications,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Campaign,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Admin Emergency Alert Dispatcher",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                        )
                        Text(
                            text = "Broadcast Heavy Rain, Heatwave & Custom alerts directly",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.error
                ) {
                    Text(
                        text = "OPEN",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onError,
                            fontSize = 11.sp
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun QuickActionButton(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    OutlinedCard(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            )
        }
    }
}
