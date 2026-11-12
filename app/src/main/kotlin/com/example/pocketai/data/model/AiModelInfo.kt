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
                tag = "Zero MB • Direct Exam & Code Answers",
                description = "Instant on-device intelligence. Direct B.Tech exam answers, algorithms, math, and code with zero wait and 0 MB download.",
                speedTokensSec = "85+ Tokens/sec",
                ramRequiredMb = 20,
                downloadUrl = "",
                localFileName = "",
                isPreinstalled = true,
                isDownloaded = true
            ),
            AiModelInfo(
                id = "qwen2.5-0.5b",
                displayName = "Qwen 2.5 0.5B Instruct",
                sizeFormatted = "395 MB",
                sizeBytes = 415_178_752L,
                tag = "Lightweight Reasoning Champion • <400MB",
                description = "Top benchmark scores for sub-500MB models. Excels at theory, math, reasoning, multi-turn conversation, and analytical questions.",
                speedTokensSec = "35-50 Tokens/sec",
                ramRequiredMb = 400,
                downloadUrl = "https://huggingface.co/Qwen/Qwen2.5-0.5B-Instruct-GGUF/resolve/main/qwen2.5-0.5b-instruct-q2_k.gguf",
                localFileName = "qwen2.5-0.5b-instruct-q2_k.gguf",
                isPreinstalled = false,
                isDownloaded = false
            ),
            AiModelInfo(
                id = "qwen2.5-coder-0.5b",
                displayName = "Qwen 2.5 Coder 0.5B",
                sizeFormatted = "395 MB",
                sizeBytes = 415_178_752L,
                tag = "SOTA Code Intelligence • <400MB",
                description = "Alibaba's dedicated code intelligence model. High quality Kotlin, Python, JS, C++, and SQL with clean syntax and zero fluff.",
                speedTokensSec = "35-50 Tokens/sec",
                ramRequiredMb = 420,
                downloadUrl = "https://huggingface.co/Qwen/Qwen2.5-Coder-0.5B-Instruct-GGUF/resolve/main/qwen2.5-coder-0.5b-instruct-q2_k.gguf",
                localFileName = "qwen2.5-coder-0.5b-instruct-q2_k.gguf",
                isPreinstalled = false,
                isDownloaded = false
            ),
            AiModelInfo(
                id = "smollm2-360m",
                displayName = "SmolLM2 360M Instruct",
                sizeFormatted = "258 MB",
                sizeBytes = 270_642_880L,
                tag = "Ultra-Compact • 258 MB",
                description = "Extremely light footprint under 300 megabytes. Runs smoothly even on entry-level Android devices with under 300MB RAM.",
                speedTokensSec = "40-65 Tokens/sec",
                ramRequiredMb = 280,
                downloadUrl = "https://huggingface.co/bartowski/SmolLM2-360M-Instruct-GGUF/resolve/main/SmolLM2-360M-Instruct-Q4_K_M.gguf",
                localFileName = "smollm2-360m-instruct-q4_k_m.gguf",
                isPreinstalled = false,
                isDownloaded = false
            ),
            AiModelInfo(
                id = "gemma2-2b-optimized",
                displayName = "Google Gemma 2 2B (IQ2)",
                sizeFormatted = "899 MB",
                sizeBytes = 943_198_208L,
                tag = "Google DeepMind • Deep Reasoning",
                description = "Google Gemma 2 2B quantized with IQ2_XXS. High-level reasoning, complex logic, and academic problem solving.",
                speedTokensSec = "25-38 Tokens/sec",
                ramRequiredMb = 750,
                downloadUrl = "https://huggingface.co/mradermacher/gemma-2-2b-it-i1-GGUF/resolve/main/gemma-2-2b-it.i1-IQ2_XXS.gguf",
                localFileName = "gemma-2-2b-it.i1-iq2_xxs.gguf",
                isPreinstalled = false,
                isDownloaded = false
            )
        )
    }
}
