package com.stefanbayne.floridafishing.presentation.explore

import android.graphics.PointF
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.stefanbayne.floridafishing.R
import com.stefanbayne.floridafishing.domain.spot.FishingSpot
import com.stefanbayne.floridafishing.presentation.theme.AtlasIcon
import com.stefanbayne.floridafishing.presentation.theme.AtlasSymbol
import com.stefanbayne.floridafishing.presentation.theme.AtlasTheme
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapLibreMapOptions
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory.backgroundColor
import org.maplibre.android.style.layers.PropertyFactory.fillColor
import org.maplibre.android.style.layers.PropertyFactory.visibility
import kotlin.math.roundToInt

internal data class GulfMapPin(
    val id: String,
    val title: String,
    val coordinate: FishingSpot.Coordinate,
    val access: SpotAccessUi?,
)

internal fun SpotUiModel.mapPin() = GulfMapPin(id, name, FishingSpot.Coordinate(latitude, longitude), access)

/** Shows the catalog fishing pin and the parking pin when the destination can be located. */
@Composable
internal fun ParkingMap(
    spot: SpotUiModel,
    parking: FishingSpot.Coordinate?,
    parkingLabel: String,
    satellite: Boolean,
    modifier: Modifier = Modifier,
    lines: List<GulfMapLine> = emptyList(),
) {
    val pins = remember(spot, parking, parkingLabel) {
        listOfNotNull(spot.mapPin(), parking?.let { GulfMapPin("parking", parkingLabel, it, null) })
    }
    GulfMapView(
        pins = pins, satellite = satellite,
        frameCoordinates = pins.map { it.coordinate } + lines.flatMap { it.coordinates },
        lines = lines,
        viewport = MapViewport(spot.latitude, spot.longitude, 16.3), maxFrameZoom = 16.3, modifier = modifier,
    )
}

/**
 * Hosts the native vector map and places accessible Compose pins on its projection.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
@Composable
internal fun GulfMapView(
    pins: List<GulfMapPin>,
    viewport: MapViewport,
    satellite: Boolean,
    frameCoordinates: List<FishingSpot.Coordinate>?,
    modifier: Modifier = Modifier,
    selectedId: String? = null,
    requestedViewport: MapViewport? = null,
    onCameraIdle: (MapViewport) -> Unit = {},
    onReframeApplied: () -> Unit = {},
    onFrameApplied: () -> Unit = {},
    onSelect: ((String) -> Unit)? = null,
    onShowList: (() -> Unit)? = null,
    maxFrameZoom: Double = 13.75,
    lines: List<GulfMapLine> = emptyList(),
    overlay: @Composable BoxScope.(failed: Boolean) -> Unit = {},
) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val colors = AtlasTheme.colors
    val dark = AtlasTheme.dark
    val reducedMotion = AtlasTheme.reduceMotion
    val water = if (dark) Color(0xFF1B326C) else Color(0xFF82CEE9)
    val land = if (dark) Color(0xFF30445A) else Color(0xFFF0F3E9)
    val initialCamera = remember { viewport.cameraPosition() }
    val mapView = remember(context) {
        MapLibre.getInstance(context.applicationContext)
        MapView(
            context,
            MapLibreMapOptions.createFromAttributes(context)
                .camera(initialCamera)
                .textureMode(true)
                .logoEnabled(false)
                .attributionEnabled(false)
                .compassEnabled(false)
                .scrollGesturesEnabled(onSelect != null)
                .zoomGesturesEnabled(onSelect != null)
                .doubleTapGesturesEnabled(onSelect != null)
                .quickZoomGesturesEnabled(onSelect != null)
                .tiltGesturesEnabled(false)
                .rotateGesturesEnabled(false)
                .foregroundLoadColor(water.toArgb()),
        ).apply { onCreate(null) }
    }

    val uriHandler = LocalUriHandler.current
    val latestCameraIdle by rememberUpdatedState(onCameraIdle)
    var map by remember(mapView) { mutableStateOf<MapLibreMap?>(null) }
    var loadedStyle by remember(mapView) { mutableStateOf<Style?>(null) }
    var nativeFailure by remember(mapView) { mutableStateOf(false) }
    var styleAttempt by remember(mapView) { mutableIntStateOf(0) }
    var projectionRevision by remember { mutableIntStateOf(0) }
    var mapSize by remember { mutableStateOf(IntSize.Zero) }
    val online = rememberMapIsOnline()

    DisposableEffect(mapView, lifecycle) {
        var stopped = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                else -> Unit
            }
        }
        val failure = MapView.OnDidFailLoadingMapListener { nativeFailure = true }
        mapView.addOnDidFailLoadingMapListener(failure)
        lifecycle.addObserver(observer)
        mapView.getMapAsync { ready ->
            if (!stopped) {
                map = ready
                ready.addOnCameraMoveListener { projectionRevision++ }
                ready.addOnCameraIdleListener {
                    projectionRevision++
                    val camera = ready.cameraPosition
                    camera.target?.let { latestCameraIdle(MapViewport(it.latitude, it.longitude, camera.zoom)) }
                }
            }
        }
        onDispose {
            stopped = true
            mapView.removeOnDidFailLoadingMapListener(failure)
            lifecycle.removeObserver(observer)
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) mapView.onPause()
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) mapView.onStop()
            mapView.onDestroy()
        }
    }

    LaunchedEffect(map, dark, satellite, online, styleAttempt) {
        val ready = map ?: return@LaunchedEffect
        if (!online) return@LaunchedEffect
        nativeFailure = false
        val styleUrl = if (dark) "https://tiles.openfreemap.org/styles/fiord" else "https://tiles.openfreemap.org/styles/bright"
        loadedStyle = null
        ready.setStyle(styleUrl) { style ->
            nativeFailure = false
            if (satellite) style.addNationalMapImagery()
            style.getLayer("water")?.setProperties(fillColor(water.toArgb()))
            style.getLayer("background")?.setProperties(backgroundColor(land.toArgb()))
            style.layers.filter { it.id.startsWith("poi") }.forEach {
                it.setProperties(visibility(Property.NONE))
            }
            loadedStyle = style
        }
    }

    val style = loadedStyle
    var renderedLineCount by remember(style) { mutableIntStateOf(0) }
    LaunchedEffect(style, lines) {
        if (style == null) return@LaunchedEffect
        for (index in 0 until renderedLineCount) style.removeMapLine(index)
        lines.forEachIndexed(style::addMapLine)
        renderedLineCount = lines.size
    }

    val edgePadding = with(LocalDensity.current) { 44.dp.roundToPx() }
    LaunchedEffect(map, mapSize, frameCoordinates) {
        val ready = map ?: return@LaunchedEffect
        if (mapSize == IntSize.Zero || frameCoordinates.isNullOrEmpty()) return@LaunchedEffect
        val points = frameCoordinates.distinct().map { LatLng(it.latitude, it.longitude) }
        val target = if (points.size == 1) {
            CameraPosition.Builder().target(points.first()).zoom(maxFrameZoom).build()
        } else {
            val bounds = LatLngBounds.Builder().includes(points).build()
            val inset = minOf(edgePadding, mapSize.height / 4, mapSize.width / 4)
            val camera = ready.getCameraForLatLngBounds(bounds, intArrayOf(inset, inset, inset, inset))
                ?: return@LaunchedEffect
            CameraPosition.Builder(camera).padding(0.0, 0.0, 0.0, 0.0).zoom(minOf(maxFrameZoom, camera.zoom)).build()
        }
        ready.reframe(CameraUpdateFactory.newCameraPosition(target), reducedMotion || onSelect == null)
        onFrameApplied()
    }

    LaunchedEffect(map, requestedViewport) {
        val ready = map ?: return@LaunchedEffect
        val target = requestedViewport ?: return@LaunchedEffect
        ready.reframe(CameraUpdateFactory.newCameraPosition(target.cameraPosition()), reducedMotion)
        onReframeApplied()
    }

    Box(
        modifier = modifier
            .clipToBounds()
            .background(water)
            .onSizeChanged { mapSize = it },
    ) {
        AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize())
        val failed = nativeFailure || !online
        if (failed) {
            Box(Modifier.fillMaxSize().background(colors.paper), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    ExploreStatus(
                        symbol = AtlasSymbol.MAP,
                        title = R.string.map_failed,
                        description = if (onShowList == null) R.string.map_parking_fallback else R.string.map_failed_description,
                        actionTitle = R.string.map_failed_action.takeIf { onShowList != null },
                        onAction = { onShowList?.invoke() },
                    )
                    if (online && nativeFailure) {
                        TextButton(onClick = { styleAttempt++ }) {
                            Text(stringResource(R.string.explore_retry))
                        }
                    }
                }
            }
        } else {
            @Suppress("UNUSED_VARIABLE")
            val currentProjection = projectionRevision
            val projection = map?.projection
            if (projection != null && mapSize != IntSize.Zero) {
                val density = LocalDensity.current
                val targetSize = with(density) { 44.dp.roundToPx() }
                pins.sortedBy { it.id == selectedId }.forEach { pin ->
                    key(pin.id) {
                        val point = projection.toScreenLocation(LatLng(pin.coordinate.latitude, pin.coordinate.longitude))
                        if (point.isWithin(mapSize, targetSize)) {
                            SpotMapPin(
                                pin = pin,
                                isSelected = pin.id == selectedId,
                                onClick = onSelect?.let { select -> { select(pin.id) } },
                                modifier = Modifier.offset {
                                    IntOffset(point.x.roundToInt() - targetSize / 2, point.y.roundToInt() - targetSize)
                                },
                            )
                        }
                    }
                }
            }
            Column(
                Modifier.align(Alignment.BottomStart).padding(3.dp)
                    .background(colors.paper.copy(alpha = 0.9f), RoundedCornerShape(3.dp))
                    .padding(horizontal = 4.dp),
            ) {
                if (satellite) {
                    Text(
                        stringResource(R.string.map_imagery_credit), color = colors.ink, fontSize = 9.sp, lineHeight = 12.sp,
                        modifier = Modifier.clickable(role = Role.Button) { uriHandler.openUri(NationalMapImageryService) },
                    )
                }
                Text(
                    remember {
                        buildAnnotatedString {
                            withLink(LinkAnnotation.Url("https://openfreemap.org/")) { append("OpenFreeMap") }
                            append(" · ")
                            withLink(LinkAnnotation.Url("https://openmaptiles.org/")) { append("© OpenMapTiles") }
                            append(" · ")
                            withLink(LinkAnnotation.Url("https://www.openstreetmap.org/copyright")) { append("© OpenStreetMap") }
                        }
                    },
                    color = colors.ink, fontSize = 9.sp, lineHeight = 12.sp,
                )
            }
        }
        overlay(failed)
    }
}

@Composable
private fun SpotMapPin(
    pin: GulfMapPin,
    isSelected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val colors = AtlasTheme.colors
    val ring by selectedPinOutline(isSelected)
    Box(
        modifier = modifier
            .size(44.dp)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .semantics {
                contentDescription = pin.title
                if (onClick != null) selected = isSelected
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(37.dp).border(2.dp, colors.accent.copy(alpha = ring), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier.size(30.dp).background(if (pin.access == null) colors.signal else colors.accent, CircleShape).border(2.dp, colors.paper, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (pin.access == null) {
                    Text("P", color = colors.onAccent, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                } else {
                    AtlasIcon(pin.access.symbol, Modifier.size(14.dp), tint = colors.onAccent)
                }
            }
        }
    }
}

private fun PointF.isWithin(bounds: IntSize, margin: Int): Boolean =
    x in -margin.toFloat()..(bounds.width + margin).toFloat() &&
        y in -margin.toFloat()..(bounds.height + margin).toFloat()

private fun MapViewport.cameraPosition(): CameraPosition = CameraPosition.Builder()
    .target(LatLng(latitude, longitude))
    .zoom(zoom)
    .build()

@Composable
private fun rememberMapIsOnline(): Boolean {
    val context = LocalContext.current
    val connection = remember(context) { context.getSystemService(ConnectivityManager::class.java) }
    var online by remember(connection) {
        mutableStateOf(connection?.getNetworkCapabilities(connection.activeNetwork).isMapNetwork())
    }

    DisposableEffect(connection) {
        var defaultNetwork = connection?.activeNetwork
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                defaultNetwork = network
            }

            override fun onLost(network: Network) {
                if (network == defaultNetwork) {
                    defaultNetwork = null
                    online = false
                }
            }

            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                if (network == defaultNetwork) online = capabilities.isMapNetwork()
            }
        }
        connection?.registerDefaultNetworkCallback(callback, Handler(Looper.getMainLooper()))
        onDispose { connection?.unregisterNetworkCallback(callback) }
    }
    return online
}

private fun NetworkCapabilities?.isMapNetwork(): Boolean =
    this != null && hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
        hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
