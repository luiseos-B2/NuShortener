package com.example.nushortener.data.repository

import com.example.nushortener.data.local.UrlMemoryDataSource
import com.example.nushortener.data.remote.datasource.ShortenUrlDataSource
import com.example.nushortener.data.remote.dto.ShortenUrlResponse
import com.example.nushortener.domain.repository.mapper.ShortenUrlMapper
import com.example.nushortener.domain.model.ShortenedUrl
import com.example.nushortener.domain.repository.UrlRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UrlRepositoryImpl @Inject constructor(
    private val shortenUrlDataSource: ShortenUrlDataSource,
    private val urlMemoryDataSource: UrlMemoryDataSource,
    private val shortenUrlMapper: ShortenUrlMapper
) : UrlRepository {

    override suspend fun shortenUrl(url: String): Result<ShortenedUrl> {
        return shortenUrlDataSource.shortenUrl(url)
            .fold(
                onSuccess = { dto -> onShortenSuccess(dto, url) },
                onFailure = { Result.failure(it) }
            )
    }

    override fun getRecentUrls(): List<ShortenedUrl> =
        urlMemoryDataSource.getAll()

    private fun onShortenSuccess(dto: ShortenUrlResponse, url: String): Result<ShortenedUrl> {
        val domain = shortenUrlMapper.toDomain(dto, url)
        urlMemoryDataSource.save(domain)
        return Result.success(domain)
    }
}
