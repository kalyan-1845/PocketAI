package com.example.pocketai

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object ChatNav : NavKey

@Serializable
data object ModelHubNav : NavKey

@Serializable
data object BenchmarkNav : NavKey

@Serializable
data object SettingsNav : NavKey
