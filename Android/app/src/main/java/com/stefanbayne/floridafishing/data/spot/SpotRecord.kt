package com.stefanbayne.floridafishing.data.spot

import org.json.JSONObject

/**
 * Reads the bundled catalog schema shared with the iPhone app.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
internal data class SpotRecord(
    val id: String,
    val name: String,
    val town: String,
    val region: String?,
    val access: String,
    val latitude: Double,
    val longitude: Double,
    val parking: String,
    val directionsQuery: String,
    val parkingCoordinate: Coordinate?,
    val fees: String,
    val hasFreeEntry: Boolean,
    val hasAccessibleFishingArea: Boolean,
    val hours: String,
    val license: String,
    val licenseCovered: Boolean,
    val accessNote: String,
    val sources: List<String>,
    val checkedOn: String,
    val tideStation: Station?,
    val waterStation: WaterStation?,
) {
    data class Coordinate(val latitude: Double, val longitude: Double)
    data class WaterStation(val id: String, val name: String, val reportsSalinity: Boolean)
    data class Station(val id: String, val name: String, val hourly: Boolean)

    companion object {
        fun read(json: JSONObject): SpotRecord = with(json) {
            val sourceUrls = getJSONArray("sources")
            SpotRecord(
                id = getString("id"),
                name = getString("name"),
                town = getString("town"),
                region = if (isNull("region")) null else getString("region"),
                access = getString("access"),
                latitude = getDouble("latitude"),
                longitude = getDouble("longitude"),
                parking = getString("parking"),
                directionsQuery = getString("directionsQuery"),
                parkingCoordinate = optJSONObject("parkingCoordinate")?.let {
                    Coordinate(it.getDouble("latitude"), it.getDouble("longitude"))
                },
                fees = getString("fees"),
                hasFreeEntry = opt("hasFreeEntry") == true,
                hasAccessibleFishingArea = opt("hasAccessibleFishingArea") == true,
                hours = getString("hours"),
                license = getString("license"),
                licenseCovered = getBoolean("licenseCovered"),
                accessNote = getString("accessNote"),
                sources = List(sourceUrls.length()) { sourceUrls.getString(it) },
                checkedOn = getString("checkedOn"),
                waterStation = optJSONObject("waterStation")?.let {
                    WaterStation(it.getString("id"), it.getString("name"), it.optBoolean("reportsSalinity"))
                },
                tideStation = optJSONObject("tideStation")?.let { station ->
                    Station(station.getString("id"), station.getString("name"), station.getBoolean("hourly"))
                },
            )
        }
    }
}
