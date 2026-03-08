package com.example.nushortener.ui.mapper

import com.example.nushortener.R
import com.example.nushortener.ui.state.InputValidationError
fun InputValidationError.toMessageResId(): Int = when (this) {
    InputValidationError.EmptyUrl -> R.string.error_empty_url
    InputValidationError.InvalidUrl -> R.string.error_invalid_url
}
