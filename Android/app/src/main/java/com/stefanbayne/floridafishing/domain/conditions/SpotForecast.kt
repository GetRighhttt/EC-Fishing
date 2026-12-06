package com.stefanbayne.floridafishing.domain.conditions

import java.time.Instant
import java.time.ZoneId

/**
 * Keeps the issue time and local zone with the remaining forecast hours for today.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
data class SpotForecast(val issued: Instant, val zone: ZoneId, val hours: List<ForecastHour>)
