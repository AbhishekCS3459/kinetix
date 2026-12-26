package com.example.myapplication.feature.diet

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.core.data.DemoScenarioController
import com.example.myapplication.core.data.DietFixtures
import com.example.myapplication.core.data.DietRepository
import com.example.myapplication.core.data.QuickFoodOption
import com.example.myapplication.core.model.DietDailySnapshot
import com.example.myapplication.core.model.MealSlot
import com.example.myapplication.core.model.UiDataState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class DietDayChip(
    val id: String,
    val dayShort: String,
    val dayNumber: String,
    val isToday: Boolean = false,
)

@Immutable
data class DietUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val isOffline: Boolean = false,
    val snapshot: DietDailySnapshot? = null,
    val days: List<DietDayChip> = defaultDays,
    val selectedDayId: String = "sat26",
    val skippedMealIds: Set<String> = emptySet(),
    val isCoachNoteExpanded: Boolean = true,
    val weeklyAdherence: List<Pair<String, Int>> = DietFixtures.weeklyAdherencePercent,
    val lastUndoAction: DietUndoAction? = null,
    val feedbackMessage: String? = null,
)

sealed interface DietUndoAction {
    data class WaterDelta(val delta: Int) : DietUndoAction
    data class ToggleMeal(val mealId: String) : DietUndoAction
    data class UnskipMeal(val mealId: String) : DietUndoAction
}

private val defaultDays = listOf(
    DietDayChip("wed23", "W", "23"),
    DietDayChip("thu24", "T", "24"),
    DietDayChip("fri25", "F", "25"),
    DietDayChip("sat26", "S", "26", isToday = true),
    DietDayChip("sun27", "S", "27"),
    DietDayChip("mon28", "M", "28"),
    DietDayChip("tue29", "T", "29"),
)

@Immutable
data class LogMealFormState(
    val slot: MealSlot = MealSlot.SNACK,
    val searchQuery: String = "",
    val selectedQuickFood: QuickFoodOption? = null,
    val servings: Float = 1f,
    val title: String = "",
    val kcalText: String = "320",
    val proteinText: String = "24",
    val carbsText: String = "30",
    val fatsText: String = "10",
    val validationError: String? = null,
    val saved: Boolean = false,
) {
    val filteredFoods: List<QuickFoodOption>
        get() {
            val q = searchQuery.trim().lowercase()
            if (q.isEmpty()) return DietFixtures.quickFoods
            return DietFixtures.quickFoods.filter { it.name.lowercase().contains(q) }
        }
}

@HiltViewModel
class DietViewModel @Inject constructor(
    private val dietRepository: DietRepository,
    private val scenarioController: DemoScenarioController,
) : ViewModel() {

    private val _selectedDayId = MutableStateFlow("sat26")
    private val _skippedIds = MutableStateFlow<Set<String>>(emptySet())
    private val _coachExpanded = MutableStateFlow(true)
    private val _undo = MutableStateFlow<Pair<String, DietUndoAction>?>(null)

    val uiState: StateFlow<DietUiState> = combine(
        dietRepository.dietState,
        _selectedDayId,
        _skippedIds,
        _coachExpanded,
        _undo,
    ) { state, dayId, skipped, expanded, undoPair ->
        when (state) {
            is UiDataState.Loading -> DietUiState(isLoading = true, selectedDayId = dayId)
            is UiDataState.Error -> DietUiState(isLoading = false, errorMessage = state.message, selectedDayId = dayId)
            is UiDataState.Success -> DietUiState(
                isLoading = false,
                isOffline = state.isOffline,
                snapshot = state.data,
                selectedDayId = dayId,
                skippedMealIds = skipped,
                isCoachNoteExpanded = expanded,
                feedbackMessage = undoPair?.first,
                lastUndoAction = undoPair?.second,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DietUiState(isLoading = true),
    )

    private val _logForm = MutableStateFlow(LogMealFormState())
    val logForm: StateFlow<LogMealFormState> = _logForm.asStateFlow()

    fun retry() = scenarioController.retry()

    fun selectDay(dayId: String) {
        _selectedDayId.value = dayId
    }

    fun toggleCoachNote() {
        _coachExpanded.update { !it }
    }

    fun toggleMealLogged(mealId: String) {
        viewModelScope.launch {
            _skippedIds.update { it - mealId }
            dietRepository.toggleMealLogged(mealId)
            _undo.value = "Meal updated" to DietUndoAction.ToggleMeal(mealId)
        }
    }

    fun skipMeal(mealId: String) {
        _skippedIds.update { it + mealId }
        _undo.value = "Meal marked skipped" to DietUndoAction.UnskipMeal(mealId)
    }

    fun adjustWater(delta: Int) {
        viewModelScope.launch {
            dietRepository.adjustWater(delta)
            _undo.value = (if (delta > 0) "Added 1 glass of water" else "Removed 1 glass") to DietUndoAction.WaterDelta(-delta)
        }
    }

    fun undoLastAction() {
        val action = _undo.value?.second ?: return
        _undo.value = null
        viewModelScope.launch {
            when (action) {
                is DietUndoAction.WaterDelta -> dietRepository.adjustWater(action.delta)
                is DietUndoAction.ToggleMeal -> dietRepository.toggleMealLogged(action.mealId)
                is DietUndoAction.UnskipMeal -> _skippedIds.update { it - action.mealId }
            }
        }
    }

    fun consumeFeedback() {
        _undo.value = null
    }

    fun applySubstitution(mealId: String, foodId: String, substitutionId: String) {
        viewModelScope.launch {
            dietRepository.applySubstitution(mealId, foodId, substitutionId)
            _undo.value = "Substitution applied" to DietUndoAction.ToggleMeal(mealId)
        }
    }

    fun deleteCustomMeal(mealId: String) {
        viewModelScope.launch { dietRepository.deleteCustomMeal(mealId) }
    }

    fun updateLogSlot(slot: MealSlot) = _logForm.update { it.copy(slot = slot) }
    fun updateSearchQuery(query: String) = _logForm.update { it.copy(searchQuery = query) }
    fun updateServings(delta: Float) = _logForm.update { form ->
        val next = (form.servings + delta).coerceIn(0.5f, 3f)
        val qf = form.selectedQuickFood
        if (qf != null) {
            form.copy(
                servings = next,
                kcalText = (qf.kcal * next).toInt().toString(),
                proteinText = (qf.protein * next).toInt().toString(),
                carbsText = (qf.carbs * next).toInt().toString(),
                fatsText = (qf.fats * next).toInt().toString(),
            )
        } else {
            form.copy(servings = next)
        }
    }

    fun selectQuickFood(food: QuickFoodOption) = _logForm.update { form ->
        val s = form.servings
        form.copy(
            selectedQuickFood = food,
            title = food.name,
            kcalText = (food.kcal * s).toInt().toString(),
            proteinText = (food.protein * s).toInt().toString(),
            carbsText = (food.carbs * s).toInt().toString(),
            fatsText = (food.fats * s).toInt().toString(),
            validationError = null,
        )
    }

    fun updateLogTitle(value: String) = _logForm.update { it.copy(title = value, selectedQuickFood = null, validationError = null) }
    fun updateLogKcal(value: String) = _logForm.update { it.copy(kcalText = value.filter { c -> c.isDigit() }.take(4), validationError = null) }
    fun updateLogProtein(value: String) = _logForm.update { it.copy(proteinText = value.filter { c -> c.isDigit() }.take(3)) }
    fun updateLogCarbs(value: String) = _logForm.update { it.copy(carbsText = value.filter { c -> c.isDigit() }.take(3)) }
    fun updateLogFats(value: String) = _logForm.update { it.copy(fatsText = value.filter { c -> c.isDigit() }.take(3)) }

    fun resetLogForm() {
        _logForm.value = LogMealFormState()
    }

    fun submitCustomMeal() {
        val form = _logForm.value
        val title = form.title.trim()
        val kcal = form.kcalText.toIntOrNull()
        if (title.length < 2) {
            _logForm.update { it.copy(validationError = "Please enter or pick a meal name.") }
            return
        }
        if (kcal == null || kcal <= 0) {
            _logForm.update { it.copy(validationError = "Enter calories greater than 0.") }
            return
        }

        viewModelScope.launch {
            dietRepository.addCustomMeal(
                slot = form.slot,
                title = title,
                kcal = kcal,
                protein = form.proteinText.toIntOrNull() ?: 0,
                carbs = form.carbsText.toIntOrNull() ?: 0,
                fats = form.fatsText.toIntOrNull() ?: 0,
            )
            _logForm.update { it.copy(saved = true) }
        }
    }
}
