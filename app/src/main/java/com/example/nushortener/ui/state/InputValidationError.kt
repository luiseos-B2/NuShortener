package com.example.nushortener.ui.state

sealed interface InputValidationError {

    data object EmptyUrl : InputValidationError

    data object InvalidUrl : InputValidationError
}

