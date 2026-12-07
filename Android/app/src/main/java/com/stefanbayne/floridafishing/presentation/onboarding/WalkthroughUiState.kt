package com.stefanbayne.floridafishing.presentation.onboarding

import androidx.annotation.StringRes
import com.stefanbayne.floridafishing.R

/**
 * Keeps paging and presentation together so Help can replay the intro over Explore.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
internal data class WalkthroughUiState(
    val page: WalkthroughPage = WalkthroughPage.SPOTS,
    val presentation: Presentation,
) {
    enum class Presentation { FIRST_LAUNCH, FINISHED, REPLAY }

    @get:StringRes
    val dismissLabel: Int
        get() = if (presentation == Presentation.REPLAY) R.string.walkthrough_close else R.string.walkthrough_skip

    @get:StringRes
    val advanceLabel: Int
        get() = when {
            page != WalkthroughPage.PARKING -> R.string.walkthrough_continue
            presentation == Presentation.REPLAY -> R.string.about_done
            else -> R.string.walkthrough_start
        }
}
