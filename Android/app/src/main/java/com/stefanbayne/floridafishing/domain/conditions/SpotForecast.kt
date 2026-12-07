package com.stefanbayne.floridafishing.domain.conditions

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Groups forecast hours by the calendar date at the fishing spot.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
data class SpotForecast(val issued: Instant, val zone: ZoneId, val hours: List<ForecastHour>) {
    fun hoursFor(date: LocalDate): List<ForecastHour> = hours.filter { it.start.atZone(zone).toLocalDate() == date }
}
