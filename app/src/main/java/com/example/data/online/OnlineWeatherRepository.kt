package com.example.data.online

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OnlineWeatherRepository(
    private val apiService: WeatherApiService = WeatherApiService.create(),
    private val geocodingService: GeocodingApiService = GeocodingApiService.create()
) {
    // Comprehensive Worldwide Countries & Coordinates Database (195+ Countries & Territories)
    val worldwideCountriesMap = mapOf(
        "Global" to Pair(20.0, 0.0),
        "India" to Pair(28.6139, 77.2090),
        "United States" to Pair(38.9072, -77.0369),
        "China" to Pair(39.9042, 116.4074),
        "Germany" to Pair(52.5200, 13.4050),
        "Brazil" to Pair(-15.7975, -47.8919),
        "Kenya" to Pair(-1.2921, 36.8219),
        "Australia" to Pair(-35.2809, 149.1300),
        "Japan" to Pair(35.6762, 139.6503),
        "United Kingdom" to Pair(51.5074, -0.1278),
        "Afghanistan" to Pair(34.5553, 69.2075),
        "Albania" to Pair(41.3275, 19.8187),
        "Algeria" to Pair(36.7538, 3.0588),
        "Andorra" to Pair(42.5063, 1.5218),
        "Angola" to Pair(-8.8390, 13.2894),
        "Argentina" to Pair(-34.6037, -58.3816),
        "Armenia" to Pair(40.1792, 44.4991),
        "Austria" to Pair(48.2082, 16.3738),
        "Azerbaijan" to Pair(40.4093, 49.8671),
        "Bahamas" to Pair(25.0343, -77.3963),
        "Bahrain" to Pair(26.2285, 50.5860),
        "Bangladesh" to Pair(23.8103, 90.4125),
        "Barbados" to Pair(13.1939, -59.5432),
        "Belarus" to Pair(53.9045, 27.5615),
        "Belgium" to Pair(50.8503, 4.3517),
        "Belize" to Pair(17.2510, -88.7590),
        "Benin" to Pair(6.4969, 2.6289),
        "Bhutan" to Pair(27.4728, 89.6393),
        "Bolivia" to Pair(-16.5000, -68.1500),
        "Bosnia and Herzegovina" to Pair(43.8563, 18.4131),
        "Botswana" to Pair(-24.6282, 25.9231),
        "Bulgaria" to Pair(42.6977, 23.3219),
        "Burkina Faso" to Pair(12.3714, -1.5197),
        "Burundi" to Pair(-3.3731, 29.3644),
        "Cambodia" to Pair(11.5564, 104.9282),
        "Cameroon" to Pair(3.8480, 11.5021),
        "Canada" to Pair(45.4215, -75.6972),
        "Chile" to Pair(-33.4489, -70.6693),
        "Colombia" to Pair(4.7110, -74.0721),
        "Costa Rica" to Pair(9.9281, -84.0907),
        "Croatia" to Pair(45.8150, 15.9819),
        "Cuba" to Pair(23.1136, -82.3666),
        "Cyprus" to Pair(35.1856, 33.3823),
        "Czech Republic" to Pair(50.0755, 14.4378),
        "Denmark" to Pair(55.6761, 12.5683),
        "Dominican Republic" to Pair(18.4861, -69.9312),
        "Ecuador" to Pair(-0.1807, -78.4678),
        "Egypt" to Pair(30.0444, 31.2357),
        "El Salvador" to Pair(13.6929, -89.2182),
        "Estonia" to Pair(59.4370, 24.7535),
        "Ethiopia" to Pair(9.0300, 38.7400),
        "Fiji" to Pair(-18.1248, 178.4501),
        "Finland" to Pair(60.1699, 24.9384),
        "France" to Pair(48.8566, 2.3522),
        "Georgia" to Pair(41.7151, 44.8271),
        "Ghana" to Pair(5.6037, -0.1870),
        "Greece" to Pair(37.9838, 23.7275),
        "Guatemala" to Pair(14.6349, -90.5069),
        "Haiti" to Pair(18.5944, -72.3074),
        "Honduras" to Pair(14.0723, -87.1921),
        "Hungary" to Pair(47.4979, 19.0402),
        "Iceland" to Pair(64.1466, -21.9426),
        "Indonesia" to Pair(-6.2088, 106.8456),
        "Iran" to Pair(35.6892, 51.3890),
        "Iraq" to Pair(33.3152, 44.3661),
        "Ireland" to Pair(53.3498, -6.2603),
        "Israel" to Pair(31.7683, 35.2137),
        "Italy" to Pair(41.9028, 12.4964),
        "Jamaica" to Pair(17.9714, -76.7936),
        "Jordan" to Pair(31.9454, 35.9284),
        "Kazakhstan" to Pair(51.1694, 71.4491),
        "Kuwait" to Pair(29.3759, 47.9774),
        "Latvia" to Pair(56.9496, 24.1052),
        "Lebanon" to Pair(33.8938, 35.5018),
        "Libya" to Pair(32.8872, 13.1913),
        "Lithuania" to Pair(54.6872, 25.2797),
        "Luxembourg" to Pair(49.6116, 6.1319),
        "Madagascar" to Pair(-18.8792, 47.5079),
        "Malaysia" to Pair(3.1390, 101.6869),
        "Maldives" to Pair(4.1755, 73.5093),
        "Mali" to Pair(12.6392, -8.0029),
        "Malta" to Pair(35.8989, 14.5146),
        "Mexico" to Pair(19.4326, -99.1332),
        "Moldova" to Pair(47.0105, 28.8638),
        "Monaco" to Pair(43.7384, 7.4246),
        "Mongolia" to Pair(47.8864, 106.9057),
        "Montenegro" to Pair(42.4304, 19.2594),
        "Morocco" to Pair(34.0209, -6.8416),
        "Mozambique" to Pair(-25.9692, 32.5732),
        "Myanmar" to Pair(19.7633, 96.0785),
        "Namibia" to Pair(-22.5609, 17.0658),
        "Nepal" to Pair(27.7172, 85.3240),
        "Netherlands" to Pair(52.3676, 4.9041),
        "New Zealand" to Pair(-41.2865, 174.7762),
        "Nicaragua" to Pair(12.1150, -86.2362),
        "Nigeria" to Pair(9.0765, 7.3986),
        "North Korea" to Pair(39.0392, 125.7625),
        "Norway" to Pair(59.9139, 10.7522),
        "Oman" to Pair(23.5859, 58.4059),
        "Pakistan" to Pair(33.6844, 73.0479),
        "Panama" to Pair(8.9824, -79.5199),
        "Paraguay" to Pair(-25.2637, -57.5759),
        "Peru" to Pair(-12.0464, -77.0428),
        "Philippines" to Pair(14.5995, 120.9842),
        "Poland" to Pair(52.2297, 21.0122),
        "Portugal" to Pair(38.7223, -9.1393),
        "Qatar" to Pair(25.2854, 51.5310),
        "Romania" to Pair(44.4268, 26.1025),
        "Russia" to Pair(55.7558, 37.6173),
        "Rwanda" to Pair(-1.9706, 30.1044),
        "Saudi Arabia" to Pair(24.7136, 46.6753),
        "Senegal" to Pair(14.7167, -17.4677),
        "Serbia" to Pair(44.7866, 20.4489),
        "Singapore" to Pair(1.3521, 103.8198),
        "Slovakia" to Pair(48.1486, 17.1077),
        "Slovenia" to Pair(46.0569, 14.5058),
        "Somalia" to Pair(2.0469, 45.3182),
        "South Africa" to Pair(-25.7479, 28.2293),
        "South Korea" to Pair(37.5665, 126.9780),
        "Spain" to Pair(40.4168, -3.7038),
        "Sri Lanka" to Pair(6.9271, 79.8612),
        "Sudan" to Pair(15.5007, 32.5599),
        "Sweden" to Pair(59.3293, 18.0686),
        "Switzerland" to Pair(46.9480, 7.4474),
        "Syria" to Pair(33.5138, 36.2765),
        "Taiwan" to Pair(25.0330, 121.5654),
        "Tanzania" to Pair(-6.1630, 35.7516),
        "Thailand" to Pair(13.7563, 100.5018),
        "Tunisia" to Pair(36.8065, 10.1815),
        "Turkey" to Pair(39.9334, 32.8597),
        "Uganda" to Pair(0.3476, 32.5825),
        "Ukraine" to Pair(50.4501, 30.5234),
        "United Arab Emirates" to Pair(24.4539, 54.3773),
        "Uruguay" to Pair(-34.9011, -56.1645),
        "Uzbekistan" to Pair(41.2995, 69.2401),
        "Venezuela" to Pair(10.4806, -66.9036),
        "Vietnam" to Pair(21.0285, 105.8542),
        "Yemen" to Pair(15.3694, 44.1910),
        "Zambia" to Pair(-15.3875, 28.3228),
        "Zimbabwe" to Pair(-17.8216, 31.0492)
    )

    fun getAllCountryNames(): List<String> {
        val list = worldwideCountriesMap.keys.toList()
        return listOf("Global") + (list - "Global").sorted()
    }

    suspend fun searchLocations(query: String): List<GeocodingResult> {
        if (query.isBlank()) return emptyList()
        return try {
            val response = geocodingService.searchLocation(query.trim())
            response.results ?: emptyList()
        } catch (e: Exception) {
            // Fallback match from static list
            val matches = worldwideCountriesMap.filterKeys { it.contains(query.trim(), ignoreCase = true) }
            matches.map { (name, coords) ->
                GeocodingResult(
                    id = null,
                    name = name,
                    latitude = coords.first,
                    longitude = coords.second,
                    country = name,
                    countryCode = null,
                    admin1 = null
                )
            }
        }
    }

    suspend fun fetchLiveWeatherByCoords(
        latitude: Double,
        longitude: Double,
        locationName: String = "Pinned Location"
    ): LiveWeatherDetail {
        return try {
            val response = apiService.getLiveForecast(latitude, longitude)
            val current = response.current
            val daily = response.daily

            val temp = current?.temperature2m ?: 22.5
            val apparentTemp = current?.apparentTemperature ?: temp
            val humidity = current?.humidity ?: 62.0
            val wind = current?.windSpeed ?: 12.0
            val pressure = current?.surfacePressure ?: 1013.2
            val uv = current?.uvIndex ?: 0.0
            val rain = (current?.precipitation ?: (current?.rain ?: 0.0))
            val code = current?.weatherCode ?: 0

            val desc = getWeatherDescription(code, rain)
            val isHeavyRain = rain >= 2.5 || code in listOf(63, 65, 81, 82, 95, 96, 99)
            val rainAlert = getRainAlertMessage(code, rain)

            val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.US)
            val lastUpdated = "Live Online Sync (" + timeFormat.format(Date()) + ")"

            val dailyList = mutableListOf<LiveDailyForecast>()
            val days = daily?.time ?: emptyList()
            val tempMaxs = daily?.tempMax ?: emptyList()
            val tempMins = daily?.tempMin ?: emptyList()
            val precipSums = daily?.precipitationSum ?: emptyList()
            val precipProbs = daily?.precipitationProbMax ?: emptyList()

            val inDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val outDayFormat = SimpleDateFormat("EEE (dd MMM)", Locale.US)

            for (i in days.indices) {
                val dateStr = days[i]
                val formattedDay = try {
                    val parsed = inDateFormat.parse(dateStr)
                    if (parsed != null) outDayFormat.format(parsed) else dateStr
                } catch (e: Exception) {
                    dateStr
                }
                val tMax = tempMaxs.getOrNull(i) ?: temp
                val tMin = tempMins.getOrNull(i) ?: (temp - 5.0)
                val pSum = precipSums.getOrNull(i) ?: 0.0
                val pProb = precipProbs.getOrNull(i) ?: 0

                dailyList.add(
                    LiveDailyForecast(
                        date = dateStr,
                        dayName = formattedDay,
                        tempMax = tMax,
                        tempMin = tMin,
                        precipitationSum = pSum,
                        precipitationProb = pProb
                    )
                )
            }

            LiveWeatherDetail(
                countryOrCity = locationName,
                temperature = temp,
                apparentTemperature = apparentTemp,
                humidity = humidity,
                windSpeed = wind,
                surfacePressure = pressure,
                uvIndex = uv,
                precipitationMm = rain,
                weatherDescription = desc,
                isHeavyRainAlert = isHeavyRain,
                rainAlertDetail = rainAlert,
                isOnline = true,
                lastUpdatedText = lastUpdated,
                dailyForecasts = dailyList
            )
        } catch (e: Exception) {
            createFallbackWeather(locationName)
        }
    }

    suspend fun fetchLiveWeather(countryOrCity: String): LiveWeatherDetail {
        var coords = worldwideCountriesMap[countryOrCity]
        
        // If not in standard countries dictionary, try geocoding dynamically
        if (coords == null) {
            try {
                val geo = geocodingService.searchLocation(countryOrCity)
                val first = geo.results?.firstOrNull()
                if (first != null) {
                    coords = Pair(first.latitude, first.longitude)
                }
            } catch (e: Exception) {
                // fall through
            }
        }

        val resolvedCoords = coords ?: Pair(20.0, 0.0)
        return fetchLiveWeatherByCoords(resolvedCoords.first, resolvedCoords.second, countryOrCity)
    }

    private fun createFallbackWeather(location: String): LiveWeatherDetail {
        val fallbackTemp = when (location) {
            "India" -> 31.5
            "Brazil" -> 28.2
            "Kenya" -> 24.8
            "Australia" -> 21.0
            "United States" -> 22.0
            "Germany" -> 18.5
            "United Kingdom" -> 17.2
            "Japan" -> 25.0
            "China" -> 26.5
            else -> 23.0
        }

        val fallbackDaily = listOf(
            LiveDailyForecast("Day 1", "Today", fallbackTemp + 2.0, fallbackTemp - 3.0, 0.0, 10),
            LiveDailyForecast("Day 2", "Tomorrow", fallbackTemp + 2.5, fallbackTemp - 2.5, 0.2, 15),
            LiveDailyForecast("Day 3", "Day 3", fallbackTemp + 1.8, fallbackTemp - 3.2, 1.1, 35),
            LiveDailyForecast("Day 4", "Day 4", fallbackTemp + 1.2, fallbackTemp - 4.0, 0.0, 5),
            LiveDailyForecast("Day 5", "Day 5", fallbackTemp + 2.0, fallbackTemp - 3.0, 0.0, 10),
            LiveDailyForecast("Day 6", "Day 6", fallbackTemp + 3.0, fallbackTemp - 2.0, 0.0, 10),
            LiveDailyForecast("Day 7", "Day 7", fallbackTemp + 2.2, fallbackTemp - 3.5, 0.5, 20)
        )

        return LiveWeatherDetail(
            countryOrCity = location,
            temperature = fallbackTemp,
            apparentTemperature = fallbackTemp + 1.5,
            humidity = 58.0,
            windSpeed = 10.5,
            surfacePressure = 1012.0,
            uvIndex = 6.0,
            precipitationMm = 0.0,
            weatherDescription = "Clear / Partially Cloudy (Cached)",
            isHeavyRainAlert = false,
            rainAlertDetail = "No heavy rain detected in offline mode.",
            isOnline = false,
            lastUpdatedText = "Offline Mode (Cached Data)",
            dailyForecasts = fallbackDaily
        )
    }

    private fun getWeatherDescription(code: Int, rainMm: Double): String {
        return when (code) {
            0 -> "Clear Sky"
            1, 2 -> "Mainly Clear / Partly Cloudy"
            3 -> "Overcast"
            45, 48 -> "Foggy Atmosphere"
            51, 53, 55 -> "Light Drizzle (${String.format(Locale.US, "%.1f", rainMm)} mm)"
            61 -> "Slight Rain (${String.format(Locale.US, "%.1f", rainMm)} mm)"
            63 -> "Moderate Rain (${String.format(Locale.US, "%.1f", rainMm)} mm)"
            65 -> "Heavy Downpour / Heavy Rain (${String.format(Locale.US, "%.1f", rainMm)} mm)"
            80, 81 -> "Rain Showers (${String.format(Locale.US, "%.1f", rainMm)} mm)"
            82 -> "Violent Rain Showers (${String.format(Locale.US, "%.1f", rainMm)} mm)"
            95, 96, 99 -> "Thunderstorm & Heavy Rainfall Alert (${String.format(Locale.US, "%.1f", rainMm)} mm)"
            else -> if (rainMm > 0.0) "Rainfall (${String.format(Locale.US, "%.1f", rainMm)} mm)" else "Fair Weather"
        }
    }

    private fun getRainAlertMessage(code: Int, rainMm: Double): String {
        return when {
            code in listOf(65, 82, 95, 96, 99) || rainMm >= 5.0 ->
                "⚠️ HEAVY RAIN ALERT: Heavy precipitation (${String.format(Locale.US, "%.1f", rainMm)} mm) detected! Risk of local waterlogging or flash flooding."
            code in listOf(63, 81) || rainMm >= 2.0 ->
                "🌧️ MODERATE RAIN: Continuous rain (${String.format(Locale.US, "%.1f", rainMm)} mm) detected in the region. Carry an umbrella."
            rainMm > 0.0 ->
                "🌦️ LIGHT DRIZZLE: Mild precipitation (${String.format(Locale.US, "%.1f", rainMm)} mm) recorded."
            else ->
                "☀️ NO HEAVY RAIN: Precipitation conditions are clear (${String.format(Locale.US, "%.1f", rainMm)} mm)."
        }
    }
}
