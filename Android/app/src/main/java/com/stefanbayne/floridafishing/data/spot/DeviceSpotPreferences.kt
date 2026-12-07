package com.stefanbayne.floridafishing.data.spot

import android.content.SharedPreferences
import androidx.core.content.edit
import com.stefanbayne.floridafishing.domain.spot.SpotPreferences
import org.json.JSONArray
import org.json.JSONException

/**
 * Stores the bookmark order and appearance on this device.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
class DeviceSpotPreferences(private val storage: SharedPreferences) : SpotPreferences {
    override var savedIds: List<String>
        get() {
            val stored = storage.getString("savedSpotIDs", null) ?: return emptyList()
            return try {
                val values = JSONArray(stored)
                List(values.length()) { index -> values.getString(index) }.distinct()
            } catch (_: JSONException) {
                emptyList()
            }
        }
        set(value) {
            storage.edit { putString("savedSpotIDs", JSONArray(value).toString()) }
        }

    override var appearance: SpotPreferences.Appearance
        get() = SpotPreferences.Appearance.entries.firstOrNull {
            it.name == storage.getString("atlasAppearance", null)
        } ?: SpotPreferences.Appearance.SYSTEM
        set(value) {
            storage.edit { putString("atlasAppearance", value.name) }
        }

    override var satellite: Boolean
        get() = storage.getBoolean("atlasSatellite", false)
        set(value) {
            storage.edit { putBoolean("atlasSatellite", value) }
        }
}
