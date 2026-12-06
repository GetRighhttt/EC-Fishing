package com.stefanbayne.floridafishing.presentation.saved

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stefanbayne.floridafishing.R
import com.stefanbayne.floridafishing.presentation.explore.ExploreStatus
import com.stefanbayne.floridafishing.presentation.explore.ExploreUiState
import com.stefanbayne.floridafishing.presentation.explore.SpotRow
import com.stefanbayne.floridafishing.presentation.explore.SpotUiModel
import com.stefanbayne.floridafishing.presentation.theme.AtlasSymbol
import com.stefanbayne.floridafishing.presentation.theme.AtlasTheme

/**
 * Opens bookmarks from the same local catalog used by Explore.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
@Composable
internal fun SavedScreen(
    state: ExploreUiState,
    bottomPadding: Dp,
    onOpen: (SpotUiModel) -> Unit,
    onExplore: () -> Unit,
) {
    val colors = AtlasTheme.colors
    Column(Modifier.fillMaxSize()) {
        Text(
            stringResource(R.string.saved_title),
            modifier = Modifier.padding(start = 16.dp, top = 18.dp, bottom = 9.dp).semantics { heading() },
            color = colors.ink, fontSize = 29.sp, lineHeight = 35.sp, fontWeight = FontWeight.Bold,
        )
        if (state.savedSpots.isEmpty() && !state.hasUnavailableSavedSpots) {
            Box(Modifier.fillMaxSize().padding(bottom = bottomPadding), contentAlignment = Alignment.Center) {
                ExploreStatus(
                    AtlasSymbol.BOOKMARK, R.string.saved_empty, R.string.saved_empty_description,
                    R.string.saved_empty_action, onExplore,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = bottomPadding),
            ) {
                items(state.savedSpots, key = SpotUiModel::id) { spot ->
                    SpotRow(spot, onOpen = { onOpen(spot) })
                    HorizontalDivider(color = colors.line)
                }
                if (state.hasUnavailableSavedSpots) {
                    item {
                        Text(
                            stringResource(R.string.saved_missing),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                            color = colors.muted, fontSize = 13.sp,
                        )
                    }
                }
            }
        }
    }
}
