package com.stefanbayne.floridafishing.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stefanbayne.floridafishing.domain.conditions.ConditionsRateLimitException
import com.stefanbayne.floridafishing.domain.conditions.ConditionsRepository
import com.stefanbayne.floridafishing.domain.conditions.TideDay
import com.stefanbayne.floridafishing.domain.conditions.TidePoint
import com.stefanbayne.floridafishing.presentation.explore.SpotUiModel
import java.io.InterruptedIOException
import java.net.NoRouteToHostException
import java.net.UnknownHostException
import java.text.NumberFormat
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Runs three requests independently and maps the results into the units and times shown on the spot.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
internal class SpotDetailViewModel(
    spot: SpotUiModel,
    private val repository: ConditionsRepository,
) : ViewModel() {
    private val latitude = spot.latitude
    private val longitude = spot.longitude
    private val station = spot.tideStation
    private val screen = MutableStateFlow(SpotDetailUiState())
    val uiState = screen.asStateFlow()
    val nwsUrl = "https://forecast.weather.gov/MapClick.php?lat=$latitude&lon=$longitude"
    val tideUrl = station?.let { "https://tidesandcurrents.noaa.gov/noaatidepredictions.html?id=${it.id}" }

    private var weatherJob: Job? = null
    private var alertsJob: Job? = null
    private var tideJob: Job? = null

    init {
        loadWeather()
        loadAlerts()
        loadTides()
    }

    fun loadWeather() {
        weatherJob?.cancel()
        weatherJob = viewModelScope.launch {
            screen.update { it.copy(forecast = ConditionsLoad.Loading) }
            val result = load {
                val forecast = repository.forecast(latitude, longitude)
                SpotDetailUiState.ForecastUi(
                    issued = localTime(forecast.issued, forecast.zone),
                    hours = forecast.hours.map {
                        SpotDetailUiState.Hour(
                            localTime(it.start, forecast.zone),
                            "${it.temperature}°${it.unit}",
                            it.summary,
                            it.windDirection,
                            it.windSpeed,
                            it.rainChance,
                        )
                    },
                )
            }
            screen.update { it.copy(forecast = result) }
        }
    }

    fun loadAlerts() {
        alertsJob?.cancel()
        alertsJob = viewModelScope.launch {
            screen.update { it.copy(alerts = ConditionsLoad.Loading) }
            val result = load {
                repository.activeAlerts(latitude, longitude).map {
                    SpotDetailUiState.AlertUi(
                        it.title,
                        it.headline?.takeUnless { headline -> headline == it.title },
                        localTime(it.ends, TideDay.FloridaZone),
                    )
                }
            }
            screen.update { it.copy(alerts = result) }
        }
    }

    fun loadTides() {
        val requestedStation = station ?: return
        tideJob?.cancel()
        tideJob = viewModelScope.launch {
            screen.update { it.copy(tides = ConditionsLoad.Loading) }
            val result = load { tideUi(repository.predictions(requestedStation.id, requestedStation.hourly)) }
            screen.update { it.copy(tides = result) }
        }
    }

    private fun tideUi(day: TideDay): SpotDetailUiState.TideDayUi {
        val duration = Duration.between(day.start, day.end).seconds
        val heights = NumberFormat.getNumberInstance().apply {
            minimumFractionDigits = 1
            maximumFractionDigits = 1
        }
        return SpotDetailUiState.TideDayUi(
            curve = day.samples.map {
                val fraction = Duration.between(day.start, it.time).seconds.toFloat() / duration
                SpotDetailUiState.TideSample(fraction, it.feet)
            },
            events = day.events.map {
                val kind = when (it.kind) {
                    TidePoint.Kind.HIGH -> SpotDetailUiState.TideKind.HIGH
                    TidePoint.Kind.LOW -> SpotDetailUiState.TideKind.LOW
                    null -> null
                }
                SpotDetailUiState.TideEvent(kind, localTime(it.time, TideDay.FloridaZone), heights.format(it.feet))
            },
            isPartial = day.isPartial,
        )
    }

    private fun localTime(time: Instant, zone: ZoneId): String =
        DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
            .withLocale(Locale.getDefault())
            .withZone(zone)
            .format(time)

    private suspend fun <T> load(request: suspend () -> T): ConditionsLoad<T> = try {
        val value = request()
        currentCoroutineContext().ensureActive()
        ConditionsLoad.Ready(value)
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: Exception) {
        currentCoroutineContext().ensureActive()
        val reason = when (exception) {
            is UnknownHostException, is NoRouteToHostException -> ConditionsLoad.FailureReason.CONNECTION
            is InterruptedIOException -> ConditionsLoad.FailureReason.TIMEOUT
            is ConditionsRateLimitException -> ConditionsLoad.FailureReason.RATE_LIMITED
            else -> ConditionsLoad.FailureReason.UNAVAILABLE
        }
        ConditionsLoad.Failed(reason)
    }
}
