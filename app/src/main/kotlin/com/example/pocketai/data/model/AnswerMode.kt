package com.example.pocketai.data.model

import kotlinx.serialization.Serializable

/**
 * Modes controlling the depth, length, and format of AI responses.
 */
@Serializable
enum class AnswerMode(
    val title: String,
    val icon: String,
    val description: String
) {
    BRIEF("Brief Answer", "⚡", "Concise, direct to the point"),
    DETAILED("Detailed Answer", "📚", "Full exam-ready explanation & complete solution"),
    SUMMARY("Summary Answer", "📝", "Key takeaways & bullet recap")
}
