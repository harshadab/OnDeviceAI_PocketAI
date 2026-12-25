package com.pocketai.app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pocketai.app.domain.usecase.GetChatMessagesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import com.pocketai.app.domain.usecase.SendChatMessageUseCase
import kotlinx.coroutines.launch
import com.pocketai.app.data.ai.ModelDownloader
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

@HiltViewModel
class HomeViewModel @Inject constructor(
    getChatMessagesUseCase: GetChatMessagesUseCase,
    private val sendChatMessageUseCase: SendChatMessageUseCase,
    private val modelDownloader: ModelDownloader
) : ViewModel() {

    private val _downloadProgress = MutableStateFlow<Int?>(null)
    val downloadProgress = _downloadProgress.asStateFlow()

    private val _downloadError = MutableStateFlow<String?>(null)
    val downloadError = _downloadError.asStateFlow()

    private val _isModelReady = MutableStateFlow(false)
    val isModelReady = _isModelReady.asStateFlow()

    private val _streamingResponse = MutableStateFlow("")
    val streamingResponse = _streamingResponse.asStateFlow()

    val uiState: StateFlow<HomeUiState> =
        getChatMessagesUseCase()
            .map { messages ->
                HomeUiState(messages = messages)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = HomeUiState(isLoading = true)
            )

    fun checkModelAvailability() {
        viewModelScope.launch {
            _isModelReady.value = modelDownloader.isModelDownloaded()
        }
    }
//    fun sendMessage(content: String) {
//        if (content.isBlank()) return
//
//        viewModelScope.launch {
//            try {
//                sendChatMessageUseCase(content)
//            } catch (exception: Exception) {
//                // Error handling will be improved later.
//            }
//        }
//    }

    fun sendMessage(content: String) {
        if (content.isBlank()) return

        viewModelScope.launch {
            try {
                _streamingResponse.value = ""

                sendChatMessageUseCase(content) { chunk ->
                    android.util.Log.d("PocketAI", "ViewModel received: $chunk")
                    _streamingResponse.value += chunk
                }
               // sendChatMessageUseCase(content)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _downloadError.value =
                    exception.message ?: "Failed to generate response"
            } finally {
                _streamingResponse.value = ""
            }
        }
    }

    fun downloadModel() {
        if (_downloadProgress.value != null) return

        viewModelScope.launch {
            try {
                _downloadError.value = null
                _downloadProgress.value = 0

                modelDownloader.download { progress ->
                    _downloadProgress.value = progress
                }

                _downloadProgress.value = 100
                _isModelReady.value = true

            } catch (exception: CancellationException) {
                _downloadProgress.value = null
                throw exception

            } catch (exception: Exception) {
                _downloadProgress.value = null
                _downloadError.value =
                    exception.message ?: "Model download failed"
            }
        }
    }
}