package com.stefanbayne.floridafishing.presentation.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stefanbayne.floridafishing.R
import kotlin.math.PI
import kotlin.math.cos

private const val CycleMillis = 780
private const val FloatMillis = 390
private const val BubbleDelayMillis = 130

/** Keeps the loading text still while three bubbles rise after it. */
@Composable
internal fun FishingProgress(
    description: String? = null,
    compact: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val colors = AtlasTheme.colors
    val bubbleBaseline = with(LocalDensity.current) { 5.dp.roundToPx() }
    val phase = if (AtlasTheme.reduceMotion) null else {
        rememberInfiniteTransition(label = "Loading bubbles").animateFloat(
            initialValue = 0f,
            targetValue = CycleMillis.toFloat(),
            animationSpec = infiniteRepeatable(tween(CycleMillis, easing = LinearEasing)),
            label = "Bubble timing",
        )
    }
    Row(
        modifier.clearAndSetSemantics {
            if (description != null) {
                contentDescription = description
                progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
            }
        },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            stringResource(R.string.loading_fishing),
            modifier = Modifier.alignByBaseline(),
            color = colors.muted,
            fontSize = if (compact) 11.sp else 13.sp,
            lineHeight = if (compact) 15.sp else 18.sp,
            letterSpacing = 0.sp,
        )
        Canvas(Modifier.size(30.dp, 15.dp).alignBy { it.measuredHeight / 2 + bubbleBaseline }) {
            val radius = 3.dp.toPx()
            val stroke = 1.25.dp.toPx()
            repeat(3) { index ->
                val lift = phase?.value?.let { bubbleLift(it, index) } ?: 0f
                val bubbleCenter = Offset(
                    (3 + 12 * index).dp.toPx(),
                    center.y + (2 - 5 * lift).dp.toPx(),
                )
                drawCircle(colors.accent.copy(alpha = 0.12f + 0.20f * lift), radius, bubbleCenter)
                drawCircle(
                    colors.accent.copy(alpha = 0.72f + 0.28f * lift),
                    radius - stroke / 2,
                    bubbleCenter,
                    style = Stroke(stroke),
                )
            }
        }
    }
}

private fun bubbleLift(time: Float, index: Int): Float {
    val elapsed = (time + CycleMillis - index * BubbleDelayMillis) % CycleMillis
    val progress = (elapsed / FloatMillis).coerceAtMost(1f)
    return ((1 - cos(2 * PI * progress)) / 2).toFloat()
}
