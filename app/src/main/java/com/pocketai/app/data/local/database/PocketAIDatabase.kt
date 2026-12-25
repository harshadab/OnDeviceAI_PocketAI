package com.pocketai.app.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.pocketai.app.data.local.dao.ChatMessageDao
import com.pocketai.app.data.local.entity.ChatMessageEntity

@Database(
    entities = [ChatMessageEntity::class],
    version = 1,
    exportSchema = false
)
abstract class PocketAIDatabase : RoomDatabase() {

    abstract fun chatMessageDao(): ChatMessageDao
}