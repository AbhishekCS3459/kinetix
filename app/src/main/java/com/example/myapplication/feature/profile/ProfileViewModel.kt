package com.example.myapplication.feature.profile

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.core.data.DemoScenarioController
import com.example.myapplication.core.data.MemberRepository
import com.example.myapplication.core.model.DemoScenario
import com.example.myapplication.core.model.ExperienceLevel
import com.example.myapplication.core.model.FitnessGoal
import com.example.myapplication.core.model.GymBranch
import com.example.myapplication.core.model.MemberProfile
import com.example.myapplication.core.model.NotificationSettings
import com.example.myapplication.core.model.PrivacySettings
import com.example.myapplication.core.model.Trainer
import com.example.myapplication.core.model.UiDataState
import com.example.myapplication.core.model.UnitSystem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class ProfileUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val isOffline: Boolean = false,
    val member: MemberProfile? = null,
    val branches: List<GymBranch> = emptyList(),
    val trainers: List<Trainer> = emptyList(),
    val currentScenario: DemoScenario = DemoScenario.NORMAL,
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val memberRepository: MemberRepository,
    private val scenarioController: DemoScenarioController,
) : ViewModel() {

    val uiState: StateFlow<ProfileUiState> = combine(
        memberRepository.memberState,
        memberRepository.branches,
        memberRepository.trainers,
        scenarioController.scenario,
    ) { memberState, branches, trainers, scenario ->
        when (memberState) {
            is UiDataState.Loading -> ProfileUiState(
                isLoading = true,
                branches = branches,
                trainers = trainers,
                currentScenario = scenario,
            )
            is UiDataState.Error -> ProfileUiState(
                isLoading = false,
                errorMessage = memberState.message,
                branches = branches,
                trainers = trainers,
                currentScenario = scenario,
            )
            is UiDataState.Success -> ProfileUiState(
                isLoading = false,
                isOffline = memberState.isOffline,
                member = memberState.data,
                branches = branches,
                trainers = trainers,
                currentScenario = scenario,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProfileUiState(isLoading = true),
    )

    fun setScenario(scenario: DemoScenario) = scenarioController.setScenario(scenario)
    fun retry() = scenarioController.retry()

    fun updateProfileDetails(
        fullName: String,
        phone: String,
        heightCm: Int,
        weightKg: Float,
        unitSystem: UnitSystem,
        goal: FitnessGoal,
        level: ExperienceLevel,
    ) {
        viewModelScope.launch {
            memberRepository.updateProfile(
                fullName = fullName.trim(),
                phone = phone.trim(),
                heightCm = heightCm,
                weightKg = weightKg,
                unitSystem = unitSystem,
                goal = goal,
                experienceLevel = level,
            )
        }
    }

    fun selectBranch(branch: GymBranch) {
        viewModelScope.launch { memberRepository.updateBranch(branch) }
    }

    fun selectTrainer(trainer: Trainer?) {
        viewModelScope.launch { memberRepository.updateTrainer(trainer) }
    }

    fun updateNotifications(settings: NotificationSettings) {
        viewModelScope.launch { memberRepository.updateNotifications(settings) }
    }

    fun updatePrivacy(settings: PrivacySettings) {
        viewModelScope.launch { memberRepository.updatePrivacy(settings) }
    }

    fun replayOnboarding(onReady: () -> Unit) {
        viewModelScope.launch {
            memberRepository.signOutToOnboarding()
            onReady()
        }
    }
}
