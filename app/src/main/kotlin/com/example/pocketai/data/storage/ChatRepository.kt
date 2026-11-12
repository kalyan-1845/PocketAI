package com.example.pocketai.data.storage

import android.content.Context
import com.example.pocketai.data.model.AppSettings
import com.example.pocketai.data.model.ChatMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Manages conversation history and local user settings.
 * Sanitizes legacy boilerplate on upgrade so old canned text never reappears.
 */
class ChatRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = false
    }

    private val messagesFile = File(context.filesDir, "chat_history.json")
    private val settingsFile = File(context.filesDir, "app_settings.json")

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _settings = MutableStateFlow(AppSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    init {
        loadHistory()
        loadSettings()
    }

    private fun loadHistory() {
        try {
            if (messagesFile.exists()) {
                val content = messagesFile.readText()
                if (content.isNotBlank()) {
                    val list = json.decodeFromString<List<ChatMessage>>(content)
                    // Sanitize old canned responses from previous version
                    val cleanList = list.filter { msg ->
                        !msg.text.contains("Offline GGUF Mode", ignoreCase = true) &&
                        !msg.text.contains("Offline Analysis", ignoreCase = true) &&
                        !msg.text.contains("Thank you for your prompt", ignoreCase = true) &&
                        !msg.text.contains("When designing or building software solutions", ignoreCase = true) &&
                        !msg.text.contains("Best Practices:\n   - Break down complex logic", ignoreCase = true)
                    }
                    if (cleanList.isNotEmpty()) {
                        _messages.value = cleanList
                        return
                    }
                }
            }
        } catch (_: Exception) {}

        // Fresh v3 Welcome Banner
        val initialWelcome = ChatMessage(
            text = "Welcome to **PocketAI v3**! Offline intelligence for B.Tech exams, math, definitions, and clean code. Select **Brief Answer**, **Detailed Answer**, or **Summary Answer** below.",
            isUser = false,
            modelUsed = "PocketAI Neural Core"
        )
        _messages.value = listOf(initialWelcome)
    }

    suspend fun saveHistory() = withContext(Dispatchers.IO) {
        try {
            val content = json.encodeToString(_messages.value)
            messagesFile.writeText(content)
        } catch (_: Exception) {}
    }

    fun addMessage(message: ChatMessage) {
        _messages.value = _messages.value + message
    }

    fun updateLastMessage(transform: (ChatMessage) -> ChatMessage) {
        val current = _messages.value.toMutableList()
        if (current.isNotEmpty()) {
            val lastIdx = current.size - 1
            current[lastIdx] = transform(current[lastIdx])
            _messages.value = current
        }
    }

    suspend fun clearHistory() = withContext(Dispatchers.IO) {
        _messages.value = listOf(
            ChatMessage(
                text = "Chat cleared. What would you like to work on?",
                isUser = false,
                modelUsed = "PocketAI Neural Core"
            )
        )
        try {
            if (messagesFile.exists()) {
                messagesFile.delete()
            }
        } catch (_: Exception) {}
    }

    private fun loadSettings() {
        try {
            if (settingsFile.exists()) {
                val content = settingsFile.readText()
                if (content.isNotBlank()) {
                    _settings.value = json.decodeFromString<AppSettings>(content)
                }
            }
        } catch (_: Exception) {}
    }

    suspend fun updateSettings(transform: (AppSettings) -> AppSettings) = withContext(Dispatchers.IO) {
        val updated = transform(_settings.value)
        _settings.value = updated
        try {
            settingsFile.writeText(json.encodeToString(updated))
        } catch (_: Exception) {}
    }
}
