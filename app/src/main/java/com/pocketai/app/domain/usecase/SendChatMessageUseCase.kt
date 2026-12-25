package com.pocketai.app.domain.usecase

import com.pocketai.app.domain.model.ChatMessage
import com.pocketai.app.domain.model.MessageRole
import com.pocketai.app.domain.repository.AIRepository
import com.pocketai.app.domain.repository.ChatRepository
import javax.inject.Inject

class SendChatMessageUseCase @Inject constructor(
    private val chatRepository: ChatRepository,
    private val aiRepository: AIRepository
) {

    suspend operator fun invoke(
        content: String,
        onResponseChunk: (String) -> Unit
    ): ChatMessage {
        require(content.isNotBlank()) {
            "Message cannot be empty"
        }

        val userMessage = chatRepository.sendMessage(
            content = content,
            role = MessageRole.USER
        )

        val response = StringBuilder()

        aiRepository.generateResponse(content).collect { chunk ->
            response.append(chunk)
            onResponseChunk(chunk)
        }

        chatRepository.sendMessage(
            content = response.toString(),
            role = MessageRole.ASSISTANT
        )

        return userMessage
    }
}