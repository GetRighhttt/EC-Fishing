package com.stefanbayne.floridafishing.presentation.detail

/**
 * Keeps weather, alerts, and tide predictions in separate loading states.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
internal data class SpotDetailUiState(
    val forecast: ConditionsLoad<ForecastUi> = ConditionsLoad.Loading,
    val alerts: ConditionsLoad<List<AlertUi>> = ConditionsLoad.Loading,
    val tides: ConditionsLoad<TideDayUi> = ConditionsLoad.Loading,
) {
    data class ForecastUi(val issued: String, val hours: List<Hour>)
    data class Hour(
        val time: String,
        val temperature: String,
        val summary: String,
        val windDirection: String,
        val windSpeed: String,
        val rainChance: Int?,
    )

    data class AlertUi(val title: String, val headline: String?, val ends: String)
    data class TideDayUi(val curve: List<TideSample>, val events: List<TideEvent>, val isPartial: Boolean)
    data class TideSample(val dayFraction: Float, val feet: Double)
    data class TideEvent(val kind: TideKind?, val time: String, val feet: String)
    enum class TideKind { HIGH, LOW }
}
