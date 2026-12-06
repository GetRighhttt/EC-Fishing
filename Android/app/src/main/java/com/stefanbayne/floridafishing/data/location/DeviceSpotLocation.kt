package com.stefanbayne.floridafishing.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.stefanbayne.floridafishing.domain.location.SpotLocationSource
import com.stefanbayne.floridafishing.domain.location.SpotLocationSource.Result
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

/**
 * Asks the enabled Android location provider for one cancellable fix.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
class DeviceSpotLocation(private val context: Context) : SpotLocationSource {
    override suspend fun find(): Result {
        if (!context.hasApproximateLocation()) return Result.Denied
        val manager = context.getSystemService(LocationManager::class.java) ?: return Result.Unavailable
        val providers = buildList {
            if (Build.VERSION.SDK_INT >= 31) add(LocationManager.FUSED_PROVIDER)
            add(LocationManager.NETWORK_PROVIDER)
            add(LocationManager.GPS_PROVIDER)
        }
        val provider = providers.firstOrNull {
            LocationManagerCompat.hasProvider(manager, it) && manager.isProviderEnabled(it)
        } ?: return Result.Unavailable

        return try {
            val fix = withTimeoutOrNull(12_000) { manager.requestFix(provider) }
            if (fix != null && fix.hasAccuracy() && fix.accuracy >= 0) {
                Result.Found(fix.latitude, fix.longitude)
            } else {
                Result.Unavailable
            }
        } catch (_: SecurityException) {
            Result.Denied
        } catch (_: IllegalArgumentException) {
            Result.Unavailable
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun LocationManager.requestFix(provider: String): Location? =
        suspendCancellableCoroutine { continuation ->
            val cancellation = CancellationSignal()
            continuation.invokeOnCancellation { cancellation.cancel() }
            LocationManagerCompat.getCurrentLocation(
                this, provider, cancellation, ContextCompat.getMainExecutor(context),
            ) { location -> continuation.resume(location) }
        }
}

private fun Context.hasApproximateLocation(): Boolean =
    ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
