package com.example.myapplication.feature.home

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.core.data.DemoScenarioController
import com.example.myapplication.core.data.DietRepository
import com.example.myapplication.core.data.HomeRepository
import com.example.myapplication.core.data.MemberRepository
import com.example.myapplication.core.data.ProgressRepository
import com.example.myapplication.core.data.WorkoutRepository
import com.example.myapplication.core.model.DietDailySnapshot
import com.example.myapplication.core.model.HomeExtraSnapshot
import com.example.myapplication.core.model.MealEntry
import com.example.myapplication.core.model.MemberProfile
import com.example.myapplication.core.model.ProgressSnapshot
import com.example.myapplication.core.model.TrainerNote
import com.example.myapplication.core.model.UiDataState
import com.example.myapplication.core.model.WorkoutPlanItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class HomeUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val isOffline: Boolean = false,
    val member: MemberProfile? = null,
    val todaysWorkout: WorkoutPlanItem? = null,
    val diet: DietDailySnapshot? = null,
    val nextMeal: MealEntry? = null,
    val latestTrainerNote: TrainerNote? = null,
    val progress: ProgressSnapshot? = null,
    val extras: HomeExtraSnapshot? = null,
    val weeklyMinutesDone: Int = 0,
    val weeklySessionsDone: Int = 0,
    val selectedDayId: String? = null,
    val feedbackMessage: String? = null,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val memberRepository: MemberRepository,
    private val workoutRepository: WorkoutRepository,
    private val dietRepository: DietRepository,
    private val progressRepository: ProgressRepository,
    private val homeRepository: HomeRepository,
    private val scenarioController: DemoScenarioController,
) : ViewModel() {

    private val _isRefreshing = MutableStateFlow(false)
    private val _selectedDayId = MutableStateFlow<String?>(null)
    private val _feedback = MutableStateFlow<String?>(null)

    private data class CoreTuple(
        val member: UiDataState<MemberProfile>,
        val workouts: UiDataState<List<WorkoutPlanItem>>,
        val diet: UiDataState<DietDailySnapshot>,
        val progress: UiDataState<ProgressSnapshot>,
        val notes: List<TrainerNote>,
    )

    private data class UiTuple(
        val extras: HomeExtraSnapshot,
        val refreshing: Boolean,
        val selectedDayId: String?,
        val feedback: String?,
    )

    val uiState: StateFlow<HomeUiState> = combine(
        combine(
            memberRepository.memberState,
            workoutRepository.planState,
            dietRepository.dietState,
            progressRepository.progressState,
            memberRepository.trainerNotes,
        ) { m, w, d, p, n -> CoreTuple(m, w, d, p, n) },
        combine(
            homeRepository.homeExtras,
            _isRefreshing,
            _selectedDayId,
            _feedback,
        ) { ex, ref, day, msg -> UiTuple(ex, ref, day, msg) },
    ) { core, ui ->
        when {
            core.member is UiDataState.Loading ||
                core.workouts is UiDataState.Loading ||
                core.diet is UiDataState.Loading ||
                core.progress is UiDataState.Loading -> HomeUiState(isLoading = true)

            core.member is UiDataState.Error -> HomeUiState(isLoading = false, errorMessage = core.member.message)
            core.workouts is UiDataState.Error -> HomeUiState(isLoading = false, errorMessage = core.workouts.message)
            core.diet is UiDataState.Error -> HomeUiState(isLoading = false, errorMessage = core.diet.message)
            core.progress is UiDataState.Error -> HomeUiState(isLoading = false, errorMessage = core.progress.message)

            else -> {
                val member = (core.member as UiDataState.Success).data
                val plans = (core.workouts as UiDataState.Success).data
                val diet = (core.diet as UiDataState.Success).data
                val progress = (core.progress as UiDataState.Success).data
                val isOffline = core.member.isOffline || core.workouts.isOffline || core.diet.isOffline || core.progress.isOffline

                val today = plans.firstOrNull { it.isScheduledToday } ?: plans.firstOrNull()
                val nextMeal = diet.meals.firstOrNull { !it.isLogged }
                val minutesDone = progress.weeklyAdherence.sumOf { it.workoutMinutes }
                val sessionsDone = progress.weeklyAdherence.count { it.workoutMinutes > 0 }

                HomeUiState(
                    isLoading = false,
                    isRefreshing = ui.refreshing,
                    isOffline = isOffline,
                    member = member,
                    todaysWorkout = today,
                    diet = diet,
                    nextMeal = nextMeal,
                    latestTrainerNote = if (member.assignedTrainer != null) core.notes.firstOrNull() else null,
                    progress = progress,
                    extras = ui.extras,
                    weeklyMinutesDone = minutesDone,
                    weeklySessionsDone = sessionsDone,
                    selectedDayId = ui.selectedDayId,
                    feedbackMessage = ui.feedback,
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(isLoading = true),
    )

    fun retry() = scenarioController.retry()

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            delay(600L)
            _isRefreshing.value = false
            _feedback.value = "Home updated"
        }
    }

    fun selectDay(dayId: String) {
        _selectedDayId.value = dayId
    }

    fun addWater() {
        viewModelScope.launch {
            dietRepository.adjustWater(1)
            _feedback.value = "Added 1 glass of water"
        }
    }

    fun logWeight(weightKg: Float) {
        if (weightKg !in 25f..300f) return
        viewModelScope.launch {
            progressRepository.logWeight(weightKg, "Now")
            _feedback.value = "Logged weight: $weightKg kg"
        }
    }

    fun toggleCheckIn() {
        viewModelScope.launch {
            val wasCheckedIn = uiState.value.extras?.isCheckedInToday == true
            homeRepository.toggleCheckIn()
            _feedback.value = if (wasCheckedIn) "Checked out of gym" else "Checked in at your branch"
        }
    }

    fun markMealEaten(mealId: String) {
        viewModelScope.launch {
            dietRepository.toggleMealLogged(mealId)
            _feedback.value = "Meal marked as eaten"
        }
    }

    fun toggleClassBooking() {
        viewModelScope.launch {
            val wasBooked = uiState.value.extras?.upcomingClass?.isBooked == true
            homeRepository.toggleClassBooking()
            _feedback.value = if (wasBooked) "Class booking cancelled" else "Class booked"
        }
    }

    fun markWorkoutStarted() {
        viewModelScope.launch { homeRepository.markWorkoutStarted() }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            homeRepository.markAllNotificationsRead()
            _feedback.value = "All notifications marked read"
        }
    }

    fun sendTrainerMessage(text: String) {
        viewModelScope.launch {
            homeRepository.sendTrainerMessage(text)
            _feedback.value = "Message sent to coach"
        }
    }

    fun consumeFeedback() {
        _feedback.value = null
    }
}
