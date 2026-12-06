package com.stefanbayne.floridafishing.domain.spot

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
    val access: Access,
    val coordinate: Coordinate,
    val parking: String,
    val directionsQuery: String,
    val fees: String,
    val hours: String,
    val license: String,
    val licenseCovered: Boolean,
    val accessNote: String,
    val sources: List<String>,
    val checkedOn: String,
    val tideStation: TideStation?,
) {
    data class Coordinate(val latitude: Double, val longitude: Double)

    enum class Access(val title: String) {
        PIER("Pier"),
        SHORE("Shore"),
    }

    data class TideStation(val id: String, val name: String, val hourly: Boolean)
}
