package com.stefanbayne.floridafishing.domain.conditions

import java.io.IOException

internal class ConditionsRateLimitException : IOException("Conditions request returned HTTP 429")
