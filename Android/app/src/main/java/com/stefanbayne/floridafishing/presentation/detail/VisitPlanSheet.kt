package com.stefanbayne.floridafishing.presentation.detail

import android.app.TimePickerDialog
import android.content.Intent
import android.content.res.Resources
import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stefanbayne.floridafishing.R
import com.stefanbayne.floridafishing.presentation.explore.SpotUiModel
import com.stefanbayne.floridafishing.presentation.theme.AtlasTheme
import com.stefanbayne.floridafishing.presentation.theme.FishingProgress
import java.time.LocalDate
import java.time.LocalTime

/**
 * Shows arrival conditions and shares the visit details through the Android Sharesheet.
 *
 * @author Stefan Bayne
 * @since 2026-12-07
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun VisitPlanSheet(
    spot: SpotUiModel,
    day: SpotDetailUiState.Day,
    plan: SpotDetailUiState.VisitPlan,
    onSetArrival: (LocalDate, LocalTime) -> Unit,
    onDone: () -> Unit,
) {
    val colors = AtlasTheme.colors
    val context = LocalContext.current
    val weather = when (val forecast = plan.forecast) {
        ConditionsLoad.Loading -> null
        is ConditionsLoad.Failed -> stringResource(R.string.plan_weather_unavailable)
        is ConditionsLoad.Ready -> forecast.value?.let {
            stringResource(R.string.plan_weather_summary, it.temperature, it.summary, it.windDirection, it.windSpeed)
        } ?: stringResource(R.string.plan_weather_empty)
    }
    val tide = plannedTide(plan.nextTide, spot.tideStation?.name)
    val resources = LocalResources.current
    val shareLabel = stringResource(R.string.plan_share)

    ModalBottomSheet(
        onDismissRequest = onDone, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        dragHandle = null, containerColor = colors.paper, contentColor = colors.ink,
    ) {
        Column(
            Modifier.fillMaxWidth().fillMaxHeight(0.96f).padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.widthIn(max = 550.dp).fillMaxWidth().heightIn(min = 58.dp),
                contentAlignment = Alignment.Center) {
                Box(Modifier.padding(horizontal = 75.dp)) { SpotHeading(stringResource(R.string.plan_title)) }
                PlannerButton(stringResource(R.string.plan_done), Modifier.align(Alignment.CenterEnd), onClick = onDone)
            }
            Column(
                Modifier.weight(1f).widthIn(max = 550.dp).fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(spot.name, Modifier.semantics { heading() }, color = colors.ink, fontSize = 19.sp,
                    lineHeight = 23.sp, fontWeight = FontWeight.Bold)
                ArrivalPicker(day, plan, onSetArrival)
                SpotBody(stringResource(R.string.plan_local_time), compact = true, muted = true)
                Column(
                    Modifier.fillMaxWidth().background(colors.soft, RoundedCornerShape(12.dp)).padding(13.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    PlanCondition(stringResource(R.string.plan_weather), weather, stringResource(R.string.plan_weather_loading))
                    PlanCondition(stringResource(R.string.plan_tide), tide, stringResource(R.string.plan_tide_loading))
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SpotHeading(stringResource(R.string.plan_parking_and_access))
                    SpotBody(spot.parking, emphasized = true)
                    OfficialLink(stringResource(R.string.plan_parking_map), spot.directionsUrl)
                    SpotBody(spot.accessNote, muted = true)
                    SpotBody(stringResource(R.string.plan_labeled_value, stringResource(R.string.detail_hours), spot.hours), muted = true)
                    SpotBody(stringResource(R.string.plan_labeled_value, stringResource(R.string.detail_fees), spot.fees), muted = true)
                    SpotBody(stringResource(R.string.plan_labeled_value, stringResource(R.string.detail_license), spot.license), muted = true)
                }
            }
            PlannerButton(shareLabel, Modifier.widthIn(max = 550.dp).fillMaxWidth().padding(vertical = 8.dp),
                primary = true, icon = R.drawable.plan_share) {
                val shareText = resources.shareText(spot, plan, weather, tide)
                val intent = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, shareText)
                context.startActivity(Intent.createChooser(intent, shareLabel))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ArrivalPicker(
    day: SpotDetailUiState.Day,
    plan: SpotDetailUiState.VisitPlan,
    onSetArrival: (LocalDate, LocalTime) -> Unit,
) {
    val colors = AtlasTheme.colors
    val context = LocalContext.current
    val pickerTheme = if (AtlasTheme.dark) android.R.style.Theme_Material_Dialog_Alert else android.R.style.Theme_Material_Light_Dialog_Alert
    var dateMenu by remember { mutableStateOf(false) }
    var showClock by remember { mutableStateOf(false) }
    FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(4.dp), itemVerticalAlignment = Alignment.CenterVertically) {
        SpotBody(stringResource(R.string.plan_arrival))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Box {
                PlannerButton(day.dateLabel, onClick = { dateMenu = true })
                DropdownMenu(expanded = dateMenu, onDismissRequest = { dateMenu = false }, containerColor = colors.paper) {
                    plan.availableDays.forEach {
                        DropdownMenuItem(text = { SpotBody(it.fullDate, emphasized = it == day) }, onClick = {
                            dateMenu = false
                            onSetArrival(it.date, plan.time)
                        })
                    }
                }
            }
            PlannerButton(plan.timeLabel, onClick = { showClock = true })
        }
    }
    if (showClock) {
        DisposableEffect(day.date, plan.time) {
            val picker = TimePickerDialog(context, pickerTheme, { _, hour, minute ->
                onSetArrival(day.date, LocalTime.of(hour, minute))
            }, plan.time.hour, plan.time.minute, DateFormat.is24HourFormat(context))
            picker.setOnDismissListener { showClock = false }
            picker.show()
            onDispose { picker.dismiss() }
        }
    }
}

@Composable
private fun PlanCondition(title: String, detail: String?, loadingLabel: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SpotBody(title, emphasized = true)
        if (detail == null) FishingProgress(loadingLabel) else SpotBody(detail)
    }
}

@Composable
private fun plannedTide(tide: ConditionsLoad<SpotDetailUiState.TideEvent?>, station: String?): String? {
    if (station == null) return stringResource(R.string.detail_tide_unavailable)
    return when (tide) {
        ConditionsLoad.Loading -> null
        is ConditionsLoad.Failed -> stringResource(R.string.plan_tide_unavailable)
        is ConditionsLoad.Ready -> tide.value?.let { event ->
            val kind = when (event.kind) {
                SpotDetailUiState.TideKind.HIGH -> R.string.detail_tide_high
                SpotDetailUiState.TideKind.LOW -> R.string.detail_tide_low
                null -> R.string.detail_tide_other
            }
            stringResource(R.string.plan_tide_summary, stringResource(kind), event.time, event.feet, station)
        } ?: stringResource(R.string.plan_tide_empty)
    }
}

private fun Resources.shareText(
    spot: SpotUiModel,
    plan: SpotDetailUiState.VisitPlan,
    weather: String?,
    tide: String?,
): String = buildString {
    fun addFact(label: Int, value: String) {
        appendLine(getString(R.string.plan_labeled_value, getString(label), value))
    }
    appendLine(spot.name)
    addFact(R.string.plan_arrival, plan.arrival)
    appendLine()
    addFact(R.string.detail_parking, spot.parking)
    appendLine(spot.directionsUrl)
    addFact(R.string.plan_access, spot.accessNote)
    addFact(R.string.detail_hours, spot.hours)
    addFact(R.string.detail_fees, spot.fees)
    addFact(R.string.detail_license, spot.license)
    appendLine()
    addFact(R.string.plan_weather, weather ?: getString(R.string.plan_loading))
    addFact(R.string.plan_tide, tide ?: getString(R.string.plan_loading))
}.trimEnd()
