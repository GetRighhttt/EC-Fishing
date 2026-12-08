package com.stefanbayne.floridafishing.presentation.onboarding

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.graphics.drawscope.DrawScope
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
                WalkthroughChart(isRoute = false, active = active)
                ArtworkBadge(
                    R.string.walkthrough_example_tide, AtlasSymbol.WAVE, water,
                    Modifier.align(Alignment.TopStart).padding(14.dp),
                )
                TideMarker(R.string.walkthrough_high_tide, 0.36f, 0.37f, true, WalkthroughChartBadge.HIGH_TIDE, active)
                TideMarker(R.string.walkthrough_low_tide, 0.64f, 0.66f, false, WalkthroughChartBadge.LOW_TIDE, active)
                FlowRow(
                    Modifier.align(Alignment.BottomStart).padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ArtworkBadge(
                        R.string.walkthrough_weather, AtlasSymbol.INFO, water,
                        Modifier.walkthroughChartEntrance(WalkthroughChartBadge.WEATHER, active),
                    )
                    ArtworkBadge(
                        R.string.walkthrough_alerts, AtlasSymbol.WARNING, coral,
                        Modifier.walkthroughChartEntrance(WalkthroughChartBadge.ALERTS, active),
                    )
                }
            }
            WalkthroughPage.PARKING -> {
                WalkthroughChart(isRoute = true, active = active)
                RouteMarker(
                    R.string.detail_parking, AtlasSymbol.DIRECTIONS, coral, 0.26f, 0.65f,
                    WalkthroughChartBadge.PARKING, active,
                )
                RouteMarker(
                    R.string.walkthrough_fishing_spot, AtlasSymbol.LOCATION, water, 0.74f, 0.39f,
                    WalkthroughChartBadge.FISHING_SPOT, active,
                )
                ArtworkBadge(
                    R.string.walkthrough_share_visit_plan, AtlasSymbol.EXTERNAL, water,
                    Modifier.align(Alignment.BottomEnd).padding(14.dp)
                        .walkthroughChartEntrance(WalkthroughChartBadge.SHARE, active),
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
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            ArtworkBadge(R.string.filter_pier, AtlasSymbol.LOCATION, water, Modifier.walkthroughEntrance(active, 240))
            ArtworkBadge(R.string.filter_shore, AtlasSymbol.WAVE, water, Modifier.walkthroughEntrance(active, 340))
            ArtworkBadge(R.string.explore_access, AtlasSymbol.CHECK, coral, Modifier.walkthroughEntrance(active, 440))
        }
    }
}

@Composable
private fun TideMarker(
    @StringRes label: Int,
    x: Float,
    y: Float,
    above: Boolean,
    badge: WalkthroughChartBadge,
    active: Boolean,
) {
    ArtworkMarker(x, y, Modifier.walkthroughChartEntrance(badge, active)) {
        MarkerDot(water)
        Text(
            stringResource(label), color = water, fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.offset(y = if (above) (-18).dp else 18.dp),
        )
    }
}

@Composable
private fun RouteMarker(
    @StringRes label: Int,
    symbol: AtlasSymbol,
    tint: Color,
    x: Float,
    y: Float,
    badge: WalkthroughChartBadge,
    active: Boolean,
) {
    ArtworkMarker(x, y, Modifier.walkthroughChartEntrance(badge, active)) {
        MarkerDot(tint)
        ArtworkBadge(label, symbol, tint, Modifier.offset(y = (-24).dp))
    }
}

@Composable
private fun ArtworkMarker(x: Float, y: Float, modifier: Modifier, content: @Composable BoxScope.() -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(
            Modifier.absoluteOffset(x = maxWidth * (x - 0.5f), y = maxHeight * (y - 0.5f))
                .widthIn(max = maxWidth * 0.48f).then(modifier),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}

@Composable
private fun MarkerDot(tint: Color) {
    Box(Modifier.size(9.dp).background(chart, CircleShape).border(2.dp, tint, CircleShape))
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
private fun WalkthroughChart(isRoute: Boolean, active: Boolean) {
    val progress = walkthroughTrace(active)
    val fillProgress = if (isRoute) null else walkthroughFill(active)
    Box(
        Modifier.fillMaxSize().background(chart)
            .drawWithCache {
                val line = if (isRoute) routeLine(size) else tideLine(size)
                val tideFill = if (isRoute) null else Path().apply {
                    addPath(line)
                    lineTo(size.width * 0.92f, size.height * 0.75f)
                    lineTo(size.width * 0.08f, size.height * 0.75f)
                    close()
                }
                val tideGradient = Brush.verticalGradient(
                    colors = listOf(water.copy(alpha = 0.30f), water.copy(alpha = 0.02f)),
                    startY = size.height * 0.50f,
                    endY = size.height,
                )
                val shoreline = if (isRoute) shoreline(size) else null
                val land = shoreline?.let { coast ->
                    Path().apply {
                        addPath(coast)
                        lineTo(0f, size.height)
                        lineTo(0f, 0f)
                        close()
                    }
                }
                val measure = PathMeasure().apply { setPath(line, false) }
                val visible = Path()
                val lineStyle = Stroke(
                    width = 2.5.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = if (isRoute) PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 6.dp.toPx())) else null,
                )
                onDrawBehind {
                    if (shoreline != null && land != null) {
                        drawPath(land, Color(0xFF1F4747))
                        drawPath(shoreline, water.copy(alpha = 0.28f), style = Stroke(2.dp.toPx()))
                        drawRoads()
                    } else if (tideFill != null && fillProgress != null) {
                        drawTideGuides()
                        drawPath(tideFill, tideGradient, alpha = fillProgress.value)
                    }
                    visible.reset()
                    if (measure.getSegment(0f, measure.length * progress.value, visible)) {
                        drawPath(visible, water, style = lineStyle)
                    }
                }
            },
    )
}

private fun DrawScope.drawTideGuides() {
    for (level in listOf(0.37f, 0.53f, 0.69f)) {
        val y = size.height * level
        drawLine(water.copy(alpha = 0.12f), Offset(size.width * 0.08f, y), Offset(size.width * 0.92f, y), 1.dp.toPx())
    }
}

private fun DrawScope.drawRoads() {
    val (w, h) = size
    val tint = water.copy(alpha = 0.20f)
    for (end in listOf(0.52f, 0.65f, 0.79f)) {
        drawLine(tint, Offset(0f, h * (end + 0.04f)), Offset(w * 0.38f, h * end), 2.dp.toPx(), StrokeCap.Round)
    }
    drawLine(tint, Offset(w * 0.23f, h * 0.32f), Offset(w * 0.30f, h * 0.89f), 2.dp.toPx(), StrokeCap.Round)
}

private fun shoreline(size: Size) = Path().apply {
    val (w, h) = size
    moveTo(w * 0.50f, 0f)
    cubicTo(w * 0.70f, h * 0.25f, w * 0.35f, h * 0.67f, w * 0.58f, h)
}

private fun tideLine(size: Size) = Path().apply {
    val (w, h) = size
    moveTo(w * 0.08f, h * 0.66f)
    cubicTo(w * 0.18f, h * 0.66f, w * 0.26f, h * 0.37f, w * 0.36f, h * 0.37f)
    cubicTo(w * 0.46f, h * 0.37f, w * 0.54f, h * 0.66f, w * 0.64f, h * 0.66f)
    cubicTo(w * 0.74f, h * 0.66f, w * 0.82f, h * 0.44f, w * 0.92f, h * 0.44f)
}

private fun routeLine(size: Size) = Path().apply {
    val (w, h) = size
    moveTo(w * 0.26f, h * 0.65f)
    cubicTo(w * 0.43f, h * 0.65f, w * 0.46f, h * 0.42f, w * 0.74f, h * 0.39f)
}
