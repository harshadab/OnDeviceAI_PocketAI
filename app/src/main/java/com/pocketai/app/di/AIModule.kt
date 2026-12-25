package com.pocketai.app.di

import com.pocketai.app.data.ai.AIRepositoryImpl
import com.pocketai.app.domain.repository.AIRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AIModule {

    @Binds
    @Singleton
    abstract fun bindAIRepository(
        implementation: AIRepositoryImpl
    ): AIRepository
}