package com.stefanbayne.floridafishing.presentation.app

import com.stefanbayne.floridafishing.presentation.explore.SpotUiModel

/**
 * Identifies the active tab and its current navigation depth.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
internal sealed interface AtlasDestination {
    val tab: AtlasTab
    val depth: Int

    data class Root(override val tab: AtlasTab) : AtlasDestination {
        override val depth = 0
    }

    data class Detail(override val tab: AtlasTab, val spot: SpotUiModel) : AtlasDestination {
        override val depth = 1
    }

    data class Directions(override val tab: AtlasTab, val spot: SpotUiModel) : AtlasDestination {
        override val depth = 2
    }
}
