package com.stefanbayne.floridafishing.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.stefanbayne.floridafishing.R
import com.stefanbayne.floridafishing.domain.spot.ParkingSearch
import com.stefanbayne.floridafishing.presentation.detail.SpotDirectionsViewModel.ParkingState
import com.stefanbayne.floridafishing.presentation.explore.ParkingMap
import com.stefanbayne.floridafishing.presentation.explore.SpotUiModel
import com.stefanbayne.floridafishing.presentation.theme.AtlasIcon
import com.stefanbayne.floridafishing.presentation.theme.AtlasSymbol
import com.stefanbayne.floridafishing.presentation.theme.AtlasTheme
import com.stefanbayne.floridafishing.presentation.theme.FishingProgress

/**
 * Shows the driving destination and fishing area before opening Google Maps.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
@Composable
internal fun SpotDirectionsScreen(
    spot: SpotUiModel,
    parkingSearch: ParkingSearch,
    satellite: Boolean,
    onBack: () -> Unit,
    bottomPadding: Dp,
) {
    val colors = AtlasTheme.colors
    val uri = LocalUriHandler.current
    val model = viewModel<SpotDirectionsViewModel>(viewModelStoreOwner = rememberViewModelStoreOwner(), key = spot.id) {
        SpotDirectionsViewModel(spot, parkingSearch)
    }
    val parkingState by model.state.collectAsStateWithLifecycle()
    val pin = parkingState as? ParkingState.Pin
    val parkingLabel = stringResource(if (pin?.approximate == true) R.string.directions_parking_area else R.string.detail_parking)
    SpotPage(title = stringResource(R.string.detail_directions), onBack = onBack, bottomPadding = bottomPadding) {
        Column(
            Modifier.fillMaxWidth().background(colors.soft, RoundedCornerShape(13.dp)).padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            SpotHeading(stringResource(R.string.directions_from))
            SpotBody(stringResource(R.string.directions_current_location), muted = true)
            HorizontalDivider(Modifier.padding(vertical = 4.dp), color = colors.line)
            SpotHeading(stringResource(R.string.detail_drive_to))
            Text(spot.parking, color = colors.ink, fontSize = 17.sp, lineHeight = 21.sp, letterSpacing = 0.sp, fontWeight = FontWeight.Bold)
        }
        SpotAction(
            title = stringResource(R.string.detail_open_maps),
            symbol = AtlasSymbol.DIRECTIONS,
            primary = true,
            onClick = { uri.openUri(spot.directionsUrl) },
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ParkingMap(
                spot, pin?.coordinate, parkingLabel, satellite,
                Modifier.fillMaxWidth().height(210.dp).clip(RoundedCornerShape(13.dp)),
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    AtlasIcon(AtlasSymbol.WAVE, Modifier.size(16.dp), colors.accent)
                    Text(stringResource(R.string.directions_fishing_pin), color = colors.accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                if (pin != null) {
                    Text(stringResource(R.string.directions_parking_key, parkingLabel), color = colors.signal, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            when (val parking = parkingState) {
                ParkingState.Loading -> FishingProgress(stringResource(R.string.directions_finding_parking), compact = true)
                is ParkingState.Failed -> {
                    RequestGuidance(parking.reason)
                    SpotBody(stringResource(R.string.directions_parking_failed), compact = true, muted = true)
                    SpotTextAction(stringResource(R.string.detail_try_again), onClick = model::findParking)
                }
                ParkingState.Unavailable -> SpotBody(stringResource(R.string.directions_no_parking_pin), compact = true, muted = true)
                is ParkingState.Pin -> if (pin?.approximate == true) {
                    SpotBody(stringResource(R.string.directions_approximate_pin), compact = true, muted = true)
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            SpotHeading(stringResource(R.string.detail_fishing_area))
            SpotBody(spot.accessNote)
        }
    }
}
