package com.stefanbayne.floridafishing.presentation.onboarding

import androidx.lifecycle.ViewModel
import com.stefanbayne.floridafishing.presentation.onboarding.WalkthroughUiState.Presentation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Saves first-launch completion and starts each replay at the first page.
 *
 * @author Stefan Bayne
 * @since 2026-12-06
 */
internal class WalkthroughViewModel(
    completed: Boolean,
    private val saveCompletion: () -> Unit,
) : ViewModel() {
    private val mutableState = MutableStateFlow(
        WalkthroughUiState(presentation = if (completed) Presentation.FINISHED else Presentation.FIRST_LAUNCH),
    )
    val state = mutableState.asStateFlow()

    fun show(page: WalkthroughPage) {
        mutableState.update { it.copy(page = page) }
    }

    fun startReplay() {
        if (state.value.presentation == Presentation.FINISHED) {
            mutableState.value = WalkthroughUiState(presentation = Presentation.REPLAY)
        }
    }

    fun endReplay() {
        if (state.value.presentation == Presentation.REPLAY) {
            mutableState.update { it.copy(presentation = Presentation.FINISHED) }
        }
    }

    fun goBack() {
        WalkthroughPage.entries.getOrNull(state.value.page.ordinal - 1)?.let(::show)
    }

    fun advance() {
        val next = WalkthroughPage.entries.getOrNull(state.value.page.ordinal + 1)
        if (next == null) finish() else show(next)
    }

    fun finish() {
        when (state.value.presentation) {
            Presentation.FIRST_LAUNCH -> {
                saveCompletion()
                mutableState.update { it.copy(presentation = Presentation.FINISHED) }
            }
            Presentation.REPLAY -> endReplay()
            Presentation.FINISHED -> Unit
        }
    }
}
