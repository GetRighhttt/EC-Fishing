package com.stefanbayne.floridafishing.presentation.app

import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Matches the launch ripple and fade on iOS.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
internal suspend fun Animatable<Float, AnimationVector1D>.animateLaunchWave() {
    animateTo(1f, tween(ATLAS_LAUNCH_MILLIS, easing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)))
}

internal const val ATLAS_HANDOFF_MILLIS = 160
private const val ATLAS_LAUNCH_MILLIS = 1_500 - ATLAS_HANDOFF_MILLIS

internal fun atlasHandoff(reduceMotion: Boolean): ExitTransition =
    if (reduceMotion) ExitTransition.None else fadeOut(tween(ATLAS_HANDOFF_MILLIS, easing = LinearOutSlowInEasing))

internal fun DrawScope.drawAtlasLaunchWave(color: Color, progress: Float) {
    // Draw the launch artwork in its original 120-point coordinate space.
    val unit = size.minDimension / 120f
    val phase = 2 * PI * progress
    val stagger = 0.35 * sin(PI * progress)
    val path = Path()

    repeat(3) { line ->
        for (x in 12..108 step 2) {
            val angle = 2 * PI * (x - 24) / 48 - phase + line * stagger
            val y = 43 + line * 17 - 6.5 * cos(angle)
            val pointX = center.x + (x - 60) * unit
            val pointY = center.y + (y - 60).toFloat() * unit
            if (x == 12) {
                path.moveTo(pointX, pointY)
            } else {
                path.lineTo(pointX, pointY)
            }
        }
    }

    drawPath(path, color, style = Stroke(width = 4.1.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
}
