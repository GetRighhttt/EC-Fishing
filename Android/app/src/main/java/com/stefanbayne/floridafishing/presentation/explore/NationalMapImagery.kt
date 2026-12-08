package com.stefanbayne.floridafishing.presentation.explore

import android.graphics.Color
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.PropertyFactory.textColor
import org.maplibre.android.style.layers.PropertyFactory.textHaloColor
import org.maplibre.android.style.layers.PropertyFactory.textHaloWidth
import org.maplibre.android.style.layers.RasterLayer
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.RasterSource
import org.maplibre.android.style.sources.TileSet

internal const val NationalMapImageryService =
    "https://basemap.nationalmap.gov/arcgis/rest/services/USGSImageryOnly/MapServer"

private const val detailedImageryTiles =
    "https://imagery.nationalmap.gov/arcgis/rest/services/USGSNAIPImagery/ImageServer/exportImage" +
        "?bbox={bbox-epsg-3857}&bboxSR=3857&imageSR=3857&size=256,256&format=png32&f=image"
private const val overviewSource = "national-map-imagery"
private const val detailSource = "national-map-naip"
private const val detailZoom = 11f
private const val imageryCredit = "USDA, USGS The National Map: Orthoimagery"

/**
 * Keeps the street map beneath both imagery layers so coverage gaps still show roads and water.
 *
 * @author Stefan Bayne
 * @since 2026-12-07
 */
internal fun Style.addNationalMapImagery() {
    val labels = layers.filterIsInstance<SymbolLayer>()
    val firstLabel = labels.firstOrNull()?.id ?: return
    labels.forEach { layer ->
        layer.setProperties(textColor(Color.WHITE), textHaloColor(Color.BLACK), textHaloWidth(1.2f))
    }

    // The cached overview contains blank coastal tiles at higher resolutions, including at US 331.
    val overview = TileSet("2.2.0", "$NationalMapImageryService/tile/{z}/{y}/{x}").apply {
        maxZoom = detailZoom
        attribution = imageryCredit
    }
    val detail = TileSet("2.2.0", detailedImageryTiles).apply {
        minZoom = detailZoom
        maxZoom = 18f
        attribution = imageryCredit
    }
    addSource(RasterSource(overviewSource, overview, 256))
    addSource(RasterSource(detailSource, detail, 256))
    addLayerBelow(RasterLayer("aerial-imagery", overviewSource), firstLabel)
    addLayerBelow(RasterLayer("detailed-aerial-imagery", detailSource).apply { minZoom = detailZoom }, firstLabel)
}
