package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ClimateRepository
import com.example.models.ClimateIndicator
import com.example.ui.components.ChartSeries
import com.example.ui.components.DataTable
import com.example.ui.components.InteractiveLineChart
import com.example.ui.theme.*
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalysisDetailScreen(
    indicator: ClimateIndicator,
    repository: ClimateRepository,
    initialCountry: String = "Global",
    onBack: () -> Unit
) {
    val countries = repository.getAvailableCountries()
    var selectedCountry by remember { mutableStateOf(initialCountry) }
    var countryMenuExpanded by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${indicator.displayName} Analysis") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (indicator != ClimateIndicator.SEA_LEVEL) {
                        Box {
                            FilterChip(
                                selected = true,
                                onClick = { countryMenuExpanded = true },
                                label = { Text(selectedCountry) },
                                leadingIcon = { Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.padding(end = 12.dp)
                            )

                            DropdownMenu(
                                expanded = countryMenuExpanded,
                                onDismissRequest = { countryMenuExpanded = false }
                            ) {
                                countries.forEach { c ->
                                    DropdownMenuItem(
                                        text = { Text(c) },
                                        onClick = {
                                            selectedCountry = c
                                            countryMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
            when (indicator) {
                ClimateIndicator.TEMPERATURE -> {
                    val summary = repository.getTemperatureSummary(selectedCountry)
                    val recs = repository.getTemperatureRecords(selectedCountry)

                    SummaryCardsGrid(summary, titlePrefix = "$selectedCountry Temp")

                    Spacer(modifier = Modifier.height(16.dp))

                    InteractiveLineChart(
                        title = "Historical Temperature Trend ($selectedCountry)",
                        seriesList = listOf(ChartSeries(selectedCountry, TemperatureOrange, recs.map { Pair(it.year, it.averageTemperature) })),
                        unit = "°C",
                        lineColor = TemperatureOrange
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    EducationalExplanationCard(
                        title = "Understanding Temperature Trends",
                        explanation = "Surface temperature fluctuations reflect atmospheric thermal balance. A persistent upward trend over decades signifies global thermal forcing caused by atmospheric greenhouse gases."
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    DataTable(
                        headers = listOf("Year", "Avg Temp (°C)"),
                        rows = recs.map { listOf(it.year.toString(), String.format(Locale.US, "%.2f", it.averageTemperature)) }
                    )
                }

                ClimateIndicator.CO2 -> {
                    val summary = repository.getCo2Summary(selectedCountry)
                    val recs = repository.getCo2Records(selectedCountry)

                    SummaryCardsGrid(summary, titlePrefix = "$selectedCountry CO2")

                    Spacer(modifier = Modifier.height(16.dp))

                    InteractiveLineChart(
                        title = "Historical CO2 Emissions ($selectedCountry)",
                        seriesList = listOf(ChartSeries(selectedCountry, Co2Grey, recs.map { Pair(it.year, it.co2Emissions) })),
                        unit = "Mt",
                        lineColor = Co2Grey
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    EducationalExplanationCard(
                        title = "Understanding CO2 Emissions",
                        explanation = "Carbon dioxide is the principal long-lived greenhouse gas emitted by human activities. Tracking Megatonnes (Mt) released annually helps measure industrial carbon footprint and emission reduction progress."
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    DataTable(
                        headers = listOf("Year", "CO2 Emissions (Mt)"),
                        rows = recs.map { listOf(it.year.toString(), String.format(Locale.US, "%.1f", it.co2Emissions)) }
                    )
                }

                ClimateIndicator.RENEWABLE_ENERGY -> {
                    val summary = repository.getRenewableSummary(selectedCountry)
                    val recs = repository.getRenewableRecords(selectedCountry)

                    SummaryCardsGrid(summary, titlePrefix = "$selectedCountry Renewables")

                    Spacer(modifier = Modifier.height(16.dp))

                    InteractiveLineChart(
                        title = "Renewable Share Trend ($selectedCountry)",
                        seriesList = listOf(ChartSeries(selectedCountry, RenewableGreen, recs.map { Pair(it.year, it.totalRenewablePercentage) })),
                        unit = "%",
                        lineColor = RenewableGreen
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    EducationalExplanationCard(
                        title = "Understanding Renewable Transition",
                        explanation = "Renewable energy share measures the proportion of total power derived from clean sources like solar, wind, hydro, and biomass. Increasing clean energy share directly decouples economic growth from carbon emissions."
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    DataTable(
                        title = "Yearly Renewable Sources Breakdown",
                        headers = listOf("Year", "Solar %", "Wind %", "Hydro %", "Other %", "Total %"),
                        rows = recs.map {
                            listOf(
                                it.year.toString(),
                                String.format(Locale.US, "%.1f", it.solar),
                                String.format(Locale.US, "%.1f", it.wind),
                                String.format(Locale.US, "%.1f", it.hydro),
                                String.format(Locale.US, "%.1f", it.other),
                                String.format(Locale.US, "%.1f", it.totalRenewablePercentage)
                            )
                        }
                    )
                }

                ClimateIndicator.SEA_LEVEL -> {
                    val summary = repository.getSeaLevelSummary()
                    val recs = repository.getSeaLevelRecords()

                    SummaryCardsGrid(summary, titlePrefix = "Global Sea Level")

                    Spacer(modifier = Modifier.height(16.dp))

                    InteractiveLineChart(
                        title = "Global Mean Sea Level Trend (mm)",
                        seriesList = listOf(ChartSeries("Global Sea Level", SeaLevelBlue, recs.map { Pair(it.year, it.globalMeanSeaLevel) })),
                        unit = "mm",
                        lineColor = SeaLevelBlue
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    EducationalExplanationCard(
                        title = "Understanding Sea Level Rise",
                        explanation = "Sea level rise is caused by ocean thermal expansion (warmer water occupies greater volume) and melting land ice from Greenland and glaciers. Rising oceans erode coastlines and elevate flood risks globally."
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    DataTable(
                        headers = listOf("Year", "Sea Level (mm)"),
                        rows = recs.map { listOf(it.year.toString(), String.format(Locale.US, "%.1f", it.globalMeanSeaLevel)) }
                    )
                }
            }
        }
    }
}

@Composable
fun SummaryCardsGrid(summary: com.example.models.MetricSummary, titlePrefix: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "$titlePrefix Summary (${summary.startYear} - ${summary.endYear})",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Latest", style = MaterialTheme.typography.labelSmall)
                    Text(
                        "${String.format(Locale.US, "%.1f", summary.latestValue)} ${summary.unit}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
                Column {
                    Text("Average", style = MaterialTheme.typography.labelSmall)
                    Text(
                        "${String.format(Locale.US, "%.1f", summary.average)} ${summary.unit}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
                Column {
                    Text("Range", style = MaterialTheme.typography.labelSmall)
                    Text(
                        "${String.format(Locale.US, "%.1f", summary.minimum)} - ${String.format(Locale.US, "%.1f", summary.maximum)}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
                Column {
                    Text("10-Yr Change", style = MaterialTheme.typography.labelSmall)
                    val prefix = if (summary.periodChange > 0) "+" else ""
                    Text(
                        "$prefix${String.format(Locale.US, "%.1f", summary.periodChange)} ${summary.unit}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (summary.periodChange >= 0) Color(0xFFE65100) else Color(0xFF2E7D32)
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun EducationalExplanationCard(title: String, explanation: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = explanation,
                style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
            )
        }
    }
}
