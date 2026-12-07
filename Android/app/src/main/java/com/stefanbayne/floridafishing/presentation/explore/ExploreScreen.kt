package com.stefanbayne.floridafishing.presentation.explore

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stefanbayne.floridafishing.R
import androidx.core.content.ContextCompat
import com.stefanbayne.floridafishing.presentation.theme.AtlasIcon
import com.stefanbayne.floridafishing.presentation.theme.AtlasSymbol
import com.stefanbayne.floridafishing.presentation.theme.AtlasTheme
import com.stefanbayne.floridafishing.presentation.theme.FishingProgress

/**
 * Renders the matching map and list and gives the view ownership of the camera.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
@Composable
internal fun ExploreScreen(
    state: ExploreUiState,
    model: ExploreViewModel,
    mapState: ExploreMapState,
    onOpen: (SpotUiModel) -> Unit,
    appearance: @Composable () -> Unit,
) {
    val colors = AtlasTheme.colors
    val context = LocalContext.current
    val focus = LocalFocusManager.current
    val searchFocus = remember { FocusRequester() }
    var showList by rememberSaveable { mutableStateOf(false) }
    var previousSearch by rememberSaveable { mutableStateOf(state.query) }
    var previousFilter by rememberSaveable { mutableStateOf(state.filter) }
    val locationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        model.locationPermissionResult(it)
    }
    DisposableEffect(model) { onDispose(model::cancelLocationRequest) }
    LaunchedEffect(state.query, state.filter) {
        if (state.query == previousSearch && state.filter == previousFilter) return@LaunchedEffect
        previousSearch = state.query
        previousFilter = state.filter
        if (!showList) {
            mapState.requestedViewport = state.selectedSpot
                ?.takeIf { state.visibleSpots.size == 1 }
                ?.let(MapViewport::withinSpot) ?: MapViewport.launch
        }
    }
    LaunchedEffect(state.locationStatus) {
        val location = state.locationStatus as? LocationUiState.Found ?: return@LaunchedEffect
        mapState.requestedViewport = MapViewport.withinLocation(location)
        model.consumeLocation()
    }
    fun showSpot(spot: SpotUiModel) {
        focus.clearFocus()
        onOpen(spot)
    }
    fun toggleList() {
        showList = !showList
        focus.clearFocus()
    }

    Column(Modifier.fillMaxSize().imePadding().background(colors.paper)) {
        ExploreHeader(appearance)
        SearchControls(state, searchFocus, showList, model::updateQuery, model::selectFilter, ::toggleList)
        when {
            state.catalog == ExploreUiState.CatalogUiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    FishingProgress(stringResource(R.string.loading_catalog))
                }
            }
            state.catalog == ExploreUiState.CatalogUiState.Failed -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    ExploreStatus(AtlasSymbol.WARNING, R.string.catalog_failed, R.string.catalog_retry_description,
                        R.string.explore_retry, model::reloadCatalog)
                }
            }
            state.visibleSpots.isEmpty() -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    ExploreStatus(
                        AtlasSymbol.SEARCH, R.string.search_empty, R.string.search_empty_description,
                        R.string.clear_filters.takeIf { state.filter != ExploreFilter.ALL },
                    ) { model.selectFilter(ExploreFilter.ALL) }
                }
            }
            showList -> {
                LazyColumn(Modifier.fillMaxHeight().padding(horizontal = 16.dp)) {
                    items(state.visibleSpots, key = SpotUiModel::id) { spot ->
                        SpotRow(spot, onOpen = { showSpot(spot) })
                        HorizontalDivider(color = colors.line)
                    }
                }
            }
            else -> {
                GulfMapView(
                    spots = state.visibleSpots,
                    selectedId = state.selectedSpot?.id,
                    viewport = mapState.viewport,
                    requestedViewport = mapState.requestedViewport,
                    onCameraIdle = { mapState.viewport = it },
                    onReframeApplied = {
                        mapState.requestedViewport?.let { mapState.viewport = it }
                        mapState.requestedViewport = null
                    },
                    onSelect = {
                        focus.clearFocus()
                        model.selectSpot(it)
                    },
                    onShowList = { showList = true },
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                ) { failed ->
                    if (!failed) {
                        LocationControls(
                            state.locationStatus,
                            onCenter = {
                                val permission = Manifest.permission.ACCESS_COARSE_LOCATION
                                if (ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED) {
                                    model.findLocation()
                                } else {
                                    model.requestingLocationPermission()
                                    locationPermission.launch(permission)
                                }
                            },
                            onSearchInstead = { searchFocus.requestFocus() },
                        )
                    }
                }
                SelectionShelf(state.selectedSpot, state.visibleSpots.size, ::showSpot)
            }
        }
    }
}

@Composable
private fun ExploreHeader(appearance: @Composable () -> Unit) {
    val colors = AtlasTheme.colors
    val largeText = LocalDensity.current.fontScale > 1.15f
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp).heightIn(min = 44.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(35.dp).background(colors.accent, RoundedCornerShape(11.dp)), contentAlignment = Alignment.Center) {
            AtlasIcon(AtlasSymbol.WAVE, Modifier.size(21.dp), tint = colors.onAccent)
        }
        Text(
            stringResource(R.string.app_name), Modifier.weight(1f).semantics { heading() },
            fontSize = 16.sp, lineHeight = 20.sp, fontWeight = FontWeight.Black,
        )
        Text(
            stringResource(R.string.explore_area), color = colors.muted, textAlign = TextAlign.End,
            fontSize = 10.sp, lineHeight = 12.sp, maxLines = if (largeText) 2 else 1, overflow = TextOverflow.Ellipsis,
            modifier = if (largeText) Modifier.weight(0.75f) else Modifier,
        )
        appearance()
    }
}

@Composable
private fun SearchControls(
    state: ExploreUiState,
    searchFocus: FocusRequester,
    showList: Boolean,
    onQuery: (String) -> Unit,
    onFilter: (ExploreFilter) -> Unit,
    onToggleList: () -> Unit,
) {
    val colors = AtlasTheme.colors
    val focus = LocalFocusManager.current
    Column(
        Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 44.dp)
                .background(colors.soft, RoundedCornerShape(12.dp)).padding(start = 12.dp, end = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AtlasIcon(AtlasSymbol.SEARCH, Modifier.size(19.dp), tint = colors.ink)
            val hint = stringResource(R.string.search_hint)
            BasicTextField(
                value = state.query,
                onValueChange = onQuery,
                modifier = Modifier.weight(1f).focusRequester(searchFocus).semantics { contentDescription = hint },
                textStyle = TextStyle(color = colors.ink, fontSize = 15.sp, lineHeight = 20.sp),
                cursorBrush = SolidColor(colors.accent),
                singleLine = true,
                keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
                decorationBox = { field ->
                    Box(Modifier.padding(vertical = 8.dp)) {
                        if (state.query.isEmpty()) Text(hint, color = colors.muted, fontSize = 15.sp, lineHeight = 20.sp)
                        field()
                    }
                },
            )
            if (state.query.isNotEmpty()) {
                Box(
                    Modifier.size(44.dp).clip(CircleShape).clickable(role = Role.Button) { onQuery("") },
                    contentAlignment = Alignment.Center,
                ) {
                    AtlasIcon(AtlasSymbol.CLOSE, contentDescription = stringResource(R.string.clear_search))
                }
            }
        }
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Row(
                Modifier.horizontalScroll(rememberScrollState()).selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ExploreFilter.entries.forEach { filter ->
                    val active = state.filter == filter
                    Box(
                        Modifier.heightIn(min = 44.dp).sizeIn(minWidth = 44.dp).clip(CircleShape)
                            .background(if (active) colors.accent else Color.Transparent)
                            .border(1.dp, if (active) Color.Transparent else colors.line, CircleShape)
                            .selectable(active, role = Role.Button) { onFilter(filter) }
                            .padding(horizontal = 9.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            stringResource(filter.title), color = if (active) colors.onAccent else colors.ink,
                            fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1,
                        )
                    }
                }
                Box(
                    Modifier.sizeIn(minWidth = 44.dp, minHeight = 44.dp)
                        .clickable(role = Role.Button, onClick = onToggleList).padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        stringResource(if (showList) R.string.show_map else R.string.show_list),
                        color = colors.accent, fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun BoxScope.LocationControls(status: LocationUiState, onCenter: () -> Unit, onSearchInstead: () -> Unit) {
    val colors = AtlasTheme.colors
    val label = stringResource(R.string.center_map)
    val busy = status == LocationUiState.Finding || status == LocationUiState.RequestingPermission
    val finding = stringResource(R.string.location_finding)
    Box(
        Modifier.align(Alignment.TopEnd).padding(12.dp).sizeIn(minWidth = 44.dp, minHeight = 44.dp)
            .clip(CircleShape).background(colors.paper)
            .semantics {
                contentDescription = label
                if (busy) stateDescription = finding
            }
            .clickable(enabled = !busy, role = Role.Button, onClick = onCenter),
        contentAlignment = Alignment.Center,
    ) {
        if (busy) FishingProgress(compact = true, modifier = Modifier.padding(horizontal = 10.dp))
        else AtlasIcon(AtlasSymbol.LOCATION, Modifier.size(21.dp))
    }
    val message = when (status) {
        LocationUiState.Denied -> R.string.location_denied
        LocationUiState.Unavailable -> R.string.location_unavailable
        else -> return
    }
    Column(
        Modifier.align(Alignment.BottomCenter).padding(start = 12.dp, end = 12.dp, bottom = 26.dp)
            .clip(RoundedCornerShape(10.dp)).background(colors.paper)
            .clickable(role = Role.Button, onClick = onSearchInstead).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(stringResource(message), fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold)
        Text(stringResource(R.string.location_search_instead), color = colors.muted, fontSize = 11.sp, lineHeight = 14.sp)
    }
}

@Composable
private fun SelectionShelf(spot: SpotUiModel?, count: Int, onOpen: (SpotUiModel) -> Unit) {
    val colors = AtlasTheme.colors
    Column(Modifier.fillMaxWidth().background(colors.paper).padding(horizontal = 16.dp).padding(top = 10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(R.string.selected_spot), fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(pluralStringResource(R.plurals.spot_count, count, count), color = colors.muted, fontSize = 11.sp, lineHeight = 14.sp)
        }
        if (spot != null) {
            val opacity = rememberSelectedSpotOpacity(spot.id)
            SpotRow(
                spot, onOpen = { onOpen(spot) },
                modifier = Modifier.graphicsLayer { alpha = opacity.value },
            )
        }
    }
}
