package com.example.data.online

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class OpenMeteoResponse(
    @field:Json(name = "latitude") val latitude: Double?,
    @field:Json(name = "longitude") val longitude: Double?,
    @field:Json(name = "current") val current: CurrentUnits?,
    @field:Json(name = "daily") val daily: DailyUnits?
)

@JsonClass(generateAdapter = true)
data class CurrentUnits(
    @field:Json(name = "time") val time: String?,
    @field:Json(name = "temperature_2m") val temperature2m: Double?,
    @field:Json(name = "relative_humidity_2m") val humidity: Double?,
    @field:Json(name = "apparent_temperature") val apparentTemperature: Double?,
    @field:Json(name = "rain") val rain: Double?,
    @field:Json(name = "showers") val showers: Double?,
    @field:Json(name = "precipitation") val precipitation: Double?,
    @field:Json(name = "weather_code") val weatherCode: Int?,
    @field:Json(name = "surface_pressure") val surfacePressure: Double?,
    @field:Json(name = "wind_speed_10m") val windSpeed: Double?,
    @field:Json(name = "uv_index") val uvIndex: Double?
)

@JsonClass(generateAdapter = true)
data class DailyUnits(
    @field:Json(name = "time") val time: List<String>?,
    @field:Json(name = "temperature_2m_max") val tempMax: List<Double>?,
    @field:Json(name = "temperature_2m_min") val tempMin: List<Double>?,
    @field:Json(name = "precipitation_sum") val precipitationSum: List<Double>?,
    @field:Json(name = "precipitation_probability_max") val precipitationProbMax: List<Int>?,
    @field:Json(name = "uv_index_max") val uvIndexMax: List<Double>?
)

data class LiveDailyForecast(
    val date: String,
    val dayName: String,
    val tempMax: Double,
    val tempMin: Double,
    val precipitationSum: Double,
    val precipitationProb: Int
)

data class LiveWeatherDetail(
    val countryOrCity: String,
    val temperature: Double,
    val apparentTemperature: Double = 0.0,
    val humidity: Double,
    val windSpeed: Double,
    val surfacePressure: Double = 1013.2,
    val uvIndex: Double = 0.0,
    val precipitationMm: Double,
    val weatherDescription: String,
    val isHeavyRainAlert: Boolean,
    val rainAlertDetail: String,
    val isOnline: Boolean,
    val lastUpdatedText: String,
    val dailyForecasts: List<LiveDailyForecast> = emptyList()
)
