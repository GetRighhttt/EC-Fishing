package com.stefanbayne.floridafishing.domain.spot

/**
 * Keeps ordered bookmarks and the selected appearance between launches.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
interface SpotPreferences {
    var savedIds: List<String>
    var appearance: Appearance
    var satellite: Boolean

    enum class Appearance {
        SYSTEM,
        LIGHT,
        DARK,
    }
}
