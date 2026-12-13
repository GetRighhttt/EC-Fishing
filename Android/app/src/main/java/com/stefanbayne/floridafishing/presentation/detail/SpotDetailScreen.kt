package com.stefanbayne.floridafishing.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.ViewModelStoreOwner
import com.stefanbayne.floridafishing.R
import com.stefanbayne.floridafishing.domain.conditions.ConditionsRepository
import com.stefanbayne.floridafishing.presentation.explore.SpotUiModel
import com.stefanbayne.floridafishing.presentation.explore.TideStationUi
import com.stefanbayne.floridafishing.presentation.theme.AtlasIcon
import com.stefanbayne.floridafishing.presentation.theme.AtlasSymbol
import com.stefanbayne.floridafishing.presentation.theme.AtlasTheme
import com.stefanbayne.floridafishing.presentation.theme.FishingProgress

/**
 * Shows access and parking before the optional weather and tides for a fishing spot.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpotDetailScreen(
    spot: SpotUiModel,
    isSaved: Boolean,
    onToggleSaved: () -> Unit,
    onBack: () -> Unit,
    onOpenDirections: () -> Unit,
    conditions: ConditionsRepository,
    owner: ViewModelStoreOwner,
    bottomPadding: Dp = 84.dp,
) {
    val colors = AtlasTheme.colors
    val model = viewModel<SpotDetailViewModel>(viewModelStoreOwner = owner, key = spot.id) {
        SpotDetailViewModel(spot, conditions, savedState = createSavedStateHandle())
    }
    val state by model.uiState.collectAsStateWithLifecycle()
    val view = LocalView.current
    val saveAnnouncement = stringResource(if (isSaved) R.string.detail_removed_announcement else R.string.detail_saved_announcement)

    SpotPage(title = stringResource(R.string.detail_spot_details), onBack = onBack, bottomPadding = bottomPadding) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                spot.name,
                modifier = Modifier.semantics { heading() },
                color = colors.ink,
                fontSize = 29.sp,
                letterSpacing = 0.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                stringResource(R.string.detail_spot_subtitle, spot.town, spot.accessTitle),
                color = colors.muted,
                fontSize = 14.sp,
                letterSpacing = 0.sp,
                lineHeight = 19.sp,
            )
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            SpotAction(
                title = stringResource(R.string.detail_directions),
                symbol = AtlasSymbol.DIRECTIONS,
                primary = true,
                onClick = onOpenDirections,
            )
            SpotAction(
                title = stringResource(if (isSaved) R.string.detail_saved else R.string.detail_save),
                label = stringResource(if (isSaved) R.string.detail_remove_saved else R.string.detail_save_spot),
                symbol = if (isSaved) AtlasSymbol.BOOKMARK_FILLED else AtlasSymbol.BOOKMARK,
                primary = false,
                onClick = {
                    onToggleSaved()
                    @Suppress("DEPRECATION")
                    view.announceForAccessibility(saveAnnouncement)
                },
            )
        }
        VisitFacts(spot)
        OfficialLink(stringResource(R.string.conditions_street_view), model.streetViewUrl)
        NearbyEssentials(spot)
        BeforeYouGo(spot.accessNote, state.alerts, model.nwsUrl, model::loadAlerts)
        Column {
            TextButton(onClick = model::refreshConditions, enabled = !model.isLoadingConditions(state)) {
                Text(stringResource(R.string.conditions_refresh_all))
            }
            state.lastConditionsCheck?.let {
                SpotBody(stringResource(R.string.conditions_last_check, it), compact = true, muted = true)
            }
            if (state.checkedTooRecently) {
                SpotBody(stringResource(R.string.conditions_refresh_wait), compact = true, muted = true)
            }
            SpotBody(stringResource(R.string.conditions_refresh_source), compact = true, muted = true)
        }
        ConditionsCalendar(state.days, state.selectedDay, model::selectDay)
        PlannerButton(stringResource(R.string.plan_title), icon = R.drawable.plan_calendar, onClick = model::startPlan)
        key(state.selectedDay.date) {
            WeatherSection(state.forecast, state.selectedDay == state.days.first(), model.nwsUrl, model::loadWeather)
        }
        spot.waterStation?.let { station ->
            WaterNowSection(station.name, state.water, model.waterUrl, model::loadWater)
        }
        TideSection(spot.tideStation, state.tides, model.tideUrl, model::loadTides)
        OfficialInformation(spot)
    }
    state.plan?.let { plan ->
        VisitPlanSheet(spot, state.selectedDay, plan, model::setArrival, model::closePlan)
    }
}

@Composable
private fun VisitFacts(spot: SpotUiModel) {
    val colors = AtlasTheme.colors
    Column {
        HorizontalDivider(color = colors.line)
        Column(
            Modifier.padding(vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SpotFact(stringResource(R.string.detail_parking), spot.parking)
            SpotFact(stringResource(R.string.detail_hours), spot.hours)
            SpotFact(stringResource(R.string.detail_fees), spot.fees)
            SpotFact(stringResource(R.string.detail_license), spot.license)
        }
        HorizontalDivider(color = colors.line)
    }
}

@Composable
private fun SpotFact(label: String, value: String) {
    val colors = AtlasTheme.colors
    Row(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            label, Modifier.widthIn(max = 110.dp), color = colors.muted,
            fontSize = 13.sp, lineHeight = 17.sp, letterSpacing = 0.sp,
        )
        Text(
            value,
            Modifier.weight(1f),
            color = colors.ink,
            textAlign = TextAlign.End,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            lineHeight = 17.sp,
            letterSpacing = 0.sp,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BeforeYouGo(note: String, alerts: ConditionsLoad<List<SpotDetailUiState.AlertUi>>, nwsUrl: String, onRetry: () -> Unit) {
    val colors = AtlasTheme.colors
    Column(
        Modifier.fillMaxWidth()
            .background(colors.soft, androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
            .padding(13.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        SpotHeading(stringResource(R.string.detail_before_you_go))
        SpotBody(note)
        when (alerts) {
            ConditionsLoad.Loading -> FishingProgress(stringResource(R.string.detail_alerts_loading), compact = true)
            is ConditionsLoad.Failed -> {
                RequestGuidance(alerts.reason)
                Text(
                    stringResource(R.string.detail_alerts_failed),
                    color = colors.ink,
                    fontSize = 11.sp,
                    letterSpacing = 0.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SpotTextAction(stringResource(R.string.detail_try_again), compact = true, onClick = onRetry)
                    OfficialLink(stringResource(R.string.detail_alerts_link), nwsUrl, compact = true)
                }
            }
            is ConditionsLoad.Ready -> alerts.value.forEach { alert ->
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                        AtlasIcon(AtlasSymbol.WARNING, Modifier.size(15.dp), colors.signal)
                        Text(alert.title, color = colors.signal, fontSize = 13.sp, letterSpacing = 0.sp, fontWeight = FontWeight.SemiBold)
                    }
                    alert.headline?.let { SpotBody(it, compact = true) }
                    alert.ends?.let { SpotBody(stringResource(R.string.detail_alert_end, it), compact = true, muted = true) }
                    OfficialLink(stringResource(R.string.detail_alert_link), nwsUrl, compact = true)
                }
            }
        }
    }
}

@Composable
private fun WeatherSection(forecast: ConditionsLoad<SpotDetailUiState.ForecastUi>, today: Boolean, nwsUrl: String, onRetry: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        SpotHeading(stringResource(R.string.conditions_hourly))
        when (forecast) {
            ConditionsLoad.Loading -> FishingProgress(stringResource(R.string.detail_weather_loading))
            is ConditionsLoad.Failed -> {
                RequestGuidance(forecast.reason)
                SpotBody(stringResource(R.string.detail_weather_failed))
                SpotTextAction(stringResource(R.string.detail_try_again), onClick = onRetry)
            }
            is ConditionsLoad.Ready -> {
                val report = forecast.value
                if (report.overnight.isEmpty() && report.preview.isEmpty()) {
                    SpotBody(stringResource(if (today) R.string.detail_weather_empty else R.string.conditions_empty_date))
                }
                ForecastDisclosure(stringResource(R.string.conditions_overnight), report.overnight)
                report.preview.forEach { ForecastRow(it) }
                ForecastDisclosure(stringResource(R.string.conditions_later), report.later)
                SpotBody(stringResource(R.string.detail_weather_issued, report.issued), compact = true, muted = true)
            }
        }
        OfficialLink(stringResource(R.string.detail_weather_link), nwsUrl)
    }
}

@Composable
private fun ForecastDisclosure(title: String, hours: List<SpotDetailUiState.Hour>) {
    if (hours.isEmpty()) return
    var expanded by rememberSaveable { mutableStateOf(false) }
    ExpandableForecastButton(title, expanded, onClick = { expanded = !expanded })
    if (expanded) hours.forEach { ForecastRow(it) }
}

@Composable
private fun ForecastRow(hour: SpotDetailUiState.Hour) {
    Column(Modifier.semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            SpotBody(hour.time, emphasized = true)
            SpotBody(hour.temperature, emphasized = true)
        }
        SpotBody(stringResource(R.string.detail_weather_wind, hour.summary, hour.windDirection, hour.windSpeed), compact = true)
        hour.rainChance?.let { SpotBody(stringResource(R.string.detail_weather_rain, it), compact = true) }
    }
    HorizontalDivider(color = AtlasTheme.colors.line)
}

@Composable
private fun TideSection(
    station: TideStationUi?,
    tides: ConditionsLoad<SpotDetailUiState.TideDayUi>,
    tideUrl: String?,
    onRetry: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        SpotHeading(stringResource(R.string.detail_tide_predictions))
        if (station == null) {
            SpotBody(stringResource(R.string.detail_tide_unavailable))
            return@Column
        }
        SpotBody(stringResource(R.string.detail_tide_station, station.name), compact = true, muted = true)
        if (!station.hourly) {
            SpotBody(stringResource(R.string.detail_tide_high_low_only), compact = true, muted = true)
        }
        when (tides) {
            ConditionsLoad.Loading -> FishingProgress(stringResource(R.string.detail_tide_loading))
            is ConditionsLoad.Failed -> {
                RequestGuidance(tides.reason)
                SpotBody(stringResource(R.string.detail_tide_failed))
                SpotTextAction(stringResource(R.string.detail_try_again), onClick = onRetry)
            }
            is ConditionsLoad.Ready -> {
                TideChart(tides.value)
                if (tides.value.isPartial) {
                    tides.value.partialFailure?.let { RequestGuidance(it) }
                    val message = if (tides.value.events.isEmpty()) R.string.detail_tide_events_unavailable
                        else R.string.detail_tide_chart_unavailable
                    SpotBody(stringResource(message), compact = true, muted = true)
                    SpotTextAction(stringResource(R.string.detail_try_again), onClick = onRetry)
                }
            }
        }
        tideUrl?.let { OfficialLink(stringResource(R.string.detail_tide_link), it) }
    }
}

@Composable
internal fun RequestGuidance(reason: ConditionsLoad.FailureReason) {
    val message = when (reason) {
        ConditionsLoad.FailureReason.Connection -> stringResource(R.string.detail_connection_failed)
        ConditionsLoad.FailureReason.Timeout -> stringResource(R.string.detail_request_timeout)
        is ConditionsLoad.FailureReason.Http -> stringResource(httpGuidanceResource(reason.code), reason.code)
        ConditionsLoad.FailureReason.NoTidePredictions -> stringResource(R.string.detail_noaa_no_tides)
        ConditionsLoad.FailureReason.NoaaRejected -> stringResource(R.string.detail_noaa_rejected)
        ConditionsLoad.FailureReason.InvalidResponse -> stringResource(R.string.detail_invalid_response)
        ConditionsLoad.FailureReason.Unavailable -> return
    }
    SpotBody(message, compact = true, muted = true)
}

private fun httpGuidanceResource(status: Int): Int = when (status) {
    400 -> R.string.detail_http_bad_request
    401 -> R.string.detail_http_unauthorized
    403 -> R.string.detail_http_forbidden
    404 -> R.string.detail_http_not_found
    408 -> R.string.detail_http_request_timeout
    410 -> R.string.detail_http_gone
    422 -> R.string.detail_http_unprocessable
    429 -> R.string.detail_rate_limited
    500 -> R.string.detail_http_internal_error
    502 -> R.string.detail_http_bad_gateway
    503 -> R.string.detail_http_unavailable
    504 -> R.string.detail_http_gateway_timeout
    in 500..599 -> R.string.detail_http_server_error
    else -> R.string.detail_http_unexpected
}

@Composable
private fun OfficialInformation(spot: SpotUiModel) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        SpotHeading(stringResource(R.string.detail_official_information))
        SpotBody(stringResource(R.string.detail_checked, spot.checkedOn), compact = true, muted = true)
        spot.sources.forEachIndexed { index, url ->
            OfficialLink(
                stringResource(if (index == 0) R.string.detail_official_spot else R.string.detail_official_parking),
                url,
            )
        }
        OfficialLink(
            stringResource(R.string.detail_visitor_license),
            "https://myfwc.com/license/recreational/visitors/",
        )
    }
}

@Composable
internal fun OfficialLink(title: String, url: String, compact: Boolean = false) {
    val handler = LocalUriHandler.current
    SpotTextAction(title, compact = compact, onClick = { handler.openUri(url) })
}
