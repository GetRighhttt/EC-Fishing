package com.stefanbayne.floridafishing.presentation.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.stefanbayne.floridafishing.R
import com.stefanbayne.floridafishing.domain.spot.FishingSpot
import com.stefanbayne.floridafishing.presentation.explore.SpotUiModel
import okhttp3.HttpUrl.Companion.toHttpUrl

/**
 * Builds Google Maps handoffs using public catalog places and visitor-selected searches.
 *
 * @author Stefan Bayne
 * @since 2026-12-08
 */
internal object VisitMaps {
    fun walking(spot: SpotUiModel, parking: FishingSpot.Coordinate): String =
        "https://www.google.com/maps/dir/".toHttpUrl().newBuilder()
            .addQueryParameter("api", "1")
            .addQueryParameter("origin", "${parking.latitude},${parking.longitude}")
            .addQueryParameter("destination", "${spot.latitude},${spot.longitude}")
            .addQueryParameter("travelmode", "walking")
            .build().toString()

    fun nearby(query: String): String =
        "https://www.google.com/maps/search/".toHttpUrl().newBuilder()
            .addQueryParameter("api", "1")
            .addQueryParameter("query", query)
            .build().toString()
}

@Composable
internal fun NearbyEssentials(spot: SpotUiModel) {
    var expanded by rememberSaveable(spot.id) { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        ExpandableForecastButton(stringResource(R.string.nearby_essentials), expanded) { expanded = !expanded }
        if (expanded) {
            SpotBody(stringResource(R.string.nearby_maps_detail), muted = true)
            for (category in listOf(R.string.nearby_restrooms, R.string.nearby_parking, R.string.nearby_bait)) {
                val label = stringResource(category)
                val query = stringResource(R.string.nearby_search, label, spot.name, spot.town)
                OfficialLink(label, VisitMaps.nearby(query))
            }
        }
    }
}
