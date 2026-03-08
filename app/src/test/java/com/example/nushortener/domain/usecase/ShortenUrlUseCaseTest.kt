package com.example.nushortener.domain.usecase

import com.example.nushortener.domain.model.ShortenedUrl
import com.example.nushortener.domain.repository.UrlRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

class ShortenUrlUseCaseTest {

    private lateinit var repository: UrlRepository
    private lateinit var useCase: ShortenUrlUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = ShortenUrlUseCase(repository)
    }

    @Test
    fun should_returnSameResultAndCallRepositoryOnce_whenRepositorySuccess() = runTest {
        // Given
        val url = "https://example.com"
        val expected = ShortenedUrl(
            alias = "abc",
            originalUrl = url,
            shortUrl = "https://short/abc"
        )
        coEvery { repository.shortenUrl(url) } returns Result.success(expected)
        // When
        val result = useCase(url)
        // Then
        assertTrue(result.isSuccess)
        assertSame(expected, result.getOrNull())
        coVerify(exactly = 1) { repository.shortenUrl(url) }
    }

    @Test
    fun should_returnFailureWithThrowable_whenRepositoryFailure() = runTest {
        // Given
        val url = "https://example.com"
        val failure: Throwable = IOException("Network error")
        coEvery { repository.shortenUrl(url) } returns Result.failure(failure)
        // When
        val result = useCase(url)
        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is Throwable)
        assertEquals(failure, result.exceptionOrNull())
        coVerify(exactly = 1) { repository.shortenUrl(url) }
    }

    @Test
    fun should_callRepositoryWithSameUrl_whenInvokeWithDifferentUrl() = runTest {
        // Given
        val url = "https://other.org"
        coEvery { repository.shortenUrl(any()) } returns Result.success(
            ShortenedUrl("x", url, "https://s/x")
        )
        // When
        useCase(url)
        // Then
        coVerify { repository.shortenUrl(url) }
    }
}
