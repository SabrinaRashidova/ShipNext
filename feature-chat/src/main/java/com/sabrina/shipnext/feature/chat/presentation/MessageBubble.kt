package com.sabrina.shipnext.feature.chat.presentation

import com.sabrina.shipnext.core.theme.TextPrimary

import android.util.Log
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.sabrina.shipnext.feature.chat.R
import com.sabrina.shipnext.feature.chat.domain.model.ChatMessage
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MessageBubble(
    message: ChatMessage,
    isMine: Boolean,
    imageUrl: String?,
    imageLoadFailed: Boolean,
    onImageClick: (String) -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    isSeen: Boolean = false
) {
    var menuExpanded by remember(message.id) { mutableStateOf(false) }

    val canEditMessage =
        isMine &&
        !message.isDeleted &&
        message.attachmentPath == null &&
        !message.body.isNullOrBlank()

    val canDeleteMessage = isMine && !message.isDeleted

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
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = if (isMine) 4.dp else 20.dp, bottomStart = if (isMine) 20.dp else 4.dp)
                )
                .combinedClickable(
                    enabled = canEditMessage ||  canDeleteMessage,
                    onClick = {},
                    onLongClick = { menuExpanded = true }
                )
                .padding(12.dp)
        ) {
            if (message.isDeleted){
                Text(
                    text = "This message was deleted",
                    color = if (isMine) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        TextPrimary
                    }
                )
            }else{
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
                                    onImageClick(imageUrl)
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
                            TextPrimary
                        }
                    )
                }
            }

            Text(
                text = formatMessageTime(message.createdAt),
                modifier = Modifier.align(Alignment.End),
                style = MaterialTheme.typography.labelSmall,
                color = if (isMine) {
                    MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )

            if (isMine) {
                Text(
                    text = if (isSeen) "Seen" else "Unseen",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),
                    modifier = Modifier.align(Alignment.End)
                )
            }

            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false}
            ) {
                if (canEditMessage){
                    DropdownMenuItem(
                        text = { Text("Edit") },
                        onClick = {
                            menuExpanded = false
                            onEditClick()
                        }
                    )
                }
                if (canDeleteMessage){
                    DropdownMenuItem(
                        text = { Text("Delete") },
                        onClick = {
                            menuExpanded = false
                            onDeleteClick()
                        }
                    )
                }
            }
        }
    }
}

private fun formatMessageTime(createdAt: String): String = runCatching {
    val instant = OffsetDateTime.parse(createdAt).toInstant()
    DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
        .withLocale(Locale.getDefault())
        .withZone(ZoneId.systemDefault())
        .format(instant)
}.onFailure { error->
    Log.e("ChatTime", "Could not parse createdAt: $createdAt", error)
}
    .getOrDefault("")