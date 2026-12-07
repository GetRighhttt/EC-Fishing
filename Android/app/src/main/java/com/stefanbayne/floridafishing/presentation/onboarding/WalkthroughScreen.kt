package com.stefanbayne.floridafishing.presentation.onboarding

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stefanbayne.floridafishing.R
import com.stefanbayne.floridafishing.presentation.onboarding.WalkthroughUiState.Presentation
import com.stefanbayne.floridafishing.presentation.theme.AtlasIcon
import com.stefanbayne.floridafishing.presentation.theme.AtlasSymbol
import com.stefanbayne.floridafishing.presentation.theme.AtlasTheme

/**
 * Shares the intro pager between first launch and the replay dialog opened from Explore.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
@Composable
internal fun WalkthroughScreen(
    state: WalkthroughUiState,
    model: WalkthroughViewModel,
    visible: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = AtlasTheme.colors
    val reduceMotion = AtlasTheme.reduceMotion
    val pages = WalkthroughPage.entries
    val pager = rememberPagerState(initialPage = state.page.ordinal) { pages.size }
    LaunchedEffect(state.page, reduceMotion) {
        if (pager.settledPage != state.page.ordinal) pager.showWalkthroughPage(state.page.ordinal, reduceMotion)
    }
    LaunchedEffect(pager, model) {
        snapshotFlow { pager.settledPage }.collect { model.show(pages[it]) }
    }
    val canNavigate = visible && !pager.isScrollInProgress && state.page.ordinal == pager.settledPage
    BackHandler(enabled = visible && state.presentation == Presentation.FIRST_LAUNCH && state.page != WalkthroughPage.SPOTS) {
        if (canNavigate) model.goBack()
    }

    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 520.dp).fillMaxWidth().fillMaxHeight().background(colors.paper)) {
            Row(
                Modifier.fillMaxWidth().padding(start = 22.dp, end = 22.dp, bottom = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AtlasIcon(AtlasSymbol.WAVE, Modifier.size(26.dp), colors.accent)
                Text(stringResource(R.string.walkthrough_brand), color = colors.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Box(
                    Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                        .clickable(enabled = visible, role = Role.Button, onClick = model::finish),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        stringResource(state.dismissLabel),
                        Modifier.padding(horizontal = 7.dp),
                        color = colors.accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            HorizontalPager(
                state = pager,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                userScrollEnabled = visible,
                verticalAlignment = Alignment.Top,
            ) { index ->
                val page = pages[index]
                WalkthroughContent(page, active = visible && pager.settledPage == index)
            }
            WalkthroughFooter(state.page, state.advanceLabel, canNavigate, model::goBack, model::advance)
        }
    }
}

@Composable
private fun WalkthroughContent(page: WalkthroughPage, active: Boolean) {
    val colors = AtlasTheme.colors
    val largeText = LocalDensity.current.fontScale >= 1.6f
    BoxWithConstraints(Modifier.fillMaxWidth().fillMaxHeight()) {
        val width = (maxWidth - 44.dp).coerceAtLeast(0.dp)
        val height = if (largeText) width / 1.45f else {
            (maxHeight * 0.72f).coerceIn(width / 1.13f, width * 1.2f)
        }
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 22.dp, end = 22.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            WalkthroughArtwork(page, active, height)
            Text(
                stringResource(page.title), Modifier.semantics { heading() },
                color = colors.ink, fontSize = 20.sp, lineHeight = 25.sp, fontWeight = FontWeight.Bold,
            )
            Text(stringResource(page.detail), color = colors.muted, fontSize = 14.sp, lineHeight = 19.sp)
        }
    }
}

@Composable
private fun WalkthroughFooter(
    page: WalkthroughPage,
    @StringRes continueLabel: Int,
    enabled: Boolean,
    onBack: () -> Unit,
    onContinue: () -> Unit,
) {
    val colors = AtlasTheme.colors
    val pages = WalkthroughPage.entries
    val corner = RoundedCornerShape(12.dp)
    HorizontalDivider(color = colors.line)
    Column(
        Modifier.fillMaxWidth().padding(start = 22.dp, end = 22.dp, top = 10.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            pages.forEach {
                val color = if (it.ordinal <= page.ordinal) colors.accent else colors.line
                Box(Modifier.size(22.dp, 3.dp).background(color, RoundedCornerShape(2.dp)))
            }
            Spacer(Modifier.weight(1f))
            Text(
                stringResource(R.string.walkthrough_step, page.ordinal + 1, pages.size),
                color = colors.muted, fontSize = 11.sp, fontWeight = FontWeight.Medium,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (page != WalkthroughPage.SPOTS) {
                Box(
                    Modifier.size(50.dp).clip(corner).background(colors.soft)
                        .clickable(enabled = enabled, role = Role.Button, onClick = onBack),
                    contentAlignment = Alignment.Center,
                ) {
                    AtlasIcon(AtlasSymbol.BACK, Modifier.size(19.dp), colors.ink, stringResource(R.string.detail_back))
                }
            }
            Row(
                Modifier.weight(1f).heightIn(min = 50.dp).clip(corner).background(colors.accent)
                    .clickable(enabled = enabled, role = Role.Button, onClick = onContinue)
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(continueLabel),
                    color = colors.onAccent, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                )
                AtlasIcon(AtlasSymbol.CHEVRON, Modifier.size(15.dp), colors.onAccent)
            }
        }
    }
}
