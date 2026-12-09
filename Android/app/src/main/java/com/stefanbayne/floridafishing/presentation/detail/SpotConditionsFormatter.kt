package com.stefanbayne.floridafishing.presentation.detail

import com.stefanbayne.floridafishing.domain.conditions.ForecastHour
import com.stefanbayne.floridafishing.domain.conditions.SpotForecast
import com.stefanbayne.floridafishing.domain.conditions.TideDay
import com.stefanbayne.floridafishing.domain.conditions.TidePoint
import com.stefanbayne.floridafishing.domain.conditions.WaterObservation
import java.text.NumberFormat
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/**
 * Formats forecast hours, tide events and water readings in the fishing spot's time zone.
 *
 * @author Stefan Bayne
 * @since 2026-12-07
 */
internal class SpotConditionsFormatter(private val zone: ZoneId) {
    private val clock = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withZone(zone)
    private val dateTime = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT).withZone(zone)
    private val zoneName = DateTimeFormatter.ofPattern("z").withZone(zone)
    private val height = NumberFormat.getNumberInstance().apply {
        minimumFractionDigits = 1
        maximumFractionDigits = 1
    }
    private val waterLevel = NumberFormat.getNumberInstance().apply {
        minimumFractionDigits = 1
        maximumFractionDigits = 2
    }
    private val waterValue = NumberFormat.getNumberInstance().apply { maximumFractionDigits = 1 }

    fun localDateTime(time: Instant): String = dateTime.format(time)
    fun localTime(time: Instant): String = clock.format(time)
    fun arrival(time: Instant): String = "${localDateTime(time)} ${zoneName.format(time)}"

    fun day(date: LocalDate) = SpotDetailUiState.Day(
        date = date,
        weekday = DateTimeFormatter.ofPattern("EEE").format(date),
        dayNumber = DateTimeFormatter.ofPattern("d").format(date),
        fullDate = DateTimeFormatter.ofPattern("EEEE, MMM d").format(date),
        dateLabel = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).format(date),
    )

    fun forecast(value: SpotForecast, date: LocalDate, today: LocalDate): SpotDetailUiState.ForecastUi {
        val hours = value.hoursFor(date)
        val overnight = if (date == today) emptyList() else hours.takeWhile { it.start.atZone(zone).hour < 6 }
        val daytime = hours.drop(overnight.size)
        return SpotDetailUiState.ForecastUi(
            issued = localDateTime(value.issued),
            overnight = overnight.map(::hour),
            preview = daytime.take(6).map(::hour),
            later = daytime.drop(6).map(::hour),
        )
    }

    fun hour(value: ForecastHour) = SpotDetailUiState.Hour(
        time = localTime(value.start),
        temperature = "${value.temperature}°${value.unit}",
        summary = value.summary,
        windDirection = value.windDirection,
        windSpeed = value.windSpeed,
        rainChance = value.rainChance,
    )

    fun tideDay(day: TideDay): SpotDetailUiState.TideDayUi {
        val duration = Duration.between(day.start, day.end).seconds
        return SpotDetailUiState.TideDayUi(
            curve = day.samples.map {
                val fraction = Duration.between(day.start, it.time).seconds.toFloat() / duration
                SpotDetailUiState.TideSample(fraction, it.feet)
            },
            events = day.events.map(::event),
            isPartial = day.isPartial,
            partialFailure = day.partialFailure?.let { ConditionsLoad.FailureReason.from(it) },
        )
    }

    fun event(value: TidePoint): SpotDetailUiState.TideEvent {
        val kind = when (value.kind) {
            TidePoint.Kind.HIGH -> SpotDetailUiState.TideKind.HIGH
            TidePoint.Kind.LOW -> SpotDetailUiState.TideKind.LOW
            null -> null
        }
        return SpotDetailUiState.TideEvent(kind, localTime(value.time), height.format(value.feet))
    }

    fun water(value: WaterObservation): List<SpotDetailUiState.WaterReading> = buildList {
        value.temperatureInFahrenheit?.let {
            add(SpotDetailUiState.WaterReading(SpotDetailUiState.Measurement.TEMPERATURE, waterValue.format(it.value), localDateTime(it.measuredAt)))
        }
        value.levelInFeet?.let {
            add(SpotDetailUiState.WaterReading(SpotDetailUiState.Measurement.LEVEL, waterLevel.format(it.value), localDateTime(it.measuredAt)))
        }
        value.salinity?.let {
            add(SpotDetailUiState.WaterReading(SpotDetailUiState.Measurement.SALINITY, waterValue.format(it.value), localDateTime(it.measuredAt)))
        }
    }
}
