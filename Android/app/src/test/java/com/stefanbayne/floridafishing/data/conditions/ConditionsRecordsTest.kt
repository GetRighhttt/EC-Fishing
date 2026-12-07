package com.stefanbayne.floridafishing.data.conditions

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Checks the spot-local forecast window and NOAA's freshness and value rules.
 *
 * @author Stefan Bayne
 * @since 2026-12-07
 */
class ConditionsRecordsTest {
    @Test
    fun `five Eastern days include both fall-back hours and stop at local midnight`() {
        val date = LocalDate.parse("2026-11-01")
        val now = Instant.parse("2026-11-01T05:15:00Z")
        val starts = listOf(
            "2026-11-01T04:00:00Z", // Expired at 05:00 UTC.
            "2026-11-01T05:00:00Z",
            "2026-11-01T06:00:00Z",
            "2026-11-06T04:00:00Z", // 11 PM on the fifth local day.
            "2026-11-06T05:00:00Z",
        ).map(Instant::parse)
        val records = WeatherRecords.Forecast(now, starts.map { start ->
            WeatherRecords.Period(start, start.plusSeconds(3600), 76, "F", "Clear", "5 mph", "N", null)
        })

        val forecast = records.toForecast(date, ZoneId.of("America/New_York"), now)

        assertEquals(starts.slice(1..3), forecast.hours.map { it.start })
        assertEquals(starts.slice(1..2), forecast.hoursFor(date).map { it.start })
        assertEquals(listOf(starts[3]), forecast.hoursFor(date.plusDays(4)).map { it.start })
    }

    @Test
    fun `latest salinity rejects invalid samples and timestamps outside the reporting window`() {
        val now = Instant.parse("2026-12-07T20:00:00Z")
        val records = listOf(
            WaterRecords.Record("2026-12-07 19:29", "35"),
            WaterRecords.Record("2026-12-07 20:06", "32"),
            WaterRecords.Record("2026-12-07 20:00", "-2"),
            WaterRecords.Record("2026-12-07 20:01", "NaN"),
            WaterRecords.Record("2026-02-30 19:58", "34"),
        )
        val salinity = WaterRecords.Product.SALINITY
        assertNull(WaterRecords.latest(records, salinity, now))

        val boundarySamples = listOf(
            WaterRecords.Record("2026-12-07 20:05", "32.1"),
            WaterRecords.Record("2026-12-07 19:30", "33"),
        )
        val reading = WaterRecords.latest(records + boundarySamples, salinity, now)
        assertEquals(now.plusSeconds(300), reading?.measuredAt)
        assertEquals(32.1, reading!!.value, 0.0)
        assertEquals(-2.0, WaterRecords.latest(records, WaterRecords.Product.LEVEL, now)!!.value, 0.0)
    }
}
