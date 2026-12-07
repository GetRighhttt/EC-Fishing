package com.stefanbayne.floridafishing

import android.app.Application
import com.stefanbayne.floridafishing.data.conditions.LiveConditionsRepository
import com.stefanbayne.floridafishing.domain.conditions.ConditionsRepository
import java.io.File

/**
 * Shares one conditions cache across Activity recreation.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
class FloridaFishingApplication : Application() {
    val conditions: ConditionsRepository by lazy {
        LiveConditionsRepository(
            cacheDirectory = File(cacheDir, "conditions"),
            supportContact = "stefanbusiness95@gmail.com",
            versionName = BuildConfig.VERSION_NAME,
        )
    }
}
