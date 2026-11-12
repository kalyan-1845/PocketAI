package com.example.pocketai.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketai.PocketApplication
import com.example.pocketai.data.model.AnswerMode
import com.example.pocketai.data.model.ChatMessage
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel governing the reactive streaming chat session with conversational memory and answer modes.
 */
class ChatViewModel : ViewModel() {

    private val chatRepository = PocketApplication.instance.chatRepository
    private val engineManager = PocketApplication.instance.engineManager

    val messages: StateFlow<List<ChatMessage>> = chatRepository.messages
    val activeEngine = engineManager.activeEngine

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _selectedMode = MutableStateFlow(AnswerMode.DETAILED)
    val selectedMode: StateFlow<AnswerMode> = _selectedMode.asStateFlow()

    private var activeJob: Job? = null

    fun setAnswerMode(mode: AnswerMode) {
        _selectedMode.value = mode
    }

    fun sendMessage(input: String, mode: AnswerMode = _selectedMode.value) {
        val trimmed = input.trim()
        if (trimmed.isBlank() || _isGenerating.value) return

        val currentEngine = activeEngine.value
        val modelName = currentEngine.engineName

        // Capture history BEFORE appending new messages
        val previousHistory = messages.value

        val userMessage = ChatMessage(
            text = trimmed,
            isUser = true,
            modelUsed = modelName
        )
        chatRepository.addMessage(userMessage)

        val aiPlaceholder = ChatMessage(
            text = "",
            isUser = false,
            modelUsed = modelName,
            isStreaming = true
        )
        chatRepository.addMessage(aiPlaceholder)

        _isGenerating.value = true

        activeJob = viewModelScope.launch {
            try {
                val settings = chatRepository.settings.value
                currentEngine.generateStream(
                    prompt = trimmed,
                    systemPrompt = settings.systemPersona,
                    history = previousHistory,
                    temperature = settings.temperature,
                    maxTokens = settings.maxTokens,
                    answerMode = mode
                ).collect { chunk ->
                    chatRepository.updateLastMessage { current ->
                        current.copy(
                            text = chunk.accumulatedText,
                            tokensPerSecond = chunk.tokensPerSecond,
                            latencyMs = chunk.elapsedMs,
                            isStreaming = !chunk.isComplete
                        )
                    }
                }
            } catch (e: Exception) {
                chatRepository.updateLastMessage { current ->
                    current.copy(
                        text = if (current.text.isBlank()) "Error: ${e.localizedMessage ?: "Inference error"}" else current.text,
                        isStreaming = false,
                        isError = true
                    )
                }
            } finally {
                _isGenerating.value = false
                chatRepository.saveHistory()
            }
        }
    }

    fun stopGeneration() {
        activeEngine.value.stopGeneration()
        activeJob?.cancel()
        _isGenerating.value = false
        chatRepository.updateLastMessage { current ->
            current.copy(isStreaming = false)
        }
        viewModelScope.launch {
            chatRepository.saveHistory()
        }
    }

    fun clearChat() {
        stopGeneration()
        viewModelScope.launch {
            chatRepository.clearHistory()
        }
    }
}
