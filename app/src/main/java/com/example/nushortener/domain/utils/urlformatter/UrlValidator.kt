package com.example.nushortener.domain.utils.urlformatter

object UrlValidator {
    private val URL_PATTERN = Regex(
        "^(https?://)" +
            "([a-zA-Z0-9]([a-zA-Z0-9-]*[a-zA-Z0-9])?\\.)+[a-zA-Z]{2,}" +
            "(/[^\\s]*)?$"
    )

    fun isValid(url: String): Boolean {
        if (url.isBlank()) return false
        return URL_PATTERN.matches(url)
    }
}