package com.example.nushortener.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.nushortener.domain.model.ShortenedUrl
import com.example.nushortener.domain.usecase.GetRecentUrlsUseCase
import com.example.nushortener.domain.usecase.ShortenUrlUseCase
import com.example.nushortener.domain.usecase.ValidateUrlUseCase
import com.example.nushortener.ui.screen.HomeScreen
import com.example.nushortener.ui.theme.NuShortenerTheme
import com.example.nushortener.ui.viewmodel.HomeViewModel
import kotlinx.coroutines.CompletableDeferred
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private object TestTags {
    const val URL_INPUT_FIELD = "url_input_field"
    const val BTN_SHORTEN = "shorten_button"
    const val RECENT_TITLE = "recent_title"
    const val LOADING_INDICATOR = "loading_indicator"
    const val URL_ITEM_COPY = "url_item_copy"
    const val SHORT_URL_TEXT = "short_url_text"
    const val ORIGINAL_URL_TEXT = "original_url_text"
}

private class HomeRobot(
    private val rule: ComposeContentTestRule
) {

    fun typeUrl(url: String) {
        rule.onNodeWithTag(TestTags.URL_INPUT_FIELD).performTextInput(url)
        rule.waitForIdle()
    }

    fun clickShorten() {
        rule.onNodeWithTag(TestTags.BTN_SHORTEN).performClick()
        rule.waitForIdle()
    }

    fun assertInputAndShortenVisible() {
        rule.onNodeWithTag(TestTags.URL_INPUT_FIELD).assertExists()
        rule.onNodeWithTag(TestTags.BTN_SHORTEN).assertIsDisplayed()
    }

    fun assertRecentTitleDisplayed() {
        rule.onNodeWithTag(TestTags.RECENT_TITLE).assertIsDisplayed()
        rule.onNodeWithText("Recently shortened URLs").assertIsDisplayed()
    }

    fun assertErrorEmptyUrlInSupportingText() {
        rule.onNodeWithText("Please enter a URL").assertIsDisplayed()
    }

    fun assertErrorInvalidUrlDisplayed() {
        rule.onNodeWithText("Invalid URL").assertIsDisplayed()
    }

    fun assertErrorEmptyUrlNotDisplayed() {
        rule.onNodeWithText("Please enter a URL").assertDoesNotExist()
    }

    fun assertErrorInvalidUrlNotDisplayed() {
        rule.onNodeWithText("Invalid URL").assertDoesNotExist()
    }
    fun assertUrlItemWithUrls(shortUrl: String, originalUrl: String, timeoutMs: Long = 5_000L) {
        val shortMatcher = hasTestTag(TestTags.SHORT_URL_TEXT) and hasText(shortUrl)
        val start = System.currentTimeMillis()
        while (System.currentTimeMillis() - start < timeoutMs) {
            rule.waitForIdle()
            try {
                rule.onNode(shortMatcher, useUnmergedTree = true).assertExists()
                break
            } catch (_: AssertionError) {
                Thread.sleep(50)
            }
        }
        rule.onNode(shortMatcher, useUnmergedTree = true).assertIsDisplayed()
        rule.onNode(hasTestTag(TestTags.ORIGINAL_URL_TEXT) and hasText(originalUrl), useUnmergedTree = true).assertIsDisplayed()
    }

    fun clickCopyOnFirstItem() {
        rule.onNodeWithTag(TestTags.URL_ITEM_COPY).performClick()
        rule.waitForIdle()
    }

    fun assertSnackbarCopiedDisplayed() {
        rule.onNodeWithText("Copied to clipboard").assertIsDisplayed()
    }

    fun assertLoadingDisplayed() {
        rule.onNodeWithTag(TestTags.LOADING_INDICATOR).assertExists()
    }

    fun assertLoadingNotDisplayed() {
        rule.onNodeWithTag(TestTags.LOADING_INDICATOR).assertDoesNotExist()
    }

    fun assertGenericErrorDisplayed() {
        rule.onNodeWithText("Something went wrong, try again later.").assertIsDisplayed()
    }
}

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val robot: HomeRobot get() = HomeRobot(composeTestRule)

    private fun createViewModel(fakeRepo: FakeUrlRepository = FakeUrlRepository()): HomeViewModel =
        HomeViewModel(
            shortenUrlUseCase = ShortenUrlUseCase(fakeRepo),
            getRecentUrlsUseCase = GetRecentUrlsUseCase(fakeRepo),
            validateUrlUseCase = ValidateUrlUseCase()
        )

    private fun launchScreen(viewModel: HomeViewModel) {
        composeTestRule.setContent {
            NuShortenerTheme {
                HomeScreen(viewModel = viewModel)
            }
        }
        composeTestRule.waitForIdle()
    }

    @Test
    fun given_themeAndScreen_when_initialState_then_inputAndShortenVisibleAndRecentTitleDisplayed() {
        launchScreen(createViewModel())
        with(robot) {
            assertInputAndShortenVisible()
            assertRecentTitleDisplayed()
        }
    }

    @Test
    fun given_validUrl_when_clickShorten_then_shortenedUrlDisplayedInList() {
        val fakeRepo = FakeUrlRepository()
        launchScreen(createViewModel(fakeRepo))
        with(robot) {
            typeUrl("https://example.com")
            clickShorten()
            assertUrlItemWithUrls("https://short/fake-0", "https://example.com")
        }
    }

    @Test
    fun given_shortenedUrlInList_when_clickCopy_then_snackbarCopiedToClipboardDisplayed() {
        val fakeRepo = FakeUrlRepository()
        launchScreen(createViewModel(fakeRepo))
        with(robot) {
            typeUrl("https://example.com")
            clickShorten()
            assertUrlItemWithUrls("https://short/fake-0", "https://example.com")
            clickCopyOnFirstItem()
            assertSnackbarCopiedDisplayed()
        }
    }

    @Test
    fun given_preExistingUrls_when_screenLoads_then_listShowsShortAndOriginal() {
        val fakeRepo = FakeUrlRepository().apply {
            emitUrl(
                ShortenedUrl(
                    alias = "abc",
                    originalUrl = "https://long-url.example.com/page",
                    shortUrl = "https://short.nu/abc"
                )
            )
        }
        launchScreen(createViewModel(fakeRepo))
        robot.assertUrlItemWithUrls("https://short.nu/abc", "https://long-url.example.com/page")
    }

    @Test
    fun given_emptyInput_when_clickShorten_then_emptyUrlErrorDisplayed() {
        launchScreen(createViewModel())
        with(robot) {
            clickShorten()
            assertErrorEmptyUrlInSupportingText()
        }
    }

    @Test
    fun given_invalidUrl_when_clickShorten_then_invalidUrlErrorDisplayed() {
        launchScreen(createViewModel())
        with(robot) {
            typeUrl("not-a-valid-url")
            clickShorten()
            assertErrorInvalidUrlDisplayed()
        }
    }

    @Test
    fun given_networkError_when_shortenCompletesWithFailure_then_genericErrorSnackbarDisplayed() {
        val fakeRepo = FakeUrlRepository().apply { setError(RuntimeException("Network error")) }
        launchScreen(createViewModel(fakeRepo))
        with(robot) {
            typeUrl("https://example.com")
            clickShorten()
            assertGenericErrorDisplayed()
        }
    }

    @Test
    fun given_emptyUrlError_shown_when_userTypes_then_errorCleared() {
        launchScreen(createViewModel())
        with(robot) {
            clickShorten()
            assertErrorEmptyUrlInSupportingText()
            typeUrl("h")
            assertErrorEmptyUrlNotDisplayed()
        }
    }

    @Test
    fun given_invalidUrlError_shown_when_userTypes_then_errorCleared() {
        launchScreen(createViewModel())
        with(robot) {
            typeUrl("x")
            clickShorten()
            assertErrorInvalidUrlDisplayed()
            typeUrl("y")
            assertErrorInvalidUrlNotDisplayed()
        }
    }

    @Test
    fun given_validUrl_when_shortenInFlight_then_loadingIndicatorDisplayedThenGone() {
        val deferred = CompletableDeferred<Unit>()
        val fakeRepo = FakeUrlRepository().apply { delayShortenUntil = deferred }
        launchScreen(createViewModel(fakeRepo))
        with(robot) {
            typeUrl("https://example.com")
            clickShorten()
            assertLoadingDisplayed()
        }
        deferred.complete(Unit)
        composeTestRule.waitForIdle()
        with(robot) {
            assertLoadingNotDisplayed()
            assertUrlItemWithUrls("https://short/fake-0", "https://example.com")
        }
    }
}
