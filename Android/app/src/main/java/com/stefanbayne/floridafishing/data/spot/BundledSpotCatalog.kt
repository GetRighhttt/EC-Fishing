package com.stefanbayne.floridafishing.data.spot

import android.content.res.AssetManager
import com.stefanbayne.floridafishing.domain.spot.FishingSpot
import com.stefanbayne.floridafishing.domain.spot.SpotCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

/**
 * Loads checked records off the main thread and rejects a partial catalog.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
class BundledSpotCatalog(private val assets: AssetManager) : SpotCatalog {
    override suspend fun load(): List<FishingSpot> = withContext(Dispatchers.IO) {
        val records = assets.open("FishingSpots.json").bufferedReader().use { JSONArray(it.readText()) }
        val spots = List(records.length()) { index -> SpotRecord.read(records.getJSONObject(index)).toDomain() }
        require(spots.map { it.id }.toSet().size == spots.size)
        spots
    }

    private fun SpotRecord.toDomain(): FishingSpot {
        require(latitude in -90.0..90.0 && longitude in -180.0..180.0)
        val accessType = when (access) {
            "pier" -> FishingSpot.Access.PIER
            "shore" -> FishingSpot.Access.SHORE
            else -> error("Unrecognized fishing access")
        }
        return FishingSpot(
            id = id,
            name = name,
            town = town,
            access = accessType,
            coordinate = FishingSpot.Coordinate(latitude, longitude),
            parking = parking,
            directionsQuery = directionsQuery,
            fees = fees,
            hours = hours,
            license = license,
            licenseCovered = licenseCovered,
            accessNote = accessNote,
            sources = sources,
            checkedOn = checkedOn,
            tideStation = tideStation?.let { FishingSpot.TideStation(it.id, it.name, it.hourly) },
        )
    }
}
