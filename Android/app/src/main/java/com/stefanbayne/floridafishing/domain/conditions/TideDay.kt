package com.stefanbayne.floridafishing.domain.conditions

import java.time.Instant
import java.time.ZoneId

/**
 * Holds a Florida local day of NOAA events and any supported hourly samples.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
data class TideDay(
    val start: Instant,
    val end: Instant,
    val samples: List<TidePoint>,
    val events: List<TidePoint>,
    val isPartial: Boolean = false,
    val zone: ZoneId = FloridaZone,
    val partialFailure: Throwable? = null,
) {
    companion object {
        val FloridaZone: ZoneId = ZoneId.of("America/Chicago")
    }
}
