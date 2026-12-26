package com.example.myapplication.feature.workout

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.core.data.DemoScenarioController
import com.example.myapplication.core.data.WorkoutFixtures
import com.example.myapplication.core.data.WorkoutRepository
import com.example.myapplication.core.model.ActiveWorkoutSummary
import com.example.myapplication.core.model.LoggedSet
import com.example.myapplication.core.model.PersonalRecord
import com.example.myapplication.core.model.TrainingProgramSummary
import com.example.myapplication.core.model.UiDataState
import com.example.myapplication.core.model.WorkoutPlanItem
import com.example.myapplication.core.model.WorkoutSessionRecord
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class WorkoutHubTab(val label: String) {
    PLAN("Plan"),
    SCHEDULE("Schedule"),
    HISTORY("History"),
}

enum class ScheduleViewMode(val label: String) {
    WEEK("Week"),
    MONTH("Month"),
}

@Immutable
data class WorkoutHubUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val isOffline: Boolean = false,
    val selectedTab: WorkoutHubTab = WorkoutHubTab.PLAN,
    val scheduleMode: ScheduleViewMode = ScheduleViewMode.WEEK,
    val selectedDateOfMonth: Int = 26,
    val programSummary: TrainingProgramSummary = WorkoutFixtures.programSummary,
    val plans: List<WorkoutPlanItem> = emptyList(),
    val history: List<WorkoutSessionRecord> = emptyList(),
    val personalRecords: List<PersonalRecord> = WorkoutFixtures.personalRecords,
    val streakDays: Int = 6,
    val hasStartedToday: Boolean = false,
)

@Immutable
data class ActiveSessionUiState(
    val workout: WorkoutPlanItem? = null,
    val setsByExercise: Map<String, List<LoggedSet>> = emptyMap(),
    val elapsedSeconds: Int = 0,
    val restSecondsRemaining: Int = 0,
    val restTotalSeconds: Int = 0,
    val isTimerPaused: Boolean = false,
    val summary: ActiveWorkoutSummary? = null,
) {
    val totalSets: Int get() = setsByExercise.values.sumOf { it.size }
    val completedSets: Int get() = setsByExercise.values.sumOf { list -> list.count { it.completed } }
    val totalVolumeKg: Int
        get() = setsByExercise.values.flatten()
            .filter { it.completed }
            .sumOf { (it.weightKg * it.reps).toInt() }
}

@HiltViewModel
class WorkoutViewModel @Inject constructor(
    private val workoutRepository: WorkoutRepository,
    private val scenarioController: DemoScenarioController,
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(WorkoutHubTab.PLAN)
    private val _scheduleMode = MutableStateFlow(ScheduleViewMode.WEEK)
    private val _selectedDate = MutableStateFlow(26)
    private val _hasStartedToday = MutableStateFlow(false)
    private val _activeSession = MutableStateFlow(ActiveSessionUiState())
    val activeSession: StateFlow<ActiveSessionUiState> = _activeSession.asStateFlow()

    private var timerJob: Job? = null

    val uiState: StateFlow<WorkoutHubUiState> = combine(
        combine(
            workoutRepository.planState,
            workoutRepository.history,
            _selectedTab,
        ) { p, h, t -> Triple(p, h, t) },
        combine(
            _scheduleMode,
            _selectedDate,
            _hasStartedToday,
        ) { m, d, s -> Triple(m, d, s) },
    ) { (planState, history, tab), (mode, date, started) ->
        when (planState) {
            is UiDataState.Loading -> WorkoutHubUiState(isLoading = true, selectedTab = tab, scheduleMode = mode, selectedDateOfMonth = date)
            is UiDataState.Error -> WorkoutHubUiState(isLoading = false, errorMessage = planState.message, selectedTab = tab, scheduleMode = mode, selectedDateOfMonth = date)
            is UiDataState.Success -> {
                val doneCount = planState.data.count { it.isCompletedThisWeek }
                WorkoutHubUiState(
                    isLoading = false,
                    isOffline = planState.isOffline,
                    selectedTab = tab,
                    scheduleMode = mode,
                    selectedDateOfMonth = date,
                    programSummary = WorkoutFixtures.programSummary.copy(
                        completedThisWeek = doneCount.coerceAtLeast(WorkoutFixtures.programSummary.completedThisWeek),
                    ),
                    plans = planState.data,
                    history = history,
                    personalRecords = WorkoutFixtures.personalRecords,
                    hasStartedToday = started,
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WorkoutHubUiState(isLoading = true),
    )

    fun selectTab(tab: WorkoutHubTab) {
        _selectedTab.value = tab
    }

    fun selectScheduleMode(mode: ScheduleViewMode) {
        _scheduleMode.value = mode
    }

    fun selectDate(dayOfMonth: Int) {
        _selectedDate.value = dayOfMonth
    }

    fun retry() = scenarioController.retry()

    fun findWorkout(workoutId: String): WorkoutPlanItem? =
        uiState.value.plans.firstOrNull { it.id == workoutId }

    fun startSession(workoutId: String) {
        val current = _activeSession.value
        if (current.workout?.id == workoutId && current.summary == null) return

        val workout = findWorkout(workoutId) ?: return
        if (workout.isScheduledToday) _hasStartedToday.value = true

        val initialSets = workout.exercises.associate { ex ->
            val defaultReps = ex.targetReps.filter { it.isDigit() }.take(2).toIntOrNull() ?: 10
            ex.id to List(ex.sets) { idx ->
                LoggedSet(
                    exerciseId = ex.id,
                    setIndex = idx,
                    weightKg = ex.targetWeightKg,
                    reps = defaultReps,
                    completed = false,
                )
            }
        }
        _activeSession.value = ActiveSessionUiState(
            workout = workout,
            setsByExercise = initialSets,
        )
        startTicker()
    }

    private fun startTicker() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1_000L)
                _activeSession.update { state ->
                    if (state.isTimerPaused || state.summary != null) {
                        state
                    } else {
                        state.copy(
                            elapsedSeconds = state.elapsedSeconds + 1,
                            restSecondsRemaining = (state.restSecondsRemaining - 1).coerceAtLeast(0),
                        )
                    }
                }
            }
        }
    }

    fun toggleSetCompleted(exerciseId: String, setIndex: Int) {
        val restSec = _activeSession.value.workout?.exercises
            ?.firstOrNull { it.id == exerciseId }?.restSeconds ?: 60

        _activeSession.update { state ->
            val updated = state.setsByExercise[exerciseId]?.map { set ->
                if (set.setIndex == setIndex) set.copy(completed = !set.completed) else set
            } ?: return@update state
            val nowCompleted = updated.firstOrNull { it.setIndex == setIndex }?.completed == true
            state.copy(
                setsByExercise = state.setsByExercise + (exerciseId to updated),
                restSecondsRemaining = if (nowCompleted) restSec else state.restSecondsRemaining,
                restTotalSeconds = if (nowCompleted) restSec else state.restTotalSeconds,
            )
        }
    }

    fun adjustSetWeight(exerciseId: String, setIndex: Int, deltaKg: Float) {
        _activeSession.update { state ->
            val updated = state.setsByExercise[exerciseId]?.map { set ->
                if (set.setIndex == setIndex) {
                    set.copy(weightKg = (set.weightKg + deltaKg).coerceAtLeast(0f))
                } else set
            } ?: return@update state
            state.copy(setsByExercise = state.setsByExercise + (exerciseId to updated))
        }
    }

    fun adjustSetReps(exerciseId: String, setIndex: Int, deltaReps: Int) {
        _activeSession.update { state ->
            val updated = state.setsByExercise[exerciseId]?.map { set ->
                if (set.setIndex == setIndex) {
                    set.copy(reps = (set.reps + deltaReps).coerceIn(1, 100))
                } else set
            } ?: return@update state
            state.copy(setsByExercise = state.setsByExercise + (exerciseId to updated))
        }
    }

    fun skipRest() {
        _activeSession.update { it.copy(restSecondsRemaining = 0) }
    }

    fun togglePause() {
        _activeSession.update { it.copy(isTimerPaused = !it.isTimerPaused) }
    }

    fun finishSession(): ActiveWorkoutSummary? {
        val state = _activeSession.value
        val workout = state.workout ?: return null
        timerJob?.cancel()

        val completed = state.completedSets.coerceAtLeast(0)
        val total = state.totalSets.coerceAtLeast(1)
        val ratio = completed.toFloat() / total.toFloat()
        val calories = (workout.estimatedKcal * ratio).toInt().coerceAtLeast(if (completed > 0) 45 else 0)

        val summary = ActiveWorkoutSummary(
            workoutId = workout.id,
            workoutTitle = workout.title,
            durationSeconds = state.elapsedSeconds.coerceAtLeast(60),
            caloriesBurned = calories,
            completedSets = completed,
            totalSets = total,
            totalVolumeKg = state.totalVolumeKg,
            personalRecords = if (completed >= total / 2) 1 else 0,
        )
        _activeSession.update { it.copy(summary = summary, restSecondsRemaining = 0) }

        viewModelScope.launch {
            workoutRepository.recordSession(summary, workout)
        }
        return summary
    }

    fun clearActiveSession() {
        timerJob?.cancel()
        _activeSession.value = ActiveSessionUiState()
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
