package com.stefanbayne.floridafishing.presentation.explore

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import com.stefanbayne.floridafishing.presentation.theme.AtlasTheme
import org.maplibre.android.camera.CameraUpdate
import org.maplibre.android.maps.MapLibreMap

/**
 * Uses the short iPhone selection and camera timings at the renderer boundary.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
@Composable
internal fun selectedPinOutline(selected: Boolean): State<Float> = animateFloatAsState(
    targetValue = if (selected) 1f else 0f,
    animationSpec = if (AtlasTheme.reduceMotion) snap() else tween(180, easing = FastOutSlowInEasing),
    label = "Selected spot",
)

internal fun MapLibreMap.reframe(update: CameraUpdate, reduceMotion: Boolean) {
    if (reduceMotion) moveCamera(update) else easeCamera(update, 300)
}


@Composable
internal fun rememberSelectedSpotOpacity(spotId: String): State<Float> {
    val reduceMotion = AtlasTheme.reduceMotion
    val opacity = remember(spotId) { Animatable(if (reduceMotion) 1f else 0.72f) }
    LaunchedEffect(opacity, reduceMotion) {
        if (reduceMotion) opacity.snapTo(1f)
        else opacity.animateTo(1f, tween(180, easing = FastOutSlowInEasing))
    }
    return opacity.asState()
}
