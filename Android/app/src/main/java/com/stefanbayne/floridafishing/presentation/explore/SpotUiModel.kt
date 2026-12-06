package com.stefanbayne.floridafishing.presentation.explore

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
) {
    val accessTitle: String get() = access.title
}
