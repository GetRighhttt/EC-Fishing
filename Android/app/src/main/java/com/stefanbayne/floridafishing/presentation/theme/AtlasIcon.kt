package com.stefanbayne.floridafishing.presentation.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * Draws the map and navigation symbols at the requested visual size.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
@Composable
fun AtlasIcon(
    symbol: AtlasSymbol,
    modifier: Modifier = Modifier,
    tint: Color = AtlasTheme.colors.accent,
    contentDescription: String? = null,
) {
    val accessibility = if (contentDescription == null) Modifier else Modifier.semantics {
        this.contentDescription = contentDescription
        role = Role.Image
    }
    Canvas(modifier.then(accessibility).size(20.dp)) {
        scale(size.width / 24f, size.height / 24f, pivot = Offset.Zero) {
            val stroke = Stroke(width = 1.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            fun point(x: Number, y: Number) = Offset(x.toFloat(), y.toFloat())
            fun line(x1: Number, y1: Number, x2: Number, y2: Number) {
                drawLine(tint, point(x1, y1), point(x2, y2), stroke.width, StrokeCap.Round)
            }
            fun outline(vararg points: Pair<Number, Number>, filled: Boolean = false, closed: Boolean = false) {
                val path = Path()
                points.forEachIndexed { index, coordinate ->
                    val (x, y) = coordinate
                    if (index == 0) path.moveTo(x.toFloat(), y.toFloat()) else path.lineTo(x.toFloat(), y.toFloat())
                }
                if (closed) path.close()
                if (filled) drawPath(path, tint) else drawPath(path, tint, style = stroke)
            }
            fun circle(x: Number, y: Number, radius: Float, filled: Boolean = false) {
                if (filled) drawCircle(tint, radius, point(x, y))
                else drawCircle(tint, radius, point(x, y), style = stroke)
            }
            when (symbol) {
                AtlasSymbol.WAVE -> for (y in listOf(7f, 12f, 17f)) {
                    val wave = Path().apply {
                        moveTo(2.5f, y)
                        cubicTo(6f, y, 6f, y - 3f, 9f, y - 3f)
                        cubicTo(12f, y - 3f, 12f, y, 15f, y)
                        cubicTo(18f, y, 18f, y - 3f, 21.5f, y - 3f)
                    }
                    drawPath(wave, tint, style = stroke)
                }
                AtlasSymbol.WALK -> {
                    circle(13.5, 4, 2f, filled = true)
                    outline(6 to 11, 10 to 8, 13 to 8, 16 to 11, 19 to 11)
                    outline(13 to 8, 11 to 14, 8 to 21)
                    outline(11 to 14, 15 to 16, 16 to 21)
                }
                AtlasSymbol.BACK -> outline(15 to 4, 7 to 12, 15 to 20)
                AtlasSymbol.CHEVRON -> outline(9 to 5, 16 to 12, 9 to 19)
                AtlasSymbol.MAP, AtlasSymbol.MAP_FILLED -> {
                    val filled = symbol == AtlasSymbol.MAP_FILLED
                    if (filled) {
                        outline(2 to 5, 8 to 2, 8 to 19, 2 to 22, filled = true, closed = true)
                        outline(9.25 to 2, 15 to 5, 15 to 22, 9.25 to 19, filled = true, closed = true)
                        outline(16.25 to 5, 22 to 2, 22 to 19, 16.25 to 22, filled = true, closed = true)
                    } else {
                        outline(2 to 5, 9 to 2, 15 to 5, 22 to 2, 22 to 19, 15 to 22, 9 to 19, 2 to 22, closed = true)
                        line(9, 2, 9, 19)
                        line(15, 5, 15, 22)
                    }
                }
                AtlasSymbol.BOOKMARK, AtlasSymbol.BOOKMARK_FILLED -> outline(
                    6 to 3, 18 to 3, 18 to 21, 12 to 16, 6 to 21,
                    filled = symbol == AtlasSymbol.BOOKMARK_FILLED, closed = true,
                )
                AtlasSymbol.SEARCH -> {
                    circle(10, 10, 5.8f)
                    line(14.2, 14.2, 20.5, 20.5)
                }
                AtlasSymbol.CLOSE -> {
                    circle(12, 12, 8.5f)
                    line(9, 9, 15, 15)
                    line(15, 9, 9, 15)
                }
                AtlasSymbol.LOCATION -> outline(3 to 10, 21 to 3, 14 to 21, 11 to 13, closed = true)
                AtlasSymbol.APPEARANCE -> {
                    circle(12, 12, 8.5f)
                    drawArc(tint, 90f, 180f, true, topLeft = point(3.5, 3.5), size = Size(17f, 17f))
                }
                AtlasSymbol.INFO -> {
                    circle(12, 12, 9f)
                    circle(12, 7.2, 0.9f, filled = true)
                    line(12, 10, 12, 16)
                }
                AtlasSymbol.HELP -> {
                    circle(12, 12, 9f)
                    val question = Path().apply {
                        moveTo(9.5f, 9f)
                        cubicTo(9.5f, 6f, 15f, 6f, 15f, 9.1f)
                        cubicTo(15f, 11.1f, 12f, 11.5f, 12f, 13.5f)
                    }
                    drawPath(question, tint, style = stroke)
                    circle(12, 17, 0.9f, filled = true)
                }
                AtlasSymbol.WARNING -> {
                    outline(12 to 3, 22 to 21, 2 to 21, closed = true)
                    line(12, 9, 12, 14)
                    circle(12, 17, 0.9f, filled = true)
                }
                AtlasSymbol.EXTERNAL -> {
                    outline(11 to 5, 4 to 5, 4 to 20, 19 to 20, 19 to 13)
                    outline(14 to 4, 20 to 4, 20 to 10)
                    line(11, 13, 20, 4)
                }
                AtlasSymbol.DIRECTIONS ->
                    outline(3 to 10, 21 to 3, 14 to 21, 11 to 13, filled = true, closed = true)
                AtlasSymbol.CHECK -> outline(4 to 12, 9 to 17, 20 to 6)
            }
        }
    }
}
