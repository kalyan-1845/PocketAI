package com.example.pocketai.data.engine

import com.example.pocketai.data.model.AnswerMode
import com.example.pocketai.data.model.ChatMessage
import com.example.pocketai.data.model.GenerationChunk
import kotlinx.coroutines.flow.Flow

/**
 * Universal interface for edge on-device inference engines.
 */
interface AiEngine {
    val engineId: String
    val engineName: String
    val isReady: Boolean

    /**
     * Streams generated tokens asynchronously with full conversation context and answer mode.
     */
    fun generateStream(
        prompt: String,
        systemPrompt: String = "",
        history: List<ChatMessage> = emptyList(),
        temperature: Float = 0.7f,
        maxTokens: Int = 512,
        answerMode: AnswerMode = AnswerMode.DETAILED
    ): Flow<GenerationChunk>

    /**
     * Immediately stops ongoing inference.
     */
    fun stopGeneration()

    /**
     * Release allocated memory and handles.
     */
    fun release()
}
