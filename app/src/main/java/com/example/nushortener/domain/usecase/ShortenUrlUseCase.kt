package com.example.nushortener.domain.usecase

import com.example.nushortener.domain.model.ShortenedUrl
import com.example.nushortener.domain.repository.UrlRepository
import javax.inject.Inject

class ShortenUrlUseCase @Inject constructor(
    private val repository: UrlRepository
) {

    suspend operator fun invoke(url: String): Result<ShortenedUrl> =
        repository.shortenUrl(url)
}
