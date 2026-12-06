package com.stefanbayne.floridafishing.domain.conditions

/**
 * Loads each set of conditions using the public spot coordinate or its named NOAA station.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
interface ConditionsRepository {
    suspend fun forecast(latitude: Double, longitude: Double): SpotForecast
    suspend fun activeAlerts(latitude: Double, longitude: Double): List<SpotWeatherAlert>
    suspend fun predictions(stationId: String, hourly: Boolean): TideDay
}
