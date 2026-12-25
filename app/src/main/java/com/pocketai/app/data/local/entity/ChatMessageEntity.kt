package com.pocketai.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(

    @PrimaryKey
    val id: String,

    val content: String,

    val role: String,

    val timestamp: Long
)