package com.stefanbayne.floridafishing.domain.location

/**
 * Requests a single approximate foreground fix for the map.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
fun interface SpotLocationSource {
    suspend fun find(): Result

    sealed interface Result {
        data class Found(val latitude: Double, val longitude: Double) : Result
        data object Denied : Result
        data object Unavailable : Result
    }
}
