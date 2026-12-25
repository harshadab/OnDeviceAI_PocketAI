package com.pocketai.app.di

import android.content.Context
import androidx.room.Room
import com.pocketai.app.data.local.dao.ChatMessageDao
import com.pocketai.app.data.local.database.PocketAIDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): PocketAIDatabase {
        return Room.databaseBuilder(
            context,
            PocketAIDatabase::class.java,
            "pocketai_database"
        ).build()
    }

    @Provides
    fun provideChatMessageDao(
        database: PocketAIDatabase
    ): ChatMessageDao {
        return database.chatMessageDao()
    }
}