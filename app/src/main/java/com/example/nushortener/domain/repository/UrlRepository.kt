package com.example.nushortener.domain.repository

import com.example.nushortener.domain.model.ShortenedUrl

interface UrlRepository {

    suspend fun shortenUrl(url: String): Result<ShortenedUrl>

    fun getRecentUrls(): List<ShortenedUrl>
}
