package com.stefanbayne.floridafishing.presentation.explore

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stefanbayne.floridafishing.R
import com.stefanbayne.floridafishing.presentation.theme.AtlasIcon
import com.stefanbayne.floridafishing.presentation.theme.AtlasSymbol
import com.stefanbayne.floridafishing.presentation.theme.AtlasTheme

/**
 * Shows the same spot name and access in Explore, the selection shelf, and Saved.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
@Composable
internal fun SpotRow(spot: SpotUiModel, onOpen: () -> Unit, modifier: Modifier = Modifier, showsVisitInfo: Boolean = false) {
    val colors = AtlasTheme.colors
    Row(
        modifier = modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onOpen)
            .heightIn(min = 51.dp).padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(35.dp).background(colors.soft, RoundedCornerShape(9.dp)), contentAlignment = Alignment.Center) {
            AtlasIcon(spot.access.symbol, Modifier.size(14.dp))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(spot.name, color = colors.ink, fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold)
            Text(stringResource(R.string.spot_context, spot.town, spot.accessTitle), color = colors.muted, fontSize = 11.sp, lineHeight = 14.sp)
            if (showsVisitInfo) {
                Text(stringResource(R.string.explore_parking_summary, spot.parking), color = colors.muted, fontSize = 11.sp, lineHeight = 14.sp)
                if (spot.licenseCovered) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        AtlasIcon(AtlasSymbol.CHECK, Modifier.size(13.dp))
                        Text(stringResource(R.string.filter_license_covered), color = colors.accent, fontSize = 11.sp, lineHeight = 14.sp)
                    }
                } else {
                    Text(spot.license, color = colors.muted, fontSize = 11.sp, lineHeight = 14.sp)
                }
            }
        }
        AtlasIcon(AtlasSymbol.CHEVRON, Modifier.size(12.dp), tint = colors.muted)
    }
}

internal val SpotAccessUi.symbol: AtlasSymbol
    get() = when (this) {
        SpotAccessUi.PIER -> AtlasSymbol.WAVE
        SpotAccessUi.SHORE -> AtlasSymbol.WALK
    }
