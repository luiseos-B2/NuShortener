package com.example.nushortener.domain.usecase

import com.example.nushortener.domain.model.ShortenedUrl
import com.example.nushortener.domain.repository.UrlRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GetRecentUrlsUseCaseTest {

    private lateinit var repository: UrlRepository
    private lateinit var useCase: GetRecentUrlsUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = GetRecentUrlsUseCase(repository)
    }

    @Test
    fun givenRepositoryReturnsEmptyList_whenInvoke_thenReturnsEmptyList() {
        // Given
        every { repository.getRecentUrls() } returns emptyList()

        // When
        val result = useCase()

        // Then
        assertTrue(result.isEmpty())
        verify(exactly = 1) { repository.getRecentUrls() }
    }

    @Test
    fun givenRepositoryReturnsList_whenInvoke_thenReturnsSameList() {
        // Given
        val list = listOf(
            ShortenedUrl("a", "https://a.com", "https://short/a"),
            ShortenedUrl("b", "https://b.com", "https://short/b")
        )
        every { repository.getRecentUrls() } returns list

        // When
        val result = useCase()

        // Then
        assertEquals(2, result.size)
        assertEquals(list[0], result[0])
        assertEquals(list[1], result[1])
        verify(exactly = 1) { repository.getRecentUrls() }
    }
}
