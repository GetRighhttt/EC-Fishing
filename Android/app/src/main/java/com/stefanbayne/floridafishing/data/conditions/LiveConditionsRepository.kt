package com.stefanbayne.floridafishing.data.conditions

import com.stefanbayne.floridafishing.domain.conditions.ConditionsRepository
import com.stefanbayne.floridafishing.domain.conditions.NoaaResponseException
import com.stefanbayne.floridafishing.domain.conditions.SpotForecast
import com.stefanbayne.floridafishing.domain.conditions.SpotWeatherAlert
import com.stefanbayne.floridafishing.domain.conditions.TideDay
import com.stefanbayne.floridafishing.domain.conditions.TidePoint
import com.stefanbayne.floridafishing.domain.conditions.WaterObservation
import java.io.File
import java.io.IOException
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import okhttp3.CacheControl
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Request

/**
 * Maps NWS and NOAA records into conditions for the spot's local day.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
class LiveConditionsRepository(
    cacheDirectory: File,
    supportContact: String,
    versionName: String,
) : ConditionsRepository {
    private val client = ConditionsHttpClient(cacheDirectory)
    private val userAgent = "EC-Fishing/$versionName ($supportContact)"

    override suspend fun forecast(
        latitude: Double, longitude: Double, firstDate: LocalDate, zone: ZoneId, refresh: Boolean,
    ): SpotForecast {
        val pointAddress = "https://api.weather.gov/points/${point(latitude, longitude)}".toHttpUrl()
        val hourly = WeatherRecords.hourlyAddress(client.read(weatherRequest(pointAddress))).toHttpUrl()
        if (!hourly.isHttps || hourly.host != "api.weather.gov" || hourly.port != 443) {
            throw IOException("Unexpected NWS forecast address")
        }
        val record = WeatherRecords.forecast(client.read(weatherRequest(hourly, if (refresh) CacheControl.FORCE_NETWORK else null)))
        return record.toForecast(firstDate, zone, Instant.now())
    }

    override suspend fun activeAlerts(latitude: Double, longitude: Double): List<SpotWeatherAlert> {
        val address = "https://api.weather.gov/alerts/active".toHttpUrl().newBuilder()
            .addQueryParameter("point", point(latitude, longitude))
            .build()
        val now = Instant.now()
        val request = weatherRequest(address, CacheControl.FORCE_NETWORK)
        return WeatherRecords.alerts(client.read(request)).mapNotNull {
            if (it.expires <= now || (it.ends != null && it.ends <= now)) return@mapNotNull null
            SpotWeatherAlert(it.id, it.event, it.headline, it.ends)
        }
    }

    override suspend fun predictions(
        stationId: String, hourly: Boolean, date: LocalDate, zone: ZoneId, refresh: Boolean,
    ): TideDay = coroutineScope {
        val start = date.atStartOfDay(zone).toInstant()
        val end = date.plusDays(1).atStartOfDay(zone).toInstant()
        val hourlyRequest = if (hourly) async {
            noaaResult { tidePoints(stationId, "h", start, end, refresh) }
        } else null
        val eventResult = noaaResult { tidePoints(stationId, "hilo", start, end, refresh) }
        val hourlyResult = hourlyRequest?.await()
        val samples = hourlyResult?.getOrNull().orEmpty()
        val events = eventResult.getOrNull().orEmpty()
        if (samples.size < 2 && events.isEmpty()) {
            throw eventResult.exceptionOrNull() ?: hourlyResult?.exceptionOrNull()
                ?: NoaaResponseException(noTidePredictions = true)
        }
        val isPartial = events.isEmpty() || (hourly && samples.size < 2)
        val partialFailure = when {
            events.isEmpty() -> eventResult.exceptionOrNull()
            samples.size < 2 -> hourlyResult?.exceptionOrNull()
            else -> null
        }
        TideDay(start, end, samples, events, isPartial, zone, partialFailure)
    }

    override suspend fun water(stationId: String, reportsSalinity: Boolean): WaterObservation = coroutineScope {
        val now = Instant.now()
        val level = async { waterReading(stationId, WaterRecords.Product.LEVEL, now) }
        val temperature = async { waterReading(stationId, WaterRecords.Product.TEMPERATURE, now) }
        val salinity = if (reportsSalinity) async {
            waterReading(stationId, WaterRecords.Product.SALINITY, now)
        } else null
        val levelResult = level.await()
        val temperatureResult = temperature.await()
        val salinityResult = salinity?.await()
        val levelReading = levelResult.getOrNull()
        val temperatureReading = temperatureResult.getOrNull()
        val salinityReading = salinityResult?.getOrNull()
        if (levelReading == null && temperatureReading == null && salinityReading == null) {
            val failure = levelResult.exceptionOrNull() ?: temperatureResult.exceptionOrNull() ?: salinityResult?.exceptionOrNull()
            if (failure != null) throw failure
        }
        WaterObservation(levelReading, temperatureReading, salinityReading)
    }

    private suspend fun waterReading(
        stationId: String, product: WaterRecords.Product, now: Instant,
    ): Result<WaterObservation.Reading?> = noaaResult {
        val address = NoaaDataApi.address(stationId, product.apiName).addQueryParameter("date", "latest")
        if (product == WaterRecords.Product.LEVEL) address.addQueryParameter("datum", "MLLW")
        val request = Request.Builder().url(address.build()).cacheControl(CacheControl.FORCE_NETWORK).build()
        val records = WaterRecords.readings(client.read(request), stationId, product)
        WaterRecords.latest(records, product, now)
    }

    private suspend fun <T> noaaResult(load: suspend () -> T): Result<T> = try {
        Result.success(load())
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: Exception) {
        Result.failure(exception)
    }

    private fun weatherRequest(address: HttpUrl, cacheControl: CacheControl? = null): Request {
        val request = Request.Builder().url(address)
            .header("Accept", "application/geo+json")
            .header("User-Agent", userAgent)
        cacheControl?.let(request::cacheControl)
        return request.build()
    }

    private suspend fun tidePoints(
        stationId: String, interval: String, start: Instant, end: Instant, refresh: Boolean,
    ): List<TidePoint> {
        val date = DateTimeFormatter.BASIC_ISO_DATE
        val address = NoaaDataApi.address(stationId, "predictions")
            .addQueryParameter("begin_date", date.format(start.atOffset(ZoneOffset.UTC).toLocalDate()))
            .addQueryParameter("end_date", date.format(end.atOffset(ZoneOffset.UTC).toLocalDate()))
            .addQueryParameter("datum", "MLLW")
            .addQueryParameter("interval", interval)
            .build()
        val request = Request.Builder().url(address)
        if (refresh) request.cacheControl(CacheControl.FORCE_NETWORK)
        val json = client.read(request.build())
        return TideRecords.predictions(json).mapNotNull {
            val time = NoaaDataApi.instant(it.time) ?: return@mapNotNull null
            val feet = it.feet.toDoubleOrNull()?.takeIf(Double::isFinite) ?: return@mapNotNull null
            if (time < start || time >= end) return@mapNotNull null
            val kind = when (it.type) {
                "H" -> TidePoint.Kind.HIGH
                "L" -> TidePoint.Kind.LOW
                else -> null
            }
            TidePoint(time, feet, kind)
        }.sortedBy { it.time }
    }

    private fun point(latitude: Double, longitude: Double) = String.format(Locale.US, "%.4f,%.4f", latitude, longitude)
}
