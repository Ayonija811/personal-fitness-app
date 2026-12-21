package com.ayonija.fitness.feature.workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ayonija.fitness.feature.history.domain.LogSessionUseCase
import com.ayonija.fitness.feature.workout.domain.ObserveWeekUseCase
import com.ayonija.fitness.feature.workout.domain.SessionPhase
import com.ayonija.fitness.feature.workout.domain.SessionProgress
import com.ayonija.fitness.feature.workout.domain.SessionResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SessionUiState(
    val loaded: Boolean = false,
    val title: String = "",
    val progress: SessionProgress? = null,
    val paused: Boolean = false,
    val elapsedSeconds: Int = 0,
    val weightKg: Double = 60.0,
    val result: SessionResult? = null,
)

sealed interface SessionEvent {
    data object CompleteSet : SessionEvent
    data object SkipRest : SessionEvent
    data object SkipExercise : SessionEvent
    data object TogglePause : SessionEvent
    data object FinishEarly : SessionEvent
}

class WorkoutSessionViewModel(
    private val observeWeek: ObserveWeekUseCase,
    private val logSession: LogSessionUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(SessionUiState())
    val state: StateFlow<SessionUiState> = _state.asStateFlow()
    private var started = false

    fun start(day: Int) {
        if (started) return
        started = true
        viewModelScope.launch {
            val week = observeWeek().first()
            val session = week?.week?.days?.getOrNull(day)?.session
            _state.value = SessionUiState(
                loaded = true,
                title = session?.type?.label ?: "",
                progress = session?.let { SessionProgress.start(it.exercises) },
                weightKg = week?.weightKg ?: 60.0,
            )
            launch {
                val result = _state.map { it.result }.filterNotNull().first()
                logSession(_state.value.title, result)
            }
            while (true) {
                delay(1000)
                _state.update { s ->
                    val p = s.progress
                    if (p == null || s.paused || p.phase == SessionPhase.FINISHED || s.result != null) s
                    else withProgress(s.copy(elapsedSeconds = s.elapsedSeconds + 1), p.tick())
                }
            }
        }
    }

    fun onEvent(event: SessionEvent) {
        _state.update { s ->
            val p = s.progress ?: return@update s
            when (event) {
                SessionEvent.CompleteSet -> withProgress(s, p.completeSet())
                SessionEvent.SkipRest -> withProgress(s, p.skipRest())
                SessionEvent.SkipExercise -> withProgress(s, p.skipExercise())
                SessionEvent.TogglePause -> s.copy(paused = !s.paused)
                SessionEvent.FinishEarly -> withProgress(s, p.finishNow())
            }
        }
    }

    /** Stores new progress and builds the result once the workout is over. */
    private fun withProgress(s: SessionUiState, p: SessionProgress): SessionUiState =
        if (p.phase == SessionPhase.FINISHED) s.copy(progress = p, result = p.result(s.elapsedSeconds, s.weightKg))
        else s.copy(progress = p)
}
