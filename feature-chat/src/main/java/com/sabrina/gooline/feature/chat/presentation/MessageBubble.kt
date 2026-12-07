package com.sabrina.gooline.feature.chat.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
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
    imageLoadFailed: Boolean,
    onImageClick: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) {
            Arrangement.End
        } else {
            Arrangement.Start
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .background(
                    color = if (isMine) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    shape = RoundedCornerShape(18.dp)
                )
                .padding(8.dp)
        ) {
            if (message.attachmentPath != null) {
                if (imageUrl != null) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = stringResource(R.string.chat_image_description),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = true){
                                imageUrl.let(onImageClick)
                            }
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
                Text(
                    text = caption,
                    modifier = Modifier.padding(top = 8.dp),
                    color = if (isMine) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        Color.White
                    }
                )
            }
        }
    }
}