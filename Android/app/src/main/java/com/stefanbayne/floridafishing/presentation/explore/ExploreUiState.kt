package com.stefanbayne.floridafishing.presentation.explore

import com.stefanbayne.floridafishing.domain.spot.FishingSpot

/**
 * Keeps catalog results, the selected spot, and bookmarks in sync.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
data class ExploreUiState(
    val catalog: CatalogUiState = CatalogUiState.Loading,
    val region: FishingSpot.Region? = FishingSpot.Region.NORTHWEST_FLORIDA,
    val town: String? = null,
    val towns: List<String> = emptyList(),
    val satellite: Boolean = false,
    val query: String = "",
    val filter: ExploreFilter = ExploreFilter.ALL,
    val freeEntryOnly: Boolean = false,
    val accessibleFishingOnly: Boolean = false,
    val visibleSpots: List<SpotUiModel> = emptyList(),
    val selectedSpot: SpotUiModel? = null,
    val savedIds: List<String> = emptyList(),
    val savedSpots: List<SpotUiModel> = emptyList(),
    val hasUnavailableSavedSpots: Boolean = false,
    val appearance: AppearanceUi = AppearanceUi.SYSTEM,
    val locationStatus: LocationUiState = LocationUiState.Idle,
) {
    val hasFilters: Boolean
        get() = town != null || filter != ExploreFilter.ALL || freeEntryOnly || accessibleFishingOnly

    sealed interface CatalogUiState {
        data object Loading : CatalogUiState
        data object Failed : CatalogUiState
        data object Ready : CatalogUiState
    }
}
