package com.stefanbayne.floridafishing.presentation.explore

import androidx.annotation.StringRes
import com.stefanbayne.floridafishing.R

/**
 * Names the appearance choices in the Explore menu.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
enum class AppearanceUi(@param:StringRes val title: Int) {
    SYSTEM(R.string.appearance_system),
    LIGHT(R.string.appearance_light),
    DARK(R.string.appearance_dark),
}
