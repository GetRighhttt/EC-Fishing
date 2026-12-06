package com.stefanbayne.floridafishing.presentation.app

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith

/**
 * Moves between Explore, the spot, and directions with a standard screen push.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
internal fun AnimatedContentTransitionScope<AtlasDestination>.atlasNavigation(
    reduceMotion: Boolean,
): ContentTransform {
    if (reduceMotion || initialState.tab != targetState.tab || initialState.depth == targetState.depth) {
        return EnterTransition.None togetherWith ExitTransition.None
    }
    val edge = if (targetState.depth > initialState.depth) {
        AnimatedContentTransitionScope.SlideDirection.Start
    } else {
        AnimatedContentTransitionScope.SlideDirection.End
    }
    val motion = tween<androidx.compose.ui.unit.IntOffset>(260, easing = FastOutSlowInEasing)
    return slideIntoContainer(edge, motion) togetherWith slideOutOfContainer(edge, motion)
}
