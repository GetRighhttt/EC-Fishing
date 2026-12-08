package com.stefanbayne.floridafishing.presentation.onboarding

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.stefanbayne.floridafishing.presentation.theme.AtlasTheme

/**
 * Defines the intro’s page and illustration motion, including the settled state for reduced motion.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
internal suspend fun PagerState.showWalkthroughPage(index: Int, reduceMotion: Boolean) {
    if (reduceMotion) scrollToPage(index)
    else animateScrollToPage(index, animationSpec = tween(260))
}

@Composable
internal fun Modifier.walkthroughEntrance(active: Boolean, delayMillis: Int): Modifier =
    walkthroughEntrance(active, durationMillis = 460, delayMillis = delayMillis)

/** Staggers the chart badges while the line draws across the page. */
internal enum class WalkthroughChartBadge(internal val delayMillis: Int) {
    WEATHER(240),
    ALERTS(440),
    HIGH_TIDE(500),
    LOW_TIDE(790),
    PARKING(120),
    FISHING_SPOT(1180),
    SHARE(1300),
}

@Composable
internal fun Modifier.walkthroughChartEntrance(badge: WalkthroughChartBadge, active: Boolean): Modifier =
    walkthroughEntrance(active, durationMillis = 710, delayMillis = badge.delayMillis)

@Composable
private fun Modifier.walkthroughEntrance(active: Boolean, durationMillis: Int, delayMillis: Int): Modifier {
    val visible = walkthroughReveal(active, durationMillis, delayMillis)
    return graphicsLayer {
        val reveal = visible.value
        alpha = reveal
        translationY = 15.dp.toPx() * (1f - reveal)
        rotationZ = -4f * (1f - reveal)
    }
}

@Composable
internal fun Modifier.walkthroughBob(active: Boolean): Modifier {
    if (!active || AtlasTheme.reduceMotion) return this
    val offset = rememberInfiniteTransition(label = "Bobber").animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "Bobber height",
    )
    return graphicsLayer { translationY = offset.value.dp.toPx() }
}

@Composable
internal fun walkthroughTrace(active: Boolean): State<Float> =
    walkthroughReveal(active, durationMillis = 1150, delayMillis = 160)

@Composable
internal fun walkthroughFill(active: Boolean): State<Float> =
    walkthroughReveal(active, durationMillis = 650, delayMillis = 530)

@Composable
private fun walkthroughReveal(active: Boolean, durationMillis: Int, delayMillis: Int): State<Float> {
    val animates = active && !AtlasTheme.reduceMotion
    val progress = remember { Animatable(0f) }
    LaunchedEffect(animates, durationMillis, delayMillis) {
        progress.snapTo(0f)
        if (animates) progress.animateTo(1f, tween(durationMillis, delayMillis, FastOutSlowInEasing))
    }
    val settled = rememberUpdatedState(1f)
    return if (animates) progress.asState() else settled
}
