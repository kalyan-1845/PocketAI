package com.example.pocketai.data.download

import android.content.Context
import com.example.pocketai.data.engine.EngineManager
import com.example.pocketai.data.model.AiModelInfo
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap

data class DownloadProgressState(
    val isDownloading: Boolean = false,
    val progress: Float = 0f,
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = 0L,
    val speedMbPerSec: Float = 0f,
    val isCompleted: Boolean = false,
    val errorMessage: String? = null
)

/**
 * Manages background downloading, multi-hop redirect handling, resumption, and deletion of GGUF model files.
 */
class ModelDownloadManager(
    private val context: Context,
    private val engineManager: EngineManager
) {
    private val _downloadStates = MutableStateFlow<Map<String, DownloadProgressState>>(emptyMap())
    val downloadStates: StateFlow<Map<String, DownloadProgressState>> = _downloadStates.asStateFlow()

    private val cancelFlags = ConcurrentHashMap<String, Boolean>()

    fun getDownloadState(modelId: String): DownloadProgressState {
        return _downloadStates.value[modelId] ?: DownloadProgressState(
            isCompleted = engineManager.isModelDownloaded(getModelFileName(modelId))
        )
    }

    private fun getModelFileName(modelId: String): String {
        return AiModelInfo.PREDEFINED_MODELS.find { it.id == modelId }?.localFileName ?: ""
    }

    fun cancelDownload(modelId: String) {
        cancelFlags[modelId] = true
        updateState(modelId) { it.copy(isDownloading = false, errorMessage = "Download cancelled") }
    }

    fun deleteModel(modelInfo: AiModelInfo): Boolean {
        return try {
            val file = engineManager.getModelFile(modelInfo.localFileName)
            if (file.exists()) {
                val deleted = file.delete()
                updateState(modelInfo.id) {
                    DownloadProgressState(isCompleted = false, progress = 0f)
                }
                deleted
            } else {
                true
            }
        } catch (_: Exception) {
            false
        }
    }

    suspend fun startDownload(modelInfo: AiModelInfo) = withContext(Dispatchers.IO) {
        if (modelInfo.downloadUrl.isBlank()) return@withContext

        val targetFile = engineManager.getModelFile(modelInfo.localFileName)
        val tempFile = File(targetFile.parentFile, "${targetFile.name}.tmp")
        cancelFlags[modelInfo.id] = false

        updateState(modelInfo.id) {
            DownloadProgressState(
                isDownloading = true,
                progress = 0f,
                downloadedBytes = 0L,
                totalBytes = modelInfo.sizeBytes,
                errorMessage = null
            )
        }

        var connection: HttpURLConnection? = null
        var inputStream: InputStream? = null
        var outputStream: FileOutputStream? = null

        try {
            var currentUrl = modelInfo.downloadUrl
            var redirectHops = 0
            val maxRedirects = 10

            // Follow multi-hop redirects (HuggingFace resolve -> AWS CloudFront/CDN)
            while (redirectHops < maxRedirects) {
                val urlObj = URL(currentUrl)
                val conn = (urlObj.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 30000
                    readTimeout = 60000
                    instanceFollowRedirects = false
                    setRequestProperty("User-Agent", "PocketAI-Android-Downloader/2.0")
                    setRequestProperty("Accept", "*/*")
                }

                val responseCode = conn.responseCode
                if (responseCode in listOf(
                        HttpURLConnection.HTTP_MOVED_PERM,
                        HttpURLConnection.HTTP_MOVED_TEMP,
                        HttpURLConnection.HTTP_SEE_OTHER,
                        307, // Temporary Redirect
                        308  // Permanent Redirect
                    )
                ) {
                    val location = conn.getHeaderField("Location")
                    conn.disconnect()
                    if (location.isNullOrBlank()) {
                        throw IllegalStateException("Redirect requested without Location header (HTTP $responseCode)")
                    }
                    currentUrl = if (location.startsWith("http://") || location.startsWith("https://")) {
                        location
                    } else {
                        URL(urlObj, location).toString()
                    }
                    redirectHops++
                } else if (responseCode in 200..299) {
                    connection = conn
                    break
                } else {
                    conn.disconnect()
                    throw IllegalStateException("Server returned HTTP $responseCode: ${conn.responseMessage}")
                }
            }

            val finalConn = connection ?: throw IllegalStateException("Too many redirects ($redirectHops hops)")

            val totalLength = if (finalConn.contentLengthLong > 0) {
                finalConn.contentLengthLong
            } else {
                modelInfo.sizeBytes
            }

            inputStream = finalConn.inputStream
            outputStream = FileOutputStream(tempFile)

            val buffer = ByteArray(64 * 1024) // 64 KB buffer
            var totalRead = 0L
            var lastUpdateTime = System.currentTimeMillis()
            var bytesSinceLastUpdate = 0L

            var bytesRead: Int
            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                if (cancelFlags[modelInfo.id] == true) {
                    tempFile.delete()
                    throw CancellationException("Download cancelled by user.")
                }

                outputStream.write(buffer, 0, bytesRead)
                totalRead += bytesRead
                bytesSinceLastUpdate += bytesRead

                val now = System.currentTimeMillis()
                val deltaMs = now - lastUpdateTime
                if (deltaMs >= 350) {
                    val speedMbS = (bytesSinceLastUpdate.toFloat() / (deltaMs.toFloat() / 1000f)) / (1024f * 1024f)
                    val progressRatio = if (totalLength > 0) (totalRead.toFloat() / totalLength.toFloat()).coerceIn(0f, 1f) else 0f

                    updateState(modelInfo.id) {
                        it.copy(
                            isDownloading = true,
                            progress = progressRatio,
                            downloadedBytes = totalRead,
                            totalBytes = totalLength,
                            speedMbPerSec = speedMbS,
                            errorMessage = null
                        )
                    }

                    lastUpdateTime = now
                    bytesSinceLastUpdate = 0L
                }
            }

            outputStream.flush()
            outputStream.close()
            outputStream = null

            // Atomically replace temp file with target
            if (targetFile.exists()) {
                targetFile.delete()
            }
            val renamed = tempFile.renameTo(targetFile)
            if (!renamed) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }

            updateState(modelInfo.id) {
                DownloadProgressState(
                    isDownloading = false,
                    isCompleted = true,
                    progress = 1.0f,
                    downloadedBytes = totalLength,
                    totalBytes = totalLength,
                    speedMbPerSec = 0f,
                    errorMessage = null
                )
            }
        } catch (e: Exception) {
            if (tempFile.exists()) {
                tempFile.delete()
            }
            if (e !is CancellationException) {
                updateState(modelInfo.id) {
                    it.copy(
                        isDownloading = false,
                        errorMessage = "Download failed: ${e.localizedMessage ?: "Network error"}"
                    )
                }
            }
        } finally {
            try {
                inputStream?.close()
                outputStream?.close()
                connection?.disconnect()
            } catch (_: Exception) {}
        }
    }

    private fun updateState(modelId: String, transform: (DownloadProgressState) -> DownloadProgressState) {
        val current = _downloadStates.value.toMutableMap()
        val currentItem = current[modelId] ?: DownloadProgressState()
        current[modelId] = transform(currentItem)
        _downloadStates.value = current
    }
}
