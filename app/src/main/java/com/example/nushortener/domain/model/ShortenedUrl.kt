package com.example.nushortener.domain.model

data class ShortenedUrl(
    val alias: String,
    val originalUrl: String,
    val shortUrl: String
)
