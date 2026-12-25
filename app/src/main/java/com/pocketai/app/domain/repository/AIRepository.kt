package com.pocketai.app.domain.repository

import kotlinx.coroutines.flow.Flow

interface AIRepository {

    fun generateResponse(prompt: String): Flow<String>

}