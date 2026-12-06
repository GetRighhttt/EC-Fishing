package com.stefanbayne.floridafishing.presentation.explore

/**
 * Shows progress and gives Explore a one-time location to center on.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
sealed interface LocationUiState {
    data object Idle : LocationUiState
    data object RequestingPermission : LocationUiState
    data object Finding : LocationUiState
    data object Denied : LocationUiState
    data object Unavailable : LocationUiState
    data class Found(val latitude: Double, val longitude: Double) : LocationUiState
}
