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
            region = region?.let { key -> FishingSpot.Region.entries.first { it.catalogKey == key } }
                ?: FishingSpot.Region.NORTHWEST_FLORIDA,
            access = accessType,
            coordinate = FishingSpot.Coordinate(latitude, longitude),
            parking = parking,
            directionsQuery = directionsQuery,
            parkingCoordinate = parkingCoordinate?.takeIf { it.latitude in -90.0..90.0 && it.longitude in -180.0..180.0 }
                ?.let { FishingSpot.Coordinate(it.latitude, it.longitude) },
            fees = fees,
            hasFreeEntry = hasFreeEntry,
            hasAccessibleFishingArea = hasAccessibleFishingArea,
            hours = hours,
            license = license,
            licenseCovered = licenseCovered,
            accessNote = accessNote,
            sources = sources,
            checkedOn = checkedOn,
            waterStation = waterStation?.let { FishingSpot.WaterStation(it.id, it.name, it.reportsSalinity) },
            tideStation = tideStation?.let { FishingSpot.TideStation(it.id, it.name, it.hourly) },
        )
    }
}
