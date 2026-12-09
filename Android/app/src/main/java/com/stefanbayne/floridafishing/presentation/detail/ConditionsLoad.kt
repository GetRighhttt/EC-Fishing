package com.stefanbayne.floridafishing.presentation.detail

import com.stefanbayne.floridafishing.domain.conditions.ConditionsHttpException
import com.stefanbayne.floridafishing.domain.conditions.NoaaResponseException
import java.io.InterruptedIOException
import java.net.NoRouteToHostException
import java.net.UnknownHostException
import org.json.JSONException

/**
 * Shows whether one conditions section is loading, failed, or available.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
internal sealed interface ConditionsLoad<out T> {
    data object Loading : ConditionsLoad<Nothing>
    data class Failed(val reason: FailureReason) : ConditionsLoad<Nothing>
    data class Ready<T>(val value: T) : ConditionsLoad<T>

    sealed interface FailureReason {
        data object Connection : FailureReason
        data object Timeout : FailureReason
        data class Http(val code: Int) : FailureReason
        data object NoTidePredictions : FailureReason
        data object NoaaRejected : FailureReason
        data object InvalidResponse : FailureReason
        data object Unavailable : FailureReason

        companion object {
            fun from(error: Throwable): FailureReason = when (error) {
                is UnknownHostException, is NoRouteToHostException -> Connection
                is InterruptedIOException -> Timeout
                is ConditionsHttpException -> Http(error.statusCode)
                is NoaaResponseException -> if (error.noTidePredictions) NoTidePredictions else NoaaRejected
                is JSONException -> InvalidResponse
                else -> Unavailable
            }
        }
    }
}

internal inline fun <T, R> ConditionsLoad<T>.map(transform: (T) -> R): ConditionsLoad<R> = when (this) {
    ConditionsLoad.Loading -> ConditionsLoad.Loading
    is ConditionsLoad.Failed -> this
    is ConditionsLoad.Ready -> ConditionsLoad.Ready(transform(value))
}
