package com.example.nushortener.ui.screen

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.example.nushortener.R
import com.example.nushortener.ui.components.NuTextField
import com.example.nushortener.ui.components.UrlItem
import com.example.nushortener.ui.mapper.toMessageResId
import com.example.nushortener.ui.state.HomeUiState
import com.example.nushortener.ui.theme.Dimens
import com.example.nushortener.ui.viewmodel.HomeUiEvent
import com.example.nushortener.ui.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    val errorMessage = state.inputError?.let { stringResource(it.toMessageResId()) }
        ?: if (state.hasError) stringResource(R.string.error_something_went_wrong) else null


    HomeScreenContent(
        state = state,
        errorMessage = errorMessage,
        onEvent = viewModel::onEvent,
        modifier = modifier
    )
}

@Composable
fun HomeScreenContent(
    state: HomeUiState,
    errorMessage: String?,
    onEvent: (HomeUiEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val snackBarHostState = remember { SnackbarHostState() }
    val clipboardManager = remember { context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager }
    val copiedMessage = stringResource(R.string.msg_copied_to_clipboard)

    LaunchedEffect(state.showCopySuccessSnackBar) {
        if (state.showCopySuccessSnackBar) {
            snackBarHostState.showSnackbar(copiedMessage)
            onEvent(HomeUiEvent.OnSnackBarConsumed)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackBarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(
                    horizontal = Dimens.spacingLarge,
                    vertical = Dimens.spacingXLarge
                )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSmall)
            ) {
                NuTextField(
                    value = state.inputText,
                    onValueChange = { onEvent(HomeUiEvent.OnUrlChanged(it)) },
                    modifier = Modifier.weight(1f),
                    isError = state.hasError,
                    errorMessage = errorMessage,
                    singleLine = true,
                    onImeAction = { onEvent(HomeUiEvent.OnShortenClicked) },
                    testTag = "url_input_field"
                ) {
                    Text(stringResource(R.string.url_input_placeholder))
                }
                Box(
                    modifier = Modifier.height(Dimens.inputFieldMinHeight),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        onClick = { onEvent(HomeUiEvent.OnShortenClicked) },
                        modifier = Modifier
                            .size(Dimens.iconSizeDefault)
                            .testTag("shorten_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = stringResource(R.string.action_shorten)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(Dimens.spacingLarge))

            Text(
                text = stringResource(R.string.recently_shortened_urls),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.testTag("recent_title")
            )

            Spacer(modifier = Modifier.height(Dimens.spacingMedium))

            if (state.isLoading) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Dimens.spacingXLarge)
                        .testTag("loading_indicator"),
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(Dimens.progressIndicatorSize)
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("shortened_url_list"),
                verticalArrangement = Arrangement.spacedBy(Dimens.spacingSmall)
            ) {
                items(
                    items = state.historyList,
                    key = { it.alias }
                ) { item ->
                    UrlItem(
                        item = item,
                        onCopy = {
                            clipboardManager.setPrimaryClip(ClipData.newPlainText(null, item.shortUrl))
                            onEvent(HomeUiEvent.OnCopySuccess)
                        }
                    )
                }
            }
        }
    }
}
