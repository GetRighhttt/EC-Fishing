package com.stefanbayne.floridafishing.domain.spot

/**
 * Records the operator rules and mapped fishing segments for a spot.
 *
 * @author Stefan Bayne
 * @since 2026-12-08
 */
internal data class FishingAccessArea(
    val rulesUrl: String,
    val mapUrl: String,
    val segments: List<Segment>,
) {
    data class Segment(
        val label: String,
        val rule: Rule,
        val coordinates: List<FishingSpot.Coordinate>,
    )

    enum class Rule { FISHING, NO_FISHING }
}
