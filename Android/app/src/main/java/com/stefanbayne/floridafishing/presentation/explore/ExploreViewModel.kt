package com.stefanbayne.floridafishing.presentation.explore

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stefanbayne.floridafishing.domain.location.SpotLocationSource
import com.stefanbayne.floridafishing.domain.spot.FishingSpot
import com.stefanbayne.floridafishing.domain.spot.SpotCatalog
import com.stefanbayne.floridafishing.domain.spot.SpotPreferences
import com.stefanbayne.floridafishing.presentation.explore.ExploreUiState.CatalogUiState
import java.text.Normalizer
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Keeps the same search, map selection, and bookmarks across the app.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
class ExploreViewModel(
    private val catalog: SpotCatalog,
    private val preferences: SpotPreferences,
    private val location: SpotLocationSource,
    private val savedState: SavedStateHandle = SavedStateHandle(),
) : ViewModel() {
    private val restoredRegion = savedState.get<String>("region")
    private val mutableState = MutableStateFlow(
        ExploreUiState(
            region = if (restoredRegion == "") null else FishingSpot.Region.entries.firstOrNull {
                it.name == restoredRegion
            } ?: FishingSpot.Region.NORTHWEST_FLORIDA,
            town = savedState["town"],
            query = savedState["query"] ?: "",
            filter = ExploreFilter.entries.firstOrNull { it.name == savedState.get<String>("filter") } ?: ExploreFilter.ALL,
            freeEntryOnly = savedState["freeEntryOnly"] ?: false,
            accessibleFishingOnly = savedState["accessibleFishingOnly"] ?: false,
            savedIds = preferences.savedIds,
            appearance = preferences.appearance.toUi(),
            satellite = preferences.satellite,
        ),
    )
    val state = mutableState.asStateFlow()

    private var allSpots = emptyList<SpotUiModel>()
    private var catalogRequest: Job? = null
    private var locationRequest: Job? = null

    init {
        reloadCatalog()
    }

    fun reloadCatalog() {
        if (catalogRequest?.isActive == true) return
        catalogRequest = viewModelScope.launch {
            mutableState.update { it.copy(catalog = CatalogUiState.Loading) }
            try {
                allSpots = catalog.load().map { it.toUi() }
                mutableState.update { it.copy(catalog = CatalogUiState.Ready).withVisibleSpots().withSavedSpots() }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                mutableState.update { it.copy(catalog = CatalogUiState.Failed) }
            }
        }
    }

    fun updateQuery(query: String) {
        savedState["query"] = query
        mutableState.update { it.copy(query = query).withVisibleSpots() }
    }

    fun selectFilter(filter: ExploreFilter) {
        savedState["filter"] = filter.name
        mutableState.update { it.copy(filter = filter).withVisibleSpots() }
    }

    fun setFreeEntryOnly(enabled: Boolean) {
        savedState["freeEntryOnly"] = enabled
        mutableState.update { it.copy(freeEntryOnly = enabled).withVisibleSpots() }
    }

    fun setAccessibleFishingOnly(enabled: Boolean) {
        savedState["accessibleFishingOnly"] = enabled
        mutableState.update { it.copy(accessibleFishingOnly = enabled).withVisibleSpots() }
    }

    fun selectRegion(region: FishingSpot.Region?) {
        savedState["region"] = region?.name.orEmpty()
        savedState.remove<String>("town")
        savedState.remove<String>("query")
        mutableState.update { it.copy(region = region, town = null, query = "").withVisibleSpots() }
    }

    fun selectTown(town: String?) {
        savedState["town"] = town
        mutableState.update { it.copy(town = town).withVisibleSpots() }
    }

    fun clearFilters() {
        savedState.remove<String>("town")
        savedState.remove<String>("filter")
        savedState.remove<Boolean>("freeEntryOnly")
        savedState.remove<Boolean>("accessibleFishingOnly")
        mutableState.update {
            it.copy(town = null, filter = ExploreFilter.ALL, freeEntryOnly = false, accessibleFishingOnly = false)
                .withVisibleSpots()
        }
    }

    fun setSatellite(enabled: Boolean) {
        preferences.satellite = enabled
        mutableState.update { it.copy(satellite = enabled) }
    }

    fun selectSpot(id: String) {
        mutableState.update { state ->
            state.visibleSpots.firstOrNull { it.id == id }
                ?.let { state.copy(selectedSpot = it) } ?: state
        }
        savedState["selectedSpot"] = state.value.selectedSpot?.id
    }

    fun spot(id: String): SpotUiModel? = allSpots.firstOrNull { it.id == id }


    fun toggleSaved(id: String) {
        val previous = state.value.savedIds
        val ids = if (id in previous) previous - id else listOf(id) + previous
        preferences.savedIds = ids
        mutableState.update { it.copy(savedIds = ids).withSavedSpots() }
    }

    fun setAppearance(choice: AppearanceUi) {
        preferences.appearance = when (choice) {
            AppearanceUi.SYSTEM -> SpotPreferences.Appearance.SYSTEM
            AppearanceUi.LIGHT -> SpotPreferences.Appearance.LIGHT
            AppearanceUi.DARK -> SpotPreferences.Appearance.DARK
        }
        mutableState.update { it.copy(appearance = choice) }
    }

    fun requestingLocationPermission() {
        mutableState.update { it.copy(locationStatus = LocationUiState.RequestingPermission) }
    }

    fun locationPermissionResult(granted: Boolean) {
        if (granted) findLocation() else mutableState.update { it.copy(locationStatus = LocationUiState.Denied) }
    }

    fun findLocation() {
        if (locationRequest?.isActive == true) return
        locationRequest = viewModelScope.launch {
            mutableState.update { it.copy(locationStatus = LocationUiState.Finding) }
            val status = when (val result = location.find()) {
                is SpotLocationSource.Result.Found -> LocationUiState.Found(result.latitude, result.longitude)
                SpotLocationSource.Result.Denied -> LocationUiState.Denied
                SpotLocationSource.Result.Unavailable -> LocationUiState.Unavailable
            }
            mutableState.update { it.copy(locationStatus = status) }
        }
    }

    fun cancelLocationRequest() {
        locationRequest?.cancel()
        locationRequest = null
        mutableState.update { state ->
            when (state.locationStatus) {
                LocationUiState.Finding, is LocationUiState.Found -> state.copy(locationStatus = LocationUiState.Idle)
                else -> state
            }
        }
    }

    fun consumeLocation() {
        mutableState.update { state ->
            if (state.locationStatus is LocationUiState.Found) state.copy(locationStatus = LocationUiState.Idle)
            else state
        }
    }

    private fun ExploreUiState.withVisibleSpots(): ExploreUiState {
        val words = query.trim().split(Regex("\\s+")).filter(String::isNotEmpty).map(String::searchText)
        val inScope = if (region == null || words.isNotEmpty()) allSpots else allSpots.filter { it.region == region }
        val filtered = inScope.filter { spot ->
            val searchable = "${spot.name} ${spot.town} ${spot.region.title} ${spot.directionsQuery} ${spot.accessTitle}".searchText()
            val matchesFilter = when (filter) {
                ExploreFilter.ALL -> true
                ExploreFilter.PIER -> spot.access == SpotAccessUi.PIER
                ExploreFilter.SHORE -> spot.access == SpotAccessUi.SHORE
                ExploreFilter.LICENSE_COVERED -> spot.licenseCovered
            }
            (town == null || spot.town == town) && matchesFilter &&
                (!freeEntryOnly || spot.hasFreeEntry) &&
                (!accessibleFishingOnly || spot.hasAccessibleFishingArea) &&
                words.all(searchable::contains)
        }
        return copy(
            towns = inScope.map { it.town }.distinct().sorted(),
            visibleSpots = filtered,
            selectedSpot = filtered.firstOrNull { it.id == (selectedSpot?.id ?: savedState.get<String>("selectedSpot")) }
                ?: filtered.firstOrNull(),
        )
    }

    private fun ExploreUiState.withSavedSpots(): ExploreUiState {
        val byId = allSpots.associateBy { it.id }
        val available = savedIds.mapNotNull(byId::get)
        return copy(savedSpots = available, hasUnavailableSavedSpots = available.size != savedIds.size)
    }

    private fun SpotPreferences.Appearance.toUi(): AppearanceUi = when (this) {
        SpotPreferences.Appearance.SYSTEM -> AppearanceUi.SYSTEM
        SpotPreferences.Appearance.LIGHT -> AppearanceUi.LIGHT
        SpotPreferences.Appearance.DARK -> AppearanceUi.DARK
    }
}

private val searchMarks = Regex("\\p{M}+")
private fun String.searchText(): String =
    Normalizer.normalize(this, Normalizer.Form.NFKD).replace(searchMarks, "").lowercase(Locale.ROOT)
