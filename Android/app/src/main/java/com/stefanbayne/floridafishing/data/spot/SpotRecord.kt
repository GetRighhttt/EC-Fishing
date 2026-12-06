package com.stefanbayne.floridafishing.data.spot

import org.json.JSONObject

/**
 * Reads the original bundled catalog schema shared with the iPhone app.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
internal data class SpotRecord(
    val id: String,
    val name: String,
    val town: String,
    val access: String,
    val latitude: Double,
    val longitude: Double,
    val parking: String,
    val directionsQuery: String,
    val fees: String,
    val hours: String,
    val license: String,
    val licenseCovered: Boolean,
    val accessNote: String,
    val sources: List<String>,
    val checkedOn: String,
    val tideStation: Station?,
) {
    data class Station(val id: String, val name: String, val hourly: Boolean)

    companion object {
        fun read(json: JSONObject): SpotRecord = with(json) {
            val sourceUrls = getJSONArray("sources")
            SpotRecord(
                id = getString("id"),
                name = getString("name"),
                town = getString("town"),
                access = getString("access"),
                latitude = getDouble("latitude"),
                longitude = getDouble("longitude"),
                parking = getString("parking"),
                directionsQuery = getString("directionsQuery"),
                fees = getString("fees"),
                hours = getString("hours"),
                license = getString("license"),
                licenseCovered = getBoolean("licenseCovered"),
                accessNote = getString("accessNote"),
                sources = List(sourceUrls.length()) { sourceUrls.getString(it) },
                checkedOn = getString("checkedOn"),
                tideStation = optJSONObject("tideStation")?.let { station ->
                    Station(station.getString("id"), station.getString("name"), station.getBoolean("hourly"))
                },
            )
        }
    }
}
