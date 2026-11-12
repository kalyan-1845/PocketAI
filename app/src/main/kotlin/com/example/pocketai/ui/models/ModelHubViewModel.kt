package com.example.pocketai.ui.models

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketai.PocketApplication
import com.example.pocketai.data.download.DownloadProgressState
import com.example.pocketai.data.model.AiModelInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * ViewModel managing offline AI model downloads, storage, and activation.
 */
class ModelHubViewModel : ViewModel() {

    private val engineManager = PocketApplication.instance.engineManager
    private val downloadManager = PocketApplication.instance.downloadManager

    val activeModelId: StateFlow<String> = engineManager.activeModelId
    val downloadStates: StateFlow<Map<String, DownloadProgressState>> = downloadManager.downloadStates

    private val _customModels = MutableStateFlow<List<AiModelInfo>>(emptyList())
    val customModels: StateFlow<List<AiModelInfo>> = _customModels.asStateFlow()

    fun isModelDownloaded(modelInfo: AiModelInfo): Boolean {
        if (modelInfo.isPreinstalled) return true
        return engineManager.isModelDownloaded(modelInfo.localFileName)
    }

    fun startDownload(modelInfo: AiModelInfo) {
        viewModelScope.launch {
            downloadManager.startDownload(modelInfo)
        }
    }

    fun cancelDownload(modelId: String) {
        downloadManager.cancelDownload(modelId)
    }

    fun selectModel(modelInfo: AiModelInfo): Boolean {
        return engineManager.selectModel(modelInfo)
    }

    fun deleteModel(modelInfo: AiModelInfo) {
        downloadManager.deleteModel(modelInfo)
    }

    fun importCustomGgufFile(uri: Uri, context: android.content.Context) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val contentResolver = context.contentResolver
                val fileName = "custom_${System.currentTimeMillis()}.gguf"
                val destFile = engineManager.getModelFile(fileName)

                contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(destFile).use { output ->
                        input.copyTo(output)
                    }
                }

                if (destFile.exists() && destFile.length() > 1024) {
                    val customModel = AiModelInfo(
                        id = "custom-${System.currentTimeMillis()}",
                        displayName = "Imported GGUF Model",
                        sizeFormatted = "${destFile.length() / (1024 * 1024)} MB",
                        sizeBytes = destFile.length(),
                        tag = "User Custom GGUF",
                        description = "Imported from internal device storage.",
                        speedTokensSec = "Variable",
                        ramRequiredMb = 300,
                        downloadUrl = "",
                        localFileName = fileName,
                        isDownloaded = true,
                        isCustomUserFile = true
                    )
                    _customModels.value = _customModels.value + customModel
                }
            } catch (_: Exception) {}
        }
    }
}
