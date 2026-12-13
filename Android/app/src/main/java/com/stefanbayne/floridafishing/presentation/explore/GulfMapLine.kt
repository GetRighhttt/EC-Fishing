package com.stefanbayne.floridafishing.presentation.explore

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.stefanbayne.floridafishing.domain.spot.FishingSpot
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory.lineCap
import org.maplibre.android.style.layers.PropertyFactory.lineColor
import org.maplibre.android.style.layers.PropertyFactory.lineDasharray
import org.maplibre.android.style.layers.PropertyFactory.lineJoin
import org.maplibre.android.style.layers.PropertyFactory.lineWidth
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.LineString
import org.maplibre.geojson.Point

/**
 * Draws a map line with a dashed pattern when the legend calls for it.
 *
 * @author Stefan Bayne
 * @since 2026-12-08
 */
internal data class GulfMapLine(
    val coordinates: List<FishingSpot.Coordinate>,
    val color: Color,
    val dashed: Boolean,
)

internal fun Style.addMapLine(index: Int, line: GulfMapLine) {
    val id = "ec-fishing-line-$index"
    val geometry = LineString.fromLngLats(line.coordinates.map { Point.fromLngLat(it.longitude, it.latitude) })
    addSource(GeoJsonSource(id, geometry))
    val layer = LineLayer(id, id).withProperties(
        lineColor(line.color.toArgb()),
        lineWidth(5f),
        lineCap(Property.LINE_CAP_ROUND),
        lineJoin(Property.LINE_JOIN_ROUND),
    )
    if (line.dashed) layer.setProperties(lineDasharray(arrayOf(1.5f, 1.5f)))
    addLayer(layer)
}

internal fun Style.removeMapLine(index: Int) {
    val id = "ec-fishing-line-$index"
    removeLayer(id)
    removeSource(id)
}
