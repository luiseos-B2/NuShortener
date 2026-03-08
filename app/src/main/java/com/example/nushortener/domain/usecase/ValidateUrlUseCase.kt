package com.example.nushortener.domain.usecase

import com.example.nushortener.domain.model.ValidationResult
import com.example.nushortener.domain.utils.urlformatter.UrlFormatter
import com.example.nushortener.domain.utils.urlformatter.UrlValidator
import javax.inject.Inject

class ValidateUrlUseCase @Inject constructor() {

    operator fun invoke(url: String): ValidationResult {
        val trimmed = url.trim()
        if (trimmed.isBlank()) return ValidationResult.EmptyUrl
        val formatted = UrlFormatter.format(trimmed)
        return if (UrlValidator.isValid(formatted)) {
            ValidationResult.Valid(formatted)
        } else {
            ValidationResult.InvalidUrl
        }
    }
}

