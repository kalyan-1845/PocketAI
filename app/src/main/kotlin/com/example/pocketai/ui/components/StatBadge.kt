package com.example.pocketai.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pocketai.ui.theme.EmeraldSuccess
import com.example.pocketai.ui.theme.PrimaryIndigo
import com.example.pocketai.ui.theme.SecondaryCyan
import com.example.pocketai.ui.theme.TextPrimary
import com.example.pocketai.ui.theme.TextSecondary
import java.util.Locale

/**
 * Chip presenting live generation telemetry: tokens/sec, latency, model used.
 */
@Composable
fun StatBadge(
    tokensPerSecond: Float,
    latencyMs: Long,
    modelName: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF141A26))
            .border(1.dp, Color(0xFF232D3F), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Model name pill
        Text(
            text = modelName,
            color = SecondaryCyan,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )

        // Tokens/sec badge
        if (tokensPerSecond > 0f) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(EmeraldSuccess)
                )
                Text(
                    text = String.format(Locale.US, "%.1f T/s", tokensPerSecond),
                    color = EmeraldSuccess,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Latency
        if (latencyMs > 0L) {
            Text(
                text = "${latencyMs}ms",
                color = TextSecondary,
                fontSize = 11.sp
            )
        }
    }
}

/**
 * Subtle pulsing indicator during token generation.
 */
@Composable
fun TypingIndicator(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "pulse")
    val alpha1 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
        label = "alpha1"
    )
    val alpha2 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600, delayMillis = 200), RepeatMode.Reverse),
        label = "alpha2"
    )
    val alpha3 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600, delayMillis = 400), RepeatMode.Reverse),
        label = "alpha3"
    )

    Row(
        modifier = modifier.padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(7.dp).clip(CircleShape).alpha(alpha1).background(PrimaryIndigo))
        Box(modifier = Modifier.size(7.dp).clip(CircleShape).alpha(alpha2).background(PrimaryIndigo))
        Box(modifier = Modifier.size(7.dp).clip(CircleShape).alpha(alpha3).background(PrimaryIndigo))
    }
}
