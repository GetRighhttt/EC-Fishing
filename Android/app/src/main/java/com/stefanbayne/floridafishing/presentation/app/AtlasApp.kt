package com.stefanbayne.floridafishing.presentation.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.stefanbayne.floridafishing.R
import com.stefanbayne.floridafishing.domain.conditions.ConditionsRepository
import com.stefanbayne.floridafishing.presentation.detail.SpotDetailScreen
import com.stefanbayne.floridafishing.presentation.detail.SpotDirectionsScreen
import com.stefanbayne.floridafishing.presentation.explore.ExploreMapState
import com.stefanbayne.floridafishing.presentation.explore.ExploreScreen
import com.stefanbayne.floridafishing.presentation.explore.ExploreUiState
import com.stefanbayne.floridafishing.presentation.explore.ExploreViewModel
import com.stefanbayne.floridafishing.presentation.saved.SavedScreen
import com.stefanbayne.floridafishing.presentation.theme.AtlasIcon
import com.stefanbayne.floridafishing.presentation.theme.AtlasSymbol
import com.stefanbayne.floridafishing.presentation.theme.AtlasTheme

/**
 * Keeps each tab's destination and opens Help and About over Explore.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
@Composable
internal fun AtlasApp(
    state: ExploreUiState,
    model: ExploreViewModel,
    conditions: ConditionsRepository,
    onReplayIntro: () -> Unit,
) {
    val colors = AtlasTheme.colors
    val stateHolder = rememberSaveableStateHolder()
    val mapState = remember { ExploreMapState() }
    val reduceMotion = AtlasTheme.reduceMotion
    val keyboardVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val tabPadding = 68.dp
    var activeTab by rememberSaveable { mutableStateOf(AtlasTab.EXPLORE) }
    var showAbout by rememberSaveable { mutableStateOf(false) }
    var showIntroHelp by rememberSaveable { mutableStateOf(false) }
    var exploreSpotId by rememberSaveable { mutableStateOf<String?>(null) }
    var savedSpotId by rememberSaveable { mutableStateOf<String?>(null) }
    var exploreDirections by rememberSaveable { mutableStateOf(false) }
    var savedDirections by rememberSaveable { mutableStateOf(false) }

    val spotId = if (activeTab == AtlasTab.EXPLORE) exploreSpotId else savedSpotId
    val directions = if (activeTab == AtlasTab.EXPLORE) exploreDirections else savedDirections
    val spot = spotId?.let(model::spot)
    fun setDirections(show: Boolean) {
        when (activeTab) {
            AtlasTab.EXPLORE -> exploreDirections = show
            AtlasTab.SAVED -> savedDirections = show
        }
    }
    fun openSpot(id: String?) {
        if (spotId != null && spotId != id) stateHolder.removeState(detailStateKey(activeTab, spotId))
        setDirections(false)
        when (activeTab) {
            AtlasTab.EXPLORE -> exploreSpotId = id
            AtlasTab.SAVED -> savedSpotId = id
        }
    }
    fun goBack() {
        if (directions) setDirections(false) else openSpot(null)
    }
    BackHandler(enabled = spotId != null && !showAbout, onBack = ::goBack)

    Box(Modifier.fillMaxSize().background(colors.paper)) {
        Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            val destination = when {
                spot != null && directions -> AtlasDestination.Directions(activeTab, spot)
                spot != null -> AtlasDestination.Detail(activeTab, spot)
                else -> AtlasDestination.Root(activeTab)
            }
            AnimatedContent(
                targetState = destination,
                modifier = Modifier.fillMaxSize(),
                transitionSpec = { atlasNavigation(reduceMotion) },
                label = "Visit navigation",
            ) { screen ->
                when (screen) {
                    is AtlasDestination.Directions -> SpotDirectionsScreen(screen.spot, ::goBack, bottomPadding = tabPadding)
                    is AtlasDestination.Detail -> {
                        val detailSpot = screen.spot
                        stateHolder.SaveableStateProvider(detailStateKey(screen.tab, detailSpot.id)) {
                            SpotDetailScreen(
                                spot = detailSpot,
                                isSaved = detailSpot.id in state.savedIds,
                                onToggleSaved = { model.toggleSaved(detailSpot.id) },
                                onBack = ::goBack,
                                onOpenDirections = { setDirections(true) },
                                conditions = conditions,
                                bottomPadding = tabPadding,
                            )
                        }
                    }
                    is AtlasDestination.Root -> when (screen.tab) {
                        AtlasTab.EXPLORE -> Box(
                            Modifier.fillMaxSize().padding(bottom = if (keyboardVisible) 0.dp else tabPadding),
                        ) {
                            stateHolder.SaveableStateProvider(AtlasTab.EXPLORE.name) {
                                ExploreScreen(state, model, mapState, onOpen = { openSpot(it.id) }) {
                                    Row {
                                        IconButton(onClick = { showIntroHelp = true }, modifier = Modifier.size(44.dp)) {
                                            AtlasIcon(
                                                AtlasSymbol.HELP, Modifier.size(20.dp), colors.accent,
                                                contentDescription = stringResource(R.string.walkthrough_help),
                                            )
                                        }
                                        AppearanceMenu(state.appearance, model::setAppearance) { showAbout = true }
                                    }
                                }
                            }
                        }
                        AtlasTab.SAVED -> stateHolder.SaveableStateProvider(AtlasTab.SAVED.name) {
                            SavedScreen(
                                state, bottomPadding = tabPadding, onOpen = { openSpot(it.id) },
                                onExplore = { activeTab = AtlasTab.EXPLORE },
                            )
                        }
                    }
                }
            }
            if (!keyboardVisible) {
                AtlasTabs(
                    activeTab,
                    onSelect = { tab ->
                        if (activeTab == tab && spotId != null) openSpot(null) else activeTab = tab
                    },
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 3.dp),
                )
            }
        }
    }
    if (showAbout) AboutScreen { showAbout = false }
    if (showIntroHelp) {
        AlertDialog(
            onDismissRequest = { showIntroHelp = false },
            containerColor = colors.paper,
            titleContentColor = colors.ink,
            textContentColor = colors.muted,
            title = { Text(stringResource(R.string.walkthrough_replay_title)) },
            text = { Text(stringResource(R.string.walkthrough_replay_detail)) },
            confirmButton = {
                TextButton(onClick = {
                    showIntroHelp = false
                    onReplayIntro()
                }) { Text(stringResource(R.string.walkthrough_replay)) }
            },
            dismissButton = {
                TextButton(onClick = { showIntroHelp = false }) { Text(stringResource(android.R.string.cancel)) }
            },
        )
    }
}

private fun detailStateKey(tab: AtlasTab, spotId: String): String = "${tab.name}:$spotId"
