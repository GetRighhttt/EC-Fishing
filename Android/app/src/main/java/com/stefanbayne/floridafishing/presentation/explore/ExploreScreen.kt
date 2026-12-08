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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.draw.rotate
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
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stefanbayne.floridafishing.R
import com.stefanbayne.floridafishing.domain.spot.FishingSpot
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
    onDirections: (SpotUiModel) -> Unit,
    headerActions: @Composable () -> Unit,
) {
    val colors = AtlasTheme.colors
    val context = LocalContext.current
    val focus = LocalFocusManager.current
    val searchFocus = remember { FocusRequester() }
    var showList by rememberSaveable { mutableStateOf(false) }
    val visibleIds = remember(state.visibleSpots) { state.visibleSpots.map { it.id } }
    val locationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        model.locationPermissionResult(it)
    }
    DisposableEffect(model) { onDispose(model::cancelLocationRequest) }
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
        mapState.framedSpots = null
        showList = !showList
        focus.clearFocus()
    }

    Column(Modifier.fillMaxSize().imePadding().background(colors.paper)) {
        ExploreHeader(state, { focus.clearFocus(); model.selectRegion(it) }, headerActions)
        SearchControls(
            state, searchFocus, showList, model::updateQuery, model::selectFilter, model::selectTown,
            model::setFreeEntryOnly, model::setAccessibleFishingOnly, ::toggleList,
        )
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
                        R.string.clear_filters.takeIf { state.hasFilters },
                    ) { model.clearFilters() }
                }
            }
            showList -> {
                LazyColumn(Modifier.fillMaxHeight().padding(horizontal = 16.dp)) {
                    items(state.visibleSpots, key = SpotUiModel::id) { spot ->
                        SpotRow(spot, onOpen = { showSpot(spot) }, showsVisitInfo = true)
                        HorizontalDivider(color = colors.line)
                    }
                }
            }
            else -> {
                GulfMapView(
                    pins = remember(state.visibleSpots) { state.visibleSpots.map(SpotUiModel::mapPin) },
                    selectedId = state.selectedSpot?.id,
                    satellite = state.satellite,
                    frameCoordinates = if (mapState.framedSpots == visibleIds) null else state.visibleSpots.map {
                        FishingSpot.Coordinate(it.latitude, it.longitude)
                    },
                    onFrameApplied = { mapState.framedSpots = visibleIds },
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
                    if (failed) {
                        Box(Modifier.align(Alignment.TopEnd).padding(12.dp)) {
                            MapStyleMenu(state.satellite, model::setSatellite)
                        }
                    } else {
                        LocationControls(
                            status = state.locationStatus,
                            spot = state.selectedSpot,
                            satellite = state.satellite,
                            onSatellite = model::setSatellite,
                            onDirections = onDirections,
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
private fun ExploreHeader(state: ExploreUiState, onRegion: (FishingSpot.Region?) -> Unit, actions: @Composable () -> Unit) {
    val colors = AtlasTheme.colors
    val selectedRegion = state.region.takeIf { state.query.isBlank() }
    val largeText = LocalDensity.current.fontScale > 1.15f
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 5.dp).heightIn(min = 44.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(35.dp).background(colors.accent, RoundedCornerShape(11.dp)), contentAlignment = Alignment.Center) {
            AtlasIcon(AtlasSymbol.WAVE, Modifier.size(21.dp), tint = colors.onAccent)
        }
        Text(
            stringResource(R.string.app_name),
            (if (largeText) Modifier.weight(0.9f) else Modifier).semantics { heading() },
            fontSize = 16.sp, lineHeight = 20.sp, fontWeight = FontWeight.Black,
        )
        ExplorePicker(
            label = stringResource(R.string.explore_region),
            value = selectedRegion,
            choices = FishingSpot.Region.entries,
            allTitle = stringResource(R.string.explore_all_regions),
            title = { it.title },
            onSelect = onRegion,
            modifier = Modifier.weight(1.15f),
            compact = true,
        )
        actions()
    }
}

@Composable
private fun <T> ExplorePicker(
    label: String,
    value: T?,
    choices: List<T>,
    allTitle: String,
    title: (T) -> String,
    onSelect: (T?) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val colors = AtlasTheme.colors
    val selection = value?.let(title) ?: allTitle
    var expanded by remember { mutableStateOf(false) }
    Box(modifier, contentAlignment = if (compact) Alignment.CenterEnd else Alignment.CenterStart) {
        Row(
            Modifier.heightIn(min = 44.dp).clickable(role = Role.Button) { expanded = true }
                .semantics { contentDescription = label; stateDescription = selection },
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                selection, Modifier.weight(1f, fill = false), color = colors.accent,
                fontSize = if (compact) 11.sp else 13.sp, lineHeight = if (compact) 14.sp else 17.sp,
                fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp,
                textAlign = if (compact) TextAlign.End else TextAlign.Start,
            )
            AtlasIcon(AtlasSymbol.CHEVRON, Modifier.size(10.dp).rotate(90f))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, containerColor = colors.paper) {
            (listOf(null) + choices).forEach { choice ->
                DropdownMenuItem(
                    text = { Text(choice?.let(title) ?: allTitle, color = colors.ink, fontSize = 15.sp) },
                    onClick = { expanded = false; onSelect(choice) },
                    modifier = Modifier.semantics { selected = choice == value },
                    trailingIcon = { if (choice == value) AtlasIcon(AtlasSymbol.CHECK) },
                )
            }
        }
    }
}

@Composable
private fun SearchControls(
    state: ExploreUiState,
    searchFocus: FocusRequester,
    showList: Boolean,
    onQuery: (String) -> Unit,
    onFilter: (ExploreFilter) -> Unit,
    onTown: (String?) -> Unit,
    onFreeEntry: (Boolean) -> Unit,
    onAccessibleFishing: (Boolean) -> Unit,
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
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ExplorePicker(
                stringResource(R.string.explore_town), state.town, state.towns, stringResource(R.string.explore_all_towns),
                title = { it }, onSelect = { focus.clearFocus(); onTown(it) }, modifier = Modifier.weight(1f),
            )
            AccessFilterMenu(state, onFreeEntry, onAccessibleFishing)
            Box(
                Modifier.sizeIn(minWidth = 44.dp, minHeight = 44.dp).clickable(role = Role.Button, onClick = onToggleList),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    stringResource(if (showList) R.string.show_map else R.string.show_list),
                    color = colors.accent, fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.SemiBold,
                )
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

            }
        }
    }
}

@Composable
private fun AccessFilterMenu(
    state: ExploreUiState,
    onFreeEntry: (Boolean) -> Unit,
    onAccessibleFishing: (Boolean) -> Unit,
) {
    val colors = AtlasTheme.colors
    val focus = LocalFocusManager.current
    val active = state.freeEntryOnly || state.accessibleFishingOnly
    val label = stringResource(R.string.explore_access_filters)
    val summary = stringResource(when {
        state.freeEntryOnly && state.accessibleFishingOnly -> R.string.explore_access_both
        state.freeEntryOnly -> R.string.explore_access_free_entry
        state.accessibleFishingOnly -> R.string.explore_access_accessible_fishing
        else -> R.string.explore_access_any
    })
    var expanded by remember { mutableStateOf(false) }
    Box {
        Row(
            Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                .clickable(role = Role.Button) { focus.clearFocus(); expanded = true }
                .semantics { contentDescription = label; stateDescription = summary },
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (active) AtlasIcon(AtlasSymbol.CHECK, Modifier.size(12.dp), tint = colors.accent)
            Text(
                stringResource(R.string.explore_access),
                color = colors.accent, fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.SemiBold,
            )
            AtlasIcon(AtlasSymbol.CHEVRON, Modifier.size(10.dp).rotate(90f))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, containerColor = colors.paper) {
            AccessFilterOption(R.string.explore_access_free_entry, state.freeEntryOnly, onFreeEntry)
            AccessFilterOption(R.string.explore_access_accessible_fishing, state.accessibleFishingOnly, onAccessibleFishing)
        }
    }
}

@Composable
private fun AccessFilterOption(title: Int, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    DropdownMenuItem(
        text = { Text(stringResource(title), color = AtlasTheme.colors.ink, fontSize = 15.sp) },
        onClick = { onCheckedChange(!checked) },
        modifier = Modifier.semantics { role = Role.Checkbox; toggleableState = ToggleableState(checked) },
        trailingIcon = { if (checked) AtlasIcon(AtlasSymbol.CHECK) },
    )
}

@Composable
private fun BoxScope.LocationControls(
    status: LocationUiState,
    spot: SpotUiModel?,
    satellite: Boolean,
    onSatellite: (Boolean) -> Unit,
    onDirections: (SpotUiModel) -> Unit,
    onCenter: () -> Unit,
    onSearchInstead: () -> Unit,
) {
    val colors = AtlasTheme.colors
    val label = stringResource(R.string.center_map)
    val busy = status == LocationUiState.Finding || status == LocationUiState.RequestingPermission
    val finding = stringResource(R.string.location_finding)
    Column(
        Modifier.align(Alignment.TopEnd).padding(12.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (spot != null) {
            val directionsLabel = stringResource(R.string.explore_directions_to, spot.name)
            Row(
                Modifier.heightIn(min = 44.dp).clip(CircleShape).background(colors.paper)
                    .clickable(role = Role.Button) { onDirections(spot) }
                    .semantics { contentDescription = directionsLabel }.padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AtlasIcon(AtlasSymbol.DIRECTIONS, Modifier.size(16.dp))
                Text(stringResource(R.string.detail_directions), color = colors.accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MapStyleMenu(satellite, onSatellite)
            Box(
                Modifier.sizeIn(minWidth = 44.dp, minHeight = 44.dp).clip(CircleShape).background(colors.paper)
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
        }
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
internal fun MapStyleMenu(satellite: Boolean, onSatellite: (Boolean) -> Unit) {
    val colors = AtlasTheme.colors
    var expanded by remember { mutableStateOf(false) }
    val label = stringResource(R.string.explore_map_style)
    val style = stringResource(if (satellite) R.string.explore_satellite else R.string.explore_standard)
    Box {
        Box(
            Modifier.size(44.dp).clip(CircleShape).background(colors.paper)
                .clickable(role = Role.Button) { expanded = true }
                .semantics { contentDescription = label; stateDescription = style },
            contentAlignment = Alignment.Center,
        ) {
            AtlasIcon(AtlasSymbol.MAP, Modifier.size(21.dp))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, containerColor = colors.paper) {
            listOf(false, true).forEach { imagery ->
                DropdownMenuItem(
                    text = { Text(stringResource(if (imagery) R.string.explore_satellite else R.string.explore_standard), color = colors.ink) },
                    onClick = { expanded = false; onSatellite(imagery) },
                    modifier = Modifier.semantics { selected = satellite == imagery },
                    trailingIcon = { if (satellite == imagery) AtlasIcon(AtlasSymbol.CHECK) },
                )
            }
        }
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
                spot, onOpen = { onOpen(spot) }, showsVisitInfo = true,
                modifier = Modifier.graphicsLayer { alpha = opacity.value },
            )
        }
    }
}
