package com.example.pocketai.ui.benchmark

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketai.PocketApplication
import com.example.pocketai.data.benchmark.BenchmarkResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BenchmarkViewModel : ViewModel() {

    private val benchmarkManager = PocketApplication.instance.benchmarkManager

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _result = MutableStateFlow<BenchmarkResult?>(null)
    val result: StateFlow<BenchmarkResult?> = _result.asStateFlow()

    fun runDeviceBenchmark() {
        if (_isRunning.value) return
        _isRunning.value = true

        viewModelScope.launch {
            try {
                val benchResult = benchmarkManager.runBenchmark()
                _result.value = benchResult
            } catch (_: Exception) {
            } finally {
                _isRunning.value = false
            }
        }
    }
}
