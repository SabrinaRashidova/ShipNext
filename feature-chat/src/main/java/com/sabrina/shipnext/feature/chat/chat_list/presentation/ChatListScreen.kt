package com.sabrina.shipnext.feature.chat.chat_list.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Badge
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.sabrina.shipnext.feature.chat.R
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun ChatListScreen(
    onConversationClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ChatListViewModel = hiltViewModel()
){

    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadConversations()
    }

    when{
        state.isLoading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ){
                CircularProgressIndicator()
            }
        }

        state.error != null -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = state.error ?: "Could not load conversations.",
                    color = MaterialTheme.colorScheme.error
                )
                TextButton(onClick = viewModel::loadConversations) {
                    Text("Try again")
                }
            }
        }

        state.conversations.isEmpty() -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ){
                Text("No conversations yet.")
            }
        }

        else -> {
            LazyColumn(
                modifier = modifier.fillMaxSize()
            ) {
                item {
                    Text(
                        stringResource(R.string.chat_inbox_title),
                        modifier = Modifier.padding(start = 20.dp, top = 24.dp, bottom = 12.dp),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                itemsIndexed(items = state.conversations, key = {_,inboxItem -> inboxItem.conversation.id}){index,inboxItem->
                    val conversation = inboxItem.conversation
                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier.fillMaxWidth()
                            .clickable { onConversationClick(conversation.cargoId) }
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val name = conversation.otherParticipantName?.takeIf { it.isNotBlank() }
                        Box(
                            modifier = Modifier.size(48.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer, androidx.compose.foundation.shape.CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(name?.take(1)?.uppercase() ?: "•", style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                        androidx.compose.foundation.layout.Spacer(Modifier.size(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(name ?: stringResource(R.string.chat_title), style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface)
                            Text(stringResource(R.string.chat_cargo_label, conversation.cargoId.takeLast(6)),
                                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (inboxItem.unreadCount > 0) {
                            Badge { Text(inboxItem.unreadCount.toString()) }
                        }
                    }

                    if (index < state.conversations.lastIndex){
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 16.dp)
                        )
                    }
                }
            }
        }
    }
}