package com.pocketai.app.data.repository

import com.pocketai.app.data.local.dao.ChatMessageDao
import com.pocketai.app.data.local.entity.ChatMessageEntity
import com.pocketai.app.domain.model.ChatMessage
import com.pocketai.app.domain.model.MessageRole
import com.pocketai.app.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject

class ChatRepositoryImpl @Inject constructor(
    private val chatMessageDao: ChatMessageDao
) : ChatRepository {

    override fun getMessages(): Flow<List<ChatMessage>> {
        return chatMessageDao.getAllMessages().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun sendMessage(
        content: String,
        role: MessageRole
    ): ChatMessage {
        val message = ChatMessage(
            id = UUID.randomUUID().toString(),
            content = content,
            role = role,
            timestamp = System.currentTimeMillis()
        )

        chatMessageDao.insertMessage(message.toEntity())

        return message
    }

    private fun ChatMessageEntity.toDomain() = ChatMessage(
        id = id,
        content = content,
        role = MessageRole.valueOf(role),
        timestamp = timestamp
    )

    private fun ChatMessage.toEntity() = ChatMessageEntity(
        id = id,
        content = content,
        role = role.name,
        timestamp = timestamp
    )
}