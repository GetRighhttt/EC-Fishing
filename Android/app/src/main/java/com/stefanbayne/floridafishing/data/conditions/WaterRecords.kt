package com.stefanbayne.floridafishing.data.conditions

import com.stefanbayne.floridafishing.domain.conditions.NoaaResponseException

import com.stefanbayne.floridafishing.domain.conditions.WaterObservation
import java.io.IOException
import java.time.Instant
import org.json.JSONObject

/**
 * Decodes observations from the requested gauge and discards stale or invalid measurements.
 *
 * @author Stefan Bayne
 * @since 2026-12-07
 */
internal object WaterRecords {
    enum class Product(val apiName: String) {
        LEVEL("water_level"),
        TEMPERATURE("water_temperature"),
        SALINITY("salinity"),
    }

    data class Record(val time: String, val value: String?)

    fun readings(json: JSONObject, stationId: String, product: Product): List<Record> {
        json.optJSONObject("error")?.let { error ->
            if (error.optString("message").contains("no data", ignoreCase = true)) return emptyList()
            throw NoaaResponseException()
        }
        val rows = json.getJSONArray("data")
        if (rows.length() == 0) return emptyList()
        if (json.getJSONObject("metadata").getString("id") != stationId) {
            throw IOException("NOAA returned readings for a different station")
        }
        val valueKey = if (product == Product.SALINITY) "s" else "v"
        return List(rows.length()) { index ->
            val row = rows.getJSONObject(index)
            Record(row.getString("t"), if (row.isNull(valueKey)) null else row.getString(valueKey))
        }
    }

    fun latest(records: List<Record>, product: Product, now: Instant): WaterObservation.Reading? {
        val earliest = now.minusSeconds(30 * 60)
        val latest = now.plusSeconds(5 * 60)
        return records.mapNotNull { record ->
            val value = record.value?.toDoubleOrNull() ?: return@mapNotNull null
            if (!value.isFinite() || (product == Product.SALINITY && value < 0)) return@mapNotNull null
            val time = NoaaDataApi.instant(record.time) ?: return@mapNotNull null
            if (time < earliest || time > latest) return@mapNotNull null
            WaterObservation.Reading(value, time)
        }.maxByOrNull { it.measuredAt }
    }
}
