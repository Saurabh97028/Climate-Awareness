package com.example.models

enum class ClimateIndicator(val displayName: String, val unit: String) {
    TEMPERATURE("Temperature", "°C"),
    CO2("CO2 Emissions", "Mt"),
    RENEWABLE_ENERGY("Renewable Energy", "%"),
    SEA_LEVEL("Sea Level", "mm")
}

data class TemperatureRecord(
    val country: String,
    val year: Int,
    val averageTemperature: Double
)

data class Co2Record(
    val country: String,
    val year: Int,
    val co2Emissions: Double
)

data class RenewableEnergyRecord(
    val country: String,
    val year: Int,
    val solar: Double,
    val wind: Double,
    val hydro: Double,
    val other: Double,
    val totalRenewablePercentage: Double
)

data class SeaLevelRecord(
    val year: Int,
    val globalMeanSeaLevel: Double
)

data class ClimateFact(
    val id: Int,
    val category: String,
    val fact: String
)

data class GreenTip(
    val id: Int,
    val category: String,
    val tip: String
)

data class EducationalTopic(
    val id: String,
    val title: String,
    val category: String,
    val iconName: String,
    val summary: String,
    val explanation: String,
    val practicalExamples: List<String>
)

data class MetricSummary(
    val latestValue: Double,
    val unit: String,
    val average: Double,
    val minimum: Double,
    val maximum: Double,
    val periodChange: Double,
    val startYear: Int,
    val endYear: Int
)
