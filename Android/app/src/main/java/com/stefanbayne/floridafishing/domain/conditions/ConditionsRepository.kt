package com.stefanbayne.floridafishing.domain.conditions

import java.time.LocalDate
import java.time.ZoneId

/**
 * Loads each set of conditions using the public spot coordinate or its named NOAA station.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
interface ConditionsRepository {
    suspend fun forecast(latitude: Double, longitude: Double, firstDate: LocalDate, zone: ZoneId, refresh: Boolean = false): SpotForecast
    suspend fun activeAlerts(latitude: Double, longitude: Double): List<SpotWeatherAlert>
    suspend fun predictions(stationId: String, hourly: Boolean, date: LocalDate, zone: ZoneId, refresh: Boolean = false): TideDay
    suspend fun water(stationId: String, reportsSalinity: Boolean): WaterObservation
}
