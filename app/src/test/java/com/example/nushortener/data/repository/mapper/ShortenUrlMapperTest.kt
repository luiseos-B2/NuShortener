package com.example.nushortener.data.repository.mapper

import com.example.nushortener.data.remote.dto.ShortenUrlResponse
import com.example.nushortener.domain.repository.mapper.ShortenUrlMapper
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class ShortenUrlMapperTest {

    private lateinit var mapper: ShortenUrlMapper

    @Before
    fun setup() {
        mapper = ShortenUrlMapper()
    }

    @Test
    fun should_mapToDomainWithShortUrl_whenDtoHasLinksAndShortUrl() {
        // Given
        val dto = ShortenUrlResponse(
            alias = "xyz",
            links = ShortenUrlResponse.Links(self = "https://api/xyz", shortUrl = "https://short/xyz")
        )
        // When
        val result = mapper.toDomain(dto, "https://original.com")
        // Then
        assertEquals("xyz", result.alias)
        assertEquals("https://original.com", result.originalUrl)
        assertEquals("https://short/xyz", result.shortUrl)
    }

    @Test
    fun should_mapToDomainWithEmptyShortUrl_whenDtoLinksNull() {
        // Given
        val dto = ShortenUrlResponse(alias = "abc", links = null)
        // When
        val result = mapper.toDomain(dto, "https://example.com")
        // Then
        assertEquals("abc", result.alias)
        assertEquals("https://example.com", result.originalUrl)
        assertEquals("", result.shortUrl)
    }

    @Test
    fun should_mapToDomainWithEmptyShortUrl_whenDtoLinksShortUrlNull() {
        // Given
        val dto = ShortenUrlResponse(
            alias = "id1",
            links = ShortenUrlResponse.Links(self = null, shortUrl = null)
        )
        // When
        val result = mapper.toDomain(dto, "https://original.com")
        // Then
        assertEquals("id1", result.alias)
        assertEquals("", result.shortUrl)
    }

    @Test
    fun should_trimShortUrl_whenDtoHasBlankShortUrl() {
        // Given
        val dto = ShortenUrlResponse(
            alias = "id2",
            links = ShortenUrlResponse.Links(self = null, shortUrl = "  \t ")
        )
        // When
        val result = mapper.toDomain(dto, "https://original.com")
        // Then
        assertEquals("id2", result.alias)
        assertEquals("", result.shortUrl)
    }

    @Test
    fun should_mapToDomainWithEmptyAliasAndShortUrl_whenDtoAliasNull() {
        // Given
        val dto = ShortenUrlResponse(alias = null, links = null)
        // When
        val result = mapper.toDomain(dto, "https://example.com")
        // Then
        assertEquals("", result.alias)
        assertEquals("", result.shortUrl)
    }

    @Test
    fun should_mapToDomainWithEmptyShortUrl_whenDtoLinksHasOnlySelf() {
        // Given
        val dto = ShortenUrlResponse(
            alias = "x",
            links = ShortenUrlResponse.Links(self = "https://self", shortUrl = null)
        )
        // When
        val result = mapper.toDomain(dto, "https://input.com")
        // Then
        assertEquals("", result.shortUrl)
        assertEquals("x", result.alias)
        assertEquals("https://input.com", result.originalUrl)
    }
}
