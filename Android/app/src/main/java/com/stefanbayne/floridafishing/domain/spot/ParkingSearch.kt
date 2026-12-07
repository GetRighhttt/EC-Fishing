package com.stefanbayne.floridafishing.domain.spot

/**
 * Finds a nearby match for the catalog's driving destination when it has no parking pin.
 *
 * @author Stefan Bayne
 * @since 2026-12-07
 */
fun interface ParkingSearch {
    suspend fun find(query: String, near: FishingSpot.Coordinate): FishingSpot.Coordinate?
}
