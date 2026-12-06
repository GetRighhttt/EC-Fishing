package com.stefanbayne.floridafishing.presentation.app

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stefanbayne.floridafishing.R
import com.stefanbayne.floridafishing.presentation.theme.AtlasIcon
import com.stefanbayne.floridafishing.presentation.theme.AtlasSymbol
import com.stefanbayne.floridafishing.presentation.theme.AtlasTheme

/**
 * Shows the two tabs in the floating control used by the iPhone reference.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
@Composable
internal fun AtlasTabs(selected: AtlasTab, onSelect: (AtlasTab) -> Unit, modifier: Modifier = Modifier) {
    val colors = AtlasTheme.colors
    val capsule = RoundedCornerShape(50)
    val dark = AtlasTheme.dark
    Row(
        modifier.shadow(2.dp, capsule).clip(capsule)
            .background(if (dark) Color(0xFF2A3D55) else Color(0xFFEEF4FA))
            .border(1.dp, colors.line, capsule).selectableGroup().padding(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AtlasTab.entries.forEach { tab ->
            val active = selected == tab
            val tint = if (active) colors.accent else colors.ink
            val fill = when {
                !active -> Color.Transparent
                dark -> Color(0xFF102945)
                else -> colors.accent.copy(alpha = 0.10f)
            }
            Column(
                modifier = Modifier.widthIn(min = 84.dp).heightIn(min = 51.dp).clip(capsule)
                    .background(fill)
                    .selectable(selected = active, role = Role.Tab) { onSelect(tab) }
                    .padding(horizontal = 11.dp, vertical = 3.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(1.dp, Alignment.CenterVertically),
            ) {
                AtlasIcon(tab.symbol, Modifier.size(25.dp), tint = tint)
                Text(stringResource(tab.label), color = tint, fontSize = 10.sp, lineHeight = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

internal enum class AtlasTab(@param:StringRes val label: Int, val symbol: AtlasSymbol) {
    EXPLORE(R.string.tab_explore, AtlasSymbol.MAP_FILLED),
    SAVED(R.string.tab_saved, AtlasSymbol.BOOKMARK_FILLED),
}
