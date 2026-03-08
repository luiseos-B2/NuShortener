package com.example.nushortener.domain.utils.urlformatter

object UrlFormatter {

    private const val PREFIX_HTTPS = "https://"
    private const val PREFIX_HTTP = "http://"

    fun format(input: String): String {
        val trimmed = input.trim()
        if (trimmed.isBlank()) return trimmed
        return when {
            trimmed.startsWith(PREFIX_HTTPS, ignoreCase = true) -> trimmed
            trimmed.startsWith(PREFIX_HTTP, ignoreCase = true) -> trimmed
            else -> PREFIX_HTTPS + trimmed
        }
    }
}
