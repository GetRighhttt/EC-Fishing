package com.stefanbayne.floridafishing.presentation.detail

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.stefanbayne.floridafishing.domain.conditions.ConditionsRepository
import com.stefanbayne.floridafishing.domain.conditions.ConditionsHttpException
import com.stefanbayne.floridafishing.domain.conditions.ForecastHour
import com.stefanbayne.floridafishing.domain.conditions.SpotForecast
import com.stefanbayne.floridafishing.domain.conditions.SpotWeatherAlert
import com.stefanbayne.floridafishing.domain.conditions.TideDay
import com.stefanbayne.floridafishing.domain.conditions.VisitPlanTiming
import com.stefanbayne.floridafishing.domain.conditions.WaterObservation
import com.stefanbayne.floridafishing.domain.spot.FishingSpot
import com.stefanbayne.floridafishing.domain.conditions.TidePoint
import com.stefanbayne.floridafishing.presentation.explore.SpotAccessUi
import com.stefanbayne.floridafishing.presentation.explore.SpotUiModel
import com.stefanbayne.floridafishing.presentation.explore.TideStationUi
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Checks that retry and navigation cancel the intended conditions requests.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SpotDetailViewModelTest {
    @Test
    fun `retry cancels the previous forecast while alerts and tides keep loading`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        try {
            val repository = PendingConditions()
            val model = modelIn(store, repository)
            runCurrent()

            model.loadWeather()
            runCurrent()
            assertEquals(2, repository.forecasts.size)
            assertEquals(setOf("forecast 1"), repository.finished)
            assertSame(ConditionsLoad.Loading, model.uiState.value.forecast)

            val issued = Instant.parse("2026-12-06T18:00:00Z")
            repository.forecasts[1].complete(
                SpotForecast(
                    issued, TideDay.FloridaZone,
                    listOf(ForecastHour(issued, 74, "F", "Sunny", "10 mph", "S", null)),
                ),
            )
            runCurrent()

            val forecast = model.uiState.value.forecast as ConditionsLoad.Ready<SpotDetailUiState.ForecastUi>
            assertEquals("74°F", forecast.value.preview.single().temperature)
            assertSame(ConditionsLoad.Loading, model.uiState.value.alerts)
            assertSame(ConditionsLoad.Loading, model.uiState.value.tides)
        } finally {
            store.clear()
            runCurrent()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `network failures remain independent and each failed section can recover`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        try {
            val repository = PendingConditions()
            val model = modelIn(store, repository)
            runCurrent()

            repository.forecasts.single().completeExceptionally(UnknownHostException())
            repository.alertResponses.single().completeExceptionally(ConditionsHttpException(429))
            repository.tideResponses.single().completeExceptionally(SocketTimeoutException())
            runCurrent()

            val failed = model.uiState.value
            assertEquals(ConditionsLoad.Failed(ConditionsLoad.FailureReason.Connection), failed.forecast)
            assertEquals(ConditionsLoad.Failed(ConditionsLoad.FailureReason.Http(429)), failed.alerts)
            assertEquals(ConditionsLoad.Failed(ConditionsLoad.FailureReason.Timeout), failed.tides)

            model.loadAlerts()
            model.loadTides()
            runCurrent()
            val start = Instant.parse("2026-12-06T06:00:00Z")
            val tide = TidePoint(start.plusSeconds(3_600), 1.2, TidePoint.Kind.HIGH)
            repository.alertResponses.last().complete(emptyList())
            repository.tideResponses.last().complete(
                TideDay(
                    start, start.plusSeconds(86_400), emptyList(), listOf(tide),
                    isPartial = true, partialFailure = ConditionsHttpException(503),
                ),
            )
            runCurrent()

            val state = model.uiState.value
            val day = state.tides as ConditionsLoad.Ready<SpotDetailUiState.TideDayUi>
            assertEquals(failed.forecast, state.forecast)
            assertEquals(ConditionsLoad.Ready(emptyList<SpotDetailUiState.AlertUi>()), state.alerts)
            assertTrue(day.value.isPartial)
            assertEquals(ConditionsLoad.FailureReason.Http(503), day.value.partialFailure)
            assertEquals(SpotDetailUiState.TideKind.HIGH, day.value.events.single().kind)
        } finally {
            store.clear()
            runCurrent()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `leaving the screen cancels all four requests without publishing failure`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        try {
            val repository = PendingConditions()
            val model = modelIn(store, repository)
            runCurrent()

            val beforeLeaving = model.uiState.value
            store.clear()
            runCurrent()

            assertTrue(repository.finished.containsAll(setOf("forecast 1", "alerts", "tides", "water")))
            assertEquals(beforeLeaving, model.uiState.value)
        } finally {
            store.clear()
            runCurrent()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `changing the arrival date selects its local forecast and next tide and reuses complete tide days`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        try {
            val repository = PendingConditions()
            val model = modelIn(store, repository)
            runCurrent()
            val days = model.uiState.value.days
            val midnight = days[1].date.atStartOfDay(TideDay.FloridaZone).toInstant()
            val hours = (0L..23).map {
                ForecastHour(midnight.plusSeconds(it * 3600), it.toInt(), "F", "Clear", "10 mph", "S", null)
            }
            repository.forecasts.single().complete(SpotForecast(midnight, TideDay.FloridaZone, hours))
            model.selectDay(days[1])
            runCurrent()
            val report = (model.uiState.value.forecast as ConditionsLoad.Ready).value
            assertEquals(6, report.overnight.size)
            assertEquals(6, report.preview.size)
            assertEquals(12, report.later.size)

            val events = listOf(
                TidePoint(midnight.plusSeconds(7 * 3600), 0.8, TidePoint.Kind.LOW),
                TidePoint(midnight.plusSeconds(10 * 3600), 3.5, TidePoint.Kind.HIGH),
            )
            repository.tideResponses.last().complete(TideDay(midnight, midnight.plusSeconds(86_400), emptyList(), events))
            runCurrent()
            model.startPlan()
            val plan = checkNotNull(model.uiState.value.plan)
            assertEquals(LocalTime.of(8, 0), plan.time)
            assertEquals("8°F", (plan.forecast as ConditionsLoad.Ready).value?.temperature)
            assertEquals(SpotDetailUiState.TideKind.HIGH, (plan.nextTide as ConditionsLoad.Ready).value?.kind)

            model.setArrival(days.first().date, LocalTime.MIN)
            runCurrent()
            assertEquals(LocalTime.NOON, model.uiState.value.plan?.time)
            model.setArrival(days[1].date, LocalTime.of(11, 0))
            runCurrent()
            assertEquals(ConditionsLoad.Ready(null), model.uiState.value.plan?.nextTide)
            assertEquals(listOf(days[0].date, days[1].date, days[0].date), repository.tideDates)
            assertEquals(1, repository.forecasts.size)
            assertEquals(1, repository.waterResponses.size)
        } finally {
            store.clear()
            runCurrent()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `refresh waits between checks then bypasses cached conditions`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        try {
            val repository = PendingConditions()
            var now = Instant.parse("2026-12-07T05:59:00Z")
            val clock = object : Clock() {
                override fun instant(): Instant = now
                override fun getZone(): ZoneId = ZoneId.of("UTC")
                override fun withZone(zone: ZoneId): Clock = fixed(now, zone)
            }
            val model = modelIn(store, repository, clock)
            runCurrent()

            val firstDay = model.uiState.value.selectedDay.date
            val start = firstDay.atStartOfDay(TideDay.FloridaZone).toInstant()
            repository.forecasts.single().complete(SpotForecast(now, TideDay.FloridaZone, emptyList()))
            repository.alertResponses.single().complete(emptyList())
            repository.tideResponses.single().complete(TideDay(start, start.plusSeconds(86_400), emptyList(), emptyList()))
            repository.waterResponses.single().complete(WaterObservation(null, null, null))
            runCurrent()
            val previousCheck = checkNotNull(model.uiState.value.lastConditionsCheck)

            model.refreshConditions()
            runCurrent()
            assertTrue(model.uiState.value.checkedTooRecently)
            assertEquals(listOf(false), repository.forecastRefreshes)

            now = now.plusSeconds(90)
            model.refreshConditions()
            runCurrent()
            assertEquals(firstDay.plusDays(1), model.uiState.value.selectedDay.date)
            assertEquals(listOf(false, true), repository.forecastRefreshes)
            assertEquals(listOf(false, true), repository.tideRefreshes)
            assertEquals(2, repository.alertResponses.size)
            assertEquals(2, repository.waterResponses.size)
            assertEquals(previousCheck, model.uiState.value.lastConditionsCheck)
        } finally {
            store.clear()
            runCurrent()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `an arrival in the repeated fall hour can use its remaining occurrence`() {
        val date = LocalDate.of(2026, 11, 1)
        val timing = VisitPlanTiming(date, ZoneId.of("America/New_York"))
        val afterClocksChange = Instant.parse("2026-11-01T06:10:00Z")
        assertEquals(Instant.parse("2026-11-01T06:45:00Z"), timing.arrival(date, LocalTime.of(1, 45), afterClocksChange))
    }

    private fun modelIn(
        store: ViewModelStore,
        repository: ConditionsRepository,
        clock: Clock = Clock.fixed(Instant.parse("2026-12-06T18:00:00Z"), ZoneId.of("UTC")),
    ): SpotDetailViewModel {
        val spot = SpotUiModel(
            id = "liza-jackson",
            name = "Liza Jackson Park",
            town = "Fort Walton Beach",
            access = SpotAccessUi.PIER,
            latitude = 30.4057,
            longitude = -86.6374,
            parking = "Visitor parking",
            directionsQuery = "Liza Jackson Park",
            directionsUrl = "https://www.google.com/maps/",
            fees = "Free",
            hours = "Sunrise to sunset",
            license = "Check state rules",
            licenseCovered = false,
            accessNote = "Fish from the pier.",
            sources = emptyList(),
            checkedOn = "2026-12-06",
            tideStation = TideStationUi("8729572", "Mary Esther", true),
            waterStation = FishingSpot.WaterStation("8729108", "Panama City Beach", false),
        )
        val factory = viewModelFactory { initializer { SpotDetailViewModel(spot, repository, clock) } }
        return ViewModelProvider.create(store, factory)[SpotDetailViewModel::class]
    }

    private class PendingConditions : ConditionsRepository {
        val forecasts = mutableListOf<CompletableDeferred<SpotForecast>>()
        val alertResponses = mutableListOf<CompletableDeferred<List<SpotWeatherAlert>>>()
        val tideDates = mutableListOf<LocalDate>()
        val waterResponses = mutableListOf<CompletableDeferred<WaterObservation>>()
        val tideResponses = mutableListOf<CompletableDeferred<TideDay>>()
        val finished = mutableSetOf<String>()
        val forecastRefreshes = mutableListOf<Boolean>()
        val tideRefreshes = mutableListOf<Boolean>()

        override suspend fun forecast(latitude: Double, longitude: Double, firstDate: LocalDate, zone: ZoneId, refresh: Boolean): SpotForecast {
            forecastRefreshes.add(refresh)
            val response = CompletableDeferred<SpotForecast>()
            forecasts.add(response)
            return response.waitFor("forecast ${forecasts.size}")
        }

        override suspend fun activeAlerts(latitude: Double, longitude: Double): List<SpotWeatherAlert> =
            CompletableDeferred<List<SpotWeatherAlert>>().also(alertResponses::add).waitFor("alerts")

        override suspend fun predictions(stationId: String, hourly: Boolean, date: LocalDate, zone: ZoneId, refresh: Boolean): TideDay {
            tideRefreshes.add(refresh)
            tideDates.add(date)
            return CompletableDeferred<TideDay>().also(tideResponses::add).waitFor("tides")
        }

        override suspend fun water(stationId: String, reportsSalinity: Boolean): WaterObservation =
            CompletableDeferred<WaterObservation>().also(waterResponses::add).waitFor("water")

        private suspend fun <T> CompletableDeferred<T>.waitFor(request: String): T = try {
            await()
        } finally {
            finished.add(request)
        }
    }
}
