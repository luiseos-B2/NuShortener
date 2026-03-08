package com.example.nushortener.ui.viewmodel

sealed interface HomeUiEvent {

    data class OnUrlChanged(val text: String) : HomeUiEvent

    data object OnShortenClicked : HomeUiEvent

    data object OnCopySuccess : HomeUiEvent

    data object OnSnackBarConsumed : HomeUiEvent
}
