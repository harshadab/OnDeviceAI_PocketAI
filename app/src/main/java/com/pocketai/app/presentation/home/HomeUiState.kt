package com.pocketai.app.presentation.home

import com.pocketai.app.domain.model.ChatMessage

data class HomeUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)