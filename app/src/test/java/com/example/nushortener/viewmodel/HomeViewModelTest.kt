package com.example.nushortener.viewmodel

import app.cash.turbine.test
import com.example.nushortener.domain.model.ShortenedUrl
import com.example.nushortener.domain.usecase.GetRecentUrlsUseCase
import com.example.nushortener.domain.usecase.ShortenUrlUseCase
import com.example.nushortener.domain.model.ValidationResult
import com.example.nushortener.domain.usecase.ValidateUrlUseCase
import com.example.nushortener.ui.state.InputValidationError
import com.example.nushortener.ui.viewmodel.HomeUiEvent
import com.example.nushortener.ui.viewmodel.HomeViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.coVerify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var shortenUrlUseCase: ShortenUrlUseCase
    private lateinit var getRecentUrlsUseCase: GetRecentUrlsUseCase
    private lateinit var validateUrlUseCase: ValidateUrlUseCase
    private lateinit var viewModel: HomeViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        shortenUrlUseCase = mockk(relaxed = true)
        getRecentUrlsUseCase = mockk(relaxed = true)
        validateUrlUseCase = mockk(relaxed = true)
        every { getRecentUrlsUseCase() } returns emptyList()
        every { validateUrlUseCase(any()) } returns ValidationResult.Valid("https://example.com")
        every { validateUrlUseCase("   ") } returns ValidationResult.EmptyUrl
        viewModel = HomeViewModel(shortenUrlUseCase, getRecentUrlsUseCase, validateUrlUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun givenInitialState_whenObservingState_thenReflectsEmptyInputNoErrorAndHistoryFromUseCase() {
        // Given
        val state = viewModel.state.value

        // Then
        assertEquals("", state.inputText)
        assertNull(state.inputError)
        assertFalse(state.showError)
        assertFalse(state.isLoading)
        assertFalse(state.showCopySuccessSnackBar)
        assertTrue(state.historyList.isEmpty())
    }

    @Test
    fun givenUserTypesUrl_whenOnUrlChanged_thenInputTextUpdatesAndErrorCleared() {
        // Given
        val url = "https://example.com"

        // When
        viewModel.onEvent(HomeUiEvent.OnUrlChanged(url))

        // Then
        var state = viewModel.state.value
        assertEquals(url, state.inputText)
        assertNull(state.inputError)

        // When
        viewModel.onEvent(HomeUiEvent.OnUrlChanged("x"))

        // Then
        state = viewModel.state.value
        assertEquals("x", state.inputText)
    }

    @Test
    fun givenEmptyUrl_whenOnShortenClicked_thenShowsEmptyUrlErrorAndDoesNotCallShortenUseCase() = runTest {
        // Given: UseCase retorna EmptyUrl para input em branco (validação encapsulada no UseCase)
        viewModel.onEvent(HomeUiEvent.OnUrlChanged("   "))

        // When
        viewModel.onEvent(HomeUiEvent.OnShortenClicked)

        // Then
        val state = viewModel.state.value
        assertEquals(InputValidationError.EmptyUrl, state.inputError)
        coVerify(exactly = 0) { shortenUrlUseCase(any()) }
    }

    @Test
    fun givenInvalidUrl_whenOnShortenClicked_thenShowsInvalidUrlErrorAndDoesNotCallShortenUseCase() = runTest {
        // Given: UseCase retorna InvalidUrl para URL malformada
        every { validateUrlUseCase(any()) } returns ValidationResult.InvalidUrl
        viewModel.onEvent(HomeUiEvent.OnUrlChanged("not-a-valid-url"))

        // When
        viewModel.onEvent(HomeUiEvent.OnShortenClicked)

        // Then
        val state = viewModel.state.value
        assertEquals(InputValidationError.InvalidUrl, state.inputError)
        coVerify(exactly = 0) { shortenUrlUseCase(any()) }
    }

    @Test
    fun givenUrlWithoutScheme_whenOnShortenClicked_thenCallsShortenWithFormattedUrl() = runTest {
        // When
        every { validateUrlUseCase("google.com") } returns ValidationResult.Valid("https://google.com")
        coEvery { shortenUrlUseCase("https://google.com") } returns Result.success(
            ShortenedUrl(alias = "x", originalUrl = "https://google.com", shortUrl = "https://short/x")
        )
        every { getRecentUrlsUseCase() } returns emptyList()
        viewModel.onEvent(HomeUiEvent.OnUrlChanged("google.com"))
        viewModel.onEvent(HomeUiEvent.OnShortenClicked)
        advanceUntilIdle()
        coVerify(exactly = 1) { shortenUrlUseCase("https://google.com") }
    }

    @Test
    fun givenValidUrl_whenOnShortenClickedAndSuccess_thenLoadingActivatedThenDeactivatedAndHistoryUpdated() = runTest {
        // Given
        val shortened = ShortenedUrl(
            alias = "abc",
            originalUrl = "https://example.com",
            shortUrl = "https://short/abc"
        )
        coEvery { shortenUrlUseCase("https://example.com") } returns Result.success(shortened)
        every { getRecentUrlsUseCase() } returns listOf(shortened)
        viewModel.onEvent(HomeUiEvent.OnUrlChanged("https://example.com"))

        // When
        viewModel.state.test {
            awaitItem()
            viewModel.onEvent(HomeUiEvent.OnShortenClicked)
            this@runTest.advanceUntilIdle()
            val loadingState = awaitItem()
            val finalState = awaitItem()
            cancel()
            // Then
            assertTrue("loading deve ser ativado", loadingState.isLoading)
            assertFalse("loading deve ser desativado ao terminar", finalState.isLoading)
            assertTrue(finalState.historyList.isNotEmpty())
            assertEquals(shortened.shortUrl, finalState.historyList.first().shortUrl)
            assertEquals("", finalState.inputText)
            assertNull(finalState.inputError)
            assertFalse(finalState.showError)
        }
    }

    @Test
    fun givenValidUrl_whenShortenUseCaseFailsWithNetworkOrApiError_thenShowErrorTrueAndNoValidationError() = runTest {
        // Given: falha vem do repositório (rede/API), não da validação
        coEvery { shortenUrlUseCase(any()) } returns Result.failure(RuntimeException("Network error"))
        viewModel.onEvent(HomeUiEvent.OnUrlChanged("https://example.com"))

        // When
        viewModel.state.test {
            awaitItem()
            viewModel.onEvent(HomeUiEvent.OnShortenClicked)
            this@runTest.advanceUntilIdle()
            val loadingState = awaitItem()
            val finalState = awaitItem()
            cancel()
            // Then: erro de execução (showError), não erro de validação (inputError)
            assertTrue(loadingState.isLoading)
            assertFalse(finalState.isLoading)
            assertTrue("deve mostrar mensagem genérica de erro (ex.: rede)", finalState.showError)
            assertNull("erro de rede não deve ser tratado como validação", finalState.inputError)
            assertTrue(finalState.hasError)
        }
    }

    @Test
    fun givenUserClicksCopy_whenOnCopySuccess_thenShowCopySuccessSnackbarTrue() {
        viewModel.onEvent(HomeUiEvent.OnCopySuccess)
        assertTrue(viewModel.state.value.showCopySuccessSnackBar)
    }

    @Test
    fun givenShowCopySuccessSnackbarTrue_whenOnSnackbarConsumed_thenShowCopySuccessSnackbarFalse() {
        viewModel.onEvent(HomeUiEvent.OnCopySuccess)
        assertTrue(viewModel.state.value.showCopySuccessSnackBar)
        viewModel.onEvent(HomeUiEvent.OnSnackBarConsumed)
        assertFalse(viewModel.state.value.showCopySuccessSnackBar)
    }
}
