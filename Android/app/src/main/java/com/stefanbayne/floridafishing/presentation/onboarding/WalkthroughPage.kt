package com.stefanbayne.floridafishing.presentation.onboarding

import androidx.annotation.StringRes
import com.stefanbayne.floridafishing.R

/**
 * Pairs each step in the intro with its instructional copy.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
internal enum class WalkthroughPage(@StringRes val title: Int, @StringRes val detail: Int) {
    SPOTS(R.string.walkthrough_spots_title, R.string.walkthrough_spots_detail),
    CONDITIONS(R.string.walkthrough_conditions_title, R.string.walkthrough_conditions_detail),
    PARKING(R.string.walkthrough_parking_title, R.string.walkthrough_parking_detail),
}
