package com.stefanbayne.floridafishing.presentation.explore

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stefanbayne.floridafishing.presentation.theme.AtlasIcon
import com.stefanbayne.floridafishing.presentation.theme.AtlasSymbol
import com.stefanbayne.floridafishing.presentation.theme.AtlasTheme

/**
 * Pairs a discovery status with the available next action.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
@Composable
internal fun ExploreStatus(
    symbol: AtlasSymbol,
    @StringRes title: Int,
    @StringRes description: Int,
    @StringRes actionTitle: Int? = null,
    onAction: () -> Unit = {},
) {
    val colors = AtlasTheme.colors
    Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AtlasIcon(symbol, Modifier.size(33.dp), tint = colors.muted)
        Text(stringResource(title), color = colors.ink, fontWeight = FontWeight.Bold, fontSize = 19.sp, textAlign = TextAlign.Center)
        Text(stringResource(description), color = colors.muted, fontSize = 13.sp, textAlign = TextAlign.Center)
        if (actionTitle != null) TextButton(onClick = onAction) { Text(stringResource(actionTitle)) }
    }
}
