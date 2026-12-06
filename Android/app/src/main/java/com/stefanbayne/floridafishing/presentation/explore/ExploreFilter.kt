package com.stefanbayne.floridafishing.presentation.explore

import androidx.annotation.StringRes
import com.stefanbayne.floridafishing.R

/**
 * Names the catalog filters shown above the map and list.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
enum class ExploreFilter(@param:StringRes val title: Int) {
    ALL(R.string.filter_all),
    PIER(R.string.filter_pier),
    SHORE(R.string.filter_shore),
    LICENSE_COVERED(R.string.filter_license_covered),
}
