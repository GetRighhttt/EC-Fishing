package com.stefanbayne.floridafishing.data.conditions

import com.stefanbayne.floridafishing.domain.conditions.NoaaResponseException

import org.json.JSONObject

/**
 * Reads NOAA's UTC timestamp, height string, and optional event code.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
internal object TideRecords {
    data class Prediction(val time: String, val feet: String, val type: String?)

    fun predictions(json: JSONObject): List<Prediction> {
        json.optJSONObject("error")?.let { error ->
            val noPredictions = error.optString("message").contains("no predictions data", ignoreCase = true)
            throw NoaaResponseException(noTidePredictions = noPredictions)
        }
        val predictions = json.getJSONArray("predictions")
        return List(predictions.length()) { index ->
            val item = predictions.getJSONObject(index)
            Prediction(
                time = item.getString("t"),
                feet = item.getString("v"),
                type = if (item.isNull("type")) null else item.getString("type"),
            )
        }
    }
}
