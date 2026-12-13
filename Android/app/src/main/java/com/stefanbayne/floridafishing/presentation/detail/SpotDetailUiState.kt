package com.stefanbayne.floridafishing.presentation.detail

import java.time.LocalDate
import java.time.LocalTime

/**
 * Keeps the selected day and independently loaded conditions with the visit plan they describe.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
internal data class SpotDetailUiState(
    val days: List<Day>,
    val selectedDay: Day,
    val forecast: ConditionsLoad<ForecastUi> = ConditionsLoad.Loading,
    val alerts: ConditionsLoad<List<AlertUi>> = ConditionsLoad.Loading,
    val tides: ConditionsLoad<TideDayUi> = ConditionsLoad.Loading,
    val water: ConditionsLoad<List<WaterReading>> = ConditionsLoad.Loading,
    val plan: VisitPlan? = null,
    val lastConditionsCheck: String? = null,
    val checkedTooRecently: Boolean = false,
) {
    data class Day(
        val date: LocalDate,
        val weekday: String,
        val dayNumber: String,
        val fullDate: String,
        val dateLabel: String,
    )
    data class ForecastUi(val issued: String, val overnight: List<Hour>, val preview: List<Hour>, val later: List<Hour>)
    data class Hour(
        val time: String,
        val temperature: String,
        val summary: String,
        val windDirection: String,
        val windSpeed: String,
        val rainChance: Int?,
    )

    data class AlertUi(val title: String, val headline: String?, val ends: String?)
    data class TideDayUi(
        val curve: List<TideSample>,
        val events: List<TideEvent>,
        val isPartial: Boolean,
        val partialFailure: ConditionsLoad.FailureReason? = null,
    )
    data class TideSample(val dayFraction: Float, val feet: Double)
    data class TideEvent(val kind: TideKind?, val time: String, val feet: String)
    enum class TideKind { HIGH, LOW }
    enum class Measurement { TEMPERATURE, LEVEL, SALINITY }
    data class WaterReading(val measurement: Measurement, val value: String, val measuredAt: String)
    data class VisitPlan(
        val arrival: String,
        val time: LocalTime,
        val timeLabel: String,
        val availableDays: List<Day>,
        val forecast: ConditionsLoad<Hour?>,
        val nextTide: ConditionsLoad<TideEvent?>,
    )
}
