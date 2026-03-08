package com.example.nushortener.data.local

import com.example.nushortener.domain.model.ShortenedUrl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class UrlMemoryDataSourceImplTest {

    private lateinit var dataSource: UrlMemoryDataSourceImpl

    @Before
    fun setup() {
        dataSource = UrlMemoryDataSourceImpl(maxSize = 3)
    }

    @Test
    fun should_returnEmptyList_whenNoUrlsSaved() {
        // When
        val result = dataSource.getAll()
        // Then
        assertTrue(result.isEmpty())
    }

    @Test
    fun should_returnSavedUrl_whenOneUrlIsSaved() {
        // Given
        val url = ShortenedUrl(alias = "a1", originalUrl = "https://a.com", shortUrl = "https://s/a1")
        // When
        dataSource.save(url)
        val result = dataSource.getAll()
        // Then
        assertEquals(1, result.size)
        assertEquals(url, result[0])
    }

    @Test
    fun should_returnUrlsInReverseOrder_whenMultipleUrlsSaved() {
        // Given
        val url1 = ShortenedUrl("a1", "https://first.com", "https://s/a1")
        val url2 = ShortenedUrl("a2", "https://second.com", "https://s/a2")
        dataSource.save(url1)
        dataSource.save(url2)
        // When
        val result = dataSource.getAll()
        // Then
        assertEquals(2, result.size)
        assertEquals(url2, result[0])
        assertEquals(url1, result[1])
    }

    @Test
    fun should_evictOldestEntry_whenMaxSizeExceeded() {
        // Given
        val url1 = ShortenedUrl("a1", "https://one.com", "https://s/a1")
        val url2 = ShortenedUrl("a2", "https://two.com", "https://s/a2")
        val url3 = ShortenedUrl("a3", "https://three.com", "https://s/a3")
        val url4 = ShortenedUrl("a4", "https://four.com", "https://s/a4")
        dataSource.save(url1)
        dataSource.save(url2)
        dataSource.save(url3)
        // When
        dataSource.save(url4)
        val result = dataSource.getAll()
        // Then
        assertEquals(3, result.size)
        assertTrue(result.any { it.alias == "a4" })
        assertTrue(result.any { it.alias == "a3" })
        assertTrue(result.any { it.alias == "a2" })
        assertTrue(result.none { it.alias == "a1" })
    }

    @Test
    fun should_returnEmptyList_whenClearCalled() {
        // Given
        dataSource.save(ShortenedUrl("x", "https://x.com", "https://s/x"))
        // When
        dataSource.clear()
        val result = dataSource.getAll()
        // Then
        assertTrue(result.isEmpty())
    }

    @Test
    fun should_overwriteExisting_whenSameAliasSavedAgain() {
        // Given
        val first = ShortenedUrl("same", "https://first.com", "https://s/same")
        val second = ShortenedUrl("same", "https://second.com", "https://s/same2")
        dataSource.save(first)
        // When
        dataSource.save(second)
        val result = dataSource.getAll()
        // Then
        assertEquals(1, result.size)
        assertEquals("https://second.com", result[0].originalUrl)
    }
}
