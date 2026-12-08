package com.stefanbayne.floridafishing

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.edit
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.stefanbayne.floridafishing.data.location.DeviceSpotLocation
import com.stefanbayne.floridafishing.data.location.DeviceParkingSearch
import com.stefanbayne.floridafishing.data.spot.BundledSpotCatalog
import com.stefanbayne.floridafishing.data.spot.DeviceSpotPreferences
import com.stefanbayne.floridafishing.presentation.app.AtlasApp
import com.stefanbayne.floridafishing.presentation.app.AtlasSplash
import com.stefanbayne.floridafishing.presentation.explore.AppearanceUi
import com.stefanbayne.floridafishing.presentation.explore.ExploreViewModel
import com.stefanbayne.floridafishing.presentation.onboarding.WalkthroughScreen
import com.stefanbayne.floridafishing.presentation.onboarding.WalkthroughUiState.Presentation
import com.stefanbayne.floridafishing.presentation.onboarding.WalkthroughViewModel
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
        val parkingSearch = DeviceParkingSearch(context)
        val preferences = context.getSharedPreferences("gulfAtlas", MODE_PRIVATE)
        val factory = viewModelFactory {
            initializer {
                ExploreViewModel(
                    catalog = BundledSpotCatalog(context.assets),
                    preferences = DeviceSpotPreferences(preferences),
                    location = DeviceSpotLocation(context),
                    savedState = createSavedStateHandle(),
                )
            }
        }
        val walkthroughFactory = viewModelFactory {
            initializer {
                val completionKey = "atlasWalkthroughComplete"
                WalkthroughViewModel(preferences.getBoolean(completionKey, false)) {
                    preferences.edit { putBoolean(completionKey, true) }
                }
            }
        }

        setContent {
            val model: ExploreViewModel = viewModel(factory = factory)
            val state by model.state.collectAsStateWithLifecycle()
            val walkthrough: WalkthroughViewModel = viewModel(factory = walkthroughFactory)
            val walkthroughState by walkthrough.state.collectAsStateWithLifecycle()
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
                Box(Modifier.fillMaxSize().background(AtlasTheme.colors.paper)) {
                    if (walkthroughState.presentation != Presentation.FIRST_LAUNCH) {
                        AtlasApp(state, model, conditions, parkingSearch, onReplayIntro = walkthrough::startReplay)
                    } else {
                        val accessibility = if (showSplash) {
                            Modifier.clearAndSetSemantics { hideFromAccessibility() }
                        } else Modifier
                        WalkthroughScreen(
                            walkthroughState, walkthrough, visible = !showSplash,
                            modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing).then(accessibility),
                        )
                    }
                    if (showSplash) AtlasSplash { showSplash = false }
                }
                if (walkthroughState.presentation == Presentation.REPLAY) {
                    Dialog(
                        onDismissRequest = walkthrough::endReplay,
                        properties = DialogProperties(usePlatformDefaultWidth = false),
                    ) {
                        WalkthroughScreen(
                            walkthroughState, walkthrough, visible = true,
                            modifier = Modifier.fillMaxSize().background(AtlasTheme.colors.paper),
                        )
                    }
                }
            }
        }
    }
}
