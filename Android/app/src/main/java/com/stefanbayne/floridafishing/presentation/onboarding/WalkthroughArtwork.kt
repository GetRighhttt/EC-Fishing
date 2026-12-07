package com.stefanbayne.floridafishing.presentation.onboarding

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stefanbayne.floridafishing.R
import com.stefanbayne.floridafishing.presentation.theme.AtlasIcon
import com.stefanbayne.floridafishing.presentation.theme.AtlasSymbol
import com.stefanbayne.floridafishing.presentation.theme.AtlasTheme

/**
 * Illustrates each step. The surrounding page supplies the instructions for screen readers.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
@Composable
internal fun WalkthroughArtwork(page: WalkthroughPage, active: Boolean, height: Dp) {
    val corner = RoundedCornerShape(20.dp)
    Box(
        Modifier.fillMaxWidth().height(height).clip(corner).border(1.dp, AtlasTheme.colors.line, corner)
            .clearAndSetSemantics { hideFromAccessibility() },
    ) {
        when (page) {
            WalkthroughPage.SPOTS -> PierArtwork(active)
            WalkthroughPage.CONDITIONS -> {
                WalkthroughChart(page, active)
                Row(Modifier.align(Alignment.TopStart).padding(14.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ArtworkBadge(
                        R.string.walkthrough_weather, AtlasSymbol.INFO, water,
                        Modifier.walkthroughChartEntrance(WalkthroughChartBadge.WEATHER, active),
                    )
                    ArtworkBadge(
                        R.string.walkthrough_alerts, AtlasSymbol.WARNING, coral,
                        Modifier.walkthroughChartEntrance(WalkthroughChartBadge.ALERTS, active),
                    )
                }
                ArtworkBadge(
                    R.string.walkthrough_tides, AtlasSymbol.WAVE, water,
                    Modifier.align(Alignment.BottomEnd).padding(14.dp).walkthroughChartEntrance(WalkthroughChartBadge.TIDES, active),
                )
            }
            WalkthroughPage.PARKING -> {
                WalkthroughChart(page, active)
                ArtworkBadge(
                    R.string.detail_parking, AtlasSymbol.DIRECTIONS, coral,
                    Modifier.align(Alignment.TopEnd).padding(14.dp).walkthroughChartEntrance(WalkthroughChartBadge.PARKING, active),
                )
                ArtworkBadge(
                    R.string.detail_save, AtlasSymbol.BOOKMARK, water,
                    Modifier.align(Alignment.BottomStart).padding(14.dp).walkthroughChartEntrance(WalkthroughChartBadge.SAVED, active),
                )
            }
        }
    }
}

private val chart = Color(0xFF093040)
private val water = Color(0xFF7BE3E0)
private val coral = Color(0xFFFFB37A)

@Composable
private fun BoxScope.PierArtwork(active: Boolean) {
    Image(
        painterResource(R.drawable.walkthrough_pier), contentDescription = null,
        modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop, alignment = Alignment.CenterStart,
    )
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, chart.copy(alpha = 0.55f)))))
    Column(
        Modifier.align(Alignment.BottomEnd).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.End,
    ) {
        Box(
            Modifier.walkthroughEntrance(active, 120).walkthroughBob(active)
                .size(37.dp).border(1.dp, water.copy(alpha = 0.50f), CircleShape)
                .background(chart.copy(alpha = 0.86f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.size(17.dp)) {
                drawCircle(coral, style = Stroke(1.dp.toPx()))
                drawArc(coral, startAngle = 0f, sweepAngle = 180f, useCenter = false)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ArtworkBadge(R.string.filter_pier, AtlasSymbol.LOCATION, water, Modifier.walkthroughEntrance(active, 240))
            ArtworkBadge(R.string.filter_shore, AtlasSymbol.WAVE, water, Modifier.walkthroughEntrance(active, 340))
        }
    }
}

@Composable
private fun ArtworkBadge(@StringRes label: Int, symbol: AtlasSymbol, color: Color, modifier: Modifier) {
    val corner = RoundedCornerShape(8.dp)
    Row(
        modifier.background(chart, corner).border(1.dp, color.copy(alpha = 0.46f), corner)
            .padding(horizontal = 9.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AtlasIcon(symbol, Modifier.size(13.dp), color)
        Text(stringResource(label), color = color, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun WalkthroughChart(page: WalkthroughPage, active: Boolean) {
    val progress = walkthroughTrace(active)
    Box(
        Modifier.fillMaxSize().background(Brush.linearGradient(listOf(chart, chart.copy(alpha = 0.90f))))
            .drawWithCache {
                val isRoute = page == WalkthroughPage.PARKING
                val line = if (isRoute) routeLine(size) else tideLine(size)
                val measure = PathMeasure().apply { setPath(line, false) }
                val visible = Path()
                val lineStyle = Stroke(
                    width = 2.5.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = if (isRoute) PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 6.dp.toPx())) else null,
                )
                onDrawBehind {
                    for (column in 1 until 10) {
                        val x = size.width * column / 10
                        drawLine(water.copy(alpha = 0.18f), Offset(x, 0f), Offset(x, size.height), 1.dp.toPx())
                    }
                    for (row in 1 until 8) {
                        val y = size.height * row / 8
                        drawLine(water.copy(alpha = 0.18f), Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
                    }
                    visible.reset()
                    if (measure.getSegment(0f, measure.length * progress.value, visible)) {
                        drawPath(visible, water, style = lineStyle)
                    }
                }
            },
    )
}

private fun tideLine(size: Size) = Path().apply {
    val (w, h) = size
    moveTo(w * 0.08f, h * 0.66f)
    cubicTo(w * 0.18f, h * 0.66f, w * 0.26f, h * 0.44f, w * 0.36f, h * 0.44f)
    cubicTo(w * 0.46f, h * 0.44f, w * 0.54f, h * 0.66f, w * 0.64f, h * 0.66f)
    cubicTo(w * 0.74f, h * 0.66f, w * 0.82f, h * 0.44f, w * 0.92f, h * 0.44f)
}

private fun routeLine(size: Size) = Path().apply {
    val (w, h) = size
    moveTo(w * 0.83f, h * 0.18f)
    cubicTo(w * 0.83f, h * 0.48f, w * 0.16f, h * 0.52f, w * 0.16f, h * 0.83f)
}
