package com.ayonija.fitness.feature.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ayonija.fitness.core.designsystem.PillShape
import com.ayonija.fitness.core.designsystem.Spacing
import com.ayonija.fitness.core.designsystem.components.FitTextField
import com.ayonija.fitness.core.designsystem.components.PrimaryButton
import com.ayonija.fitness.core.designsystem.components.ScreenHeader

private data class ChatMessage(val fromUser: Boolean, val text: String)

private val suggestions = listOf("Suggest a workout", "What should I eat?", "Hydration tips")

private const val PLACEHOLDER_REPLY =
    "I'm not connected yet, so I can't give real answers. 🙂 Soon I'll help with your workout plan, meals and water goals using your profile."

/** Chat UI only. There is no AI behind it yet; replies are a fixed placeholder, never made-up health advice. */
@Composable
fun ChatScreen(onBack: () -> Unit) {
    val messages = remember { mutableStateListOf(ChatMessage(false, "Hello! I'm your FitMate assistant. Ask me about workouts, meals or hydration.")) }
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    fun send(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        messages.add(ChatMessage(true, trimmed))
        messages.add(ChatMessage(false, PLACEHOLDER_REPLY))
        input = ""
    }

    LaunchedEffect(messages.size) { listState.animateScrollToItem(messages.lastIndex) }

    Column(Modifier.fillMaxSize().imePadding().padding(horizontal = Spacing.lg)) {
        ScreenHeader("FitMate Assistant 🤖", onBack = onBack)
        LazyColumn(Modifier.weight(1f), state = listState, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            items(messages) { Bubble(it) }
        }
        Row(Modifier.padding(vertical = Spacing.sm), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            suggestions.forEach { s ->
                Box(
                    Modifier.clip(PillShape).background(MaterialTheme.colorScheme.primaryContainer).clickable { send(s) }
                        .padding(horizontal = 12.dp, vertical = Spacing.sm),
                ) { Text(s, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, maxLines = 1, softWrap = false) }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm), modifier = Modifier.padding(bottom = Spacing.md)) {
            Box(Modifier.weight(1f)) { FitTextField(input, { input = it }, "Type a message", "💬") }
            Box(Modifier.width(96.dp)) { PrimaryButton("Send", { send(input) }, enabled = input.isNotBlank()) }
        }
    }
}

@Composable
private fun Bubble(message: ChatMessage) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start) {
        Box(
            Modifier.fillMaxWidth(0.8f).clip(RoundedCornerShape(18.dp))
                .background(if (message.fromUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                .padding(Spacing.md),
        ) {
            Text(
                message.text,
                fontSize = 15.sp,
                color = if (message.fromUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
