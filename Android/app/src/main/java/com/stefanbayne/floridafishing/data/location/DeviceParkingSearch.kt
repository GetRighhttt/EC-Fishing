package com.stefanbayne.floridafishing.data.location

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.os.Build
import com.stefanbayne.floridafishing.domain.spot.FishingSpot.Coordinate
import com.stefanbayne.floridafishing.domain.spot.ParkingSearch
import java.io.IOException
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

/**
 * Matches the public parking name or street address within 1.5 km of the fishing spot.
 *
 * @author Stefan Bayne
 * @since 2026-12-07
 */
class DeviceParkingSearch(private val context: Context) : ParkingSearch {
    override suspend fun find(query: String, near: Coordinate): Coordinate? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(context, Locale.US)
        val parts = query.split(',').map(String::trim)
        val streetAddresses = parts.filter { it.firstOrNull()?.isDigit() == true }.map(::addressKey)
        val results = geocoder.addresses(query, near)
        return results.firstOrNull { address ->
            if (!address.hasLatitude() || !address.hasLongitude()) return@firstOrNull false
            val distance = FloatArray(1)
            Location.distanceBetween(near.latitude, near.longitude, address.latitude, address.longitude, distance)
            val street = listOfNotNull(address.subThoroughfare, address.thoroughfare).joinToString(" ")
            distance[0] in 25f..1500f && (address.featureName.equals(parts.first(), ignoreCase = true) ||
                addressKey(street) in streetAddresses)
        }?.let { Coordinate(it.latitude, it.longitude) }
    }

    private suspend fun Geocoder.addresses(query: String, near: Coordinate): List<Address> {
        // The search bounds cover the fishing area. The distance check excludes nearby towns.
        val south = near.latitude - 0.015
        val west = near.longitude - 0.02
        val north = near.latitude + 0.015
        val east = near.longitude + 0.02
        return if (Build.VERSION.SDK_INT >= 33) {
            suspendCancellableCoroutine { continuation ->
                getFromLocationName(query, 5, south, west, north, east, object : Geocoder.GeocodeListener {
                    override fun onGeocode(addresses: List<Address>) = continuation.resume(addresses)
                    override fun onError(errorMessage: String?) =
                        continuation.resumeWithException(IOException(errorMessage))
                })
            }
        } else {
            @Suppress("DEPRECATION")
            withContext(Dispatchers.IO) { getFromLocationName(query, 5, south, west, north, east).orEmpty() }
        }
    }

    private fun addressKey(value: String): List<String> = value.lowercase(Locale.US)
        .split(Regex("[^a-z0-9]+")).filter(String::isNotEmpty).map { streetSpellings[it] ?: it }

    private companion object {
        val streetSpellings = mapOf(
            "first" to "1st", "second" to "2nd", "third" to "3rd", "street" to "st", "avenue" to "ave",
            "boulevard" to "blvd", "road" to "rd", "drive" to "dr", "parkway" to "pkwy", "highway" to "hwy",
            "north" to "n", "south" to "s", "east" to "e", "west" to "w",
        )
    }
}
