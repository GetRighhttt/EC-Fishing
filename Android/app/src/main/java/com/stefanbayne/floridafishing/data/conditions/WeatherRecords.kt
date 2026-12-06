package com.stefanbayne.floridafishing.data.conditions

import java.time.Instant
import java.time.OffsetDateTime
import org.json.JSONObject

/**
 * Decodes the NWS forecast and alert fields used by the app.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
internal object WeatherRecords {
    data class Point(val forecastHourly: String, val timeZone: String)
    data class Forecast(val generatedAt: Instant, val periods: List<Period>)
    data class Period(
        val start: Instant,
        val end: Instant,
        val temperature: Int,
        val temperatureUnit: String,
        val shortForecast: String,
        val windSpeed: String,
        val windDirection: String,
        val precipitation: Int?,
    )

    data class Alert(
        val id: String,
        val event: String,
        val headline: String?,
        val expires: Instant,
        val ends: Instant?,
    )

    fun point(json: JSONObject): Point {
        val properties = json.getJSONObject("properties")
        return Point(properties.getString("forecastHourly"), properties.getString("timeZone"))
    }

    fun forecast(json: JSONObject): Forecast {
        val properties = json.getJSONObject("properties")
        val periods = properties.getJSONArray("periods")
        return Forecast(
            instant(properties.getString("generatedAt")),
            List(periods.length()) { index ->
                val period = periods.getJSONObject(index)
                val precipitation = period.optJSONObject("probabilityOfPrecipitation")
                Period(
                    start = instant(period.getString("startTime")),
                    end = instant(period.getString("endTime")),
                    temperature = period.getInt("temperature"),
                    temperatureUnit = period.getString("temperatureUnit"),
                    shortForecast = period.getString("shortForecast"),
                    windSpeed = period.getString("windSpeed"),
                    windDirection = period.getString("windDirection"),
                    precipitation = precipitation?.takeUnless { it.isNull("value") }?.getInt("value"),
                )
            },
        )
    }

    fun alerts(json: JSONObject): List<Alert> {
        val features = json.getJSONArray("features")
        return List(features.length()) { index ->
            val feature = features.getJSONObject(index)
            val properties = feature.getJSONObject("properties")
            Alert(
                id = feature.getString("id"),
                event = properties.getString("event"),
                headline = properties.optionalString("headline"),
                expires = instant(properties.getString("expires")),
                ends = properties.optionalString("ends")?.let(::instant),
            )
        }
    }

    private fun JSONObject.optionalString(key: String): String? = if (isNull(key)) null else getString(key)

    private fun instant(value: String): Instant = OffsetDateTime.parse(value).toInstant()
}
