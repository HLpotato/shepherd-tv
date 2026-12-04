package com.shepherdtv.launcher.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.roundToInt

data class WeatherSnapshot(
    val temperatureDisplay: String,
    val conditionLabel: String,
    val cityLabel: String
)

object WeatherService {
    suspend fun fetch(
        latitude: Double,
        longitude: Double,
        useFahrenheit: Boolean,
        cityLabel: String
    ): WeatherSnapshot? = withContext(Dispatchers.IO) {
        if (latitude == 0.0 && longitude == 0.0) return@withContext null
        try {
            val unit = if (useFahrenheit) "fahrenheit" else "celsius"
            val url = URL(
                "https://api.open-meteo.com/v1/forecast?latitude=$latitude&longitude=$longitude&current=temperature_2m,weather_code&temperature_unit=$unit"
            )
            val conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 5000
                readTimeout = 5000
            }
            if (conn.responseCode != 200) return@withContext null
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val current = JSONObject(body).getJSONObject("current")
            val temp = current.getDouble("temperature_2m").roundToInt()
            val code = current.getInt("weather_code")
            val unitSymbol = if (useFahrenheit) "°F" else "°C"
            WeatherSnapshot(
                temperatureDisplay = "$temp$unitSymbol",
                conditionLabel = describeWmoCode(code),
                cityLabel = cityLabel
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun describeWmoCode(code: Int): String = when (code) {
        0 -> "Clear"
        1, 2, 3 -> "Partly Cloudy"
        45, 48 -> "Foggy"
        51, 53, 55, 61, 63, 65 -> "Rain"
        71, 73, 75 -> "Snow"
        80, 81, 82 -> "Showers"
        95, 96, 99 -> "Thunderstorm"
        else -> "Fair"
    }
}
