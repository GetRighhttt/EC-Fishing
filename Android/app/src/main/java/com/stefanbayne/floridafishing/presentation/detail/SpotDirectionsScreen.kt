package com.stefanbayne.floridafishing.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stefanbayne.floridafishing.R
import com.stefanbayne.floridafishing.presentation.explore.SpotUiModel
import com.stefanbayne.floridafishing.presentation.theme.AtlasSymbol
import com.stefanbayne.floridafishing.presentation.theme.AtlasTheme

/**
 * Shows the driving destination and fishing area before opening Google Maps.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
@Composable
fun SpotDirectionsScreen(spot: SpotUiModel, onBack: () -> Unit, bottomPadding: Dp = 84.dp) {
    val colors = AtlasTheme.colors
    val uri = LocalUriHandler.current
    SpotPage(title = stringResource(R.string.detail_directions), onBack = onBack, bottomPadding = bottomPadding) {
        Column(
            Modifier.fillMaxWidth().background(colors.soft, RoundedCornerShape(13.dp)).padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            SpotHeading(stringResource(R.string.detail_drive_to))
            Text(spot.parking, color = colors.ink, fontSize = 17.sp, lineHeight = 21.sp, letterSpacing = 0.sp, fontWeight = FontWeight.Bold)
        }
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            SpotHeading(stringResource(R.string.detail_fishing_area))
            Text(spot.accessNote, color = colors.ink, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.sp)
        }
        SpotAction(
            title = stringResource(R.string.detail_open_maps),
            symbol = AtlasSymbol.DIRECTIONS,
            primary = true,
            onClick = { uri.openUri(spot.directionsUrl) },
        )
    }
}
