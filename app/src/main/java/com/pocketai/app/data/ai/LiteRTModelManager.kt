
package com.pocketai.app.data.ai

import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Conversation
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Contents
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LiteRTModelManager @Inject constructor(
    private val modelDownloader: ModelDownloader
) {
    private val mutex = Mutex()

    private var engine: Engine? = null
    private var conversation: Conversation? = null

    suspend fun initialize() = mutex.withLock {
        if (engine?.isInitialized() == true) return@withLock

        val modelFile = modelDownloader.getModelFile()

        require(modelFile.exists()) {
            "AI model has not been downloaded."
        }

        withContext(Dispatchers.IO) {
            val newEngine = Engine(
                EngineConfig(
                    modelPath = modelFile.absolutePath,
                    backend = Backend.CPU()
                )
            )

            try {
                newEngine.initialize()

                val newConversation = newEngine.createConversation(
                    ConversationConfig(
                        systemInstruction = Contents.of(
                            "You are PocketAI, a helpful and friendly assistant."
                        )
                    )
                )

                engine = newEngine
                conversation = newConversation
            } catch (exception: Exception) {
                newEngine.close()
                throw exception
            }
        }
    }

    suspend fun generateResponse(prompt: String): String =
        mutex.withLock {
            withContext(Dispatchers.IO) {
                val activeConversation = requireNotNull(conversation) {
                    "AI model is not initialized."
                }

                buildString {
                    activeConversation
                        .sendMessageAsync(prompt)
                        .collect { message ->
                            append(message)
                        }
                }
            }
        }

    fun generateResponseStream(prompt: String): Flow<String> = flow {
        mutex.withLock {
            val activeConversation = requireNotNull(conversation) {
                "AI model is not initialized."
            }

            activeConversation
                .sendMessageAsync(prompt)
                .collect { message ->
                    val text = message.contents.toString()
                    if (text.isNotEmpty()) {
                        emit(text)
                    }
                }
        }
    }

    suspend fun close() = mutex.withLock {
        withContext(Dispatchers.IO) {
            conversation?.close()
            conversation = null

            engine?.close()
            engine = null
        }
    }
}
