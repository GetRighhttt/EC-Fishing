package com.stefanbayne.floridafishing.presentation.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stefanbayne.floridafishing.R
import com.stefanbayne.floridafishing.presentation.theme.AtlasTheme
import kotlinx.coroutines.delay

/**
 * Hands off from the Android launch window to the Explore screen.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
@Composable
internal fun AtlasSplash(onHandoff: () -> Unit) {
    val colors = AtlasTheme.colors
    val reduceMotion = AtlasTheme.reduceMotion
    val scale = remember { Animatable(1.06f) }
    var visible by remember { mutableStateOf(!reduceMotion) }
    LaunchedEffect(reduceMotion) {
        if (visible && !reduceMotion) scale.settleLaunchMark()
        visible = false
        if (!reduceMotion) delay(ATLAS_HANDOFF_MILLIS.toLong())
        onHandoff()
    }

    AnimatedVisibility(visible, enter = EnterTransition.None, exit = atlasHandoff(reduceMotion)) {
        Box(
            modifier = Modifier.fillMaxSize().background(colors.launch).clearAndSetSemantics { hideFromAccessibility() },
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Image(
                    painterResource(R.drawable.launch_wave), contentDescription = null,
                    modifier = Modifier.size(width = 65.dp, height = 62.dp).graphicsLayer {
                        scaleX = scale.value
                        scaleY = scale.value
                    },
                    colorFilter = ColorFilter.tint(colors.launchInk),
                )
                Text(stringResource(R.string.app_name), color = colors.launchInk, fontSize = 31.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
