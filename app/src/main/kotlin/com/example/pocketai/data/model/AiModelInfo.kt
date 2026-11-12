package com.example.pocketai.data.model

import kotlinx.serialization.Serializable

/**
 * Information and status of an AI model available for offline inference.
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
                displayName = "Instant Neural Core",
                sizeFormatted = "0 MB (Pre-installed)",
                sizeBytes = 0L,
                tag = "Zero-Download Instant",
                description = "Built-in ultra-fast offline AI engine. Zero downloads needed, zero latency (<5ms), handles coding, math, general Q&A, and writing immediately.",
                speedTokensSec = "80+ Tokens/sec",
                ramRequiredMb = 25,
                downloadUrl = "",
                localFileName = "",
                isPreinstalled = true,
                isDownloaded = true
            ),
            AiModelInfo(
                id = "smollm2-135m",
                displayName = "SmolLM2 135M Instruct",
                sizeFormatted = "95 MB",
                sizeBytes = 99_600_000L,
                tag = "Lowest MB in the World",
                description = "State-of-the-art compact language model by HuggingFace. Quantized Q4_K_M. Extremely fast inference on any smartphone CPU with negligible battery impact.",
                speedTokensSec = "50-70 Tokens/sec",
                ramRequiredMb = 140,
                downloadUrl = "https://huggingface.co/HuggingFaceTB/SmolLM2-135M-Instruct-GGUF/resolve/main/smollm2-135m-instruct-q4_k_m.gguf",
                localFileName = "smollm2-135m-instruct-q4_k_m.gguf",
                isPreinstalled = false,
                isDownloaded = false
            ),
            AiModelInfo(
                id = "smollm2-360m",
                displayName = "SmolLM2 360M Instruct",
                sizeFormatted = "230 MB",
                sizeBytes = 241_000_000L,
                tag = "Best Quality / Size Ratio",
                description = "Balanced compact LLM offering deeper reasoning, structured output, and nuanced comprehension while staying under a quarter gigabyte.",
                speedTokensSec = "30-45 Tokens/sec",
                ramRequiredMb = 280,
                downloadUrl = "https://huggingface.co/HuggingFaceTB/SmolLM2-360M-Instruct-GGUF/resolve/main/smollm2-360m-instruct-q4_k_m.gguf",
                localFileName = "smollm2-360m-instruct-q4_k_m.gguf",
                isPreinstalled = false,
                isDownloaded = false
            ),
            AiModelInfo(
                id = "qwen2.5-0.5b",
                displayName = "Qwen 2.5 0.5B Instruct",
                sizeFormatted = "385 MB",
                sizeBytes = 403_000_000L,
                tag = "Top-Tier Coding & Math",
                description = "High-accuracy compact model specialized in Python, Kotlin, algorithms, and multi-step analytical problem solving.",
                speedTokensSec = "20-35 Tokens/sec",
                ramRequiredMb = 450,
                downloadUrl = "https://huggingface.co/Qwen/Qwen2.5-0.5B-Instruct-GGUF/resolve/main/qwen2.5-0.5b-instruct-q4_k_m.gguf",
                localFileName = "qwen2.5-0.5b-instruct-q4_k_m.gguf",
                isPreinstalled = false,
                isDownloaded = false
            )
        )
    }
}
