package com.stefanbayne.floridafishing.data.conditions

import com.stefanbayne.floridafishing.domain.conditions.ConditionsRateLimitException
import com.stefanbayne.floridafishing.domain.conditions.ConditionsRepository
import com.stefanbayne.floridafishing.domain.conditions.ForecastHour
import com.stefanbayne.floridafishing.domain.conditions.SpotForecast
import com.stefanbayne.floridafishing.domain.conditions.SpotWeatherAlert
import com.stefanbayne.floridafishing.domain.conditions.TideDay
import com.stefanbayne.floridafishing.domain.conditions.TidePoint
import java.io.File
import java.io.IOException
import java.time.DateTimeException
import java.time.Instant
import java.time.LocalDateTime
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
import org.json.JSONObject

/**
 * Maps NWS and NOAA records into conditions for the spot's local day.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
class LiveConditionsRepository(
    cacheDirectory: File,
    supportContact: String,
) : ConditionsRepository {
    private val client = ConditionsHttpClient(cacheDirectory)
    private val userAgent = "FloridaFishing/1.0 ($supportContact)"

    override suspend fun forecast(latitude: Double, longitude: Double): SpotForecast {
        val now = Instant.now()
        val pointAddress = "https://api.weather.gov/points/${point(latitude, longitude)}".toHttpUrl()
        val point = WeatherRecords.point(read(weatherRequest(pointAddress)))
        val hourly = point.forecastHourly.toHttpUrl()
        if (!hourly.isHttps || hourly.host != "api.weather.gov" || hourly.port != 443) {
            throw IOException("Unexpected NWS forecast address")
        }
        val record = WeatherRecords.forecast(read(weatherRequest(hourly)))
        if (record.periods.isEmpty()) throw IOException("NWS returned no forecast periods")
        val zone = runCatching { ZoneId.of(point.timeZone) }.getOrDefault(TideDay.FloridaZone)
        val today = now.atZone(zone).toLocalDate()
        val hours = record.periods.asSequence()
            .filter { it.end > now && it.start.atZone(zone).toLocalDate() == today }
            .take(6)
            .map {
                ForecastHour(it.start, it.temperature, it.temperatureUnit, it.shortForecast,
                    it.windSpeed, it.windDirection, it.precipitation)
            }
            .toList()
        return SpotForecast(record.generatedAt, zone, hours)
    }

    override suspend fun activeAlerts(latitude: Double, longitude: Double): List<SpotWeatherAlert> {
        val address = "https://api.weather.gov/alerts/active".toHttpUrl().newBuilder()
            .addQueryParameter("point", point(latitude, longitude))
            .build()
        val now = Instant.now()
        val request = weatherRequest(address, CacheControl.FORCE_NETWORK)
        return WeatherRecords.alerts(read(request)).mapNotNull {
            val ends = minOf(it.ends ?: it.expires, it.expires)
            if (ends > now) SpotWeatherAlert(it.id, it.event, it.headline, ends) else null
        }
    }

    override suspend fun predictions(stationId: String, hourly: Boolean): TideDay = coroutineScope {
        val day = Instant.now().atZone(TideDay.FloridaZone).toLocalDate()
        val start = day.atStartOfDay(TideDay.FloridaZone).toInstant()
        val end = day.plusDays(1).atStartOfDay(TideDay.FloridaZone).toInstant()
        val hourlyRequest = if (hourly) async {
            predictionResult(stationId, "h", start, end)
        } else null
        val eventResult = predictionResult(stationId, "hilo", start, end)
        val hourlyResult = hourlyRequest?.await()
        val samples = hourlyResult?.getOrNull().orEmpty()
        val events = eventResult.getOrNull().orEmpty()
        if (samples.size < 2 && events.isEmpty()) {
            eventResult.getOrThrow()
            hourlyResult?.getOrThrow()
            throw IOException("NOAA returned no predictions for today")
        }
        val isPartial = events.isEmpty() || (hourly && samples.size < 2)
        TideDay(start, end, samples, events, isPartial)
    }

    private suspend fun predictionResult(
        stationId: String,
        interval: String,
        start: Instant,
        end: Instant,
    ): Result<List<TidePoint>> = try {
        Result.success(tidePoints(stationId, interval, start, end))
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: Exception) {
        Result.failure(exception)
    }

    private suspend fun read(request: Request): JSONObject = try {
        client.read(request)
    } catch (failure: ConditionsHttpClient.HttpFailure) {
        if (failure.statusCode == 429) throw ConditionsRateLimitException()
        throw failure
    }

    private fun weatherRequest(address: HttpUrl, cacheControl: CacheControl? = null): Request {
        val request = Request.Builder().url(address)
            .header("Accept", "application/geo+json")
            .header("User-Agent", userAgent)
        cacheControl?.let(request::cacheControl)
        return request.build()
    }

    private suspend fun tidePoints(stationId: String, interval: String, start: Instant, end: Instant): List<TidePoint> {
        val date = DateTimeFormatter.BASIC_ISO_DATE
        val address = "https://api.tidesandcurrents.noaa.gov/api/prod/datagetter".toHttpUrl().newBuilder()
            .addQueryParameter("begin_date", date.format(start.atOffset(ZoneOffset.UTC).toLocalDate()))
            .addQueryParameter("end_date", date.format(end.atOffset(ZoneOffset.UTC).toLocalDate()))
            .addQueryParameter("station", stationId)
            .addQueryParameter("product", "predictions")
            .addQueryParameter("datum", "MLLW")
            .addQueryParameter("time_zone", "gmt")
            .addQueryParameter("units", "english")
            .addQueryParameter("interval", interval)
            .addQueryParameter("application", "FloridaFishing")
            .addQueryParameter("format", "json")
            .build()
        val json = read(Request.Builder().url(address).build())
        return TideRecords.predictions(json).mapNotNull {
            val time = try {
                LocalDateTime.parse(it.time, TideTimestamp).toInstant(ZoneOffset.UTC)
            } catch (_: DateTimeException) {
                return@mapNotNull null
            }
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

    private companion object {
        val TideTimestamp: DateTimeFormatter = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm", Locale.US)
    }
}
