package com.example.nushortener.domain.model

sealed interface ValidationResult {
    data class Valid(val formattedUrl: String) : ValidationResult
    data object EmptyUrl : ValidationResult
    data object InvalidUrl : ValidationResult
}
