package com.example.nushortener.ui

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.nushortener.domain.usecase.GetRecentUrlsUseCase
import com.example.nushortener.domain.usecase.ShortenUrlUseCase
import com.example.nushortener.domain.usecase.ValidateUrlUseCase
import com.example.nushortener.ui.screen.HomeScreen
import com.example.nushortener.ui.theme.NuShortenerTheme
import com.example.nushortener.ui.viewmodel.HomeViewModel
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeScreenRobolectricTest : BaseRobolectricComposeTest() {

    private fun createViewModel(fakeRepo: FakeUrlRepository = FakeUrlRepository()): HomeViewModel =
        HomeViewModel(
            shortenUrlUseCase = ShortenUrlUseCase(fakeRepo),
            getRecentUrlsUseCase = GetRecentUrlsUseCase(fakeRepo),
            validateUrlUseCase = ValidateUrlUseCase()
        )

    private fun launchScreen(rule: ComposeContentTestRule, viewModel: HomeViewModel) {
        rule.setContent {
            NuShortenerTheme {
                HomeScreen(viewModel = viewModel)
            }
        }
        rule.waitForIdle()
    }

    private fun ComposeContentTestRule.waitUntilShortenedUrlInList(
        shortUrl: String,
        timeoutMs: Long = 5_000L
    ) {
        val matcher = hasTestTag(HomeScreenTestTags.SHORT_URL_TEXT) and hasText(shortUrl)
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            waitForIdle()
            try {
                onNode(matcher, useUnmergedTree = true).fetchSemanticsNode()
                return
            } catch (_: Exception) { }
        }
        onNode(matcher, useUnmergedTree = true).assertExists()
    }

    private fun ComposeContentTestRule.waitUntilInputIsEmpty(timeoutMs: Long = 5_000L) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            waitForIdle()
            val nodes = onAllNodesWithTag(HomeScreenTestTags.URL_INPUT_FIELD, useUnmergedTree = true).fetchSemanticsNodes()
            val isEmpty = nodes.any { node ->
                node.config.getOrNull(SemanticsProperties.EditableText)?.text.isNullOrEmpty()
            }
            if (isEmpty) return
        }
        val nodes = onAllNodesWithTag(HomeScreenTestTags.URL_INPUT_FIELD, useUnmergedTree = true).fetchSemanticsNodes()
        val editable = nodes.firstOrNull()?.config?.getOrNull(SemanticsProperties.EditableText)?.text
        error("Timeout: url_input_field EditableText ainda não está vazio (valor='$editable')")
    }

    @Test
    fun should_DisplayInputAndShortenButton_when_ScreenLoads() {
        // Given
        val viewModel = createViewModel()

        // When
        launchScreen(composeTestRule, viewModel)
        composeTestRule.waitForIdle()

        // Then
        composeTestRule.onNodeWithTag(HomeScreenTestTags.URL_INPUT_FIELD).assertExists()
        composeTestRule.onNodeWithTag(HomeScreenTestTags.SHORTEN_BUTTON).assertExists()
        composeTestRule.onNodeWithText("Recently shortened URLs").assertExists()
    }

    @Test
    fun should_DisplayShortenedUrlInList_when_ValidUrlIsEntered() {
        // Given
        val originalUrl = "https://example.com"
        val fakeShortenedUrl = "https://short/fake-0"
        val fakeRepo = FakeUrlRepository().apply { setSuccess() }
        launchScreen(composeTestRule, createViewModel(fakeRepo))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(HomeScreenTestTags.SHORTENED_URL_LIST).assertExists()
        composeTestRule.onNodeWithTag(HomeScreenTestTags.URL_INPUT_FIELD).assertExists()

        // When
        composeTestRule.onNodeWithTag(HomeScreenTestTags.URL_INPUT_FIELD).performTextInput(originalUrl)
        composeTestRule.onNodeWithTag(HomeScreenTestTags.SHORTEN_BUTTON).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.waitUntilShortenedUrlInList(fakeShortenedUrl)

        // Then
        composeTestRule.onNodeWithTag(HomeScreenTestTags.SHORTENED_URL_LIST).assertExists()
        composeTestRule
            .onNode(hasTestTag(HomeScreenTestTags.SHORT_URL_TEXT) and hasText(fakeShortenedUrl), useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()
        composeTestRule
            .onNode(hasTestTag(HomeScreenTestTags.ORIGINAL_URL_TEXT) and hasText(originalUrl), useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()
        composeTestRule.waitUntilInputIsEmpty()
        val nodes = composeTestRule.onAllNodesWithTag(HomeScreenTestTags.URL_INPUT_FIELD, useUnmergedTree = true).fetchSemanticsNodes()
        val editableText = nodes.firstOrNull()?.config?.getOrNull(SemanticsProperties.EditableText)?.text
        assertTrue("Campo de URL deve estar vazio após sucesso (EditableText='$editableText')", editableText.isNullOrEmpty())
    }

    @Test
    fun should_DisplaySnackbarCopied_when_CopyIsClickedOnShortenedItem() {
        // Given
        val fakeRepo = FakeUrlRepository()
        launchScreen(composeTestRule, createViewModel(fakeRepo))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(HomeScreenTestTags.URL_INPUT_FIELD).performTextInput("https://example.com")
        composeTestRule.onNodeWithTag(HomeScreenTestTags.SHORTEN_BUTTON).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.waitUntilShortenedUrlInList("https://short/fake-0")

        // When
        composeTestRule.onNodeWithTag(HomeScreenTestTags.URL_ITEM_COPY, useUnmergedTree = true).performClick()
        composeTestRule.waitForIdle()

        // Then
        composeTestRule.onNodeWithText("Copied to clipboard").assertExists()
    }

    @Test
    fun should_DisplayEmptyUrlError_when_ShortenClickedWithEmptyInput() {
        // Given
        launchScreen(composeTestRule, createViewModel())
        composeTestRule.waitForIdle()

        // When
        composeTestRule.onNodeWithTag(HomeScreenTestTags.SHORTEN_BUTTON).performClick()
        composeTestRule.waitForIdle()

        // Then
        composeTestRule.onNodeWithText("Please enter a URL").assertExists()
    }

    @Test
    fun should_DisplayInvalidUrlError_when_InvalidUrlIsEntered() {
        // Given
        launchScreen(composeTestRule, createViewModel())
        composeTestRule.waitForIdle()

        // When
        composeTestRule.onNodeWithTag(HomeScreenTestTags.URL_INPUT_FIELD).performTextInput("not-a-valid-url")
        composeTestRule.onNodeWithTag(HomeScreenTestTags.SHORTEN_BUTTON).performClick()
        composeTestRule.waitForIdle()

        // Then
        composeTestRule.onNodeWithText("Invalid URL").assertExists()
    }

    @Test
    fun should_DisplayGenericErrorSnackbar_when_NetworkFails() {
        // Given
        val fakeRepo = FakeUrlRepository().apply { setError(RuntimeException("Network error")) }
        launchScreen(composeTestRule, createViewModel(fakeRepo))
        composeTestRule.waitForIdle()

        // When
        composeTestRule.onNodeWithTag(HomeScreenTestTags.URL_INPUT_FIELD).performTextInput("https://example.com")
        composeTestRule.onNodeWithTag(HomeScreenTestTags.SHORTEN_BUTTON).performClick()
        composeTestRule.waitForIdle()

        // Then
        composeTestRule.onNodeWithText("Something went wrong, try again later.").assertExists()
    }

    @Test
    fun should_ClearEmptyUrlError_when_UserTypesAfterError() {
        // Given
        launchScreen(composeTestRule, createViewModel())
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(HomeScreenTestTags.SHORTEN_BUTTON).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Please enter a URL").assertExists()

        // When
        composeTestRule.onNodeWithTag(HomeScreenTestTags.URL_INPUT_FIELD).performTextInput("h")
        composeTestRule.waitForIdle()

        // Then
        composeTestRule.onNodeWithText("Please enter a URL").assertDoesNotExist()
    }

    @Test
    fun should_ClearInvalidUrlError_when_UserTypesAfterError() {
        // Given
        launchScreen(composeTestRule, createViewModel())
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(HomeScreenTestTags.URL_INPUT_FIELD).performTextInput("x")
        composeTestRule.onNodeWithTag(HomeScreenTestTags.SHORTEN_BUTTON).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Invalid URL").assertExists()

        // When
        composeTestRule.onNodeWithTag(HomeScreenTestTags.URL_INPUT_FIELD).performTextInput("y")
        composeTestRule.waitForIdle()

        // Then
        composeTestRule.onNodeWithText("Invalid URL").assertDoesNotExist()
    }

    @Test
    fun should_DisplayLoadingThenList_when_ShortenIsInFlight() {
        // Given
        val deferred = CompletableDeferred<Unit>()
        val fakeRepo = FakeUrlRepository().apply { delayShortenUntil = deferred }
        launchScreen(composeTestRule, createViewModel(fakeRepo))
        composeTestRule.waitForIdle()

        // When
        composeTestRule.onNodeWithTag(HomeScreenTestTags.URL_INPUT_FIELD).performTextInput("https://example.com")
        composeTestRule.onNodeWithTag(HomeScreenTestTags.SHORTEN_BUTTON).performClick()
        composeTestRule.waitForIdle()

        // Then
        composeTestRule.onNodeWithTag(HomeScreenTestTags.LOADING_INDICATOR).assertExists()

        // When
        deferred.complete(Unit)
        composeTestRule.waitForIdle()
        composeTestRule.waitUntilShortenedUrlInList("https://short/fake-0")

        // Then
        composeTestRule.onNodeWithTag(HomeScreenTestTags.LOADING_INDICATOR).assertDoesNotExist()
        composeTestRule
            .onNode(hasTestTag(HomeScreenTestTags.SHORT_URL_TEXT) and hasText("https://short/fake-0"), useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()
    }
}
