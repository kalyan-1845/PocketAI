package com.example.pocketai

import com.example.pocketai.data.benchmark.DeviceBenchmarkManager
import com.example.pocketai.data.engine.InstantOfflineAiEngine
import com.example.pocketai.data.model.AiModelInfo
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InstantOfflineAiEngineTest {

    @Test
    fun testInstantEngineGeneratesTokensOffline() = runBlocking {
        val engine = InstantOfflineAiEngine()
        val chunks = engine.generateStream(prompt = "Hello who are you?").toList()

        assertTrue("Engine should emit at least one chunk", chunks.isNotEmpty())
        val finalChunk = chunks.last()
        assertTrue("Final chunk must be complete", finalChunk.isComplete)
        assertTrue("Accumulated text must not be empty", finalChunk.accumulatedText.isNotBlank())
        assertTrue("Tokens per second should be positive", finalChunk.tokensPerSecond > 0f)
    }

    @Test
    fun testMathSolverOffline() = runBlocking {
        val engine = InstantOfflineAiEngine()
        val chunks = engine.generateStream(prompt = "calculate 45 * 12").toList()
        val finalChunk = chunks.last()

        assertTrue("Should calculate 540", finalChunk.accumulatedText.contains("540"))
    }

    @Test
    fun testPredefinedModelCatalogIntegrity() {
        val models = AiModelInfo.PREDEFINED_MODELS
        assertEquals("There should be 4 predefined models", 4, models.size)

        val smol135 = models.find { it.id == "smollm2-135m" }
        assertNotNull(smol135)
        assertEquals("SmolLM2 135M size formatted must be 95 MB", "95 MB", smol135?.sizeFormatted)
        assertTrue("SmolLM2 download url must point to GGUF", smol135?.downloadUrl?.endsWith(".gguf") == true)
    }

    @Test
    fun testDeviceBenchmarkRunsSuccessfully() = runBlocking {
        val benchmarkManager = DeviceBenchmarkManager()
        val result = benchmarkManager.runBenchmark()

        assertNotNull(result)
        assertTrue("GFLOPS score must be greater than 0", result.gflopsScore > 0f)
        assertTrue("Estimated SmolLM2 speed must be positive", result.estimatedSmol135mTokensSec > 0)
        assertFalse("Rating cannot be blank", result.overallRating.isBlank())
    }
}
