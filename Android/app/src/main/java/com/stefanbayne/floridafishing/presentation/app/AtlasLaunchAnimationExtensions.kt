package com.stefanbayne.floridafishing.presentation.app

import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut

/**
 * Matches the launch mark settle and fade used by the shipping iPhone build.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
internal suspend fun Animatable<Float, AnimationVector1D>.settleLaunchMark() {
    animateTo(1f, tween(420, easing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)))
}

internal const val ATLAS_HANDOFF_MILLIS = 160

internal fun atlasHandoff(reduceMotion: Boolean): ExitTransition =
    if (reduceMotion) ExitTransition.None else fadeOut(tween(ATLAS_HANDOFF_MILLIS, easing = LinearOutSlowInEasing))
