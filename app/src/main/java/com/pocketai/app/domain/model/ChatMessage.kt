package com.pocketai.app.domain.model

data class ChatMessage(
    val id: String,
    val content: String,
    val role: MessageRole,
    val timestamp: Long
)

enum class MessageRole {
    USER,
    ASSISTANT
}