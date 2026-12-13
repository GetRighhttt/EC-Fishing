package com.stefanbayne.floridafishing.presentation.app

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.stefanbayne.floridafishing.R
import com.stefanbayne.floridafishing.presentation.detail.ExpandableForecastButton
import com.stefanbayne.floridafishing.presentation.detail.SpotBody
import com.stefanbayne.floridafishing.presentation.theme.AtlasTheme

/**
 * Answers common visit questions and keeps the replay and correction actions in Explore.
 *
 * @author Stefan Bayne
 * @since 2026-12-08
 */
@Composable
internal fun HelpScreen(onDone: () -> Unit, onReplayIntro: () -> Unit) {
    AtlasInfoSheet(stringResource(R.string.help_title), onDone) {
        AtlasInfoGroup(R.string.help_before_you_go) {
            Question(R.string.help_license_q, R.string.help_license_a)
            Question(R.string.help_fee_q, R.string.help_fee_a)
            Question(R.string.help_closures_q, R.string.help_closures_a)
        }
        AtlasInfoGroup(R.string.help_getting_there) {
            Question(R.string.help_walking_q, R.string.help_walking_a)
            Question(R.string.help_nearby_q, R.string.help_nearby_a)
        }
        AtlasInfoGroup(R.string.help_using_the_app) {
            Question(R.string.help_location_q, R.string.help_location_a)
            Question(R.string.help_offline_q, R.string.help_offline_a)
            Question(R.string.help_conditions_q, R.string.help_conditions_a)
            TextButton(onClick = onReplayIntro) { Text(stringResource(R.string.walkthrough_replay)) }
        }
        AtlasInfoGroup(R.string.about_support) {
            AtlasInfoLink(R.string.help_report, "mailto:stefanbusiness95@gmail.com?subject=EC%20Fishing%20spot%20correction")
            AtlasInfoLink(R.string.about_support_link, "https://ec-fishing-help.neongrant3.chatgpt.site/")
        }
        AtlasInfoGroup(R.string.about_sources) {
            AtlasInfoLink(R.string.about_license, "https://myfwc.com/license/recreational/visitors/")
        }
    }
}

@Composable
private fun Question(@StringRes title: Int, @StringRes answer: Int) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.padding(start = 12.dp, end = 12.dp, bottom = if (expanded) 10.dp else 0.dp)) {
        ExpandableForecastButton(stringResource(title), expanded) { expanded = !expanded }
        if (expanded) {
            SpotBody(stringResource(answer), muted = true)
        }
    }
    HorizontalDivider(color = AtlasTheme.colors.line)
}
