package com.stefanbayne.floridafishing.presentation.detail

/**
 * Shows whether one conditions section is loading, failed, or available.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
internal sealed interface ConditionsLoad<out T> {
    data object Loading : ConditionsLoad<Nothing>
    data object Failed : ConditionsLoad<Nothing>
    data class Ready<T>(val value: T) : ConditionsLoad<T>
}
