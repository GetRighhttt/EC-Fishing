package com.stefanbayne.floridafishing.domain.conditions

import java.time.Instant

/**
 * Keeps the measurement time for each NOAA sensor because readings can arrive independently.
 *
 * @author Stefan Bayne
 * @since 2026-12-07
 */
data class WaterObservation(
    val levelInFeet: Reading?,
    val temperatureInFahrenheit: Reading?,
    val salinity: Reading?,
) {
    data class Reading(val value: Double, val measuredAt: Instant)
}
