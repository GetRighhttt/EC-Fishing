package com.stefanbayne.floridafishing.presentation.theme

import androidx.compose.ui.graphics.Color

/**
 * Holds the light and dark Gulf Atlas palettes used on iPhone and Android.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
data class AtlasColors(
    val paper: Color,
    val ink: Color,
    val muted: Color,
    val accent: Color,
    val onAccent: Color,
    val soft: Color,
    val line: Color,
    val signal: Color,
    val launch: Color,
    val launchInk: Color,
) {
    companion object {
        val Light = AtlasColors(
            paper = Color(0xFFF5FAFF), ink = Color(0xFF142F49), muted = Color(0xFF465F79),
            accent = Color(0xFF185A94), onAccent = Color(0xFFF8FCFF), soft = Color(0xFFE5EFF9),
            line = Color(0xFFCADBE9), signal = Color(0xFF944228),
            launch = Color(0xFF174E84), launchInk = Color(0xFFF4FAFF),
        )
        val Dark = AtlasColors(
            paper = Color(0xFF101F33), ink = Color(0xFFECF5FF), muted = Color(0xFFAEC7DF),
            accent = Color(0xFF8ACAFF), onAccent = Color(0xFF10243A), soft = Color(0xFF1B3450),
            line = Color(0xFF344E6A), signal = Color(0xFFFFC08F),
            launch = Color(0xFF0D2340), launchInk = Color(0xFFA9D7FF),
        )
    }
}
