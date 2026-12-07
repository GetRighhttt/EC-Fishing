package com.stefanbayne.floridafishing.presentation.explore

import android.graphics.Color
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory.textColor
import org.maplibre.android.style.layers.PropertyFactory.textHaloColor
import org.maplibre.android.style.layers.PropertyFactory.textHaloWidth
import org.maplibre.android.style.layers.PropertyFactory.visibility
import org.maplibre.android.style.layers.RasterLayer
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.RasterSource
import org.maplibre.android.style.sources.TileSet

internal const val NationalMapImageryService =
    "https://basemap.nationalmap.gov/arcgis/rest/services/USGSImageryOnly/MapServer"

/** Puts the National Map's orthoimagery beneath the map's road and place names. */
internal fun Style.addNationalMapImagery() {
    val tiles = TileSet("2.2.0", "$NationalMapImageryService/tile/{z}/{y}/{x}").apply {
        maxZoom = 16f
        attribution = "USDA, USGS The National Map: Orthoimagery"
    }
    layers.forEach { layer ->
        if (layer is SymbolLayer) {
            layer.setProperties(textColor(Color.WHITE), textHaloColor(Color.BLACK), textHaloWidth(1.2f))
        } else {
            layer.setProperties(visibility(Property.NONE))
        }
    }
    addSource(RasterSource("national-map-imagery", tiles, 256))
    addLayerAt(RasterLayer("aerial-imagery", "national-map-imagery"), 0)
}
