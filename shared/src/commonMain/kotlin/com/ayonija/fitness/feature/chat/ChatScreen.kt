package com.ayonija.fitness.feature.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.ayonija.fitness.feature.chat.domain.AssistantEngine
import com.ayonija.fitness.feature.chat.domain.AssistantFacts
import com.ayonija.fitness.feature.history.domain.ObserveHistoryUseCase
import com.ayonija.fitness.feature.hydration.domain.ObserveTodayWaterUseCase
import com.ayonija.fitness.feature.hydration.domain.WaterRules
import com.ayonija.fitness.feature.nutrition.domain.ObserveNutritionPlanUseCase
import com.ayonija.fitness.feature.nutrition.domain.ObserveTodayDiaryUseCase
import com.ayonija.fitness.feature.profile.domain.ObserveProfileUseCase
import com.ayonija.fitness.feature.progress.domain.ObserveWeightSummaryUseCase
import com.ayonija.fitness.feature.progress.domain.WeightRange
import com.ayonija.fitness.feature.settings.domain.SettingsRepository
import com.ayonija.fitness.feature.workout.domain.ObserveWeekUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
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

data class ChatMessage(val fromUser: Boolean, val text: String)

private const val GREETING = "Hello! I'm your FitMate assistant. Ask me about your calories, workout, water, streak or weight."

/**
 * Rule-based assistant. It reads your own data when you send a message and answers with [AssistantEngine];
 * nothing is sent anywhere and nothing is made up.
 */
class ChatViewModel(
    private val profile: ObserveProfileUseCase,
    private val plan: ObserveNutritionPlanUseCase,
    private val diary: ObserveTodayDiaryUseCase,
    private val water: ObserveTodayWaterUseCase,
    private val week: ObserveWeekUseCase,
    private val history: ObserveHistoryUseCase,
    private val weight: ObserveWeightSummaryUseCase,
    private val settings: SettingsRepository,
) : ViewModel() {
    private val _messages = MutableStateFlow(listOf(ChatMessage(false, GREETING)))
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    fun send(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        _messages.update { it + ChatMessage(true, trimmed) }
        viewModelScope.launch {
            val reply = runCatching { AssistantEngine.reply(trimmed, facts()) }
                .getOrElse { "Sorry, I couldn't read your data just now. Please try again." }
            _messages.update { it + ChatMessage(false, reply) }
        }
    }

    private suspend fun facts() = AssistantFacts(
        profile = profile().first(),
        targets = plan().first()?.active,
        diary = diary().first(),
        waterMl = water().first().sumOf { it.amountMl },
        waterGoalMl = WaterRules.DEFAULT_GOAL_ML,
        week = week().first(),
        history = history().first(),
        weight = weight(WeightRange.MONTH).first(),
        units = settings.settings.first().units,
    )
}

private val suggestions = AssistantEngine.SUGGESTIONS

@Composable
fun ChatScreen(onBack: () -> Unit, viewModel: ChatViewModel = koinViewModel()) {
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    fun send(text: String) {
        if (text.isBlank()) return
        viewModel.send(text)
        input = ""
    }

    LaunchedEffect(messages.size) { listState.animateScrollToItem(messages.lastIndex) }

    Column(Modifier.fillMaxSize().imePadding().padding(horizontal = Spacing.lg)) {
        ScreenHeader("FitMate Assistant 🤖", onBack = onBack)
        LazyColumn(Modifier.weight(1f), state = listState, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            items(messages) { Bubble(it) }
        }
        Row(Modifier.padding(vertical = Spacing.sm).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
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
