package com.stefanbayne.floridafishing.data.conditions

import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle
import java.util.Locale
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl

/**
 * Builds NOAA requests with English units and reads the UTC times used by each product.
 *
 * @author Stefan Bayne
 * @since 2026-12-07
 */
internal object NoaaDataApi {
    private val endpoint = "https://api.tidesandcurrents.noaa.gov/api/prod/datagetter".toHttpUrl()
    private val timestamp = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm", Locale.US)
        .withResolverStyle(ResolverStyle.STRICT)

    fun address(stationId: String, product: String): HttpUrl.Builder = endpoint.newBuilder()
        .addQueryParameter("station", stationId)
        .addQueryParameter("product", product)
        .addQueryParameter("time_zone", "gmt")
        .addQueryParameter("units", "english")
        .addQueryParameter("application", "FloridaFishing")
        .addQueryParameter("format", "json")

    fun instant(value: String): Instant? = try {
        LocalDateTime.parse(value, timestamp).toInstant(ZoneOffset.UTC)
    } catch (_: DateTimeParseException) {
        null
    }
}
