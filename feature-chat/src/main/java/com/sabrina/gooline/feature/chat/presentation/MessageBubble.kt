package com.sabrina.gooline.feature.chat.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.sabrina.gooline.feature.chat.R
import com.sabrina.gooline.feature.chat.domain.model.ChatMessage

@Composable
fun MessageBubble(
    message: ChatMessage,
    isMine: Boolean,
    imageUrl: String?,
    imageLoadFailed: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) {
            Arrangement.End
        } else {
            Arrangement.Start
        }
    ) {
        Column() {
            if (message.attachmentPath != null) {
                if (imageUrl != null) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = stringResource(R.string.chat_image_description),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                } else {
                    Text(
                        text = stringResource(
                            if (imageLoadFailed) R.string.chat_image_load_failed
                            else R.string.chat_photo_message
                        )
                    )
                }
            }

            message.body?.takeIf { it.isNotBlank() }?.let { caption ->
                Text(text = caption)
            }
        }
    }
}