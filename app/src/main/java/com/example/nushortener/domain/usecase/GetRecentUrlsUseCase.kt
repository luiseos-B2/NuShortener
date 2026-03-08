package com.example.nushortener.domain.usecase

import com.example.nushortener.domain.model.ShortenedUrl
import com.example.nushortener.domain.repository.UrlRepository
import javax.inject.Inject

class GetRecentUrlsUseCase @Inject constructor(
    private val repository: UrlRepository
) {

    operator fun invoke(): List<ShortenedUrl> =
        repository.getRecentUrls()
}
