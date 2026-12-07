package com.stefanbayne.floridafishing.presentation.explore

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Retains the camera across tab changes without writing a visitor's location to disk.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
internal class ExploreMapState {
    var framedSpots by mutableStateOf<List<String>?>(null)
    var viewport by mutableStateOf(MapViewport.launch)
    var requestedViewport by mutableStateOf<MapViewport?>(null)
}
