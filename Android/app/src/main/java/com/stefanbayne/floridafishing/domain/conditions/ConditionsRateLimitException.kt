package com.stefanbayne.floridafishing.domain.conditions

import java.io.IOException

/**
 * Tells callers the provider asked them to wait before requesting conditions again.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
internal class ConditionsRateLimitException : IOException("Conditions request returned HTTP 429")
