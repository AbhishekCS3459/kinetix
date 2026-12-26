package com.example.myapplication.feature.diet

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.core.data.DemoScenarioController
import com.example.myapplication.core.data.DietRepository
import com.example.myapplication.core.model.DietDailySnapshot
import com.example.myapplication.core.model.MealSlot
import com.example.myapplication.core.model.UiDataState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class DietUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val isOffline: Boolean = false,
    val snapshot: DietDailySnapshot? = null,
)

@Immutable
data class LogMealFormState(
    val slot: MealSlot = MealSlot.SNACK,
    val title: String = "",
    val kcalText: String = "320",
    val proteinText: String = "24",
    val carbsText: String = "30",
    val fatsText: String = "10",
    val validationError: String? = null,
    val saved: Boolean = false,
)

@HiltViewModel
class DietViewModel @Inject constructor(
    private val dietRepository: DietRepository,
    private val scenarioController: DemoScenarioController,
) : ViewModel() {

    val uiState: StateFlow<DietUiState> = dietRepository.dietState
        .map { state ->
            when (state) {
                is UiDataState.Loading -> DietUiState(isLoading = true)
                is UiDataState.Error -> DietUiState(isLoading = false, errorMessage = state.message)
                is UiDataState.Success -> DietUiState(
                    isLoading = false,
                    isOffline = state.isOffline,
                    snapshot = state.data,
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

    fun toggleMealLogged(mealId: String) {
        viewModelScope.launch { dietRepository.toggleMealLogged(mealId) }
    }

    fun adjustWater(delta: Int) {
        viewModelScope.launch { dietRepository.adjustWater(delta) }
    }

    fun applySubstitution(mealId: String, foodId: String, substitutionId: String) {
        viewModelScope.launch { dietRepository.applySubstitution(mealId, foodId, substitutionId) }
    }

    fun deleteCustomMeal(mealId: String) {
        viewModelScope.launch { dietRepository.deleteCustomMeal(mealId) }
    }

    fun updateLogSlot(slot: MealSlot) = _logForm.update { it.copy(slot = slot) }
    fun updateLogTitle(value: String) = _logForm.update { it.copy(title = value, validationError = null) }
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
            _logForm.update { it.copy(validationError = "Please enter a meal name.") }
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
