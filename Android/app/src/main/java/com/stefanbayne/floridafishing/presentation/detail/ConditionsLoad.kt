package com.stefanbayne.floridafishing.presentation.detail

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

    enum class FailureReason { CONNECTION, TIMEOUT, RATE_LIMITED, UNAVAILABLE }
}

internal inline fun <T, R> ConditionsLoad<T>.map(transform: (T) -> R): ConditionsLoad<R> = when (this) {
    ConditionsLoad.Loading -> ConditionsLoad.Loading
    is ConditionsLoad.Failed -> this
    is ConditionsLoad.Ready -> ConditionsLoad.Ready(transform(value))
}
