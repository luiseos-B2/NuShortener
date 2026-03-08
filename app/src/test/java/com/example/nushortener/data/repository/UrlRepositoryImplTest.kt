package com.example.nushortener.data.repository

import com.example.nushortener.data.local.UrlMemoryDataSource
import com.example.nushortener.data.remote.dto.ShortenUrlResponse
import com.example.nushortener.data.remote.datasource.ShortenUrlDataSource
import com.example.nushortener.domain.repository.mapper.ShortenUrlMapper
import com.example.nushortener.domain.model.ShortenedUrl
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

class UrlRepositoryImplTest {

    private lateinit var shortenUrlDataSource: ShortenUrlDataSource
    private lateinit var urlMemoryDataSource: UrlMemoryDataSource
    private lateinit var mapper: ShortenUrlMapper
    private lateinit var repository: UrlRepositoryImpl

    @Before
    fun setup() {
        shortenUrlDataSource = mockk()
        urlMemoryDataSource = mockk(relaxed = true)
        mapper = mockk()
        repository = UrlRepositoryImpl(shortenUrlDataSource, urlMemoryDataSource, mapper)
    }

    @Test
    fun should_returnMappedDomainAndAddToRecentUrls_whenShortenUrlSucceeds() = runTest {
        // Given
        val url = "https://example.com"
        val dto = ShortenUrlResponse(alias = "abc", links = null)
        val domain = ShortenedUrl(
            alias = "abc",
            originalUrl = url,
            shortUrl = "https://url-shortener-server.onrender.com/api/alias/abc"
        )
        coEvery { shortenUrlDataSource.shortenUrl(url) } returns Result.success(dto)
        every { mapper.toDomain(dto, url) } returns domain
        every { urlMemoryDataSource.getAll() } returns listOf(domain)
        // When
        val result = repository.shortenUrl(url)
        val recent = repository.getRecentUrls()
        // Then
        assertTrue(result.isSuccess)
        assertEquals(domain, result.getOrNull())
        assertEquals(domain, recent.single())
        verify(exactly = 1) { mapper.toDomain(dto, url) }
        verify(exactly = 1) { urlMemoryDataSource.save(domain) }
    }

    @Test
    fun should_returnDomainWithEmptyShortUrl_whenDtoHasNullShortUrlAndRealMapperUsed() = runTest {
        // Given
        val url = "https://example.com"
        val dto = ShortenUrlResponse(alias = "xyz", links = ShortenUrlResponse.Links(self = null, shortUrl = null))
        val repoWithRealMapper = UrlRepositoryImpl(shortenUrlDataSource, urlMemoryDataSource, ShortenUrlMapper())
        coEvery { shortenUrlDataSource.shortenUrl(url) } returns Result.success(dto)
        every { urlMemoryDataSource.getAll() } returns emptyList()
        // When
        val result = repoWithRealMapper.shortenUrl(url)
        // Then
        assertTrue(result.isSuccess)
        val domain = result.getOrNull()!!
        assertEquals("", domain.shortUrl)
        assertEquals("xyz", domain.alias)
        assertEquals(url, domain.originalUrl)
    }

    @Test
    fun should_returnFailureWithSameThrowable_whenDataSourceFails() = runTest {
        // Given
        val url = "https://example.com"
        coEvery { shortenUrlDataSource.shortenUrl(url) } returns Result.failure(IOException("Network error"))
        every { urlMemoryDataSource.getAll() } returns emptyList()
        // When
        val result = repository.shortenUrl(url)
        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IOException)
        verify(exactly = 0) { urlMemoryDataSource.save(any()) }
    }

    @Test
    fun should_returnEmptyList_whenNoShortenCallsYet() {
        // Given
        every { urlMemoryDataSource.getAll() } returns emptyList()
        // When
        val result = repository.getRecentUrls()
        // Then
        assertTrue(result.isEmpty())
    }

    @Test
    fun should_returnBothUrlsInReverseOrder_whenTwoSuccessfulShortens() = runTest {
        // Given
        val url1 = "https://first.com"
        val url2 = "https://second.com"
        val dto1 = ShortenUrlResponse(alias = "a1", links = null)
        val dto2 = ShortenUrlResponse(alias = "a2", links = null)
        val domain1 = ShortenedUrl("a1", url1, "https://base/a1")
        val domain2 = ShortenedUrl("a2", url2, "https://base/a2")
        coEvery { shortenUrlDataSource.shortenUrl(url1) } returns Result.success(dto1)
        coEvery { shortenUrlDataSource.shortenUrl(url2) } returns Result.success(dto2)
        every { mapper.toDomain(dto1, url1) } returns domain1
        every { mapper.toDomain(dto2, url2) } returns domain2
        every { urlMemoryDataSource.getAll() } returns listOf(domain2, domain1)
        repository.shortenUrl(url1)
        repository.shortenUrl(url2)
        // When
        val recent = repository.getRecentUrls()
        // Then
        assertEquals(2, recent.size)
        assertSame(domain2, recent[0])
        assertSame(domain1, recent[1])
    }
}
