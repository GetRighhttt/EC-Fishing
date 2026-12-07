package com.stefanbayne.floridafishing.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.stefanbayne.floridafishing.R
import com.stefanbayne.floridafishing.domain.conditions.ConditionsRepository
import com.stefanbayne.floridafishing.presentation.explore.SpotUiModel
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
    bottomPadding: Dp = 84.dp,
) {
    val colors = AtlasTheme.colors
    val owner = remember(spot.id) {
        object : ViewModelStoreOwner {
            override val viewModelStore = ViewModelStore()
        }
    }
    DisposableEffect(owner) {
        onDispose { owner.viewModelStore.clear() }
    }
    val factory = remember(spot.id, conditions) {
        viewModelFactory { initializer { SpotDetailViewModel(spot, conditions) } }
    }
    val model = viewModel<SpotDetailViewModel>(viewModelStoreOwner = owner, factory = factory)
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
        BeforeYouGo(spot.accessNote, state.alerts, model.nwsUrl, model::loadAlerts)
        WeatherSection(state.forecast, model.nwsUrl, model::loadWeather)
        TideSection(spot.tideStation?.name, state.tides, model.tideUrl, model::loadTides)
        OfficialInformation(spot)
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
                Text(
                    stringResource(R.string.detail_alerts_failed),
                    color = colors.ink,
                    fontSize = 11.sp,
                    letterSpacing = 0.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                RequestGuidance(alerts.reason)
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
                    SpotBody(stringResource(R.string.detail_alert_end, alert.ends), compact = true, muted = true)
                    OfficialLink(stringResource(R.string.detail_alert_link), nwsUrl, compact = true)
                }
            }
        }
    }
}

@Composable
private fun WeatherSection(forecast: ConditionsLoad<SpotDetailUiState.ForecastUi>, nwsUrl: String, onRetry: () -> Unit) {
    val colors = AtlasTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        SpotHeading(stringResource(R.string.detail_weather))
        when (forecast) {
            ConditionsLoad.Loading -> FishingProgress(stringResource(R.string.detail_weather_loading))
            is ConditionsLoad.Failed -> {
                SpotBody(stringResource(R.string.detail_weather_failed))
                RequestGuidance(forecast.reason)
                SpotTextAction(stringResource(R.string.detail_try_again), onClick = onRetry)
            }
            is ConditionsLoad.Ready -> {
                val report = forecast.value
                if (report.hours.isEmpty()) SpotBody(stringResource(R.string.detail_weather_empty))
                report.hours.forEach { hour ->
                    Column(
                        Modifier.semantics(mergeDescendants = true) {},
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            SpotBody(hour.time, emphasized = true)
                            Spacer(Modifier.weight(1f))
                            SpotBody(hour.temperature, emphasized = true)
                        }
                        SpotBody(stringResource(R.string.detail_weather_wind, hour.summary, hour.windDirection, hour.windSpeed), compact = true)
                        hour.rainChance?.let { SpotBody(stringResource(R.string.detail_weather_rain, it), compact = true) }
                    }
                    HorizontalDivider(color = colors.line)
                }
                SpotBody(stringResource(R.string.detail_weather_issued, report.issued), compact = true, muted = true)
            }
        }
        OfficialLink(stringResource(R.string.detail_weather_link), nwsUrl)
    }
}

@Composable
private fun TideSection(
    station: String?,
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
        SpotBody(stringResource(R.string.detail_tide_station, station), compact = true, muted = true)
        when (tides) {
            ConditionsLoad.Loading -> FishingProgress(stringResource(R.string.detail_tide_loading))
            is ConditionsLoad.Failed -> {
                SpotBody(stringResource(R.string.detail_tide_failed))
                RequestGuidance(tides.reason)
                SpotTextAction(stringResource(R.string.detail_try_again), onClick = onRetry)
            }
            is ConditionsLoad.Ready -> {
                TideChart(tides.value)
                if (tides.value.isPartial) {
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
private fun RequestGuidance(reason: ConditionsLoad.FailureReason) {
    val message = when (reason) {
        ConditionsLoad.FailureReason.CONNECTION -> R.string.detail_connection_failed
        ConditionsLoad.FailureReason.TIMEOUT -> R.string.detail_request_timeout
        ConditionsLoad.FailureReason.RATE_LIMITED -> R.string.detail_rate_limited
        ConditionsLoad.FailureReason.UNAVAILABLE -> return
    }
    SpotBody(stringResource(message), compact = true, muted = true)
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
private fun OfficialLink(title: String, url: String, compact: Boolean = false) {
    val handler = LocalUriHandler.current
    SpotTextAction(title, compact = compact, onClick = { handler.openUri(url) })
}
