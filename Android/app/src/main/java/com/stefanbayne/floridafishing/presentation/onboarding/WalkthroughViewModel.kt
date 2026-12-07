package com.stefanbayne.floridafishing.presentation.onboarding

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import com.stefanbayne.floridafishing.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal enum class WalkthroughPage(@StringRes val title: Int, @StringRes val detail: Int) {
    SPOTS(R.string.walkthrough_spots_title, R.string.walkthrough_spots_detail),
    CONDITIONS(R.string.walkthrough_conditions_title, R.string.walkthrough_conditions_detail),
    PARKING(R.string.walkthrough_parking_title, R.string.walkthrough_parking_detail),
}

internal data class WalkthroughUiState(
    val page: WalkthroughPage = WalkthroughPage.SPOTS,
    val complete: Boolean,
)

internal class WalkthroughViewModel(
    completed: Boolean,
    private val saveCompletion: () -> Unit,
) : ViewModel() {
    private val mutableState = MutableStateFlow(WalkthroughUiState(complete = completed))
    val state = mutableState.asStateFlow()

    fun show(page: WalkthroughPage) {
        mutableState.update { it.copy(page = page) }
    }

    fun goBack() {
        WalkthroughPage.entries.getOrNull(state.value.page.ordinal - 1)?.let(::show)
    }

    fun advance() {
        val next = WalkthroughPage.entries.getOrNull(state.value.page.ordinal + 1)
        if (next == null) finish() else show(next)
    }

    fun finish() {
        saveCompletion()
        mutableState.update { it.copy(complete = true) }
    }
}
