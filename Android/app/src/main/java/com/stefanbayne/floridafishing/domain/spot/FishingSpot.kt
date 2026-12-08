package com.stefanbayne.floridafishing.domain.spot

import java.time.ZoneId

/**
 * Public access details and the coordinates used to show the fishing area.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
data class FishingSpot(
    val id: String,
    val name: String,
    val town: String,
    val region: Region,
    val access: Access,
    val coordinate: Coordinate,
    val parking: String,
    val directionsQuery: String,
    val parkingCoordinate: Coordinate?,
    val fees: String,
    val hours: String,
    val license: String,
    val licenseCovered: Boolean,
    val accessNote: String,
    val sources: List<String>,
    val checkedOn: String,
    val tideStation: TideStation?,
    val waterStation: WaterStation?,
    val hasFreeEntry: Boolean = false,
    val hasAccessibleFishingArea: Boolean = false,
) {
    data class Coordinate(val latitude: Double, val longitude: Double)

    enum class Access(val title: String) {
        PIER("Pier"),
        SHORE("Shore"),
    }

    enum class Region(val catalogKey: String, val title: String) {
        NORTHWEST_FLORIDA("northwestFlorida", "Northwest Florida"),
        BIG_BEND("bigBend", "Big Bend & Nature Coast"),
        TAMPA_BAY("tampaBay", "Tampa Bay"),
        SOUTHWEST_FLORIDA("southwestFlorida", "Southwest Florida"),
        FLORIDA_KEYS("floridaKeys", "Florida Keys"),
        SOUTHEAST_FLORIDA("southeastFlorida", "Southeast Florida"),
        SPACE_AND_TREASURE_COASTS("spaceAndTreasureCoasts", "Space & Treasure Coasts"),
        NORTHEAST_FLORIDA("northeastFlorida", "Northeast Florida");

        val timeZone: ZoneId get() = ZoneId.of(if (this == NORTHWEST_FLORIDA) "America/Chicago" else "America/New_York")
    }

    data class WaterStation(val id: String, val name: String, val reportsSalinity: Boolean)
    data class TideStation(val id: String, val name: String, val hourly: Boolean)
}
