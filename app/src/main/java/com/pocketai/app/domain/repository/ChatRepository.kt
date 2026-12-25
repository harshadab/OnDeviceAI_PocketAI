package com.pocketai.app.domain.repository

import com.pocketai.app.domain.model.ChatMessage
import com.pocketai.app.domain.model.MessageRole
import kotlinx.coroutines.flow.Flow

interface ChatRepository {

    fun getMessages(): Flow<List<ChatMessage>>

    suspend fun sendMessage(
        content: String,
        role: MessageRole
    ): ChatMessage
}