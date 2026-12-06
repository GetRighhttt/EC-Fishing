package com.stefanbayne.floridafishing.presentation.theme

import android.animation.ValueAnimator
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

/**
 * Applies the chosen appearance and reads Android’s animation preference.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
object AtlasTheme {
    private val localColors = staticCompositionLocalOf { AtlasColors.Light }
    private val localDark = staticCompositionLocalOf { false }
    private val localReduceMotion = staticCompositionLocalOf { false }

    val colors: AtlasColors
        @Composable get() = localColors.current

    val dark: Boolean
        @Composable get() = localDark.current

    val reduceMotion: Boolean
        @Composable get() = localReduceMotion.current

    @Composable
    operator fun invoke(dark: Boolean, content: @Composable () -> Unit) {
        val atlas = if (dark) AtlasColors.Dark else AtlasColors.Light
        val scheme = if (dark) darkColorScheme() else lightColorScheme()
        val resolver = LocalContext.current.contentResolver
        var reduceMotion by remember { mutableStateOf(!ValueAnimator.areAnimatorsEnabled()) }
        DisposableEffect(resolver) {
            val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
                override fun onChange(selfChange: Boolean) {
                    reduceMotion = !ValueAnimator.areAnimatorsEnabled()
                }
            }
            resolver.registerContentObserver(Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE), false, observer)
            onDispose { resolver.unregisterContentObserver(observer) }
        }
        MaterialTheme(
            colorScheme = scheme.copy(
                primary = atlas.accent, onPrimary = atlas.onAccent, primaryContainer = atlas.soft,
                onPrimaryContainer = atlas.ink, background = atlas.paper, onBackground = atlas.ink,
                surface = atlas.paper, onSurface = atlas.ink, surfaceVariant = atlas.soft,
                onSurfaceVariant = atlas.muted, outline = atlas.line, error = atlas.signal,
            ),
        ) {
            CompositionLocalProvider(
                localColors provides atlas,
                localDark provides dark,
                localReduceMotion provides reduceMotion,
                LocalContentColor provides atlas.ink,
                content = content,
            )
        }
    }
}
