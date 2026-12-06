package com.stefanbayne.floridafishing.domain.conditions

import java.time.Instant

/**
 * A tide height in feet relative to mean lower low water.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
data class TidePoint(val time: Instant, val feet: Double, val kind: Kind?) {
    enum class Kind { HIGH, LOW }
}
