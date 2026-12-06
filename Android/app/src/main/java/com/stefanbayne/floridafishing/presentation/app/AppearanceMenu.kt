package com.stefanbayne.floridafishing.presentation.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stefanbayne.floridafishing.R
import com.stefanbayne.floridafishing.presentation.explore.AppearanceUi
import com.stefanbayne.floridafishing.presentation.theme.AtlasIcon
import com.stefanbayne.floridafishing.presentation.theme.AtlasSymbol
import com.stefanbayne.floridafishing.presentation.theme.AtlasTheme

/**
 * Gives appearance and About the same home in the Explore header.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
@Composable
internal fun AppearanceMenu(appearance: AppearanceUi, onAppearance: (AppearanceUi) -> Unit, onAbout: () -> Unit) {
    val colors = AtlasTheme.colors
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }, modifier = Modifier.size(44.dp)) {
            AtlasIcon(AtlasSymbol.APPEARANCE, Modifier.size(19.dp), tint = colors.ink,
                contentDescription = stringResource(R.string.appearance))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, containerColor = colors.paper) {
            AppearanceUi.entries.forEach { choice ->
                val active = choice == appearance
                DropdownMenuItem(
                    text = { Text(stringResource(choice.title), color = colors.ink, fontSize = 15.sp) },
                    onClick = { expanded = false; onAppearance(choice) },
                    modifier = Modifier.semantics { selected = active },
                    trailingIcon = {
                        if (active) AtlasIcon(AtlasSymbol.CHECK)
                    },
                )
            }
            DropdownMenuItem(
                text = { Text(stringResource(R.string.about_and_privacy), color = colors.ink, fontSize = 15.sp) },
                onClick = { expanded = false; onAbout() },
                trailingIcon = { AtlasIcon(AtlasSymbol.INFO) },
            )
        }
    }
}
