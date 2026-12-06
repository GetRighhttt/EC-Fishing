package com.stefanbayne.floridafishing.domain.conditions

import java.time.Instant

/**
 * Describes one forecast period, including whether NWS returned a rain chance.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
data class ForecastHour(
    val start: Instant,
    val temperature: Int,
    val unit: String,
    val summary: String,
    val windSpeed: String,
    val windDirection: String,
    val rainChance: Int?,
)
