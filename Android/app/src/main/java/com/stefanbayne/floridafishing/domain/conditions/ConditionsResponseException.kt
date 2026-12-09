package com.stefanbayne.floridafishing.domain.conditions

import java.io.IOException

/**
 * Keeps the provider’s HTTP status available to callers.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
internal class ConditionsHttpException(val statusCode: Int) : IOException("Conditions request returned HTTP $statusCode")

internal class NoaaResponseException(val noTidePredictions: Boolean = false) : IOException()
