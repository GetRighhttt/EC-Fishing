package com.stefanbayne.floridafishing.data.conditions

import com.stefanbayne.floridafishing.domain.conditions.ConditionsRateLimitException
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Cache
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONObject

/**
 * Reads NWS and NOAA responses and closes a request when its screen leaves.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
internal class ConditionsHttpClient(cacheDirectory: File) {
    private val client = OkHttpClient.Builder()
        .cache(Cache(cacheDirectory, 8L * 1024 * 1024))
        .callTimeout(15, TimeUnit.SECONDS)
        .followRedirects(false)
        .build()

    suspend fun read(request: Request): JSONObject = suspendCancellableCoroutine { continuation ->
        val call = client.newCall(request)
        continuation.invokeOnCancellation { call.cancel() }
        call.enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                if (continuation.isActive) continuation.resumeWithException(e)
            }

            override fun onResponse(call: Call, response: Response) {
                response.use { loaded ->
                    if (!continuation.isActive) return
                    val result = runCatching {
                        if (loaded.code == 429) throw ConditionsRateLimitException()
                        if (!loaded.isSuccessful) throw IOException("Conditions request returned HTTP ${loaded.code}")
                        val body = loaded.body ?: throw IOException("Conditions response has no body")
                        JSONObject(body.string())
                    }
                    continuation.resumeWith(result)
                }
            }
        })
    }
}
