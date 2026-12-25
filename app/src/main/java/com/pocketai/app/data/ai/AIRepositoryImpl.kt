package com.pocketai.app.data.ai

import com.pocketai.app.domain.repository.AIRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import kotlinx.coroutines.flow.collect

class AIRepositoryImpl @Inject constructor(
    private val modelManager: LiteRTModelManager
) : AIRepository {

    override fun generateResponse(prompt: String): Flow<String> {
        return kotlinx.coroutines.flow.flow {
            val initStart = System.currentTimeMillis()

            modelManager.initialize()

            android.util.Log.d(
                "PocketAI",
                "Initialization took ${System.currentTimeMillis() - initStart} ms"
            )

            modelManager.generateResponseStream(prompt).collect { chunk ->
                emit(chunk)
            }
        }
//        return kotlinx.coroutines.flow.flow {
//            modelManager.initialize()
//            modelManager.generateResponseStream(prompt).collect { chunk ->
//                android.util.Log.d("PocketAI", "Repository received: $chunk")
//                emit(chunk)
//            }
//        }
    }
}