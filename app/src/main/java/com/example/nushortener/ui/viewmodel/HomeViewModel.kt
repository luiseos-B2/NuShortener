package com.example.nushortener.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nushortener.domain.usecase.GetRecentUrlsUseCase
import com.example.nushortener.domain.usecase.ShortenUrlUseCase
import com.example.nushortener.domain.model.ValidationResult
import com.example.nushortener.domain.usecase.ValidateUrlUseCase
import com.example.nushortener.ui.state.HomeUiState
import com.example.nushortener.ui.state.InputValidationError
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val shortenUrlUseCase: ShortenUrlUseCase,
    private val getRecentUrlsUseCase: GetRecentUrlsUseCase,
    private val validateUrlUseCase: ValidateUrlUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(
        HomeUiState(historyList = getRecentUrlsUseCase())
    )
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    fun onEvent(event: HomeUiEvent) {
        when (event) {
            is HomeUiEvent.OnUrlChanged -> {
                _state.update {
                    it.copy(inputText = event.text, inputError = null, showError = false)
                }
            }
            is HomeUiEvent.OnCopySuccess -> {
                _state.update { it.copy(showCopySuccessSnackBar = true) }
            }
            is HomeUiEvent.OnSnackBarConsumed -> {
                _state.update { it.copy(showCopySuccessSnackBar = false) }
            }
            is HomeUiEvent.OnShortenClicked -> handleShortenClicked()
        }
    }

    private fun handleShortenClicked() {
        val result = validateUrlUseCase(_state.value.inputText)
        when (result) {
            is ValidationResult.EmptyUrl -> {
                _state.update { it.copy(inputError = InputValidationError.EmptyUrl, showError = false) }
            }
            is ValidationResult.InvalidUrl -> {
                _state.update { it.copy(inputError = InputValidationError.InvalidUrl, showError = false) }
            }
            is ValidationResult.Valid -> {
                viewModelScope.launch {
                    _state.update { it.copy(isLoading = true, inputError = null, showError = false) }
                    shortenUrlUseCase(result.formattedUrl)
                        .onSuccess {
                            _state.update {
                                it.copy(
                                    isLoading = false,
                                    inputText = "",
                                    historyList = getRecentUrlsUseCase(),
                                    inputError = null,
                                    showError = false
                                )
                            }
                        }
                        .onFailure {
                            _state.update { it.copy(isLoading = false, showError = true) }
                        }
                }
            }
        }
    }
}
