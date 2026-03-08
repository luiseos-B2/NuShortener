package com.example.nushortener.core.data.network

import com.example.nushortener.data.utils.safeCall
import com.google.gson.JsonParseException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.net.UnknownHostException

class SafeCallTest {

    @Test
    fun should_returnFailureWithIOException_when_blockThrowsIOException() = runTest {
        // Given
        val throwable = IOException("connection refused")
        val block: suspend () -> String = { throw throwable }
        // When
        val result = safeCall(block)
        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IOException)
        assertEquals(throwable, result.exceptionOrNull())
    }

    @Test
    fun should_returnFailureWithUnknownHostException_when_blockThrowsUnknownHostException() = runTest {
        // Given
        val throwable = UnknownHostException("host")
        val block: suspend () -> String = { throw throwable }
        // When
        val result = safeCall(block)
        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is UnknownHostException)
        assertEquals(throwable, result.exceptionOrNull())
    }

    @Test
    fun should_returnFailureWithJsonParseException_when_blockThrowsJsonParseException() = runTest {
        // Given
        val throwable = JsonParseException("bad json")
        val block: suspend () -> String = { throw throwable }
        // When
        val result = safeCall(block)
        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is JsonParseException)
        assertEquals(throwable, result.exceptionOrNull())
    }

    @Test
    fun should_returnSuccessWithValue_when_blockReturnsNormally() = runTest {
        // Given
        val expected = "ok"
        val block: suspend () -> String = { expected }
        // When
        val result = safeCall(block)
        // Then
        assertTrue(result.isSuccess)
        assertEquals(expected, result.getOrNull())
    }

    @Test
    fun should_returnFailureWithIllegalStateException_when_blockThrowsIllegalStateException() = runTest {
        // Given
        val throwable = IllegalStateException("unexpected")
        val block: suspend () -> String = { throw throwable }
        // When
        val result = safeCall(block)
        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is Throwable)
        assertTrue(result.exceptionOrNull() is IllegalStateException)
        assertEquals(throwable, result.exceptionOrNull())
    }
}
