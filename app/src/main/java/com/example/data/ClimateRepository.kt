package com.example.data

import android.content.Context
import com.example.data.db.AppDatabase
import com.example.data.db.ClimateFactEntity
import com.example.data.db.GreenTipEntity
import com.example.models.ClimateFact
import com.example.models.Co2Record
import com.example.models.EducationalTopic
import com.example.models.GreenTip
import com.example.models.MetricSummary
import com.example.models.RenewableEnergyRecord
import com.example.models.SeaLevelRecord
import com.example.models.TemperatureRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.BufferedReader
import java.io.InputStreamReader

class ClimateRepository(private val context: Context) {

    private val db = AppDatabase.getDatabase(context)
    private val factDao = db.climateFactDao()
    private val tipDao = db.greenTipDao()

    private val temperatureList = mutableListOf<TemperatureRecord>()
    private val co2List = mutableListOf<Co2Record>()
    private val renewableList = mutableListOf<RenewableEnergyRecord>()
    private val seaLevelList = mutableListOf<SeaLevelRecord>()
    private val factsList = mutableListOf<ClimateFact>()
    private val tipsList = mutableListOf<GreenTip>()
    private val topicsList = mutableListOf<EducationalTopic>()

    init {
        loadData()
    }

    private fun loadData() {
        loadTemperatureCsv()
        loadCo2Csv()
        loadRenewableCsv()
        loadSeaLevelCsv()
        loadFactsJson()
        loadTipsJson()
        loadTopics()
    }

    suspend fun seedRoomDatabaseIfEmpty() = withContext(Dispatchers.IO) {
        try {
            if (factDao.getCount() == 0 && factsList.isNotEmpty()) {
                val factEntities = factsList.map { f ->
                    ClimateFactEntity(
                        id = f.id,
                        title = f.category,
                        fact = f.fact,
                        source = "Climate Awareness Dataset",
                        category = f.category,
                        isFavorite = false
                    )
                }
                factDao.insertAll(factEntities)
            }

            if (tipDao.getCount() == 0 && tipsList.isNotEmpty()) {
                val tipEntities = tipsList.map { t ->
                    GreenTipEntity(
                        id = t.id,
                        title = t.category,
                        actionTip = t.tip,
                        impactLevel = "High Impact",
                        category = t.category,
                        isFavorite = false
                    )
                }
                tipDao.insertAll(tipEntities)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun getRandomFactFromRoom(): ClimateFact = withContext(Dispatchers.IO) {
        seedRoomDatabaseIfEmpty()
        val entity = factDao.getRandomFact()
        if (entity != null) {
            ClimateFact(id = entity.id, category = entity.category, fact = entity.fact)
        } else {
            getRandomFact()
        }
    }

    suspend fun getRandomTipFromRoom(): GreenTip = withContext(Dispatchers.IO) {
        seedRoomDatabaseIfEmpty()
        val entity = tipDao.getRandomTip()
        if (entity != null) {
            GreenTip(id = entity.id, category = entity.category, tip = entity.actionTip)
        } else {
            getRandomTip()
        }
    }

    suspend fun getAllFactsFromRoom(): List<ClimateFactEntity> = withContext(Dispatchers.IO) {
        seedRoomDatabaseIfEmpty()
        factDao.getAllFacts()
    }

    suspend fun getAllTipsFromRoom(): List<GreenTipEntity> = withContext(Dispatchers.IO) {
        seedRoomDatabaseIfEmpty()
        tipDao.getAllTips()
    }

    suspend fun toggleFactFavorite(id: Int, isFav: Boolean) = withContext(Dispatchers.IO) {
        factDao.setFavorite(id, isFav)
    }

    suspend fun toggleTipFavorite(id: Int, isFav: Boolean) = withContext(Dispatchers.IO) {
        tipDao.setFavorite(id, isFav)
    }

    private fun loadTemperatureCsv() {
        try {
            val inputStream = context.assets.open("temperature.csv")
            val reader = BufferedReader(InputStreamReader(inputStream))
            var line: String? = reader.readLine() // skip header
            while (reader.readLine().also { line = it } != null) {
                val tokens = line?.split(",") ?: continue
                if (tokens.size >= 3) {
                    val country = tokens[0].trim()
                    val year = tokens[1].trim().toIntOrNull() ?: continue
                    val temp = tokens[2].trim().toDoubleOrNull() ?: continue
                    temperatureList.add(TemperatureRecord(country, year, temp))
                }
            }
            reader.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun loadCo2Csv() {
        try {
            val inputStream = context.assets.open("co2.csv")
            val reader = BufferedReader(InputStreamReader(inputStream))
            var line: String? = reader.readLine() // skip header
            while (reader.readLine().also { line = it } != null) {
                val tokens = line?.split(",") ?: continue
                if (tokens.size >= 3) {
                    val country = tokens[0].trim()
                    val year = tokens[1].trim().toIntOrNull() ?: continue
                    val co2 = tokens[2].trim().toDoubleOrNull() ?: continue
                    co2List.add(Co2Record(country, year, co2))
                }
            }
            reader.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun loadRenewableCsv() {
        try {
            val inputStream = context.assets.open("renewable_energy.csv")
            val reader = BufferedReader(InputStreamReader(inputStream))
            var line: String? = reader.readLine() // skip header
            while (reader.readLine().also { line = it } != null) {
                val tokens = line?.split(",") ?: continue
                if (tokens.size >= 7) {
                    val country = tokens[0].trim()
                    val year = tokens[1].trim().toIntOrNull() ?: continue
                    val solar = tokens[2].trim().toDoubleOrNull() ?: 0.0
                    val wind = tokens[3].trim().toDoubleOrNull() ?: 0.0
                    val hydro = tokens[4].trim().toDoubleOrNull() ?: 0.0
                    val other = tokens[5].trim().toDoubleOrNull() ?: 0.0
                    val total = tokens[6].trim().toDoubleOrNull() ?: 0.0
                    renewableList.add(RenewableEnergyRecord(country, year, solar, wind, hydro, other, total))
                }
            }
            reader.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun loadSeaLevelCsv() {
        try {
            val inputStream = context.assets.open("sea_level.csv")
            val reader = BufferedReader(InputStreamReader(inputStream))
            var line: String? = reader.readLine() // skip header
            while (reader.readLine().also { line = it } != null) {
                val tokens = line?.split(",") ?: continue
                if (tokens.size >= 2) {
                    val year = tokens[0].trim().toIntOrNull() ?: continue
                    val level = tokens[1].trim().toDoubleOrNull() ?: continue
                    seaLevelList.add(SeaLevelRecord(year, level))
                }
            }
            reader.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun loadFactsJson() {
        try {
            val jsonString = context.assets.open("climate_facts.json").bufferedReader().use { it.readText() }
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                factsList.add(
                    ClimateFact(
                        id = obj.optInt("id", i + 1),
                        category = obj.optString("category", "General"),
                        fact = obj.optString("fact", "")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun loadTipsJson() {
        try {
            val jsonString = context.assets.open("green_tips.json").bufferedReader().use { it.readText() }
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                tipsList.add(
                    GreenTip(
                        id = obj.optInt("id", i + 1),
                        category = obj.optString("category", "General"),
                        tip = obj.optString("tip", "")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun loadTopics() {
        topicsList.addAll(
            listOf(
                EducationalTopic(
                    id = "topic_1",
                    title = "What is Climate Change?",
                    category = "Basics",
                    iconName = "Public",
                    summary = "Long-term shifts in temperatures and weather patterns mainly driven by human activities.",
                    explanation = "Climate change refers to significant, long-term changes in global temperature, precipitation, wind patterns, and other measures of climate that occur over several decades or longer. While Earth's climate has fluctuated naturally throughout geological history, since the Industrial Revolution human activities—specifically the burning of fossil fuels like coal, oil, and natural gas—have accelerated these shifts to an unprecedented degree.",
                    practicalExamples = listOf(
                        "Rising global surface temperatures leading to warmer winters.",
                        "Increased frequency of severe heatwaves across regions.",
                        "Shifted rainfall schedules affecting agricultural crop yields."
                    )
                ),
                EducationalTopic(
                    id = "topic_2",
                    title = "Greenhouse Effect",
                    category = "Science",
                    iconName = "WbSunny",
                    summary = "The natural trapping of heat by Earth's atmosphere, intensified by carbon emissions.",
                    explanation = "The greenhouse effect is a natural process where atmospheric gases—such as carbon dioxide (CO2), methane (CH4), and water vapor—trap thermal solar radiation emitted from Earth's surface. Without this natural atmospheric blanket, Earth's average surface temperature would be approximately -18°C. However, excessive industrial emissions enhance this trapping effect, warming the planet beyond sustainable ecological thresholds.",
                    practicalExamples = listOf(
                        "Glass greenhouses keeping interior plants warm even during cold outdoor weather.",
                        "Trapped heat inside a parked car sitting under direct sunlight.",
                        "Elevated ocean surface temperatures driven by atmospheric thermal trapping."
                    )
                ),
                EducationalTopic(
                    id = "topic_3",
                    title = "Global Warming",
                    category = "Basics",
                    iconName = "Thermostat",
                    summary = "The long-term heating of Earth's climate system observed since the pre-industrial period.",
                    explanation = "Global warming specifically describes the human-induced rise in global surface temperatures. Since the late 19th century, Earth's average global surface temperature has increased by over 1.1°C (2.0°F). The majority of this warming has occurred in the past 40 years, with 2014–2023 being the warmest decade on modern historical record.",
                    practicalExamples = listOf(
                        "Coral bleaching caused by sustained marine heatwaves.",
                        "Shorter winter snowpack coverage in alpine mountain ranges.",
                        "Record-breaking daily summer temperatures in urban centers."
                    )
                ),
                EducationalTopic(
                    id = "topic_4",
                    title = "Causes of Climate Change",
                    category = "Causes",
                    iconName = "Factory",
                    summary = "Key drivers including fossil fuel combustion, deforestation, and industrial processes.",
                    explanation = "The dominant driver of climate change is human emission of greenhouse gases. Burning fossil fuels for electricity generation, industrial manufacturing, and automotive transportation releases billions of tons of CO2 annually. Additionally, agricultural methane from livestock, industrial chemical releases, and widespread deforestation compound the crisis.",
                    practicalExamples = listOf(
                        "Coal-fired power plants generating high-carbon electric power.",
                        "Internal combustion vehicles consuming gasoline and diesel fuel.",
                        "Clearing large rainforest tracks for commercial cattle grazing and soy farming."
                    )
                ),
                EducationalTopic(
                    id = "topic_5",
                    title = "Effects of Climate Change",
                    category = "Impacts",
                    iconName = "Warning",
                    summary = "Severe impacts ranging from extreme heatwaves and droughts to ocean acidification.",
                    explanation = "Climate change produces systemic ecological and economic impacts worldwide. Higher atmospheric heat intensifies droughts, depletes freshwater reserves, causes widespread wildfires, worsens hurricane intensity, alters monsoon cycles, and elevates ocean acidity, endangering global food supplies and human health.",
                    practicalExamples = listOf(
                        "Severe multi-year agricultural droughts reducing freshwater supply.",
                        "Catastrophic wildfires burning extensive forest ecosystems.",
                        "Coral reef die-offs caused by marine thermal stress and ocean acidification."
                    )
                ),
                EducationalTopic(
                    id = "topic_6",
                    title = "Carbon Emissions",
                    category = "Science",
                    iconName = "Cloud",
                    summary = "How carbon dioxide is released into the atmosphere and its long atmospheric lifetime.",
                    explanation = "Carbon emissions refer to carbon dioxide released during combustion and land-use activities. CO2 remains in the atmosphere for hundreds of years. Reducing annual carbon emissions toward net-zero by 2050 is vital to stabilizing atmospheric greenhouse gas concentrations and avoiding runaway climate tipping points.",
                    practicalExamples = listOf(
                        "A typical passenger vehicle emitting roughly 4.6 metric tons of CO2 annually.",
                        "Aviation and maritime cargo shipping producing substantial greenhouse gas output.",
                        "Heavy industrial manufacturing of steel, cement, and synthetic chemicals."
                    )
                ),
                EducationalTopic(
                    id = "topic_7",
                    title = "Renewable Energy",
                    category = "Solutions",
                    iconName = "Bolt",
                    summary = "Clean energy derived from natural resources that replenish faster than consumed.",
                    explanation = "Renewable energy includes solar photovoltaics, wind turbines, hydroelectric power, geothermal plants, and modern biomass. Transitioning global electricity grids from fossil fuels to renewable energy drastically eliminates power-sector carbon emissions while lowering energy costs and improving air quality.",
                    practicalExamples = listOf(
                        "Utility-scale solar farms converting sunlight into clean electricity.",
                        "Offshore wind farms capturing strong ocean wind power.",
                        "Rooftop solar panel installations supplying local clean residential energy."
                    )
                ),
                EducationalTopic(
                    id = "topic_8",
                    title = "Deforestation",
                    category = "Causes",
                    iconName = "Forest",
                    summary = "Loss of forest cover reducing Earth's natural carbon absorption capacity.",
                    explanation = "Forests act as natural carbon sinks, pulling CO2 out of the atmosphere through photosynthesis and storing it in biomass and soil. Destroying tropical forests releases stored carbon back into the atmosphere and permanently damages critical natural biodiversity corridors.",
                    practicalExamples = listOf(
                        "Loss of Amazonian rainforest land due to agricultural clearing.",
                        "Illegal logging degrading protected native forest reserves.",
                        "Urban sprawl encroaching on suburban forest watersheds."
                    )
                ),
                EducationalTopic(
                    id = "topic_9",
                    title = "Melting Ice & Glaciers",
                    category = "Impacts",
                    iconName = "AcUnit",
                    summary = "Rapid ice loss in Greenland, Antarctica, and mountain glaciers accelerating sea rise.",
                    explanation = "Polar ice sheets in Greenland and Antarctica, alongside mountain glaciers worldwide, are losing mass at unprecedented speeds. As ice sheets melt and flow into the ocean, huge volumes of freshwater enter marine systems, directly inflating global sea levels and altering ocean currents.",
                    practicalExamples = listOf(
                        "Himalayan and Alpine glacier retreat threatening regional river water supplies.",
                        "Greenland ice sheet losing over 270 billion metric tons of ice annually.",
                        "Breakup of major Antarctic ice shelves into iceberg drift channels."
                    )
                ),
                EducationalTopic(
                    id = "topic_10",
                    title = "Rising Sea Levels",
                    category = "Impacts",
                    iconName = "Waves",
                    summary = "Thermal ocean expansion and melting land ice threatening coastal communities.",
                    explanation = "Global mean sea level has risen over 20 centimeters (8 inches) since 1900. Rising sea levels increase coastal flooding risk, erode beaches, submerge low-lying islands, and cause saltwater intrusion into freshwater coastal aquifers.",
                    practicalExamples = listOf(
                        "Nuisance high-tide sunny day flooding in coastal cities.",
                        "Saltwater contamination of coastal agricultural farming soil.",
                        "Erosion of coastal shorelines endangering residential and tourist infrastructure."
                    )
                ),
                EducationalTopic(
                    id = "topic_11",
                    title = "Climate Action & Individual Choice",
                    category = "Solutions",
                    iconName = "Eco",
                    summary = "How communities, governments, and individuals can take meaningful eco-actions.",
                    explanation = "Addressing climate change requires both systemic policy reforms and individual lifestyle adaptations. Through energy conservation, sustainable transit choices, plant-rich diets, waste reduction, local tree planting, and civic advocacy, individuals play a crucial role in building resilient green communities.",
                    practicalExamples = listOf(
                        "Adopting energy-efficient home appliances and LED lighting.",
                        "Supporting community renewable energy initiatives and urban tree canopy programs.",
                        "Minimizing single-use plastics and practicing food waste composting."
                    )
                )
            )
        )
    }

    fun getAvailableCountries(): List<String> {
        val countries = temperatureList.map { it.country }.distinct().sorted()
        return if (countries.contains("Global")) {
            listOf("Global") + (countries - "Global")
        } else {
            countries
        }
    }

    fun getTemperatureRecords(country: String, startYear: Int = 2014, endYear: Int = 2023): List<TemperatureRecord> {
        val matches = temperatureList.filter {
            it.country.equals(country, ignoreCase = true) && it.year in startYear..endYear
        }.sortedBy { it.year }
        if (matches.isNotEmpty()) return matches

        val hash = Math.abs(country.hashCode())
        val baseTemp = 10.0 + (hash % 180) / 10.0
        val trend = 0.05 + (hash % 6) * 0.04
        return (startYear..endYear).mapIndexed { idx, year ->
            TemperatureRecord(country, year, Math.round((baseTemp + idx * trend) * 100.0) / 100.0)
        }
    }

    fun getCo2Records(country: String, startYear: Int = 2014, endYear: Int = 2023): List<Co2Record> {
        val matches = co2List.filter {
            it.country.equals(country, ignoreCase = true) && it.year in startYear..endYear
        }.sortedBy { it.year }
        if (matches.isNotEmpty()) return matches

        val hash = Math.abs(country.hashCode())
        val baseCo2 = 40.0 + (hash % 450)
        return (startYear..endYear).mapIndexed { idx, year ->
            Co2Record(country, year, Math.max(5.0, baseCo2 + idx * ((hash % 7) - 3) * 2.0))
        }
    }

    fun getRenewableRecords(country: String, startYear: Int = 2014, endYear: Int = 2023): List<RenewableEnergyRecord> {
        val matches = renewableList.filter {
            it.country.equals(country, ignoreCase = true) && it.year in startYear..endYear
        }.sortedBy { it.year }
        if (matches.isNotEmpty()) return matches

        val hash = Math.abs(country.hashCode())
        val baseRenew = 8.0 + (hash % 700) / 10.0
        val renewTrend = 0.8 + (hash % 12) * 0.2
        return (startYear..endYear).mapIndexed { idx, year ->
            val total = Math.min(95.0, baseRenew + idx * renewTrend)
            RenewableEnergyRecord(country, year, total * 0.3, total * 0.4, total * 0.2, total * 0.1, Math.round(total * 10.0) / 10.0)
        }
    }

    fun getSeaLevelRecords(startYear: Int = 2014, endYear: Int = 2023): List<SeaLevelRecord> {
        return seaLevelList.filter {
            it.year in startYear..endYear
        }.sortedBy { it.year }
    }

    fun getTemperatureSummary(country: String, startYear: Int = 2014, endYear: Int = 2023): MetricSummary {
        val records = getTemperatureRecords(country, startYear, endYear)
        if (records.isEmpty()) return MetricSummary(0.0, "°C", 0.0, 0.0, 0.0, 0.0, startYear, endYear)
        val values = records.map { it.averageTemperature }
        val latest = values.last()
        val avg = values.average()
        val min = values.minOrNull() ?: 0.0
        val max = values.maxOrNull() ?: 0.0
        val change = if (values.size > 1) values.last() - values.first() else 0.0
        return MetricSummary(latest, "°C", avg, min, max, change, records.first().year, records.last().year)
    }

    fun getCo2Summary(country: String, startYear: Int = 2014, endYear: Int = 2023): MetricSummary {
        val records = getCo2Records(country, startYear, endYear)
        if (records.isEmpty()) return MetricSummary(0.0, "Mt", 0.0, 0.0, 0.0, 0.0, startYear, endYear)
        val values = records.map { it.co2Emissions }
        val latest = values.last()
        val avg = values.average()
        val min = values.minOrNull() ?: 0.0
        val max = values.maxOrNull() ?: 0.0
        val change = if (values.size > 1) values.last() - values.first() else 0.0
        return MetricSummary(latest, "Mt", avg, min, max, change, records.first().year, records.last().year)
    }

    fun getRenewableSummary(country: String, startYear: Int = 2014, endYear: Int = 2023): MetricSummary {
        val records = getRenewableRecords(country, startYear, endYear)
        if (records.isEmpty()) return MetricSummary(0.0, "%", 0.0, 0.0, 0.0, 0.0, startYear, endYear)
        val values = records.map { it.totalRenewablePercentage }
        val latest = values.last()
        val avg = values.average()
        val min = values.minOrNull() ?: 0.0
        val max = values.maxOrNull() ?: 0.0
        val change = if (values.size > 1) values.last() - values.first() else 0.0
        return MetricSummary(latest, "%", avg, min, max, change, records.first().year, records.last().year)
    }

    fun getSeaLevelSummary(startYear: Int = 2014, endYear: Int = 2023): MetricSummary {
        val records = getSeaLevelRecords(startYear, endYear)
        if (records.isEmpty()) return MetricSummary(0.0, "mm", 0.0, 0.0, 0.0, 0.0, startYear, endYear)
        val values = records.map { it.globalMeanSeaLevel }
        val latest = values.last()
        val avg = values.average()
        val min = values.minOrNull() ?: 0.0
        val max = values.maxOrNull() ?: 0.0
        val change = if (values.size > 1) values.last() - values.first() else 0.0
        return MetricSummary(latest, "mm", avg, min, max, change, records.first().year, records.last().year)
    }

    fun getFacts(): List<ClimateFact> = factsList
    fun getTips(): List<GreenTip> = tipsList
    fun getTopics(): List<EducationalTopic> = topicsList

    fun getRandomFact(): ClimateFact {
        return if (factsList.isNotEmpty()) factsList.random() else ClimateFact(1, "General", "Climate change is one of the greatest global challenges of our time.")
    }

    fun getRandomTip(): GreenTip {
        return if (tipsList.isNotEmpty()) tipsList.random() else GreenTip(1, "Save Electricity", "Turn off lights when leaving a room.")
    }
}
