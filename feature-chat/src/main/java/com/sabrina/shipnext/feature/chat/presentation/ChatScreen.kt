package com.sabrina.shipnext.feature.chat.presentation

import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.sabrina.shipnext.feature.chat.R
import com.sabrina.shipnext.feature.chat.domain.model.ChatMessage
import java.time.OffsetDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    cargoId: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onCallClick: (String) -> Unit = {},
    viewModel: ChatViewModel = hiltViewModel()
){
    val state by viewModel.state.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    val listState = rememberLazyListState()

    var selectedImageUrl by remember { mutableStateOf<String?>(null) }

    var messageToEdit by remember { mutableStateOf<ChatMessage?>(null) }
    var messageToDelete by remember { mutableStateOf<ChatMessage?>(null) }

    var editText by remember(messageToEdit?.id) {
        mutableStateOf(messageToEdit?.body.orEmpty())
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri->
            uri?.let(viewModel::sendImage)
        }
    )

    LaunchedEffect(cargoId,state.messages.isNotEmpty()) {
        if (state.messages.isNotEmpty()) {
            listState.scrollToItem(state.messages.lastIndex)
        }
    }

    DisposableEffect(lifecycleOwner,viewModel) {
        val observer = LifecycleEventObserver{_,event ->
            if (event == Lifecycle.Event.ON_RESUME){
                Log.d("ChatSync", "Chat screen resumed")
                viewModel.refreshMessages()
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(cargoId) {
        viewModel.loadChat(cargoId)
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = state.conversation?.otherParticipantName
                                ?.takeIf { it.isNotBlank() }
                                ?: stringResource(R.string.chat_title)
                        )
                        Text(
                            text = stringResource(
                                R.string.chat_cargo_label,
                                cargoId.takeLast(6)
                            ),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.chat_back)
                        )
                    }
                },
                actions = {
                    val phone = state.conversation?.otherParticipantPhone
                    if (!phone.isNullOrBlank()) {
                        IconButton(onClick = { onCallClick(phone) }) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = stringResource(R.string.chat_call)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = {
                        imagePicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = !state.isSending && state.conversation != null
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.chat_add_image)
                    )
                }

                OutlinedTextField(
                    value = state.messageInput,
                    onValueChange = viewModel::onMessageInputChange,
                    modifier = Modifier
                        .weight(1f)
                        .onPreviewKeyEvent { event ->
                            if (
                                event.key == Key.Enter &&
                                event.type == KeyEventType.KeyDown &&
                                !event.isShiftPressed
                            ) {
                                viewModel.sendMessage()
                                true
                            } else {
                                false
                            }
                        },
                    placeholder = {
                        Text(stringResource(R.string.chat_message_hint))
                    },
                    enabled = !state.isSending && state.conversation != null,
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = { viewModel.sendMessage() }
                    )
                )

                IconButton(
                    onClick = viewModel::sendMessage,
                    enabled = state.messageInput.isNotBlank() &&
                            !state.isSending &&
                            state.conversation != null
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = stringResource(R.string.chat_send)
                    )
                }
            }
        }
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
        ) {
            state.error?.let { error ->
                Text(
                    text = stringResource(
                        when (error) {
                            ChatUiError.LOAD_FAILED -> R.string.chat_load_error
                            ChatUiError.SEND_FAILED -> R.string.chat_send_error
                            ChatUiError.INVALID_IMAGE -> R.string.chat_invalid_image
                        }
                    ),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(24.dp)
                )
            } else if (state.messages.isEmpty()) {
                Text(
                    text = stringResource(R.string.chat_empty),
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(24.dp)
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = state.messages,
                        key = ChatMessage::id
                    ) { message ->
                        val isMine = message.senderId == state.currentUserId
                        val otherReadAt = state.readCursors
                            .firstOrNull { it.userId != state.currentUserId }
                            ?.lastReadAt

                        val isSeen = isMine && otherReadAt != null && runCatching {
                            OffsetDateTime.parse(otherReadAt).toInstant() >=
                                    OffsetDateTime.parse(message.createdAt).toInstant()
                        }.getOrDefault(false)

                        MessageBubble(
                            message = message,
                            isMine = message.senderId == state.currentUserId,
                            imageUrl = message.attachmentPath?.let(state.imageUrls::get),
                            imageLoadFailed = message.attachmentPath in state.failedImagePaths,
                            onImageClick = { url -> selectedImageUrl = url },
                            onEditClick = { messageToEdit = message},
                            onDeleteClick = { messageToDelete = message },
                            isSeen = isSeen
                        )
                    }
                }
            }
        }
    }

    messageToEdit?.let { message ->
        AlertDialog(
            onDismissRequest = { messageToEdit = null},
            title = { Text("Edit message")},
            text = {
                OutlinedTextField(
                    value = editText,
                    onValueChange = { editText = it },
                    maxLines = 4
                )
            },
            confirmButton = {
                TextButton(
                    enabled = editText.isNotBlank(),
                    onClick = {
                        viewModel.editMessage(message.id, editText)
                        messageToEdit = null
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { messageToEdit = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    messageToDelete?.let { message ->
        AlertDialog(
            onDismissRequest = { messageToDelete = null },
            title = { Text("Delete message?") },
            text = { Text("This message will be deleted for both participants.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteMessage(message.id,message.attachmentPath)
                        messageToDelete = null
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { messageToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    selectedImageUrl?.let { url ->
        Dialog(
            onDismissRequest = { selectedImageUrl = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .clickable { selectedImageUrl = null },
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = url,
                    contentDescription = stringResource(R.string.chat_image_description),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}