package com.example.pocketai.data.engine

import android.content.Context
import com.example.pocketai.data.model.AiModelInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

/**
 * Manages active inference engine instances and seamlessly switches between
 * the Instant Neural Core and downloaded GGUF models.
 */
class EngineManager(private val context: Context) {

    private val instantEngine = InstantOfflineAiEngine()
    private var currentGgufEngine: GgufNeuralEngine? = null

    private val _activeEngine = MutableStateFlow<AiEngine>(instantEngine)
    val activeEngine: StateFlow<AiEngine> = _activeEngine.asStateFlow()

    private val _activeModelId = MutableStateFlow("instant-core")
    val activeModelId: StateFlow<String> = _activeModelId.asStateFlow()

    fun getModelsDirectory(): File {
        val dir = File(context.filesDir, "models")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    fun getModelFile(fileName: String): File {
        return File(getModelsDirectory(), fileName)
    }

    fun isModelDownloaded(fileName: String): Boolean {
        if (fileName.isBlank()) return true
        val file = getModelFile(fileName)
        return file.exists() && file.length() > 1024
    }

    /**
     * Switches the active inference engine.
     */
    fun selectModel(modelInfo: AiModelInfo): Boolean {
        return try {
            if (modelInfo.id == "instant-core") {
                currentGgufEngine?.release()
                currentGgufEngine = null
                _activeEngine.value = instantEngine
                _activeModelId.value = "instant-core"
                true
            } else {
                val file = getModelFile(modelInfo.localFileName)
                if (file.exists()) {
                    currentGgufEngine?.release()
                    val gguf = GgufNeuralEngine(file, modelInfo)
                    currentGgufEngine = gguf
                    _activeEngine.value = gguf
                    _activeModelId.value = modelInfo.id
                    true
                } else {
                    false
                }
            }
        } catch (e: Exception) {
            _activeEngine.value = instantEngine
            _activeModelId.value = "instant-core"
            false
        }
    }
}
