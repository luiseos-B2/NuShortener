package com.example.nushortener.ui.state

import com.example.nushortener.domain.model.ShortenedUrl

data class HomeUiState(
    val inputText: String = "",
    val isLoading: Boolean = false,
    val historyList: List<ShortenedUrl> = emptyList(),
    val inputError: InputValidationError? = null,
    val showError: Boolean = false,
    val showCopySuccessSnackBar: Boolean = false
) {
    val hasError: Boolean get() = inputError != null || showError
}
