package com.stefanbayne.floridafishing.presentation.app

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.stefanbayne.floridafishing.R
import com.stefanbayne.floridafishing.presentation.theme.AtlasIcon
import com.stefanbayne.floridafishing.presentation.theme.AtlasSymbol
import com.stefanbayne.floridafishing.presentation.theme.AtlasTheme

/**
 * Lists the spot, condition, and map sources beside the app’s privacy choices.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
@Composable
internal fun AboutScreen(onDone: () -> Unit) {
    AtlasInfoSheet(stringResource(R.string.about_title), onDone) {
        AtlasInfoGroup(R.string.about_privacy) {
            AboutText(R.string.about_privacy_device)
            AboutText(R.string.about_privacy_conditions)
            AboutText(R.string.about_map_tile_privacy)
            AtlasInfoLink(R.string.about_privacy_link, "https://ec-fishing-help.neongrant3.chatgpt.site/privacy/")
            AtlasInfoLink(R.string.about_openfreemap, "https://openfreemap.org/")
            AtlasInfoLink(R.string.about_usgs, "https://www.usgs.gov/programs/national-geospatial-program/national-map")
            AtlasInfoLink(R.string.about_google_maps_privacy, "https://policies.google.com/privacy")
            AtlasInfoLink(R.string.about_nws_privacy, "https://www.weather.gov/privacy")
            AtlasInfoLink(R.string.about_noaa_privacy, "https://tidesandcurrents.noaa.gov/privacy.html")
        }
        AtlasInfoGroup(R.string.about_support) {
            AtlasInfoLink(R.string.about_support_link, "https://ec-fishing-help.neongrant3.chatgpt.site/")
        }
        AtlasInfoGroup(R.string.about_sources) {
            AboutText(R.string.about_spot_sources)
            AtlasInfoLink(R.string.about_license, "https://myfwc.com/license/recreational/visitors/")
            AtlasInfoLink(R.string.about_nws, "https://www.weather.gov/")
            AtlasInfoLink(R.string.about_noaa, "https://tidesandcurrents.noaa.gov/")
        }
    }
}

@Composable
internal fun AtlasInfoSheet(title: String, onDone: () -> Unit, content: @Composable () -> Unit) {
    val colors = AtlasTheme.colors
    Dialog(onDismissRequest = onDone, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(contentAlignment = Alignment.BottomCenter) {
            Column(
                Modifier.fillMaxWidth().fillMaxHeight(0.92f)
                    .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                    .background(colors.paper),
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        title, Modifier.weight(1f).semantics { heading() },
                        fontSize = 16.sp, fontWeight = FontWeight.Bold,
                    )
                    TextButton(onClick = onDone) { Text(stringResource(R.string.about_done)) }
                }
                Column(
                    Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    content()
                }
            }
        }
    }
}

@Composable
internal fun AtlasInfoGroup(@StringRes title: Int, content: @Composable () -> Unit) {
    val colors = AtlasTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(
            stringResource(title), modifier = Modifier.semantics { heading() }, color = colors.muted,
            fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
        )
        Column(Modifier.clip(RoundedCornerShape(12.dp)).background(colors.soft), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            content()
        }
    }
}

@Composable
private fun AboutText(@StringRes text: Int) {
    val colors = AtlasTheme.colors
    Text(stringResource(text), Modifier.padding(horizontal = 12.dp, vertical = 10.dp), fontSize = 14.sp, lineHeight = 20.sp)
    HorizontalDivider(color = colors.line)
}

@Composable
internal fun AtlasInfoLink(@StringRes title: Int, url: String) {
    val colors = AtlasTheme.colors
    val handler = LocalUriHandler.current
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button) { handler.openUri(url) }
            .padding(horizontal = 12.dp, vertical = 13.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(title), Modifier.weight(1f), color = colors.accent, fontSize = 14.sp)
        AtlasIcon(AtlasSymbol.EXTERNAL)
    }
    HorizontalDivider(color = colors.line)
}
