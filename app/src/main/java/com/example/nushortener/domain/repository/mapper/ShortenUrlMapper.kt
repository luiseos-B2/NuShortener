package com.example.nushortener.domain.repository.mapper

import com.example.nushortener.data.remote.dto.ShortenUrlResponse
import com.example.nushortener.domain.model.ShortenedUrl
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ShortenUrlMapper @Inject constructor() {
    fun toDomain(dto: ShortenUrlResponse, originalUrl: String): ShortenedUrl {
        return ShortenedUrl(
            alias = dto.alias?.trim().orEmpty(),
            originalUrl = originalUrl,
            shortUrl = dto.links?.shortUrl?.trim().orEmpty()
        )
    }
}
