package com.stefanbayne.floridafishing.presentation.explore

import android.content.Context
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
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.stefanbayne.floridafishing.R
import com.stefanbayne.floridafishing.presentation.theme.AtlasIcon
import com.stefanbayne.floridafishing.presentation.theme.AtlasSymbol
import com.stefanbayne.floridafishing.presentation.theme.AtlasTheme
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapLibreMapOptions
import org.maplibre.android.maps.MapView
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory.backgroundColor
import org.maplibre.android.style.layers.PropertyFactory.fillColor
import org.maplibre.android.style.layers.PropertyFactory.visibility
import kotlin.math.roundToInt

/**
 * Hosts the native vector map and places accessible Compose pins on its projection.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
@Composable
internal fun GulfMapView(
    spots: List<SpotUiModel>,
    selectedId: String?,
    viewport: MapViewport,
    requestedViewport: MapViewport?,
    onCameraIdle: (MapViewport) -> Unit,
    onReframeApplied: () -> Unit,
    onSelect: (String) -> Unit,
    onShowList: () -> Unit,
    modifier: Modifier = Modifier,
    overlay: @Composable BoxScope.(failed: Boolean) -> Unit,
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
                .tiltGesturesEnabled(false)
                .rotateGesturesEnabled(false)
                .foregroundLoadColor(water.toArgb()),
        ).apply { onCreate(null) }
    }

    val uriHandler = LocalUriHandler.current
    val latestCameraIdle by rememberUpdatedState(onCameraIdle)
    var map by remember(mapView) { mutableStateOf<MapLibreMap?>(null) }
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

    LaunchedEffect(map, dark, online, styleAttempt) {
        val ready = map ?: return@LaunchedEffect
        if (!online) return@LaunchedEffect
        nativeFailure = false
        val styleUrl = if (dark) "https://tiles.openfreemap.org/styles/fiord" else "https://tiles.openfreemap.org/styles/bright"
        ready.setStyle(styleUrl) { style ->
            style.getLayer("water")?.setProperties(fillColor(water.toArgb()))
            style.getLayer("background")?.setProperties(backgroundColor(land.toArgb()))
            style.layers.filter { it.id.startsWith("poi") }.forEach {
                it.setProperties(visibility(Property.NONE))
            }
        }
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
                        description = R.string.map_failed_description,
                        actionTitle = R.string.map_failed_action,
                        onAction = onShowList,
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
                spots.sortedBy { it.id == selectedId }.forEach { spot ->
                    key(spot.id) {
                        val point = projection.toScreenLocation(LatLng(spot.latitude, spot.longitude))
                        if (point.isWithin(mapSize, targetSize)) {
                            SpotMapPin(
                                spot = spot,
                                isSelected = spot.id == selectedId,
                                onClick = { onSelect(spot.id) },
                                modifier = Modifier.offset {
                                    IntOffset(point.x.roundToInt() - targetSize / 2, point.y.roundToInt() - targetSize)
                                },
                            )
                        }
                    }
                }
            }
            val mapCredits = stringResource(R.string.map_attribution_description)
            Text(
                text = stringResource(R.string.map_attribution),
                color = colors.ink,
                fontSize = 8.sp,
                lineHeight = 11.sp,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(3.dp)
                    .background(colors.paper.copy(alpha = 0.88f), RoundedCornerShape(3.dp))
                    .clickable(role = Role.Button) { uriHandler.openUri("https://openfreemap.org/") }
                    .semantics { contentDescription = mapCredits }
                    .padding(horizontal = 4.dp, vertical = 1.dp),
            )
        }
        overlay(failed)
    }
}

@Composable
private fun SpotMapPin(
    spot: SpotUiModel,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AtlasTheme.colors
    val ring by selectedPinOutline(isSelected)
    Box(
        modifier = modifier
            .size(44.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = spot.name
                selected = isSelected
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(37.dp).border(2.dp, colors.accent.copy(alpha = ring), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier.size(30.dp).background(colors.accent, CircleShape).border(2.dp, colors.paper, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                AtlasIcon(spot.access.symbol, Modifier.size(14.dp), tint = colors.onAccent)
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
