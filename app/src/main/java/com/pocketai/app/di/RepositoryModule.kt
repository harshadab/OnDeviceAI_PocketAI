package com.pocketai.app.di

import com.pocketai.app.data.repository.ChatRepositoryImpl
import com.pocketai.app.domain.repository.ChatRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindChatRepository(
        implementation: ChatRepositoryImpl
    ): ChatRepository
}