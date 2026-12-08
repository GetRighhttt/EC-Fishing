package com.stefanbayne.floridafishing.domain.conditions

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * Bounds arrivals to the remaining minutes of the spot's five local forecast days.
 *
 * @author Stefan Bayne
 * @since 2026-12-07
 */
internal class VisitPlanTiming(firstDate: LocalDate, private val zone: ZoneId) {
    val dates = List(5) { firstDate.plusDays(it.toLong()) }
    private val lastMinute = dates.last().plusDays(1).atStartOfDay(zone).toInstant().minusSeconds(60)

    fun arrival(date: LocalDate, time: LocalTime, earliest: Instant): Instant {
        val lowerBound = firstMinute(earliest)
        val local = date.atTime(time).atZone(zone)
        val first = local.toInstant()
        val requested = if (first < lowerBound) local.withLaterOffsetAtOverlap().toInstant() else first
        return requested.coerceIn(lowerBound, lastMinute)
    }

    fun clamp(arrival: Instant, earliest: Instant): Instant =
        arrival.coerceIn(firstMinute(earliest), lastMinute)

    private fun firstMinute(earliest: Instant): Instant =
        earliest.truncatedTo(ChronoUnit.MINUTES).coerceAtMost(lastMinute)
}
