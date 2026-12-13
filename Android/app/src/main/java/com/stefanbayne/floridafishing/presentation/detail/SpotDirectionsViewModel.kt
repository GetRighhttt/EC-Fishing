package com.stefanbayne.floridafishing.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stefanbayne.floridafishing.data.spot.BundledFishingAccess
import com.stefanbayne.floridafishing.domain.spot.FishingAccessArea
import com.stefanbayne.floridafishing.domain.spot.FishingSpot.Coordinate
import com.stefanbayne.floridafishing.domain.spot.ParkingSearch
import com.stefanbayne.floridafishing.presentation.explore.SpotUiModel
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

/**
 * Uses the catalog pin when available and marks a geocoded parking area as approximate.
 *
 * @author Stefan Bayne
 * @since 2026-12-07
 */
internal class SpotDirectionsViewModel(
    private val spot: SpotUiModel,
    private val search: ParkingSearch,
    accessCatalog: BundledFishingAccess,
) : ViewModel() {
    sealed interface ParkingState {
        data object Loading : ParkingState
        data object Unavailable : ParkingState
        data class Failed(val reason: ConditionsLoad.FailureReason) : ParkingState
        data class Pin(val coordinate: Coordinate, val approximate: Boolean) : ParkingState
    }

    private val parking = MutableStateFlow<ParkingState>(
        spot.parkingCoordinate?.let { ParkingState.Pin(it, approximate = false) } ?: ParkingState.Loading,
    )
    val state = parking.asStateFlow()
    private val access = MutableStateFlow<FishingAccessArea?>(null)
    val fishingAccess = access.asStateFlow()
    private var request: Job? = null

    init {
        if (spot.parkingCoordinate == null) findParking()
        viewModelScope.launch { access.value = accessCatalog.area(spot.id) }
    }

    fun findParking() {
        if (request?.isActive == true) return
        parking.value = ParkingState.Loading
        request = viewModelScope.launch {
            parking.value = try {
                val pin = withTimeout(12_000) {
                    search.find(spot.directionsQuery, Coordinate(spot.latitude, spot.longitude))
                }
                pin?.let { ParkingState.Pin(it, approximate = true) } ?: ParkingState.Unavailable
            } catch (_: TimeoutCancellationException) {
                ParkingState.Failed(ConditionsLoad.FailureReason.Timeout)
            } catch (failure: IOException) {
                ParkingState.Failed(ConditionsLoad.FailureReason.from(failure))
            }
        }
    }
}
