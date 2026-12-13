package com.stefanbayne.floridafishing.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stefanbayne.floridafishing.domain.conditions.ConditionsRepository
import com.stefanbayne.floridafishing.domain.conditions.SpotForecast
import com.stefanbayne.floridafishing.domain.conditions.TideDay
import com.stefanbayne.floridafishing.domain.conditions.VisitPlanTiming
import com.stefanbayne.floridafishing.presentation.explore.SpotUiModel
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Keeps the five-day forecast, daily tides and visit plan in the fishing spot's local time.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
internal class SpotDetailViewModel(
    private val spot: SpotUiModel,
    private val repository: ConditionsRepository,
    private val clock: Clock = Clock.systemUTC(),
    private val savedState: SavedStateHandle = SavedStateHandle(),
) : ViewModel() {
    private val zone = spot.timeZone
    private val formatter = SpotConditionsFormatter(zone)
    private var firstDate = LocalDate.now(clock.withZone(zone))
    private var timing = VisitPlanTiming(firstDate, zone)
    private var days = timing.dates.map(formatter::day)
    private var planStart = clock.instant()
    private var arrival = savedState.get<Long>("arrival")?.let(Instant::ofEpochMilli)?.let { restored ->
        timing.clamp(restored, planStart)
    }
    private val restoredDay = arrival?.atZone(zone)?.toLocalDate()?.toEpochDay()
        ?: savedState.get<Long>("selectedDay")
    private val screen = MutableStateFlow(
        SpotDetailUiState(days, days.firstOrNull { it.date.toEpochDay() == restoredDay } ?: days.first()),
    )
    val uiState = screen.asStateFlow()
    val nwsUrl = "https://forecast.weather.gov/MapClick.php?lat=${spot.latitude}&lon=${spot.longitude}"
    val tideUrl = spot.tideStation?.let { "https://tidesandcurrents.noaa.gov/noaatidepredictions.html?id=${it.id}" }
    val waterUrl = spot.waterStation?.let { "https://tidesandcurrents.noaa.gov/stationhome.html?id=${it.id}" }
    val streetViewUrl: String
        get() {
            val parking = spot.parkingCoordinate
            val viewpoint = "${parking?.latitude ?: spot.latitude}%2C${parking?.longitude ?: spot.longitude}"
            return "https://www.google.com/maps/@?api=1&map_action=pano&viewpoint=$viewpoint"
        }

    private var forecast: ConditionsLoad<SpotForecast> = ConditionsLoad.Loading
    private var tides: ConditionsLoad<TideDay> = ConditionsLoad.Loading
    private val tideDays = mutableMapOf<LocalDate, TideDay>()

    private var weatherJob: Job? = null
    private var alertsJob: Job? = null
    private var tideJob: Job? = null
    private var waterJob: Job? = null
    private var lastAlertRequest: Instant? = null

    init {
        loadWeather()
        loadAlerts()
        loadTides()
        loadWater()
    }

    fun refreshConditions() {
        val now = clock.instant()
        if (isLoadingConditions(screen.value)) return
        if (lastAlertRequest?.plusSeconds(30)?.isAfter(now) == true) {
            screen.update { it.copy(checkedTooRecently = true) }
            return
        }

        firstDate = now.atZone(zone).toLocalDate()
        timing = VisitPlanTiming(firstDate, zone)
        days = timing.dates.map(formatter::day)
        planStart = now
        arrival = arrival?.let { timing.clamp(it, now) }
        arrival?.let { savedState["arrival"] = it.toEpochMilli() }
        val selectedDate = arrival?.atZone(zone)?.toLocalDate() ?: screen.value.selectedDay.date
        val day = days.firstOrNull { it.date == selectedDate } ?: days.first()
        savedState["selectedDay"] = day.date.toEpochDay()
        tideDays.clear()
        tides = ConditionsLoad.Loading
        screen.update {
            it.copy(
                days = days,
                selectedDay = day,
                alerts = ConditionsLoad.Loading,
                water = ConditionsLoad.Loading,
                checkedTooRecently = false,
            )
        }
        loadWeather(refresh = true)
        loadAlerts()
        loadTides(refresh = true)
        loadWater()
    }

    fun isLoadingConditions(state: SpotDetailUiState): Boolean =
        state.forecast == ConditionsLoad.Loading || state.alerts == ConditionsLoad.Loading ||
            (spot.tideStation != null && state.tides == ConditionsLoad.Loading) ||
            (spot.waterStation != null && state.water == ConditionsLoad.Loading)

    private fun recordCompletedCheck() {
        screen.update {
            if (isLoadingConditions(it)) it
            else it.copy(lastConditionsCheck = formatter.localDateTime(clock.instant()))
        }
    }

    fun selectDay(day: SpotDetailUiState.Day) {
        if (day == screen.value.selectedDay || day !in days) return
        savedState["selectedDay"] = day.date.toEpochDay()
        screen.update { it.copy(selectedDay = day) }
        loadTides()
    }

    fun startPlan() {
        planStart = clock.instant()
        setArrival(screen.value.selectedDay.date, LocalTime.of(8, 0))
    }

    fun closePlan() {
        arrival = null
        savedState.remove<Long>("arrival")
        screen.update { it.copy(plan = null) }
    }

    fun setArrival(date: LocalDate, time: LocalTime) {
        val selected = timing.arrival(date, time, planStart)
        arrival = selected
        savedState["arrival"] = selected.toEpochMilli()
        val day = days.first { it.date == selected.atZone(zone).toLocalDate() }
        if (day == screen.value.selectedDay) publishConditions() else selectDay(day)
    }

    fun loadWeather() = loadWeather(refresh = false)

    private fun loadWeather(refresh: Boolean) {
        weatherJob?.cancel()
        forecast = ConditionsLoad.Loading
        publishConditions()
        weatherJob = viewModelScope.launch {
            forecast = load { repository.forecast(spot.latitude, spot.longitude, firstDate, zone, refresh) }
            publishConditions()
            recordCompletedCheck()
        }
    }

    fun loadAlerts() {
        alertsJob?.cancel()
        lastAlertRequest = clock.instant()
        screen.update { it.copy(alerts = ConditionsLoad.Loading, checkedTooRecently = false) }
        alertsJob = viewModelScope.launch {
            val result = load {
                repository.activeAlerts(spot.latitude, spot.longitude).map {
                    SpotDetailUiState.AlertUi(
                        it.title,
                        it.headline?.takeUnless { headline -> headline == it.title },
                        it.ends?.let(formatter::localDateTime),
                    )
                }
            }
            screen.update { it.copy(alerts = result) }
            recordCompletedCheck()
        }
    }

    fun loadTides() = loadTides(refresh = false)

    private fun loadTides(refresh: Boolean) {
        tideJob?.cancel()
        val date = screen.value.selectedDay.date
        val cached = tideDays[date]
        tides = cached?.let { ConditionsLoad.Ready(it) } ?: ConditionsLoad.Loading
        publishConditions()
        val station = spot.tideStation ?: return
        if (cached != null) return
        tideJob = viewModelScope.launch {
            val result = load { repository.predictions(station.id, station.hourly, date, zone, refresh) }
            if (result is ConditionsLoad.Ready && !result.value.isPartial) tideDays[date] = result.value
            tides = result
            publishConditions()
            recordCompletedCheck()
        }
    }

    fun loadWater() {
        val station = spot.waterStation ?: return
        waterJob?.cancel()
        screen.update { it.copy(water = ConditionsLoad.Loading) }
        waterJob = viewModelScope.launch {
            val result = load { formatter.water(repository.water(station.id, station.reportsSalinity)) }
            screen.update { it.copy(water = result) }
            recordCompletedCheck()
        }
    }

    private fun publishConditions() {
        screen.update { state ->
            val date = state.selectedDay.date
            state.copy(
                forecast = forecast.map { formatter.forecast(it, date, firstDate) },
                tides = tides.map(formatter::tideDay),
                plan = arrival?.let { visitPlan(date, it) },
            )
        }
    }

    private fun visitPlan(date: LocalDate, arrival: Instant): SpotDetailUiState.VisitPlan {
        val plannedForecast = forecast.map { report ->
            report.hoursFor(date).lastOrNull { hour ->
                arrival >= hour.start && arrival < hour.start.plusSeconds(3600)
            }?.let(formatter::hour)
        }
        val nextTide = tides.map { day ->
            day.events.firstOrNull { it.time >= arrival }?.let(formatter::event)
        }
        return SpotDetailUiState.VisitPlan(
            arrival = formatter.arrival(arrival),
            time = arrival.atZone(zone).toLocalTime(),
            timeLabel = formatter.localTime(arrival),
            availableDays = days.filter { it.date >= planStart.atZone(zone).toLocalDate() }.ifEmpty { listOf(days.last()) },
            forecast = plannedForecast,
            nextTide = nextTide,
        )
    }

    private suspend fun <T> load(request: suspend () -> T): ConditionsLoad<T> = try {
        val value = request()
        currentCoroutineContext().ensureActive()
        ConditionsLoad.Ready(value)
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: Exception) {
        currentCoroutineContext().ensureActive()
        ConditionsLoad.Failed(ConditionsLoad.FailureReason.from(exception))
    }
}
