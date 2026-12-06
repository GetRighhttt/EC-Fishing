package com.stefanbayne.floridafishing.domain.conditions

import java.time.Instant

/**
 * Describes a current NWS notice and when its status should expire.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
data class SpotWeatherAlert(
    val id: String,
    val title: String,
    val headline: String?,
    val ends: Instant,
)
