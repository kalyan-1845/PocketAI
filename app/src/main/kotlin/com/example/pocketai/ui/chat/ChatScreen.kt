package com.example.pocketai.ui.chat

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pocketai.data.model.ChatMessage
import com.example.pocketai.ui.components.CodeBlockView
import com.example.pocketai.ui.components.StatBadge
import com.example.pocketai.ui.components.TypingIndicator
import com.example.pocketai.ui.theme.AiBubble
import com.example.pocketai.ui.theme.BackgroundDark
import com.example.pocketai.ui.theme.CardBorder
import com.example.pocketai.ui.theme.EmeraldSuccess
import com.example.pocketai.ui.theme.PrimaryIndigo
import com.example.pocketai.ui.theme.SecondaryCyan
import com.example.pocketai.ui.theme.SurfaceDark
import com.example.pocketai.ui.theme.TextPrimary
import com.example.pocketai.ui.theme.TextSecondary
import com.example.pocketai.ui.theme.TextTertiary
import com.example.pocketai.ui.theme.UserBubble
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    onNavigateToModelHub: () -> Unit,
    onNavigateToBenchmark: () -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: ChatViewModel = viewModel()
) {
    val messages by viewModel.messages.collectAsState()
    val isGenerating by viewModel.isGenerating.collectAsState()
    val activeEngine by viewModel.activeEngine.collectAsState()

    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    // Auto-scroll when new messages arrive or when tokens stream
    LaunchedEffect(messages.lastOrNull()?.text?.length, messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        topBar = {
            TopChatHeader(
                activeModelName = activeEngine.engineName,
                onModelClick = onNavigateToModelHub,
                onBenchmarkClick = onNavigateToBenchmark,
                onSettingsClick = onNavigateToSettings,
                onClearChat = { viewModel.clearChat() }
            )
        },
        containerColor = BackgroundDark
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Chat message list
            Box(modifier = Modifier.weight(1f)) {
                if (messages.isEmpty()) {
                    EmptyChatGreeting(
                        onSuggestionClick = { suggestion ->
                            inputText = suggestion
                            viewModel.sendMessage(suggestion)
                            inputText = ""
                        }
                    )
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(messages, key = { it.id }) { message ->
                            ChatMessageBubble(message = message)
                        }
                    }
                }
            }

            // Quick suggestion chips bar (shown when not generating)
            if (!isGenerating && messages.size <= 2) {
                QuickPromptsRow(
                    onPromptSelect = { prompt ->
                        viewModel.sendMessage(prompt)
                    }
                )
            }

            // Bottom Input Bar
            BottomInputBar(
                inputText = inputText,
                onInputChange = { inputText = it },
                isGenerating = isGenerating,
                onSend = {
                    if (inputText.isNotBlank()) {
                        viewModel.sendMessage(inputText)
                        inputText = ""
                    }
                },
                onStop = { viewModel.stopGeneration() }
            )
        }
    }
}

@Composable
fun TopChatHeader(
    activeModelName: String,
    onModelClick: () -> Unit,
    onBenchmarkClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onClearChat: () -> Unit
) {
    Surface(
        color = SurfaceDark,
        modifier = Modifier.fillMaxWidth(),
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // App Title & Offline Badge
            Column {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "PocketAI",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(EmeraldSuccess.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "OFFLINE",
                            color = EmeraldSuccess,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                // Active Model Pill (Clickable)
                Row(
                    modifier = Modifier
                        .padding(top = 3.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onModelClick)
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = null,
                        tint = SecondaryCyan,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = activeModelName,
                        color = SecondaryCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "▼",
                        color = TextTertiary,
                        fontSize = 9.sp
                    )
                }
            }

            // Action Icons: Benchmark, Models, Clear
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBenchmarkClick, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Default.Speed,
                        contentDescription = "Device Benchmark",
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onModelClick, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Default.Memory,
                        contentDescription = "Model Hub",
                        tint = PrimaryIndigo,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onSettingsClick, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onClearChat, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Clear Chat",
                        tint = TextTertiary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ChatMessageBubble(message: ChatMessage) {
    val context = LocalContext.current
    var isCopied by remember { mutableStateOf(false) }

    LaunchedEffect(isCopied) {
        if (isCopied) {
            delay(2000)
            isCopied = false
        }
    }

    if (message.isUser) {
        // User Message (Right-aligned, vibrant Indigo gradient)
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.CenterEnd
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 4.dp, bottomStart = 16.dp, bottomEnd = 16.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(PrimaryIndigo, Color(0xFF4338CA))
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = message.text,
                    color = Color.White,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
        }
    } else {
        // Assistant Message (Left-aligned, dark glassmorphism card with code rendering)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(AiBubble)
                .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
                .padding(14.dp)
        ) {
            // Header: Bot Icon + Model Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(PrimaryIndigo.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = PrimaryIndigo,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = message.modelUsed,
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Copy whole message button
                IconButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("PocketAI response", message.text)
                        clipboard.setPrimaryClip(clip)
                        isCopied = true
                    },
                    modifier = Modifier.size(24.dp)
                ) {
                    if (isCopied) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(14.dp))
                    } else {
                        Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy", tint = TextTertiary, modifier = Modifier.size(14.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Body text / Streaming indicator / Formatted Code Blocks
            if (message.isStreaming && message.text.isBlank()) {
                TypingIndicator()
            } else {
                FormattedMessageContent(text = message.text)
            }

            // Footer telemetry badge
            if (!message.isStreaming && message.tokensPerSecond > 0f) {
                Spacer(modifier = Modifier.height(10.dp))
                StatBadge(
                    tokensPerSecond = message.tokensPerSecond,
                    latencyMs = message.latencyMs,
                    modelName = message.modelUsed
                )
            }
        }
    }
}

/**
 * Parses markdown code blocks (```language ... ```) and regular markdown text.
 */
@Composable
fun FormattedMessageContent(text: String) {
    val segments = remember(text) { parseMarkdownSegments(text) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (segment in segments) {
            when (segment) {
                is TextSegment.CodeBlock -> {
                    CodeBlockView(code = segment.code, language = segment.language)
                }
                is TextSegment.PlainText -> {
                    Text(
                        text = segment.text,
                        color = TextPrimary,
                        fontSize = 14.sp,
                        lineHeight = 21.sp
                    )
                }
            }
        }
    }
}

sealed class TextSegment {
    data class PlainText(val text: String) : TextSegment()
    data class CodeBlock(val code: String, val language: String) : TextSegment()
}

fun parseMarkdownSegments(input: String): List<TextSegment> {
    val results = mutableListOf<TextSegment>()
    val codeFenceRegex = Regex("```([a-zA-Z0-9_-]*)\n?([\\s\\S]*?)```")

    var lastIndex = 0
    val matches = codeFenceRegex.findAll(input)

    for (match in matches) {
        if (match.range.first > lastIndex) {
            val textBefore = input.substring(lastIndex, match.range.first)
            if (textBefore.isNotBlank()) {
                results.add(TextSegment.PlainText(textBefore.trim()))
            }
        }
        val lang = match.groupValues[1].ifBlank { "CODE" }
        val code = match.groupValues[2].trimEnd()
        results.add(TextSegment.CodeBlock(code, lang))
        lastIndex = match.range.last + 1
    }

    if (lastIndex < input.length) {
        val remaining = input.substring(lastIndex)
        if (remaining.isNotBlank()) {
            results.add(TextSegment.PlainText(remaining.trim()))
        }
    }

    return if (results.isEmpty()) listOf(TextSegment.PlainText(input)) else results
}

@Composable
fun QuickPromptsRow(onPromptSelect: (String) -> Unit) {
    val suggestions = listOf(
        "⚡ Kotlin Coroutine Flow",
        "🧮 Solve: 2x + 15 = 45",
        "🐍 Fast Python Script",
        "🚀 Explain SmolLM2 Quantization",
        "💡 REST API HTTP Codes"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        for (prompt in suggestions) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF1B2333))
                    .border(1.dp, CardBorder, RoundedCornerShape(20.dp))
                    .clickable { onPromptSelect(prompt) }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = prompt,
                    color = SecondaryCyan,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun EmptyChatGreeting(onSuggestionClick: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(PrimaryIndigo.copy(alpha = 0.15f))
                .border(1.dp, PrimaryIndigo.copy(alpha = 0.4f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Bolt,
                contentDescription = null,
                tint = PrimaryIndigo,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Welcome to PocketAI",
            color = TextPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "100% on-device AI. Fast, private, and works completely without internet.",
            color = TextSecondary,
            fontSize = 13.sp,
            lineHeight = 18.sp
        )
    }
}

@Composable
fun BottomInputBar(
    inputText: String,
    onInputChange: (String) -> Unit,
    isGenerating: Boolean,
    onSend: () -> Unit,
    onStop: () -> Unit
) {
    Surface(
        color = SurfaceDark,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = onInputChange,
                placeholder = {
                    Text(
                        text = "Ask anything offline...",
                        color = TextTertiary,
                        fontSize = 14.sp
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp)),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFF141923),
                    unfocusedContainerColor = Color(0xFF141923),
                    focusedBorderColor = PrimaryIndigo,
                    unfocusedBorderColor = CardBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                maxLines = 4,
                shape = RoundedCornerShape(24.dp)
            )

            // Send or Stop button
            if (isGenerating) {
                IconButton(
                    onClick = onStop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE11D48))
                ) {
                    Icon(
                        imageVector = Icons.Default.Stop,
                        contentDescription = "Stop",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else {
                IconButton(
                    onClick = onSend,
                    enabled = inputText.isNotBlank(),
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (inputText.isNotBlank()) PrimaryIndigo else Color(0xFF2E384D))
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Send",
                        tint = if (inputText.isNotBlank()) Color.White else TextTertiary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
