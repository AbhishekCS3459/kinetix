package com.example.myapplication.core.data

import com.example.myapplication.core.model.ActiveWorkoutSummary
import com.example.myapplication.core.model.DemoScenario
import com.example.myapplication.core.model.DietDailySnapshot
import com.example.myapplication.core.model.DietPreference
import com.example.myapplication.core.model.ExperienceLevel
import com.example.myapplication.core.model.FitnessGoal
import com.example.myapplication.core.model.GymBranch
import com.example.myapplication.core.model.MealSlot
import com.example.myapplication.core.model.MemberProfile
import com.example.myapplication.core.model.NotificationSettings
import com.example.myapplication.core.model.PrivacySettings
import com.example.myapplication.core.model.ProgressSnapshot
import com.example.myapplication.core.model.Trainer
import com.example.myapplication.core.model.TrainerNote
import com.example.myapplication.core.model.UiDataState
import com.example.myapplication.core.model.UnitSystem
import com.example.myapplication.core.model.WorkoutPlanItem
import com.example.myapplication.core.model.WorkoutSessionRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface DemoScenarioController {
    val scenario: StateFlow<DemoScenario>
    fun setScenario(scenario: DemoScenario)
    fun retry()
}

interface MemberRepository {
    val memberState: Flow<UiDataState<MemberProfile>>
    val branches: Flow<List<GymBranch>>
    val trainers: Flow<List<Trainer>>
    val trainerNotes: Flow<List<TrainerNote>>

    suspend fun completeOnboarding(
        fullName: String,
        email: String,
        phone: String,
        age: Int,
        heightCm: Int,
        weightKg: Float,
        unitSystem: UnitSystem,
        goal: FitnessGoal,
        experienceLevel: ExperienceLevel,
        dietPreferences: Set<DietPreference>,
        allergies: List<String>,
        branch: GymBranch,
        trainer: Trainer?,
        membershipPending: Boolean,
    )

    suspend fun updateProfile(
        fullName: String,
        phone: String,
        heightCm: Int,
        weightKg: Float,
        unitSystem: UnitSystem,
        goal: FitnessGoal,
        experienceLevel: ExperienceLevel,
    )

    suspend fun updateBranch(branch: GymBranch)
    suspend fun updateTrainer(trainer: Trainer?)
    suspend fun updateNotifications(settings: NotificationSettings)
    suspend fun updatePrivacy(settings: PrivacySettings)
    suspend fun signOutToOnboarding()
}

interface WorkoutRepository {
    val planState: Flow<UiDataState<List<WorkoutPlanItem>>>
    val history: Flow<List<WorkoutSessionRecord>>

    suspend fun recordSession(summary: ActiveWorkoutSummary, plan: WorkoutPlanItem)
}

interface DietRepository {
    val dietState: Flow<UiDataState<DietDailySnapshot>>

    suspend fun toggleMealLogged(mealId: String)
    suspend fun adjustWater(delta: Int)
    suspend fun addCustomMeal(
        slot: MealSlot,
        title: String,
        kcal: Int,
        protein: Int,
        carbs: Int,
        fats: Int,
    )
    suspend fun applySubstitution(mealId: String, foodId: String, substitutionId: String)
    suspend fun deleteCustomMeal(mealId: String)
}

interface ProgressRepository {
    val progressState: Flow<UiDataState<ProgressSnapshot>>

    suspend fun logWeight(weightKg: Float, dateLabel: String)
    suspend fun logMeasurement(measurementId: String, valueCm: Float)
    suspend fun addSampleProgressPhoto(poseLabel: String, note: String)
    suspend fun togglePhotoPrivacy(photoId: String)
}
