package com.example.nushortener.domain.usecase

import com.example.nushortener.domain.model.ValidationResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ValidateUrlUseCaseTest {

    private lateinit var useCase: ValidateUrlUseCase

    @Before
    fun setup() {
        useCase = ValidateUrlUseCase()
    }

    @Test
    fun should_returnValidWithHttpsPrefix_when_inputIsDomainWithoutScheme() {
        // Given
        val input = "google.com"
        // When
        val result = useCase(input)
        // Then
        assertTrue(result is ValidationResult.Valid)
        assertEquals("https://google.com", (result as ValidationResult.Valid).formattedUrl)
    }

    @Test
    fun should_returnValidWithoutChangingProtocol_when_inputHasHttpScheme() {
        // Given
        val input = "http://site.com"
        // When
        val result = useCase(input)
        // Then
        assertTrue(result is ValidationResult.Valid)
        assertEquals("http://site.com", (result as ValidationResult.Valid).formattedUrl)
    }

    @Test
    fun should_returnValidWithHttpsPrefix_when_inputIsWwwDomainWithoutScheme() {
        // Given
        val input = "www.test.com"
        // When
        val result = useCase(input)
        // Then
        assertTrue(result is ValidationResult.Valid)
        assertEquals("https://www.test.com", (result as ValidationResult.Valid).formattedUrl)
    }

    @Test
    fun should_returnInvalidUrl_when_inputIsMalformedText() {
        // Given
        val input = "texto_invalido"
        // When
        val result = useCase(input)
        // Then
        assertTrue(result is ValidationResult.InvalidUrl)
    }

    @Test
    fun should_returnValidWithSameUrl_when_inputIsValidHttpsUrl() {
        // Given
        val input = "https://example.com"
        // When
        val result = useCase(input)
        // Then
        assertTrue(result is ValidationResult.Valid)
        assertEquals("https://example.com", (result as ValidationResult.Valid).formattedUrl)
    }

    @Test
    fun should_returnValidWithPath_when_inputIsValidHttpUrlWithPath() {
        // Given
        val input = "http://sub.domain.org/path/to/page"
        // When
        val result = useCase(input)
        // Then
        assertTrue(result is ValidationResult.Valid)
        assertEquals("http://sub.domain.org/path/to/page", (result as ValidationResult.Valid).formattedUrl)
    }

    @Test
    fun should_returnInvalidUrl_when_inputIsNotAValidUrl() {
        // Given
        val input = "not-a-valid-url"
        // When
        val result = useCase(input)
        // Then
        assertTrue(result is ValidationResult.InvalidUrl)
    }

    @Test
    fun should_returnEmptyUrl_when_inputIsBlank() {
        // Given
        val input = "   "
        // When
        val result = useCase(input)
        // Then
        assertTrue(result is ValidationResult.EmptyUrl)
    }

    @Test
    fun should_returnEmptyUrl_when_inputIsEmpty() {
        // Given
        val input = ""
        // When
        val result = useCase(input)
        // Then
        assertTrue(result is ValidationResult.EmptyUrl)
    }

    @Test
    fun should_returnValidWithHttpsPrefix_when_inputIsDomainOnly() {
        // Given
        val input = "example.com"
        // When
        val result = useCase(input)
        // Then
        assertTrue(result is ValidationResult.Valid)
        assertEquals("https://example.com", (result as ValidationResult.Valid).formattedUrl)
    }
}
