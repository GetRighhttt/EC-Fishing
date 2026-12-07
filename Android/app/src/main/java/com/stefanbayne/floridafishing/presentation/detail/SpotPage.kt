package com.stefanbayne.floridafishing.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stefanbayne.floridafishing.R
import com.stefanbayne.floridafishing.presentation.theme.AtlasIcon
import com.stefanbayne.floridafishing.presentation.theme.AtlasSymbol
import com.stefanbayne.floridafishing.presentation.theme.AtlasTheme

/**
 * Shares the top bar and visit controls between a spot and its driving destination.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
@Composable
internal fun SpotPage(title: String, onBack: () -> Unit, bottomPadding: Dp, content: @Composable ColumnScope.() -> Unit) {
    val colors = AtlasTheme.colors
    val back = stringResource(R.string.detail_back)
    Column(Modifier.fillMaxSize().background(colors.paper)) {
        Box(
            Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(horizontal = 16.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier.align(Alignment.CenterStart).size(48.dp).clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onBack)
                    .semantics { contentDescription = back },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier.size(40.dp).background(colors.soft.copy(alpha = 0.55f), CircleShape)
                        .border(1.dp, colors.line, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    AtlasIcon(AtlasSymbol.BACK, Modifier.size(20.dp), colors.ink)
                }
            }
            Text(
                title, Modifier.padding(horizontal = 54.dp).semantics { heading() },
                color = colors.ink, fontSize = 16.sp, lineHeight = 20.sp,
                fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, letterSpacing = 0.sp,
            )
        }
        Box(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier.widthIn(max = 582.dp).fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = bottomPadding + 16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                content = content,
            )
        }
    }
}

@Composable
internal fun SpotHeading(title: String) {
    Text(
        title,
        modifier = Modifier.semantics { heading() },
        color = AtlasTheme.colors.ink,
        fontSize = 15.sp,
        letterSpacing = 0.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Bold,
    )
}

@Composable
internal fun SpotBody(
    text: String,
    compact: Boolean = false,
    muted: Boolean = false,
    emphasized: Boolean = false,
) {
    val colors = AtlasTheme.colors
    Text(
        text,
        color = if (muted) colors.muted else colors.ink,
        fontSize = if (compact) 11.sp else 13.sp,
        letterSpacing = 0.sp,
        lineHeight = if (compact) 15.sp else 18.sp,
        fontWeight = if (emphasized) FontWeight.SemiBold else FontWeight.Normal,
    )
}

@Composable
internal fun SpotAction(
    title: String,
    symbol: AtlasSymbol,
    primary: Boolean,
    onClick: () -> Unit,
    label: String = title,
) {
    val colors = AtlasTheme.colors
    val ink = if (primary) colors.onAccent else colors.ink
    val surface = if (primary) colors.accent else colors.line
    val iconTint by (
        if (symbol == AtlasSymbol.BOOKMARK_FILLED) colors.accent else ink
    ).spotActionTint()
    Row(
        Modifier.heightIn(min = 48.dp).clip(CircleShape).background(surface)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { if (label != title) contentDescription = label }
            .padding(horizontal = 13.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        AtlasIcon(symbol, Modifier.size(16.dp), iconTint)
        Text(title, color = ink, fontSize = 13.sp, lineHeight = 17.sp, letterSpacing = 0.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
internal fun SpotTextAction(title: String, compact: Boolean = false, onClick: () -> Unit) {
    val colors = AtlasTheme.colors
    Text(
        title,
        Modifier.clickable(role = Role.Button, onClick = onClick).padding(vertical = 3.dp),
        color = colors.accent,
        fontSize = if (compact) 11.sp else 13.sp,
        letterSpacing = 0.sp,
        lineHeight = if (compact) 15.sp else 18.sp,
    )
}

@Composable
internal fun ExpandableForecastButton(title: String, expanded: Boolean, onClick: () -> Unit) {
    val colors = AtlasTheme.colors
    val state = stringResource(if (expanded) R.string.conditions_expanded else R.string.conditions_collapsed)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 44.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { stateDescription = state },
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        SpotBody(title)
        AtlasIcon(AtlasSymbol.CHEVRON, Modifier.size(14.dp).rotate(if (expanded) 90f else 0f), colors.muted)
    }
}

@Composable
internal fun PlannerButton(title: String, modifier: Modifier = Modifier, primary: Boolean = false, icon: Int? = null, onClick: () -> Unit) {
    val colors = AtlasTheme.colors
    Box(
        modifier.clip(CircleShape).background(if (primary) colors.accent else colors.soft)
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 44.dp).padding(horizontal = 14.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        val tint = if (primary) colors.onAccent else colors.accent
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
            icon?.let { Icon(painterResource(it), contentDescription = null, modifier = Modifier.size(16.dp), tint = tint) }
            Text(title, color = tint, fontSize = 13.sp, lineHeight = 18.sp, letterSpacing = 0.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
