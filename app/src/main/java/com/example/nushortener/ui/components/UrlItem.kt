package com.example.nushortener.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.example.nushortener.R
import com.example.nushortener.domain.model.ShortenedUrl
import com.example.nushortener.ui.theme.Dimens

@Composable
fun UrlItem(
    item: ShortenedUrl,
    modifier: Modifier = Modifier,
    onCopy: () -> Unit = {}
) {
    val shape = RoundedCornerShape(Dimens.cornerRadiusSmall)
    val copyDescription = stringResource(R.string.action_copy_url)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .testTag("shortened_url_item"),
        shape = shape,
        elevation = CardDefaults.cardElevation(defaultElevation = Dimens.cardElevation),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onCopy)
                .padding(Dimens.spacingMedium),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.shortUrl,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("short_url_text")
                )
                Spacer(modifier = Modifier.height(Dimens.spacingXSmall))
                Text(
                    text = item.originalUrl,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("original_url_text")
                )
            }
            IconButton(
                onClick = onCopy,
                modifier = Modifier
                    .size(Dimens.iconSizeDefault)
                    .testTag("url_item_copy")
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = copyDescription
                )
            }
        }
    }
}
