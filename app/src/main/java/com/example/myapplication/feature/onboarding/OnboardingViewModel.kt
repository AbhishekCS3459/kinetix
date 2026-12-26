package com.example.myapplication.feature.onboarding

import androidx.compose.runtime.Immutable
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
import javax.inject.Inject

enum class OnboardingStep(val title: String) {
    WELCOME("Welcome"),
    AUTH_JOIN("Sign In or Join"),
    GOAL("Your Goal"),
    PROFILE("Basic Profile"),
    DIET_PREFS("Diet & Allergies"),
    GYM_BRANCH("Gym & Branch"),
    TRAINER_MEMBERSHIP("Coach & Membership"),
}

@Immutable
data class OnboardingUiState(
    val step: OnboardingStep = OnboardingStep.WELCOME,
    val welcomeSlideIndex: Int = 0,
    val isJoinCodeMode: Boolean = true,
    val joinCode: String = "KX-IND-2026",
    val email: String = "aarav.mehta@example.com",
    val fullName: String = "Aarav Mehta",
    val phone: String = "9876543210",
    val ageText: String = "27",
    val heightText: String = "178",
    val weightText: String = "74.6",
    val unitSystem: UnitSystem = UnitSystem.METRIC,
    val selectedGoal: FitnessGoal = FitnessGoal.BUILD_MUSCLE,
    val selectedLevel: ExperienceLevel = ExperienceLevel.INTERMEDIATE,
    val dietPreferences: Set<DietPreference> = setOf(DietPreference.HIGH_PROTEIN),
    val allergyInput: String = "",
    val allergies: List<String> = listOf("Peanuts"),
    val acceptedGuidanceDisclaimer: Boolean = true,
    val branches: List<GymBranch> = emptyList(),
    val selectedBranchId: String = "",
    val branchSearchQuery: String = "",
    val trainers: List<Trainer> = emptyList(),
    val selectedTrainerId: String? = null,
    val simulateMembershipPending: Boolean = false,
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
}

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val memberRepository: MemberRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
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
                            selectedTrainerId = state.selectedTrainerId ?: trainers.firstOrNull()?.id,
                        )
                    }
                }
        }
    }

    fun setWelcomeSlide(index: Int) {
        _uiState.update { it.copy(welcomeSlideIndex = index.coerceIn(0, 2)) }
    }

    fun setJoinCodeMode(isJoinCode: Boolean) {
        _uiState.update { it.copy(isJoinCodeMode = isJoinCode, validationError = null) }
    }

    fun updateJoinCode(value: String) = _uiState.update { it.copy(joinCode = value, validationError = null) }
    fun updateEmail(value: String) = _uiState.update { it.copy(email = value, validationError = null) }
    fun updateFullName(value: String) = _uiState.update { it.copy(fullName = value, validationError = null) }
    fun updatePhone(value: String) = _uiState.update { it.copy(phone = value.filter { ch -> ch.isDigit() }.take(12), validationError = null) }
    fun updateAge(value: String) = _uiState.update { it.copy(ageText = value.filter { ch -> ch.isDigit() }.take(3), validationError = null) }
    fun updateHeight(value: String) = _uiState.update { it.copy(heightText = value.filter { ch -> ch.isDigit() }.take(3), validationError = null) }
    fun updateWeight(value: String) = _uiState.update { it.copy(weightText = value.take(5), validationError = null) }
    fun updateUnitSystem(system: UnitSystem) = _uiState.update { it.copy(unitSystem = system) }
    fun selectGoal(goal: FitnessGoal) = _uiState.update { it.copy(selectedGoal = goal) }
    fun selectLevel(level: ExperienceLevel) = _uiState.update { it.copy(selectedLevel = level) }
    fun updateBranchSearch(query: String) = _uiState.update { it.copy(branchSearchQuery = query) }
    fun selectBranch(branchId: String) = _uiState.update { it.copy(selectedBranchId = branchId) }
    fun selectTrainer(trainerId: String?) = _uiState.update { it.copy(selectedTrainerId = trainerId) }
    fun setMembershipPending(pending: Boolean) = _uiState.update { it.copy(simulateMembershipPending = pending) }
    fun setDisclaimerAccepted(accepted: Boolean) = _uiState.update { it.copy(acceptedGuidanceDisclaimer = accepted, validationError = null) }
    fun updateAllergyInput(value: String) = _uiState.update { it.copy(allergyInput = value) }

    fun toggleDietPreference(pref: DietPreference) {
        _uiState.update { state ->
            val updated = state.dietPreferences.toMutableSet()
            if (!updated.add(pref) && updated.size > 1) updated.remove(pref)
            state.copy(dietPreferences = updated)
        }
    }

    fun addAllergy() {
        _uiState.update { state ->
            val cleaned = state.allergyInput.trim()
            if (cleaned.isEmpty() || state.allergies.any { it.equals(cleaned, ignoreCase = true) }) {
                state.copy(allergyInput = "")
            } else {
                state.copy(allergies = state.allergies + cleaned, allergyInput = "")
            }
        }
    }

    fun removeAllergy(allergy: String) {
        _uiState.update { state ->
            state.copy(allergies = state.allergies.filterNot { it == allergy })
        }
    }

    fun goToNextStep() {
        val state = _uiState.value
        val error = validateStep(state)
        if (error != null) {
            _uiState.update { it.copy(validationError = error) }
            return
        }

        val entries = OnboardingStep.entries
        val nextIndex = entries.indexOf(state.step) + 1
        if (nextIndex < entries.size) {
            _uiState.update { it.copy(step = entries[nextIndex], validationError = null) }
        } else {
            finishOnboarding()
        }
    }

    fun goToPreviousStep() {
        val entries = OnboardingStep.entries
        val prevIndex = entries.indexOf(_uiState.value.step) - 1
        if (prevIndex >= 0) {
            _uiState.update { it.copy(step = entries[prevIndex], validationError = null) }
        }
    }

    fun jumpToSignIn() {
        _uiState.update {
            it.copy(step = OnboardingStep.AUTH_JOIN, isJoinCodeMode = false, validationError = null)
        }
    }

    private fun validateStep(state: OnboardingUiState): String? = when (state.step) {
        OnboardingStep.AUTH_JOIN -> {
            if (state.isJoinCodeMode && state.joinCode.trim().length < 4) {
                "Enter a valid branch join code (at least 4 characters)."
            } else if (!state.isJoinCodeMode && !state.email.contains("@")) {
                "Enter a valid email address."
            } else null
        }
        OnboardingStep.PROFILE -> {
            val age = state.ageText.toIntOrNull()
            val height = state.heightText.toIntOrNull()
            val weight = state.weightText.toFloatOrNull()
            when {
                state.fullName.trim().length < 2 -> "Please enter your full name."
                age == null || age !in 13..100 -> "Enter a valid age between 13 and 100."
                height == null || height !in 100..250 -> "Enter a valid height (100–250 cm)."
                weight == null || weight !in 25f..300f -> "Enter a valid weight."
                else -> null
            }
        }
        OnboardingStep.DIET_PREFS -> {
            if (!state.acceptedGuidanceDisclaimer) {
                "Please acknowledge that diet plans are general fitness guidance, not medical advice."
            } else null
        }
        OnboardingStep.GYM_BRANCH -> {
            if (state.selectedBranch == null) "Select your home branch to continue." else null
        }
        else -> null
    }

    private fun finishOnboarding() {
        val state = _uiState.value
        val branch = state.selectedBranch ?: return
        viewModelScope.launch {
            memberRepository.completeOnboarding(
                fullName = state.fullName.trim(),
                email = state.email.trim(),
                phone = state.phone.trim(),
                age = state.ageText.toIntOrNull() ?: 27,
                heightCm = state.heightText.toIntOrNull() ?: 178,
                weightKg = state.weightText.toFloatOrNull() ?: 74.6f,
                unitSystem = state.unitSystem,
                goal = state.selectedGoal,
                experienceLevel = state.selectedLevel,
                dietPreferences = state.dietPreferences,
                allergies = state.allergies,
                branch = branch,
                trainer = state.selectedTrainer,
                membershipPending = state.simulateMembershipPending,
            )
            _uiState.update { it.copy(isCompleted = true) }
        }
    }
}
