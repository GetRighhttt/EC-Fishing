package com.stefanbayne.floridafishing.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stefanbayne.floridafishing.R
import com.stefanbayne.floridafishing.presentation.theme.AtlasTheme
import kotlin.math.abs

/**
 * Selects a forecast date in the fishing spot's local calendar.
 *
 * @author Stefan Bayne
 * @since 2026-12-07
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ConditionsCalendar(
    days: List<SpotDetailUiState.Day>,
    selected: SpotDetailUiState.Day,
    onSelect: (SpotDetailUiState.Day) -> Unit,
) {
    val colors = AtlasTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            SpotHeading(stringResource(R.string.conditions_title))
            SpotBody(selected.fullDate, compact = true, muted = true)
        }
        BoxWithConstraints {
            val fontScale = LocalDensity.current.fontScale
            val scrollable = maxWidth < (56 * days.size * fontScale).dp
            val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
            val navigation = if (scrollable) Modifier.horizontalScroll(rememberScrollState()) else
                Modifier.pointerInput(days, selected, rtl) {
                    var distance = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { distance = 0f },
                        onDragEnd = {
                            if (abs(distance) >= 26.dp.toPx()) {
                                val step = if ((distance < 0) != rtl) 1 else -1
                                days.getOrNull(days.indexOf(selected) + step)?.let(onSelect)
                            }
                        },
                    ) { _, amount -> distance += amount }
                }
            Row(Modifier.fillMaxWidth().then(navigation).selectableGroup(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                days.forEachIndexed { index, day ->
                    val active = day == selected
                    val label = if (index == 0) stringResource(R.string.conditions_today_date, day.fullDate) else day.fullDate
                    val ink = if (active) colors.onAccent else colors.ink
                    val surface by (if (active) colors.accent else colors.soft).daySelectionTint()
                    Column(
                        modifier = (if (scrollable) Modifier.widthIn(min = 54.dp) else Modifier.weight(1f))
                            .clip(RoundedCornerShape(11.dp)).background(surface)
                            .selectable(active, role = Role.Tab, onClick = { onSelect(day) })
                            .semantics { contentDescription = label }
                            .heightIn(min = 54.dp).padding(horizontal = 4.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(if (index == 0) stringResource(R.string.conditions_today) else day.weekday,
                            color = ink, fontSize = 11.sp, lineHeight = 15.sp, fontWeight = FontWeight.Medium)
                        Text(day.dayNumber, color = ink, fontSize = 18.sp, lineHeight = 22.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
