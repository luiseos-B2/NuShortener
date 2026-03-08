package com.example.nushortener.data.remote.datasource

import com.example.nushortener.data.remote.UrlShortenerApi
import com.example.nushortener.data.remote.dto.ShortenUrlResponse
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class ShortenUrlRemoteDataSourceTest {

    private lateinit var api: UrlShortenerApi
    private lateinit var dataSource: ShortenUrlRemoteDataSource

    @Before
    fun setup() {
        api = mockk()
        dataSource = ShortenUrlRemoteDataSource(api)
    }

    @Test
    fun should_returnSuccessWithDto_whenResponseIsSuccessfulAndBodyNotNull() = runTest {
        // Given
        val url = "https://example.com"
        val responseDto = ShortenUrlResponse(alias = "abc", links = null)
        coEvery { api.shortenUrl(any()) } returns Response.success(responseDto)
        // When
        val result = dataSource.shortenUrl(url)
        // Then
        assertTrue(result.isSuccess)
        assertEquals(responseDto, result.getOrNull())
    }

    @Test
    fun should_returnFailureWithThrowable_whenResponseIsError() = runTest {
        // Given
        val errorBody = "Error".toResponseBody("text/plain".toMediaType())
        coEvery { api.shortenUrl(any()) } returns Response.error(500, errorBody)
        // When
        val result = dataSource.shortenUrl("https://example.com")
        // Then
        assertTrue(result.isFailure)
        val failure = result.exceptionOrNull()
        assertTrue(failure is Throwable)
        assertTrue(failure is IOException)
        assertTrue(failure!!.message!!.contains("500"))
    }

    @Test
    fun should_returnFailureWithThrowable_whenResponseSuccessButBodyNull() = runTest {
        // Given
        coEvery { api.shortenUrl(any()) } returns Response.success(200, null as ShortenUrlResponse?)
        // When
        val result = dataSource.shortenUrl("https://example.com")
        // Then
        assertTrue(result.isFailure)
        val failure = result.exceptionOrNull()
        assertTrue(failure is Throwable)
        assertTrue(failure is IllegalStateException)
        assertEquals("Empty response body", failure!!.message)
    }

    @Test
    fun should_returnFailureWithThrowable_whenApiThrowsIOException() = runTest {
        // Given
        val ioException = IOException("Network error")
        coEvery { api.shortenUrl(any()) } throws ioException
        // When
        val result = dataSource.shortenUrl("https://example.com")
        // Then
        assertTrue(result.isFailure)
        val failure = result.exceptionOrNull()
        assertTrue(failure is Throwable)
        assertTrue(failure is IOException)
        assertEquals(ioException, failure)
    }
}
