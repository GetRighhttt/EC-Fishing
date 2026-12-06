package com.stefanbayne.floridafishing.presentation.explore

/**
 * Keeps the camera where the reader left it when a tab or detail covers Explore.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
internal data class MapViewport(
    val latitude: Double,
    val longitude: Double,
    val zoom: Double,
) {
    companion object {
        val launch = MapViewport(30.407, -86.605, 10.90)
        fun withinSpot(spot: SpotUiModel) = MapViewport(spot.latitude, spot.longitude, 13.75)
        fun withinLocation(location: LocationUiState.Found) =
            MapViewport(location.latitude, location.longitude, 12.60)
    }
}
