package com.example.pocketai.data.model

import kotlinx.serialization.Serializable

/**
 * Information and metadata for Gemma and Qwen on-device offline models.
 */
@Serializable
data class AiModelInfo(
    val id: String,
    val displayName: String,
    val sizeFormatted: String,
    val sizeBytes: Long,
    val tag: String,
    val description: String,
    val speedTokensSec: String,
    val ramRequiredMb: Int,
    val downloadUrl: String,
    val localFileName: String,
    val isPreinstalled: Boolean = false,
    val isDownloaded: Boolean = false,
    val isDownloading: Boolean = false,
    val downloadProgress: Float = 0.0f,
    val downloadSpeedMbS: Float = 0.0f,
    val downloadedBytes: Long = 0L,
    val isCustomUserFile: Boolean = false
) {
    companion object {
        val PREDEFINED_MODELS: List<AiModelInfo> = listOf(
            AiModelInfo(
                id = "instant-core",
                displayName = "PocketAI Neural Core",
                sizeFormatted = "0 MB (Built-in)",
                sizeBytes = 0L,
                tag = "Zero MB • Direct Expert Answers",
                description = "High-speed offline intelligence engine. Direct answers, zero fluff, production-grade Kotlin/Python/JS code, and instant <5ms latency.",
                speedTokensSec = "85+ Tokens/sec",
                ramRequiredMb = 20,
                downloadUrl = "",
                localFileName = "",
                isPreinstalled = true,
                isDownloaded = true
            ),
            AiModelInfo(
                id = "qwen2.5-coder-0.5b",
                displayName = "Qwen 2.5 Coder 0.5B",
                sizeFormatted = "395 MB",
                sizeBytes = 414_000_000L,
                tag = "Best for Code & Zero Fluff",
                description = "Alibaba's dedicated code intelligence model. Quantized Q4_K_M. Writes clean, production-grade code across 92+ languages directly on your phone.",
                speedTokensSec = "35-50 Tokens/sec",
                ramRequiredMb = 420,
                downloadUrl = "https://huggingface.co/Qwen/Qwen2.5-Coder-0.5B-Instruct-GGUF/resolve/main/qwen2.5-coder-0.5b-instruct-q4_k_m.gguf",
                localFileName = "qwen2.5-coder-0.5b-instruct-q4_k_m.gguf",
                isPreinstalled = false,
                isDownloaded = false
            ),
            AiModelInfo(
                id = "qwen2.5-0.5b",
                displayName = "Qwen 2.5 0.5B Instruct",
                sizeFormatted = "390 MB",
                sizeBytes = 409_000_000L,
                tag = "Compact Reasoning Champion",
                description = "Alibaba's flagship ultra-compact LLM. Outperforms previous 7B generation models on MMLU, math, logic, and multi-turn conversational depth.",
                speedTokensSec = "30-45 Tokens/sec",
                ramRequiredMb = 400,
                downloadUrl = "https://huggingface.co/Qwen/Qwen2.5-0.5B-Instruct-GGUF/resolve/main/qwen2.5-0.5b-instruct-q4_k_m.gguf",
                localFileName = "qwen2.5-0.5b-instruct-q4_k_m.gguf",
                isPreinstalled = false,
                isDownloaded = false
            ),
            AiModelInfo(
                id = "qwen2.5-1.5b",
                displayName = "Qwen 2.5 1.5B Instruct",
                sizeFormatted = "985 MB",
                sizeBytes = 1_032_000_000L,
                tag = "Deep Logic & Architecture",
                description = "Exceptional reasoning power for complex system design, advanced coding, and nuanced technical writing while staying under 1 GB.",
                speedTokensSec = "18-28 Tokens/sec",
                ramRequiredMb = 1100,
                downloadUrl = "https://huggingface.co/Qwen/Qwen2.5-1.5B-Instruct-GGUF/resolve/main/qwen2.5-1.5b-instruct-q4_k_m.gguf",
                localFileName = "qwen2.5-1.5b-instruct-q4_k_m.gguf",
                isPreinstalled = false,
                isDownloaded = false
            ),
            AiModelInfo(
                id = "gemma2-2b",
                displayName = "Google Gemma 2 2B Instruct",
                sizeFormatted = "1.6 GB",
                sizeBytes = 1_710_000_000L,
                tag = "Google's Best On-Device Model",
                description = "Google DeepMind's premier on-device open model. Outstanding conversational nuance, world knowledge, and academic problem-solving.",
                speedTokensSec = "12-22 Tokens/sec",
                ramRequiredMb = 1600,
                downloadUrl = "https://huggingface.co/bartowski/gemma-2-2b-it-GGUF/resolve/main/gemma-2-2b-it-Q4_K_M.gguf",
                localFileName = "gemma-2-2b-it-q4_k_m.gguf",
                isPreinstalled = false,
                isDownloaded = false
            )
        )
    }
}
