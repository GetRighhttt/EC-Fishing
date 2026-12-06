package com.stefanbayne.floridafishing

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.stefanbayne.floridafishing.data.location.DeviceSpotLocation
import com.stefanbayne.floridafishing.data.spot.BundledSpotCatalog
import com.stefanbayne.floridafishing.data.spot.DeviceSpotPreferences
import com.stefanbayne.floridafishing.presentation.app.AtlasApp
import com.stefanbayne.floridafishing.presentation.explore.AppearanceUi
import com.stefanbayne.floridafishing.presentation.explore.ExploreViewModel
import com.stefanbayne.floridafishing.presentation.theme.AtlasTheme

/**
 * Connects the Compose app to local storage, location, and spot conditions.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val context = applicationContext
        val conditions = (application as FloridaFishingApplication).conditions
        val factory = viewModelFactory {
            initializer {
                ExploreViewModel(
                    catalog = BundledSpotCatalog(context.assets),
                    preferences = DeviceSpotPreferences(context.getSharedPreferences("gulfAtlas", MODE_PRIVATE)),
                    location = DeviceSpotLocation(context),
                )
            }
        }

        setContent {
            val model: ExploreViewModel = viewModel(factory = factory)
            val state by model.state.collectAsStateWithLifecycle()
            var showSplash by rememberSaveable { mutableStateOf(true) }
            val dark = when (state.appearance) {
                AppearanceUi.SYSTEM -> isSystemInDarkTheme()
                AppearanceUi.LIGHT -> false
                AppearanceUi.DARK -> true
            }

            AtlasTheme(dark) {
                SideEffect {
                    WindowCompat.getInsetsController(window, window.decorView).apply {
                        isAppearanceLightStatusBars = !showSplash && !dark
                        isAppearanceLightNavigationBars = !showSplash && !dark
                    }
                }
                AtlasApp(state, model, conditions, showSplash) { showSplash = false }
            }
        }
    }
}
