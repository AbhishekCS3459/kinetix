package com.example.myapplication.feature.onboarding

import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.core.data.MemberRepository
import com.example.myapplication.core.model.DietPreference
import com.example.myapplication.core.model.ExperienceLevel
import com.example.myapplication.core.model.FitnessGoal
import com.example.myapplication.core.model.GymBranch
import com.example.myapplication.core.model.Trainer
import com.example.myapplication.core.model.UnitSystem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject
import kotlin.math.roundToInt

enum class OnboardingStep(val number: Int, val title: String) {
    WELCOME(0, "Welcome"),
    JOIN(1, "Join"),
    CONFIRM_GYM(2, "Confirm Gym"),
    GOAL(3, "Goal & Level"),
    ABOUT_YOU(4, "About You"),
    DIET(5, "Diet & Allergies"),
    COACH_MEMBERSHIP(6, "Coach & Membership"),
    SUMMARY(7, "Review Summary"),
}

enum class EatingStyle(val label: String) {
    BALANCED("Balanced"),
    VEGETARIAN("Vegetarian"),
    VEGAN("Vegan"),
    PESCATARIAN("Pescatarian"),
}

val COMMON_ALLERGIES = listOf("Peanuts", "Dairy", "Eggs", "Shellfish", "Soy", "Tree Nuts")

@Immutable
data class OnboardingUiState(
    val step: OnboardingStep = OnboardingStep.WELCOME,
    val welcomeSlideIndex: Int = 0,
    val isJoinCodeMode: Boolean = true,
    val joinCode: String = "",
    val email: String = "",
    val password: String = "",
    val showBranchSearch: Boolean = false,
    val branchSearchQuery: String = "",
    val branches: List<GymBranch> = emptyList(),
    val selectedBranchId: String = "",
    val selectedGoal: FitnessGoal = FitnessGoal.BUILD_MUSCLE,
    val selectedLevel: ExperienceLevel = ExperienceLevel.INTERMEDIATE,
    val fullName: String = "",
    val phone: String = "",
    val ageText: String = "",
    val heightText: String = "",
    val weightText: String = "",
    val unitSystem: UnitSystem = UnitSystem.METRIC,
    val eatingStyle: EatingStyle = EatingStyle.BALANCED,
    val highProteinOptional: Boolean = false,
    val glutenFreeOptional: Boolean = false,
    val noAllergies: Boolean = false,
    val allergyInput: String = "",
    val allergies: List<String> = emptyList(),
    val acceptedNutritionDisclaimer: Boolean = false,
    val trainers: List<Trainer> = emptyList(),
    val selectedTrainerId: String? = null,
    val validationError: String? = null,
    val isCompleted: Boolean = false,
) {
    val selectedBranch: GymBranch? get() = branches.firstOrNull { it.id == selectedBranchId }
    val selectedTrainer: Trainer? get() = trainers.firstOrNull { it.id == selectedTrainerId }

    val filteredBranches: List<GymBranch>
        get() {
            val q = branchSearchQuery.trim().lowercase()
            if (q.isEmpty()) return branches
            return branches.filter {
                it.branchName.lowercase().contains(q) ||
                    it.address.lowercase().contains(q) ||
                    it.gymName.lowercase().contains(q)
            }
        }

    val joinError: String?
        get() = if (isJoinCodeMode) {
            if (joinCode.isNotEmpty() && joinCode.trim().length < 4) "Code must be at least 4 characters." else null
        } else {
            if (email.isNotEmpty() && !email.contains("@")) "Enter a valid email address." else null
        }

    val nameError: String?
        get() = if (fullName.isNotEmpty() && fullName.trim().length < 2) "Enter at least 2 characters." else null

    val phoneError: String?
        get() = if (phone.isNotEmpty() && phone.length < 10) "Enter at least 10 digits." else null

    val ageError: String?
        get() {
            if (ageText.isEmpty()) return null
            val age = ageText.toIntOrNull()
            return if (age == null || age !in 13..100) "Age must be between 13 and 100." else null
        }

    val heightError: String?
        get() {
            if (heightText.isEmpty()) return null
            val h = heightText.toFloatOrNull()
            val valid = if (unitSystem == UnitSystem.METRIC) h != null && h in 100f..250f else h != null && h in 39f..98f
            return if (!valid) "Enter a valid height (${unitSystem.lengthUnit})." else null
        }

    val weightError: String?
        get() {
            if (weightText.isEmpty()) return null
            val w = weightText.toFloatOrNull()
            val valid = if (unitSystem == UnitSystem.METRIC) w != null && w in 25f..300f else w != null && w in 55f..660f
            return if (!valid) "Enter a valid weight (${unitSystem.weightUnit})." else null
        }

    val isCurrentStepValid: Boolean
        get() = when (step) {
            OnboardingStep.WELCOME -> true
            OnboardingStep.JOIN -> if (isJoinCodeMode) {
                joinCode.trim().length >= 4
            } else {
                email.contains("@") && email.contains(".")
            }
            OnboardingStep.CONFIRM_GYM -> selectedBranch != null
            OnboardingStep.GOAL -> true
            OnboardingStep.ABOUT_YOU -> {
                fullName.trim().length >= 2 &&
                    phone.length >= 10 &&
                    ageError == null && ageText.isNotEmpty() &&
                    heightError == null && heightText.isNotEmpty() &&
                    weightError == null && weightText.isNotEmpty()
            }
            OnboardingStep.DIET -> acceptedNutritionDisclaimer
            OnboardingStep.COACH_MEMBERSHIP -> true
            OnboardingStep.SUMMARY -> acceptedNutritionDisclaimer && selectedBranch != null
        }
}

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val memberRepository: MemberRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _uiState = MutableStateFlow(restoreState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                memberRepository.branches,
                memberRepository.trainers,
            ) { branches, trainers -> branches to trainers }
                .collect { (branches, trainers) ->
                    _uiState.update { state ->
                        state.copy(
                            branches = branches,
                            trainers = trainers,
                            selectedBranchId = state.selectedBranchId.ifBlank { branches.firstOrNull()?.id.orEmpty() },
                        )
                    }
                }
        }
    }

    private fun restoreState(): OnboardingUiState {
        val stepOrdinal = savedStateHandle.get<Int>("step") ?: 0
        val step = OnboardingStep.entries.getOrElse(stepOrdinal) { OnboardingStep.WELCOME }
        val unitOrdinal = savedStateHandle.get<Int>("unit") ?: 0
        val unit = UnitSystem.entries.getOrElse(unitOrdinal) { UnitSystem.METRIC }
        return OnboardingUiState(
            step = step,
            joinCode = savedStateHandle.get<String>("joinCode").orEmpty(),
            email = savedStateHandle.get<String>("email").orEmpty(),
            fullName = savedStateHandle.get<String>("fullName").orEmpty(),
            phone = savedStateHandle.get<String>("phone").orEmpty(),
            ageText = savedStateHandle.get<String>("ageText").orEmpty(),
            heightText = savedStateHandle.get<String>("heightText").orEmpty(),
            weightText = savedStateHandle.get<String>("weightText").orEmpty(),
            unitSystem = unit,
            selectedBranchId = savedStateHandle.get<String>("branchId").orEmpty(),
            acceptedNutritionDisclaimer = savedStateHandle.get<Boolean>("consent") ?: false,
        )
    }

    private fun persist(state: OnboardingUiState) {
        savedStateHandle["step"] = state.step.ordinal
        savedStateHandle["joinCode"] = state.joinCode
        savedStateHandle["email"] = state.email
        savedStateHandle["fullName"] = state.fullName
        savedStateHandle["phone"] = state.phone
        savedStateHandle["ageText"] = state.ageText
        savedStateHandle["heightText"] = state.heightText
        savedStateHandle["weightText"] = state.weightText
        savedStateHandle["unit"] = state.unitSystem.ordinal
        savedStateHandle["branchId"] = state.selectedBranchId
        savedStateHandle["consent"] = state.acceptedNutritionDisclaimer
    }

    private fun updateAndPersist(transform: (OnboardingUiState) -> OnboardingUiState) {
        _uiState.update { current ->
            transform(current).also(::persist)
        }
    }

    fun setWelcomeSlide(index: Int) = updateAndPersist { it.copy(welcomeSlideIndex = index.coerceIn(0, 2)) }
    fun setJoinCodeMode(isJoinCode: Boolean) = updateAndPersist { it.copy(isJoinCodeMode = isJoinCode, validationError = null) }
    fun updateJoinCode(value: String) = updateAndPersist { it.copy(joinCode = value.uppercase().take(16), validationError = null) }
    fun onQrCodeScanned(code: String) = updateAndPersist { it.copy(isJoinCodeMode = true, joinCode = code.uppercase(), validationError = null) }
    fun updateEmail(value: String) = updateAndPersist { it.copy(email = value.trim(), validationError = null) }
    fun updatePassword(value: String) = updateAndPersist { it.copy(password = value, validationError = null) }
    fun toggleBranchSearch(show: Boolean) = updateAndPersist { it.copy(showBranchSearch = show) }
    fun updateBranchSearch(query: String) = updateAndPersist { it.copy(branchSearchQuery = query) }
    fun selectBranch(branchId: String) = updateAndPersist { it.copy(selectedBranchId = branchId, showBranchSearch = false) }
    fun selectGoal(goal: FitnessGoal) = updateAndPersist { it.copy(selectedGoal = goal) }
    fun selectLevel(level: ExperienceLevel) = updateAndPersist { it.copy(selectedLevel = level) }
    fun updateFullName(value: String) = updateAndPersist { it.copy(fullName = value, validationError = null) }
    fun updatePhone(value: String) = updateAndPersist { it.copy(phone = value.filter(Char::isDigit).take(12), validationError = null) }
    fun updateAge(value: String) = updateAndPersist { it.copy(ageText = value.filter(Char::isDigit).take(3), validationError = null) }
    fun updateHeight(value: String) = updateAndPersist { it.copy(heightText = value.filter { c -> c.isDigit() || c == '.' }.take(5), validationError = null) }
    fun updateWeight(value: String) = updateAndPersist { it.copy(weightText = value.filter { c -> c.isDigit() || c == '.' }.take(5), validationError = null) }

    fun updateUnitSystem(newUnit: UnitSystem) = updateAndPersist { state ->
        if (state.unitSystem == newUnit) return@updateAndPersist state
        val h = state.heightText.toFloatOrNull()
        val w = state.weightText.toFloatOrNull()
        val convertedHeight = h?.let {
            if (newUnit == UnitSystem.IMPERIAL) String.format(Locale.US, "%.1f", it / 2.54f)
            else (it * 2.54f).roundToInt().toString()
        } ?: state.heightText
        val convertedWeight = w?.let {
            if (newUnit == UnitSystem.IMPERIAL) String.format(Locale.US, "%.1f", it * 2.20462f)
            else String.format(Locale.US, "%.1f", it / 2.20462f)
        } ?: state.weightText
        state.copy(unitSystem = newUnit, heightText = convertedHeight, weightText = convertedWeight)
    }

    fun selectEatingStyle(style: EatingStyle) = updateAndPersist { it.copy(eatingStyle = style) }
    fun toggleHighProtein(enabled: Boolean) = updateAndPersist { it.copy(highProteinOptional = enabled) }
    fun toggleGlutenFree(enabled: Boolean) = updateAndPersist { it.copy(glutenFreeOptional = enabled) }
    fun toggleNoAllergies(enabled: Boolean) = updateAndPersist {
        it.copy(noAllergies = enabled, allergies = if (enabled) emptyList() else it.allergies)
    }

    fun toggleCommonAllergy(allergy: String) = updateAndPersist { state ->
        val updated = if (allergy in state.allergies) state.allergies - allergy else state.allergies + allergy
        state.copy(allergies = updated, noAllergies = false)
    }

    fun updateAllergyInput(value: String) = updateAndPersist { it.copy(allergyInput = value) }
    fun addCustomAllergy() = updateAndPersist { state ->
        val cleaned = state.allergyInput.trim()
        if (cleaned.isEmpty() || state.allergies.any { it.equals(cleaned, ignoreCase = true) }) {
            state.copy(allergyInput = "")
        } else {
            state.copy(allergies = state.allergies + cleaned, noAllergies = false, allergyInput = "")
        }
    }

    fun removeAllergy(allergy: String) = updateAndPersist { state ->
        state.copy(allergies = state.allergies.filterNot { it == allergy })
    }

    fun setDisclaimerAccepted(accepted: Boolean) = updateAndPersist { it.copy(acceptedNutritionDisclaimer = accepted, validationError = null) }
    fun selectTrainer(trainerId: String?) = updateAndPersist { it.copy(selectedTrainerId = trainerId) }

    fun jumpToSignIn() = updateAndPersist {
        it.copy(step = OnboardingStep.JOIN, isJoinCodeMode = false, validationError = null)
    }

    fun jumpToStep(step: OnboardingStep) = updateAndPersist {
        it.copy(step = step, validationError = null)
    }

    fun goToNextStep() {
        val state = _uiState.value
        if (!state.isCurrentStepValid) {
            updateAndPersist { it.copy(validationError = "Please complete all required fields to continue.") }
            return
        }

        // Members signing in by email skip directly to Home
        if (state.step == OnboardingStep.JOIN && !state.isJoinCodeMode) {
            updateAndPersist { it.copy(isCompleted = true) }
            return
        }

        val entries = OnboardingStep.entries
        val nextIndex = entries.indexOf(state.step) + 1
        if (nextIndex < entries.size) {
            updateAndPersist { it.copy(step = entries[nextIndex], validationError = null) }
        } else {
            finishOnboarding()
        }
    }

    fun goToPreviousStep() {
        val entries = OnboardingStep.entries
        val prevIndex = entries.indexOf(_uiState.value.step) - 1
        if (prevIndex >= 0) {
            updateAndPersist { it.copy(step = entries[prevIndex], validationError = null) }
        }
    }

    private fun finishOnboarding() {
        val state = _uiState.value
        val branch = state.selectedBranch ?: return
        val heightCm = state.heightText.toFloatOrNull()?.let {
            if (state.unitSystem == UnitSystem.IMPERIAL) (it * 2.54f).roundToInt() else it.roundToInt()
        } ?: 178
        val weightKg = state.weightText.toFloatOrNull()?.let {
            if (state.unitSystem == UnitSystem.IMPERIAL) it / 2.20462f else it
        } ?: 74.6f

        val prefs = buildSet {
            when (state.eatingStyle) {
                EatingStyle.BALANCED -> add(DietPreference.NO_RESTRICTION)
                EatingStyle.VEGETARIAN -> add(DietPreference.VEGETARIAN)
                EatingStyle.VEGAN -> add(DietPreference.VEGAN)
                EatingStyle.PESCATARIAN -> add(DietPreference.PESCATARIAN)
            }
            if (state.highProteinOptional) add(DietPreference.HIGH_PROTEIN)
            if (state.glutenFreeOptional) add(DietPreference.GLUTEN_FREE)
        }

        viewModelScope.launch {
            memberRepository.completeOnboarding(
                fullName = state.fullName.trim(),
                email = state.email.trim(),
                phone = state.phone.trim(),
                age = state.ageText.toIntOrNull() ?: 27,
                heightCm = heightCm,
                weightKg = weightKg,
                unitSystem = state.unitSystem,
                goal = state.selectedGoal,
                experienceLevel = state.selectedLevel,
                dietPreferences = prefs,
                allergies = if (state.noAllergies) emptyList() else state.allergies,
                branch = branch,
                trainer = state.selectedTrainer,
                membershipPending = false,
            )
            updateAndPersist { it.copy(isCompleted = true) }
        }
    }
}
