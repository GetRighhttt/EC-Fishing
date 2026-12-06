package com.stefanbayne.floridafishing.domain.spot

/**
 * Supplies the checked spots independently of the map and conditions services.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
fun interface SpotCatalog {
    suspend fun load(): List<FishingSpot>
}
