package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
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

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ComparisonScreen(
    repository: ClimateRepository
) {
    val allCountries = repository.getAvailableCountries()
    var selectedCountries by remember { mutableStateOf(listOf("Global", "India", "United States")) }
    var comparisonIndicator by remember { mutableStateOf(ClimateIndicator.TEMPERATURE) }
    var startYear by remember { mutableStateOf(2014) }
    var endYear by remember { mutableStateOf(2023) }

    var addCountryMenuExpanded by remember { mutableStateOf(false) }

    val seriesColors = listOf(
        ClimateGreenPrimary,
        TemperatureOrange,
        SeaLevelBlue,
        Co2Grey,
        RenewableGreen,
        Color(0xFF8E24AA),
        Color(0xFFD81B60)
    )

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        Text(
            text = "Country Comparison",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        )
        Text(
            text = "Compare climate metrics across multiple nations side-by-side.",
            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Selected Countries Chips Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Selected Countries for Comparison",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    selectedCountries.forEachIndexed { idx, country ->
                        val chipColor = seriesColors[idx % seriesColors.size]
                        InputChip(
                            selected = true,
                            onClick = { },
                            label = {
                                Text(
                                    text = country,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            },
                            trailingIcon = {
                                if (selectedCountries.size > 2) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remove",
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable {
                                                selectedCountries = selectedCountries.filter { it != country }
                                            }
                                    )
                                }
                            },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .padding(1.dp)
                                ) {
                                    Surface(
                                        color = chipColor,
                                        shape = RoundedCornerShape(2.dp),
                                        modifier = Modifier.fillMaxSize()
                                    ) {}
                                }
                            },
                            shape = RoundedCornerShape(10.dp)
                        )
                    }

                    if (selectedCountries.size < 5) {
                        Box {
                            FilterChip(
                                selected = false,
                                onClick = { addCountryMenuExpanded = true },
                                label = { Text("Add Country") },
                                leadingIcon = { Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                shape = RoundedCornerShape(10.dp)
                            )

                            DropdownMenu(
                                expanded = addCountryMenuExpanded,
                                onDismissRequest = { addCountryMenuExpanded = false }
                            ) {
                                (allCountries - selectedCountries.toSet()).forEach { c ->
                                    DropdownMenuItem(
                                        text = { Text(c) },
                                        onClick = {
                                            selectedCountries = selectedCountries + c
                                            addCountryMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Indicator Chips
                Text(
                    text = "Comparison Indicator",
                    style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        ClimateIndicator.TEMPERATURE,
                        ClimateIndicator.CO2,
                        ClimateIndicator.RENEWABLE_ENERGY
                    ).forEach { ind ->
                        val isSelected = ind == comparisonIndicator
                        FilterChip(
                            selected = isSelected,
                            onClick = { comparisonIndicator = ind },
                            label = { Text(ind.displayName) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Multi-Series Chart
        val chartSeriesList = selectedCountries.mapIndexed { idx, country ->
            val color = seriesColors[idx % seriesColors.size]
            when (comparisonIndicator) {
                ClimateIndicator.TEMPERATURE -> {
                    val recs = repository.getTemperatureRecords(country, startYear, endYear)
                    ChartSeries(country, color, recs.map { Pair(it.year, it.averageTemperature) })
                }
                ClimateIndicator.CO2 -> {
                    val recs = repository.getCo2Records(country, startYear, endYear)
                    ChartSeries(country, color, recs.map { Pair(it.year, it.co2Emissions) })
                }
                ClimateIndicator.RENEWABLE_ENERGY -> {
                    val recs = repository.getRenewableRecords(country, startYear, endYear)
                    ChartSeries(country, color, recs.map { Pair(it.year, it.totalRenewablePercentage) })
                }
                else -> ChartSeries(country, color, emptyList())
            }
        }

        InteractiveLineChart(
            title = "${comparisonIndicator.displayName} Comparison (${comparisonIndicator.unit})",
            seriesList = chartSeriesList,
            unit = comparisonIndicator.unit
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Side-by-Side Summary Cards
        Text(
            text = "Latest Metrics Summary",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            selectedCountries.forEach { country ->
                val summary = when (comparisonIndicator) {
                    ClimateIndicator.TEMPERATURE -> repository.getTemperatureSummary(country, startYear, endYear)
                    ClimateIndicator.CO2 -> repository.getCo2Summary(country, startYear, endYear)
                    ClimateIndicator.RENEWABLE_ENERGY -> repository.getRenewableSummary(country, startYear, endYear)
                    else -> repository.getTemperatureSummary(country, startYear, endYear)
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = country,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Avg: ${String.format(Locale.US, "%.2f %s", summary.average, summary.unit)} | Change: ${String.format(Locale.US, "%+.2f %s", summary.periodChange, summary.unit)}",
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "${String.format(Locale.US, "%.2f", summary.latestValue)} ${summary.unit}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Comparative Data Table
        val years = (startYear..endYear).toList()
        val headers = listOf("Year") + selectedCountries
        val rows = years.map { yr ->
            val rowValues = mutableListOf(yr.toString())
            selectedCountries.forEach { country ->
                val valStr = when (comparisonIndicator) {
                    ClimateIndicator.TEMPERATURE -> {
                        val rec = repository.getTemperatureRecords(country, yr, yr).firstOrNull()
                        rec?.let { String.format(Locale.US, "%.2f °C", it.averageTemperature) } ?: "N/A"
                    }
                    ClimateIndicator.CO2 -> {
                        val rec = repository.getCo2Records(country, yr, yr).firstOrNull()
                        rec?.let { String.format(Locale.US, "%.1f Mt", it.co2Emissions) } ?: "N/A"
                    }
                    ClimateIndicator.RENEWABLE_ENERGY -> {
                        val rec = repository.getRenewableRecords(country, yr, yr).firstOrNull()
                        rec?.let { String.format(Locale.US, "%.1f %%", it.totalRenewablePercentage) } ?: "N/A"
                    }
                    else -> "N/A"
                }
                rowValues.add(valStr)
            }
            rowValues
        }

        DataTable(
            title = "Yearly Historical Comparison Table",
            headers = headers,
            rows = rows
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}
