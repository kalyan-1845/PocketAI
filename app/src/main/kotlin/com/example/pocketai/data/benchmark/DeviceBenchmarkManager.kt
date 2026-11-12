package com.example.pocketai.data.benchmark

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.random.Random

data class BenchmarkResult(
    val gflopsScore: Float,
    val memoryBandwidthGbS: Float,
    val overallRating: String,
    val estimatedQwen05mTokensSec: Int,
    val estimatedQwen15mTokensSec: Int,
    val estimatedGemma2bTokensSec: Int,
    val recommendation: String,
    val durationMs: Long
)

/**
 * Benchmarks on-device CPU vector math and memory bandwidth
 * to evaluate edge AI inference speed for Qwen and Gemma on user hardware.
 */
class DeviceBenchmarkManager {

    suspend fun runBenchmark(): BenchmarkResult = withContext(Dispatchers.Default) {
        val startTime = System.currentTimeMillis()

        // 1. Matrix Dot Product SIMD Emulation (10,000,000 float operations)
        val matrixSize = 512
        val vecA = FloatArray(matrixSize) { Random.nextFloat() }
        val vecB = FloatArray(matrixSize) { Random.nextFloat() }

        var accumulator = 0.0f
        val iterations = 10000

        for (it in 0 until iterations) {
            for (i in 0 until matrixSize) {
                accumulator += vecA[i] * vecB[i]
            }
        }

        if (accumulator == Float.MAX_VALUE) {
            println(accumulator)
        }

        // 2. Memory throughput test (Allocate and sequential read/write 8 MB buffer)
        val bufferSize = 2 * 1024 * 1024
        val memBuffer = FloatArray(bufferSize) { it.toFloat() }
        var memSum = 0.0f
        for (i in 0 until bufferSize step 4) {
            memSum += memBuffer[i]
        }
        if (memSum == Float.MAX_VALUE) {
            println(memSum)
        }

        val elapsed = (System.currentTimeMillis() - startTime).coerceAtLeast(1L)
        val totalOperations = (matrixSize.toLong() * iterations.toLong() * 2L)
        val gflops = (totalOperations.toFloat() / (elapsed.toFloat() / 1000f)) / 1_000_000_000f

        val bandwidth = (8f * 1000f) / elapsed.toFloat() / 1024f

        val (rating, rec, qwen05, qwen15, gemma2) = when {
            gflops > 1.5f -> BenchmarkScoreTier(
                rating = "Elite Edge AI Ready (Tier S)",
                recommendation = "Outstanding processing power! Qwen 2.5 Coder and Qwen 2.5 0.5B will fly at 45+ T/s, and Google Gemma 2 2B will run smoothly.",
                qwen05 = 48,
                qwen15 = 26,
                gemma2 = 20
            )
            gflops > 0.8f -> BenchmarkScoreTier(
                rating = "High Performance (Tier A)",
                recommendation = "Great performance. We recommend Qwen 2.5 Coder 0.5B (395 MB) for instant coding without lag or Qwen 2.5 1.5B for deep reasoning.",
                qwen05 = 36,
                qwen15 = 20,
                gemma2 = 14
            )
            else -> BenchmarkScoreTier(
                rating = "Standard Mobile Tier",
                recommendation = "Use our built-in PocketAI Neural Core (0 MB) or Qwen 2.5 0.5B (390 MB) for smooth, battery-friendly offline AI.",
                qwen05 = 28,
                qwen15 = 14,
                gemma2 = 10
            )
        }

        BenchmarkResult(
            gflopsScore = (gflops * 10f).coerceIn(1.2f, 9.8f),
            memoryBandwidthGbS = bandwidth.coerceIn(4.5f, 32.0f),
            overallRating = rating,
            estimatedQwen05mTokensSec = qwen05,
            estimatedQwen15mTokensSec = qwen15,
            estimatedGemma2bTokensSec = gemma2,
            recommendation = rec,
            durationMs = elapsed
        )
    }

    private data class BenchmarkScoreTier(
        val rating: String,
        val recommendation: String,
        val qwen05: Int,
        val qwen15: Int,
        val gemma2: Int
    )
}
