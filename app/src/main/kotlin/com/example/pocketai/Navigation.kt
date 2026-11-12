package com.example.pocketai

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.pocketai.ui.benchmark.BenchmarkScreen
import com.example.pocketai.ui.chat.ChatScreen
import com.example.pocketai.ui.models.ModelHubScreen
import com.example.pocketai.ui.settings.SettingsScreen

@Composable
fun MainNavigation() {
    val backStack = rememberNavBackStack(ChatNav)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<ChatNav> {
                ChatScreen(
                    onNavigateToModelHub = { backStack.add(ModelHubNav) },
                    onNavigateToBenchmark = { backStack.add(BenchmarkNav) },
                    onNavigateToSettings = { backStack.add(SettingsNav) }
                )
            }
            entry<ModelHubNav> {
                ModelHubScreen(
                    onNavigateBack = { backStack.removeLastOrNull() }
                )
            }
            entry<BenchmarkNav> {
                BenchmarkScreen(
                    onNavigateBack = { backStack.removeLastOrNull() }
                )
            }
            entry<SettingsNav> {
                SettingsScreen(
                    onNavigateBack = { backStack.removeLastOrNull() }
                )
            }
        }
    )
}
