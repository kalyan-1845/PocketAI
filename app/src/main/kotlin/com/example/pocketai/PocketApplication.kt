package com.example.pocketai

import android.app.Application
import com.example.pocketai.data.benchmark.DeviceBenchmarkManager
import com.example.pocketai.data.download.ModelDownloadManager
import com.example.pocketai.data.engine.EngineManager
import com.example.pocketai.data.storage.ChatRepository

class PocketApplication : Application() {

    lateinit var engineManager: EngineManager
        private set
    lateinit var downloadManager: ModelDownloadManager
        private set
    lateinit var chatRepository: ChatRepository
        private set
    lateinit var benchmarkManager: DeviceBenchmarkManager
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this

        engineManager = EngineManager(this)
        downloadManager = ModelDownloadManager(this, engineManager)
        chatRepository = ChatRepository(this)
        benchmarkManager = DeviceBenchmarkManager()
    }

    companion object {
        lateinit var instance: PocketApplication
            private set
    }
}
