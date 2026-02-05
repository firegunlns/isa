package com.industry.assistant.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.industry.assistant.data.api.RetrofitClient
import com.industry.assistant.data.database.ChatDatabase
import com.industry.assistant.data.database.ChatMessageEntity
import com.industry.assistant.data.model.ChatMessage
import com.industry.assistant.data.model.INDUSTRY_TEMPLATES
import com.industry.assistant.data.preferences.SettingsRepository
import com.industry.assistant.service.VoiceService
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val currentIndustry: String = "general"
)

class ChatViewModel(
    private val database: ChatDatabase,
    private val settingsRepository: SettingsRepository,
    private val voiceService: VoiceService
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private val currentSessionId = UUID.randomUUID().toString()

    val voiceState: StateFlow<Boolean> = voiceService.isRecording

    init {
        loadMessages()
        observeSettings()
    }

    private fun loadMessages() {
        viewModelScope.launch {
            database.chatMessageDao()
                .getMessagesBySession(currentSessionId)
                .collect { it ->
                    val messages = it.map { entity ->
                        ChatMessage(
                            id = entity.id,
                            content = entity.content,
                            isUser = entity.isUser,
                            timestamp = entity.timestamp
                        )
                    }
                    _uiState.value = _uiState.value.copy(messages = messages)
                }
        }
    }

    private fun observeSettings() {
        viewModelScope.launch {
            settingsRepository.currentIndustry.collect { industry ->
                _uiState.value = _uiState.value.copy(currentIndustry = industry)
            }
        }
    }

    fun sendMessage(content: String) {
        if (content.isBlank()) return

        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true, error = null)

                val userMessage = ChatMessageEntity(
                    content = content,
                    isUser = true,
                    timestamp = System.currentTimeMillis(),
                    sessionId = currentSessionId
                )
                database.chatMessageDao().insert(userMessage)

                val request = com.industry.assistant.data.model.ChatRequest(
                    message = content,
                    industry = _uiState.value.currentIndustry,
                    sessionId = currentSessionId
                )

                val response = RetrofitClient.chatApi.chat(request)

                if (response.success && response.reply != null) {
                    val assistantMessage = ChatMessageEntity(
                        content = response.reply,
                        isUser = false,
                        timestamp = System.currentTimeMillis(),
                        sessionId = currentSessionId
                    )
                    database.chatMessageDao().insert(assistantMessage)
                } else {
                    _uiState.value = _uiState.value.copy(error = response.error ?: "未知错误")
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "网络错误: ${e.message}"
                )
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    fun toggleVoiceRecording() {
        viewModelScope.launch {
            if (voiceService.isRecording.value) {
                val audioFile = voiceService.stopRecording()
                if (audioFile != null) {
                    val transcription = voiceService.simulateTranscription(audioFile)
                    if (transcription.isNotEmpty()) {
                        sendMessage(transcription)
                    }
                }
            } else {
                voiceService.startRecording()
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun clearMessages() {
        viewModelScope.launch {
            database.chatMessageDao().deleteBySession(currentSessionId)
        }
    }

    override fun onCleared() {
        super.onCleared()
        voiceService.clearTranscription()
    }
}
