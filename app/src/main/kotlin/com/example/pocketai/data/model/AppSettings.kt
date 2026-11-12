package com.example.pocketai.data.model

import kotlinx.serialization.Serializable

/**
 * An incremental chunk emitted during streaming token generation.
 */
data class GenerationChunk(
    val token: String,
    val accumulatedText: String,
    val totalTokens: Int,
    val elapsedMs: Long,
    val tokensPerSecond: Float,
    val isComplete: Boolean = false
)

/**
 * App-wide settings and inference hyperparameters.
 */
@Serializable
data class AppSettings(
    val activeModelId: String = "instant-core",
    val temperature: Float = 0.7f,
    val topP: Float = 0.9f,
    val maxTokens: Int = 512,
    val systemPersona: String = "Helpful, concise, and technically accurate offline AI assistant.",
    val hapticFeedback: Boolean = true,
    val cpuThreads: Int = 4
)
