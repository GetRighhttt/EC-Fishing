package com.stefanbayne.floridafishing.presentation.explore

import androidx.core.net.toUri
import com.stefanbayne.floridafishing.domain.spot.FishingSpot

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
    access = when (access) {
        FishingSpot.Access.PIER -> SpotAccessUi.PIER
        FishingSpot.Access.SHORE -> SpotAccessUi.SHORE
    },
    latitude = coordinate.latitude,
    longitude = coordinate.longitude,
    parking = parking,
    directionsQuery = directionsQuery,
    directionsUrl = "https://www.google.com/maps/dir/".toUri().buildUpon()
        .appendQueryParameter("api", "1")
        .appendQueryParameter("destination", directionsQuery)
        .appendQueryParameter("travelmode", "driving")
        .build()
        .toString(),
    fees = fees,
    hours = hours,
    license = license,
    licenseCovered = licenseCovered,
    accessNote = accessNote,
    sources = sources,
    checkedOn = checkedOn,
    tideStation = tideStation?.let { TideStationUi(it.id, it.name, it.hourly) },
)
