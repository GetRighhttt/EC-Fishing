package com.stefanbayne.floridafishing.domain.conditions

import java.time.Instant

/**
 * Describes a current NWS notice and its end time when the service reports one.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
data class SpotWeatherAlert(
    val id: String,
    val title: String,
    val headline: String?,
    val ends: Instant?,
)
