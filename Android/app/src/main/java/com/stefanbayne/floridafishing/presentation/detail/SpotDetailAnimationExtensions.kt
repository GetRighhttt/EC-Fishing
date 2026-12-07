package com.stefanbayne.floridafishing.presentation.detail

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.graphics.Color
import com.stefanbayne.floridafishing.presentation.theme.AtlasTheme

/**
 * Paces the tide trace and bookmark feedback on Spot Details.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
internal suspend fun Animatable<Float, AnimationVector1D>.traceTideCurve(reduceMotion: Boolean) {
    if (reduceMotion) {
        snapTo(1f)
    } else {
        animateTo(1f, tween(durationMillis = 480, easing = CubicBezierEasing(0f, 0f, 0.58f, 1f)))
    }
}

@Composable
internal fun Color.spotActionTint(): State<Color> = animateColorAsState(
    this,
    animationSpec = tween(durationMillis = if (AtlasTheme.reduceMotion) 0 else 180),
    label = "Spot action tint",
)

@Composable
internal fun Color.daySelectionTint(): State<Color> = animateColorAsState(
    this,
    animationSpec = tween(durationMillis = if (AtlasTheme.reduceMotion) 0 else 180),
    label = "Conditions day selection",
)
