package com.stefanbayne.floridafishing.presentation.explore

import com.stefanbayne.floridafishing.domain.spot.FishingSpot
import okhttp3.HttpUrl.Companion.toHttpUrl

/**
 * Gives the renderer display fields and a route to the verified lot.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
internal fun FishingSpot.toUi(): SpotUiModel = SpotUiModel(
    id = id,
    name = name,
    town = town,
    region = region,
    parkingCoordinate = parkingCoordinate,
    waterStation = waterStation,
    access = when (access) {
        FishingSpot.Access.PIER -> SpotAccessUi.PIER
        FishingSpot.Access.SHORE -> SpotAccessUi.SHORE
    },
    latitude = coordinate.latitude,
    longitude = coordinate.longitude,
    parking = parking,
    directionsQuery = directionsQuery,
    directionsUrl = "https://www.google.com/maps/dir/".toHttpUrl().newBuilder()
        .addQueryParameter("api", "1")
        .addQueryParameter("destination", parkingCoordinate?.let { "${it.latitude},${it.longitude}" } ?: directionsQuery)
        .addQueryParameter("travelmode", "driving")
        .build()
        .toString(),
    fees = fees,
    hasFreeEntry = hasFreeEntry,
    hasAccessibleFishingArea = hasAccessibleFishingArea,
    hours = hours,
    license = license,
    licenseCovered = licenseCovered,
    accessNote = accessNote,
    sources = sources,
    checkedOn = checkedOn,
    tideStation = tideStation?.let { TideStationUi(it.id, it.name, it.hourly) },
)
