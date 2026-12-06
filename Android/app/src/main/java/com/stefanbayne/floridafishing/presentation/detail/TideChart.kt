package com.stefanbayne.floridafishing.presentation.detail

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stefanbayne.floridafishing.R
import com.stefanbayne.floridafishing.presentation.theme.AtlasTheme

/**
 * Shows a curve for hourly stations and readable high and low events for every station.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
@Composable
internal fun TideChart(day: SpotDetailUiState.TideDayUi) {
    val colors = AtlasTheme.colors
    val reduceMotion = AtlasTheme.reduceMotion
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        if (day.curve.size > 1) {
            val minimum = remember(day.curve) { day.curve.minOf { it.feet } }
            val range = remember(day.curve) { (day.curve.maxOf { it.feet } - minimum).coerceAtLeast(0.1) }
            val progress = remember(day.curve) { Animatable(if (reduceMotion) 1f else 0f) }
            LaunchedEffect(progress, reduceMotion) { progress.traceTideCurve(reduceMotion) }
            Canvas(Modifier.fillMaxWidth().height(65.dp)) {
                val padding = 4.dp.toPx()
                val path = Path()
                day.curve.forEachIndexed { index, sample ->
                    val x = size.width * sample.dayFraction
                    val y = padding + (size.height - 2 * padding) * (1f - ((sample.feet - minimum) / range).toFloat())
                    if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(path, color = colors.line, style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round))
                val measure = PathMeasure().apply { setPath(path, false) }
                val shown = Path()
                val traceLength = if (reduceMotion) measure.length else measure.length * progress.value
                if (measure.getSegment(0f, traceLength, shown)) {
                    drawPath(shown, color = colors.accent, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
        }
        day.events.forEach { event ->
            Row(
                Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SpotBody(
                    stringResource(when (event.kind) {
                        SpotDetailUiState.TideKind.HIGH -> R.string.detail_tide_high
                        SpotDetailUiState.TideKind.LOW -> R.string.detail_tide_low
                        null -> R.string.detail_tide_other
                    }),
                    compact = true,
                )
                SpotBody(event.time, compact = true, muted = true)
                Spacer(Modifier.weight(1f))
                Text(
                    stringResource(R.string.detail_tide_height, event.feet),
                    style = TextStyle(fontFeatureSettings = "tnum", fontSize = 11.sp, lineHeight = 15.sp),
                    color = colors.ink,
                )
            }
        }
    }
}
