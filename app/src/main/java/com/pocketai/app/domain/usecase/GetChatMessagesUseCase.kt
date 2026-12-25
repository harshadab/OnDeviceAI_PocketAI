package com.pocketai.app.domain.usecase

import com.pocketai.app.domain.model.ChatMessage
import com.pocketai.app.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetChatMessagesUseCase @Inject constructor(
    private val chatRepository: ChatRepository
) {
    operator fun invoke(): Flow<List<ChatMessage>> {
        return chatRepository.getMessages()
    }
}