package com.stefanbayne.floridafishing.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stefanbayne.floridafishing.R
import com.stefanbayne.floridafishing.presentation.theme.AtlasTheme
import com.stefanbayne.floridafishing.presentation.theme.FishingProgress

/**
 * Shows the latest readings and measurement times from the listed NOAA station.
 *
 * @author Stefan Bayne
 * @since 2026-12-07
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun WaterNowSection(
    station: String,
    water: ConditionsLoad<List<SpotDetailUiState.WaterReading>>,
    url: String?,
    onRefresh: () -> Unit,
) {
    val colors = AtlasTheme.colors
    Column(
        Modifier.fillMaxWidth().background(colors.soft, RoundedCornerShape(12.dp)).padding(13.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SpotHeading(stringResource(R.string.conditions_water_title))
        SpotBody(stringResource(R.string.conditions_water_station, station), compact = true, muted = true)
        when (water) {
            ConditionsLoad.Loading -> FishingProgress(stringResource(R.string.conditions_water_loading))
            is ConditionsLoad.Failed -> {
                SpotBody(stringResource(R.string.conditions_water_failed))
                RequestGuidance(water.reason)
            }
            is ConditionsLoad.Ready -> {
                if (water.value.isEmpty()) SpotBody(stringResource(R.string.conditions_water_empty))
                water.value.forEach { reading ->
                    val (label, unit) = when (reading.measurement) {
                        SpotDetailUiState.Measurement.TEMPERATURE -> R.string.conditions_water_temperature to R.string.conditions_water_degrees
                        SpotDetailUiState.Measurement.LEVEL -> R.string.conditions_water_level to R.string.conditions_water_feet
                        SpotDetailUiState.Measurement.SALINITY -> R.string.conditions_water_salinity to R.string.conditions_water_psu
                    }
                    Column(Modifier.semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        SpotBody(stringResource(label), emphasized = true)
                        Text(stringResource(unit, reading.value), color = colors.ink, fontWeight = FontWeight.Bold,
                            fontSize = 18.sp, lineHeight = 22.sp)
                        SpotBody(stringResource(R.string.conditions_measured, reading.measuredAt), compact = true, muted = true)
                    }
                }
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            url?.let { OfficialLink(stringResource(R.string.conditions_water_link), it) }
            if (water != ConditionsLoad.Loading) {
                SpotTextAction(stringResource(if (water is ConditionsLoad.Failed) R.string.detail_try_again else R.string.conditions_refresh),
                    onClick = onRefresh)
            }
        }
    }
}
