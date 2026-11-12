package com.example.pocketai.data.model

import kotlinx.serialization.Serializable
import java.util.UUID

/**
 * Represents a single chat message in the conversation.
 */
@Serializable
data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val tokensPerSecond: Float = 0.0f,
    val latencyMs: Long = 0L,
    val modelUsed: String = "Instant Core",
    val isStreaming: Boolean = false,
    val isError: Boolean = false
)
