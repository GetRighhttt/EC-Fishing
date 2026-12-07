package com.stefanbayne.floridafishing.presentation.detail

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.stefanbayne.floridafishing.domain.conditions.ConditionsRepository
import com.stefanbayne.floridafishing.domain.conditions.ConditionsRateLimitException
import com.stefanbayne.floridafishing.domain.conditions.ForecastHour
import com.stefanbayne.floridafishing.domain.conditions.SpotForecast
import com.stefanbayne.floridafishing.domain.conditions.SpotWeatherAlert
import com.stefanbayne.floridafishing.domain.conditions.TideDay
import com.stefanbayne.floridafishing.domain.conditions.TidePoint
import com.stefanbayne.floridafishing.presentation.explore.SpotAccessUi
import com.stefanbayne.floridafishing.presentation.explore.SpotUiModel
import com.stefanbayne.floridafishing.presentation.explore.TideStationUi
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.time.Instant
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
            assertEquals("74°F", forecast.value.hours.single().temperature)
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
            repository.alertResponses.single().completeExceptionally(ConditionsRateLimitException())
            repository.tideResponses.single().completeExceptionally(SocketTimeoutException())
            runCurrent()

            val failed = model.uiState.value
            assertEquals(ConditionsLoad.Failed(ConditionsLoad.FailureReason.CONNECTION), failed.forecast)
            assertEquals(ConditionsLoad.Failed(ConditionsLoad.FailureReason.RATE_LIMITED), failed.alerts)
            assertEquals(ConditionsLoad.Failed(ConditionsLoad.FailureReason.TIMEOUT), failed.tides)

            model.loadAlerts()
            model.loadTides()
            runCurrent()
            val start = Instant.parse("2026-12-06T06:00:00Z")
            val tide = TidePoint(start.plusSeconds(3_600), 1.2, TidePoint.Kind.HIGH)
            repository.alertResponses.last().complete(emptyList())
            repository.tideResponses.last().complete(
                TideDay(start, start.plusSeconds(86_400), emptyList(), listOf(tide), isPartial = true),
            )
            runCurrent()

            val state = model.uiState.value
            val day = state.tides as ConditionsLoad.Ready<SpotDetailUiState.TideDayUi>
            assertEquals(failed.forecast, state.forecast)
            assertEquals(ConditionsLoad.Ready(emptyList<SpotDetailUiState.AlertUi>()), state.alerts)
            assertTrue(day.value.isPartial)
            assertEquals(SpotDetailUiState.TideKind.HIGH, day.value.events.single().kind)
        } finally {
            store.clear()
            runCurrent()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `leaving the screen cancels all three requests without publishing failure`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        try {
            val repository = PendingConditions()
            val model = modelIn(store, repository)
            runCurrent()

            store.clear()
            runCurrent()

            assertTrue(repository.finished.containsAll(setOf("forecast 1", "alerts", "tides")))
            assertEquals(SpotDetailUiState(), model.uiState.value)
        } finally {
            store.clear()
            runCurrent()
            Dispatchers.resetMain()
        }
    }

    private fun modelIn(store: ViewModelStore, repository: ConditionsRepository): SpotDetailViewModel {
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
        )
        val factory = viewModelFactory { initializer { SpotDetailViewModel(spot, repository) } }
        return ViewModelProvider.create(store, factory)[SpotDetailViewModel::class]
    }

    private class PendingConditions : ConditionsRepository {
        val forecasts = mutableListOf<CompletableDeferred<SpotForecast>>()
        val alertResponses = mutableListOf<CompletableDeferred<List<SpotWeatherAlert>>>()
        val tideResponses = mutableListOf<CompletableDeferred<TideDay>>()
        val finished = mutableSetOf<String>()

        override suspend fun forecast(latitude: Double, longitude: Double): SpotForecast {
            val response = CompletableDeferred<SpotForecast>()
            forecasts.add(response)
            return response.waitFor("forecast ${forecasts.size}")
        }

        override suspend fun activeAlerts(latitude: Double, longitude: Double): List<SpotWeatherAlert> =
            CompletableDeferred<List<SpotWeatherAlert>>().also(alertResponses::add).waitFor("alerts")

        override suspend fun predictions(stationId: String, hourly: Boolean): TideDay =
            CompletableDeferred<TideDay>().also(tideResponses::add).waitFor("tides")

        private suspend fun <T> CompletableDeferred<T>.waitFor(request: String): T = try {
            await()
        } finally {
            finished.add(request)
        }
    }
}
