package com.pocketai.app.presentation.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketai.app.domain.model.MessageRole
import com.pocketai.app.presentation.chat.components.UserMessageBubble
import com.pocketai.app.presentation.chat.components.AssistantMessageBubble
import com.pocketai.app.ui.theme.PocketTextSecondary
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import com.pocketai.app.ui.theme.PocketBackground
import androidx.compose.material3.OutlinedTextFieldDefaults
import com.pocketai.app.ui.theme.PocketPrimary
import com.pocketai.app.ui.theme.PocketTextPrimary

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isModelReady by viewModel.isModelReady.collectAsStateWithLifecycle()
    val downloadProgress by viewModel.downloadProgress.collectAsStateWithLifecycle()
    val downloadError by viewModel.downloadError.collectAsStateWithLifecycle()
    val streamingResponse by viewModel.streamingResponse.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    var message by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.checkModelAvailability()
    }

    if (!isModelReady) {
        ModelDownloadScreen(
            progress = downloadProgress,
            error = downloadError,
            onDownloadClick = { viewModel.downloadModel() }
        )
        return
    }

    LaunchedEffect(uiState.messages.size, streamingResponse) {
        val lastIndex = uiState.messages.size +
                if (streamingResponse.isNotEmpty()) 0 else -1

        if (lastIndex >= 0) {
            listState.animateScrollToItem(lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .background(PocketBackground)
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "PocketAI",
            color = PocketTextPrimary,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (uiState.isLoading) {
            CircularProgressIndicator()
        } else if (uiState.messages.isEmpty()) {
            Text(
                text = "How can I help you today?",
                color = PocketTextSecondary
            )
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(uiState.messages, key = { it.id }) { chatMessage ->
                    when (chatMessage.role) {
                        MessageRole.USER -> {
                            UserMessageBubble(chatMessage.content)
                        }

                        MessageRole.ASSISTANT -> {
                            AssistantMessageBubble(chatMessage.content)
                        }
                    }
                }

                if (streamingResponse.isNotEmpty()) {
                    item {
                        AssistantMessageBubble(streamingResponse)
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PocketPrimary,
                    unfocusedBorderColor = PocketTextSecondary,
                    focusedTextColor = PocketTextPrimary,
                    unfocusedTextColor = PocketTextPrimary,
                    focusedPlaceholderColor = PocketTextSecondary,
                    unfocusedPlaceholderColor = PocketTextSecondary
                ),
                placeholder = { Text("Ask PocketAI...") },
                maxLines = 4
            )

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = {
                    viewModel.sendMessage(message)
                    message = ""
                },
                enabled = message.isNotBlank()
            ) {
                Text("Send")
            }
        }
    }
}