package com.example.pocketai.data.model

import kotlinx.serialization.Serializable

/**
 * Information and metadata for lightweight (<500 MB) Gemma and Qwen on-device models.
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
                description = "Instant on-device intelligence. Direct code, math solving, algorithms, and technical answers with zero wait and 0 MB download.",
                speedTokensSec = "85+ Tokens/sec",
                ramRequiredMb = 20,
                downloadUrl = "",
                localFileName = "",
                isPreinstalled = true,
                isDownloaded = true
            ),
            AiModelInfo(
                id = "gemma2-2b-optimized",
                displayName = "Google Gemma 2 2B (Ultra-Light)",
                sizeFormatted = "465 MB",
                sizeBytes = 488_000_000L,
                tag = "Google DeepMind • Optimized <500MB",
                description = "Google Gemma 2 2B compressed with IQ2/Q3 quantization down to ~465 MB. High-level reasoning, logic, and dialogue without high storage burden.",
                speedTokensSec = "28-42 Tokens/sec",
                ramRequiredMb = 490,
                downloadUrl = "https://huggingface.co/bartowski/gemma-2-2b-it-GGUF/resolve/main/gemma-2-2b-it-IQ2_M.gguf",
                localFileName = "gemma-2-2b-it-iq2_m.gguf",
                isPreinstalled = false,
                isDownloaded = false
            ),
            AiModelInfo(
                id = "qwen2.5-coder-0.5b",
                displayName = "Qwen 2.5 Coder 0.5B",
                sizeFormatted = "395 MB",
                sizeBytes = 414_000_000L,
                tag = "SOTA Code Generation",
                description = "Alibaba's dedicated code intelligence model. High quality Kotlin, Python, JS, C++, and SQL with clean syntax and zero fluff.",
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
                tag = "Lightweight Reasoning Champion",
                description = "Top benchmark scores for sub-500MB models. Excels at math, reasoning, multi-turn conversation, and analytical questions.",
                speedTokensSec = "30-45 Tokens/sec",
                ramRequiredMb = 400,
                downloadUrl = "https://huggingface.co/Qwen/Qwen2.5-0.5B-Instruct-GGUF/resolve/main/qwen2.5-0.5b-instruct-q4_k_m.gguf",
                localFileName = "qwen2.5-0.5b-instruct-q4_k_m.gguf",
                isPreinstalled = false,
                isDownloaded = false
            ),
            AiModelInfo(
                id = "smollm2-360m",
                displayName = "SmolLM2 360M Instruct",
                sizeFormatted = "230 MB",
                sizeBytes = 241_000_000L,
                tag = "Ultra-Compact • 230 MB",
                description = "Extremely light footprint under a quarter gigabyte. Runs smoothly even on entry-level Android devices with under 300MB RAM.",
                speedTokensSec = "40-60 Tokens/sec",
                ramRequiredMb = 280,
                downloadUrl = "https://huggingface.co/HuggingFaceTB/SmolLM2-360M-Instruct-GGUF/resolve/main/smollm2-360m-instruct-q4_k_m.gguf",
                localFileName = "smollm2-360m-instruct-q4_k_m.gguf",
                isPreinstalled = false,
                isDownloaded = false
            )
        )
    }
}
