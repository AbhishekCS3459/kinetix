package com.example.myapplication.feature.progress

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.core.data.DemoScenarioController
import com.example.myapplication.core.data.MemberRepository
import com.example.myapplication.core.data.ProgressRepository
import com.example.myapplication.core.model.PrivacySettings
import com.example.myapplication.core.model.ProgressSnapshot
import com.example.myapplication.core.model.UiDataState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class ProgressTab(val label: String) {
    OVERVIEW("Overview"),
    MEASURES("Measures"),
    PHOTOS("Photos"),
}

@Immutable
data class ProgressUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val isOffline: Boolean = false,
    val selectedTab: ProgressTab = ProgressTab.OVERVIEW,
    val snapshot: ProgressSnapshot? = null,
    val privacy: PrivacySettings = PrivacySettings(),
)

@HiltViewModel
class ProgressViewModel @Inject constructor(
    private val progressRepository: ProgressRepository,
    private val memberRepository: MemberRepository,
    private val scenarioController: DemoScenarioController,
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(ProgressTab.OVERVIEW)

    val uiState: StateFlow<ProgressUiState> = combine(
        progressRepository.progressState,
        memberRepository.memberState,
        _selectedTab,
    ) { progressState, memberState, tab ->
        val privacy = (memberState as? UiDataState.Success)?.data?.privacy ?: PrivacySettings()
        when (progressState) {
            is UiDataState.Loading -> ProgressUiState(isLoading = true, selectedTab = tab, privacy = privacy)
            is UiDataState.Error -> ProgressUiState(isLoading = false, errorMessage = progressState.message, selectedTab = tab, privacy = privacy)
            is UiDataState.Success -> ProgressUiState(
                isLoading = false,
                isOffline = progressState.isOffline,
                selectedTab = tab,
                snapshot = progressState.data,
                privacy = privacy,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProgressUiState(isLoading = true),
    )

    fun selectTab(tab: ProgressTab) {
        _selectedTab.value = tab
    }

    fun retry() = scenarioController.retry()

    fun logWeight(weightKg: Float) {
        if (weightKg in 25f..300f) {
            viewModelScope.launch {
                progressRepository.logWeight(weightKg, "Now")
            }
        }
    }

    fun logMeasurement(measurementId: String, valueCm: Float) {
        if (valueCm in 10f..250f) {
            viewModelScope.launch {
                progressRepository.logMeasurement(measurementId, valueCm)
            }
        }
    }

    fun grantPhotoConsent() {
        val updated = uiState.value.privacy.copy(allowPhotoConsent = true)
        viewModelScope.launch {
            memberRepository.updatePrivacy(updated)
        }
    }

    fun addSamplePhoto(poseLabel: String, note: String) {
        viewModelScope.launch {
            progressRepository.addSampleProgressPhoto(poseLabel, note)
        }
    }

    fun togglePhotoPrivacy(photoId: String) {
        viewModelScope.launch {
            progressRepository.togglePhotoPrivacy(photoId)
        }
    }
}
