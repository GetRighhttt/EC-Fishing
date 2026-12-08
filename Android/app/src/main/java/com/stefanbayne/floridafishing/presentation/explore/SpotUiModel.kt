package com.stefanbayne.floridafishing.presentation.explore

import com.stefanbayne.floridafishing.domain.spot.FishingSpot
import java.time.ZoneId

/**
 * Keeps the map pin coordinates and the driving destination separate.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
data class SpotUiModel(
    val id: String,
    val name: String,
    val town: String,
    val access: SpotAccessUi,
    val latitude: Double,
    val longitude: Double,
    val parking: String,
    val directionsQuery: String,
    val directionsUrl: String,
    val fees: String,
    val hours: String,
    val license: String,
    val licenseCovered: Boolean,
    val accessNote: String,
    val sources: List<String>,
    val checkedOn: String,
    val tideStation: TideStationUi?,
    val region: FishingSpot.Region = FishingSpot.Region.NORTHWEST_FLORIDA,
    val parkingCoordinate: FishingSpot.Coordinate? = null,
    val waterStation: FishingSpot.WaterStation? = null,
    val hasFreeEntry: Boolean = false,
    val hasAccessibleFishingArea: Boolean = false,
) {
    val timeZone: ZoneId get() = region.timeZone
    val accessTitle: String get() = access.title
}
