package com.example.pocketai

import com.example.pocketai.data.benchmark.DeviceBenchmarkManager
import com.example.pocketai.data.engine.InstantOfflineAiEngine
import com.example.pocketai.data.model.AiModelInfo
import com.example.pocketai.data.model.ChatMessage
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InstantOfflineAiEngineTest {

    @Test
    fun testGreetingIsDirectAndConversational() = runBlocking {
        val engine = InstantOfflineAiEngine()
        val chunks = engine.generateStream(prompt = "hey hi").toList()
        val finalChunk = chunks.last()

        assertTrue("Must be conversational greeting", finalChunk.accumulatedText.contains("How can I help you today"))
        assertFalse("No robotic disclaimers", finalChunk.accumulatedText.contains("Offline GGUF Mode"))
        assertFalse("No robotic disclaimers", finalChunk.accumulatedText.contains("Offline Analysis"))
    }

    @Test
    fun testFactorialCodeGeneration() = runBlocking {
        val engine = InstantOfflineAiEngine()
        val chunks = engine.generateStream(prompt = "I need factorial code").toList()
        val finalChunk = chunks.last()

        assertTrue("Must contain factorial function", finalChunk.accumulatedText.contains("def factorial"))
        assertTrue("Must contain code block", finalChunk.accumulatedText.contains("```python"))
        assertFalse("No robotic disclaimers", finalChunk.accumulatedText.contains("Offline GGUF Mode"))
    }

    @Test
    fun testContextualFollowUpLanguageRecognition() = runBlocking {
        val engine = InstantOfflineAiEngine()
        val fakeHistory = listOf(
            ChatMessage(text = "I need factorial code", isUser = true),
            ChatMessage(text = "```python\ndef factorial(n):\n    return 1\n```", isUser = false)
        )

        val chunks = engine.generateStream(prompt = "in which language you gave me that", history = fakeHistory).toList()
        val finalChunk = chunks.last()

        assertTrue("Must detect Python", finalChunk.accumulatedText.contains("Python"))
        assertFalse("No robotic disclaimers", finalChunk.accumulatedText.contains("Offline GGUF Mode"))
    }

    @Test
    fun testObjectOrientedAndDatabaseAnswer() = runBlocking {
        val engine = InstantOfflineAiEngine()
        val chunks = engine.generateStream(prompt = "give me the object oriented and data basses answer").toList()
        val finalChunk = chunks.last()

        assertTrue("Must explain Encapsulation or Inheritance", finalChunk.accumulatedText.contains("Encapsulation") || finalChunk.accumulatedText.contains("Inheritance"))
        assertTrue("Must explain Relational or SQL or ACID", finalChunk.accumulatedText.contains("ACID") || finalChunk.accumulatedText.contains("Relational"))
        assertFalse("No robotic disclaimers", finalChunk.accumulatedText.contains("Offline Analysis"))
    }

    @Test
    fun testGemmaAndQwenModelCatalogIntegrity() {
        val models = AiModelInfo.PREDEFINED_MODELS
        assertEquals("There should be 5 predefined models", 5, models.size)

        val qwenCoder = models.find { it.id == "qwen2.5-coder-0.5b" }
        assertNotNull(qwenCoder)
        assertTrue("Qwen Coder must point to GGUF", qwenCoder?.downloadUrl?.endsWith(".gguf") == true)

        val gemma = models.find { it.id == "gemma2-2b" }
        assertNotNull(gemma)
        assertTrue("Gemma 2 must point to GGUF", gemma?.downloadUrl?.endsWith(".gguf") == true)
    }

    @Test
    fun testDeviceBenchmarkRunsSuccessfully() = runBlocking {
        val benchmarkManager = DeviceBenchmarkManager()
        val result = benchmarkManager.runBenchmark()

        assertNotNull(result)
        assertTrue("GFLOPS score must be greater than 0", result.gflopsScore > 0f)
        assertTrue("Estimated Qwen speed must be positive", result.estimatedQwen05mTokensSec > 0)
        assertTrue("Estimated Gemma speed must be positive", result.estimatedGemma2bTokensSec > 0)
        assertFalse("Rating cannot be blank", result.overallRating.isBlank())
    }
}
