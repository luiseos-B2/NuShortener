package com.example.nushortener.ui

import com.example.nushortener.domain.model.ShortenedUrl
import com.example.nushortener.domain.repository.UrlRepository
import kotlinx.coroutines.CompletableDeferred

class FakeUrlRepository : UrlRepository {

    private val storage = mutableListOf<ShortenedUrl>()

    var shouldReturnError: Boolean = false
    var failureThrowable: Throwable? = null

    var delayShortenUntil: CompletableDeferred<Unit>? = null

    fun emitUrl(url: ShortenedUrl) {
        storage.add(0, url)
    }

    fun setSuccess() {
        shouldReturnError = false
        failureThrowable = null
    }

    fun setError(throwable: Throwable) {
        shouldReturnError = true
        failureThrowable = throwable
    }

    override fun getRecentUrls(): List<ShortenedUrl> = storage.toList()

    override suspend fun shortenUrl(url: String): Result<ShortenedUrl> {
        delayShortenUntil?.await()
        if (shouldReturnError && failureThrowable != null) {
            val t = failureThrowable
            failureThrowable = null
            shouldReturnError = false
            return Result.failure(t!!)
        }
        val item = ShortenedUrl(
            alias = "fake-${storage.size}",
            originalUrl = url,
            shortUrl = "https://short/fake-${storage.size}"
        )
        storage.add(0, item)
        return Result.success(item)
    }
}
