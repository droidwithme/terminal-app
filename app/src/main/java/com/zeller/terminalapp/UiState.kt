package com.zeller.terminalapp

import androidx.annotation.StringRes

/**
 * A sealed class to represent the different states of the UI, especially for error handling.
 */
sealed class UiState {
    object Success : UiState()
    data class Error(@StringRes val messageResId: Int) : UiState()
}
