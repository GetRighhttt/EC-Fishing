package com.stefanbayne.floridafishing.data.spot

import android.content.Context
import com.stefanbayne.floridafishing.domain.spot.FishingAccessArea
import com.stefanbayne.floridafishing.domain.spot.FishingSpot
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject

/**
 * Reads optional fishing-access lines from the catalog shared with iOS.
 *
 * @author Stefan Bayne
 * @since 2026-12-08
 */
internal class BundledFishingAccess(context: Context) {
    private val assets = context.applicationContext.assets

    suspend fun area(spotId: String): FishingAccessArea? = withContext(Dispatchers.IO) {
        try {
            val document = assets.open("FishingAccess.json").bufferedReader().use { JSONObject(it.readText()) }
            val area = document.optJSONObject(spotId) ?: return@withContext null
            val segments = area.getJSONArray("segments")
            val mapped = (0 until segments.length()).mapNotNull { index ->
                val segment = segments.getJSONObject(index)
                val rule = when (segment.getString("rule")) {
                    "fishing" -> FishingAccessArea.Rule.FISHING
                    "noFishing" -> FishingAccessArea.Rule.NO_FISHING
                    else -> return@mapNotNull null
                }
                val path = segment.getJSONArray("coordinates")
                val coordinates = (0 until path.length()).map { point ->
                    val coordinate = path.getJSONObject(point)
                    FishingSpot.Coordinate(coordinate.getDouble("latitude"), coordinate.getDouble("longitude"))
                }
                if (coordinates.size < 2) return@mapNotNull null
                FishingAccessArea.Segment(segment.getString("label"), rule, coordinates)
            }
            if (mapped.isEmpty()) null
            else FishingAccessArea(area.getString("rulesURL"), area.getString("mapURL"), mapped)
        } catch (_: IOException) {
            null
        } catch (_: JSONException) {
            null
        }
    }
}
