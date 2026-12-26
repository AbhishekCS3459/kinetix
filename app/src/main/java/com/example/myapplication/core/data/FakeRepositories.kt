package com.example.myapplication.core.data

import com.example.myapplication.core.model.ActiveWorkoutSummary
import com.example.myapplication.core.model.DemoScenario
import com.example.myapplication.core.model.DietDailySnapshot
import com.example.myapplication.core.model.DietPreference
import com.example.myapplication.core.model.ExperienceLevel
import com.example.myapplication.core.model.FitnessGoal
import com.example.myapplication.core.model.FoodItem
import com.example.myapplication.core.model.GymBranch
import com.example.myapplication.core.model.MealEntry
import com.example.myapplication.core.model.MealSlot
import com.example.myapplication.core.model.MemberProfile
import com.example.myapplication.core.model.MembershipStatus
import com.example.myapplication.core.model.NotificationSettings
import com.example.myapplication.core.model.PrivacySettings
import com.example.myapplication.core.model.ProgressPhoto
import com.example.myapplication.core.model.ProgressSnapshot
import com.example.myapplication.core.model.Trainer
import com.example.myapplication.core.model.TrainerNote
import com.example.myapplication.core.model.UiDataState
import com.example.myapplication.core.model.UnitSystem
import com.example.myapplication.core.model.WeightPoint
import com.example.myapplication.core.model.WorkoutPlanItem
import com.example.myapplication.core.model.WorkoutSessionRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeDemoScenarioController @Inject constructor() : DemoScenarioController {
    private val _scenario = MutableStateFlow(DemoScenario.NORMAL)
    override val scenario: StateFlow<DemoScenario> = _scenario.asStateFlow()

    override fun setScenario(scenario: DemoScenario) {
        _scenario.value = scenario
    }

    override fun retry() {
        _scenario.value = DemoScenario.NORMAL
    }
}

@Singleton
class FakeMemberRepository @Inject constructor(
    private val scenarioController: DemoScenarioController,
) : MemberRepository {

    private val _member = MutableStateFlow(SampleFixtures.defaultMember)
    private val _branches = MutableStateFlow(SampleFixtures.branches)
    private val _trainers = MutableStateFlow(SampleFixtures.trainers)
    private val _notes = MutableStateFlow(SampleFixtures.trainerNotes)

    override val branches: Flow<List<GymBranch>> = _branches.asStateFlow()
    override val trainers: Flow<List<Trainer>> = _trainers.asStateFlow()
    override val trainerNotes: Flow<List<TrainerNote>> = _notes.asStateFlow()

    override val memberState: Flow<UiDataState<MemberProfile>> =
        combine(_member, scenarioController.scenario) { member, scenario ->
            when (scenario) {
                DemoScenario.LOADING -> UiDataState.Loading
                DemoScenario.ERROR -> UiDataState.Error(
                    message = "Unable to sync your member profile right now. Check your connection and try again."
                )
                DemoScenario.NO_NETWORK -> UiDataState.Success(member, isOffline = true)
                DemoScenario.NO_TRAINER -> UiDataState.Success(member.copy(assignedTrainer = null))
                DemoScenario.MEMBERSHIP_PENDING -> UiDataState.Success(
                    member.copy(
                        membershipStatus = MembershipStatus.PENDING,
                        membershipPlanName = "Kinetix Pro · Verification Pending",
                        daysRemaining = 0,
                    )
                )
                else -> UiDataState.Success(member)
            }
        }

    override suspend fun completeOnboarding(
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
    ) {
        _member.update { current ->
            current.copy(
                fullName = fullName.ifBlank { current.fullName },
                email = email.ifBlank { current.email },
                phone = phone.ifBlank { current.phone },
                age = age,
                heightCm = heightCm,
                weightKg = weightKg,
                unitSystem = unitSystem,
                fitnessGoal = goal,
                experienceLevel = experienceLevel,
                dietPreferences = dietPreferences,
                allergies = allergies,
                branch = branch,
                assignedTrainer = trainer,
                membershipStatus = if (membershipPending) MembershipStatus.PENDING else MembershipStatus.ACTIVE,
                onboardingCompleted = true,
            )
        }
        if (membershipPending) {
            scenarioController.setScenario(DemoScenario.MEMBERSHIP_PENDING)
        } else if (trainer == null) {
            scenarioController.setScenario(DemoScenario.NO_TRAINER)
        } else {
            scenarioController.setScenario(DemoScenario.NORMAL)
        }
    }

    override suspend fun updateProfile(
        fullName: String,
        phone: String,
        heightCm: Int,
        weightKg: Float,
        unitSystem: UnitSystem,
        goal: FitnessGoal,
        experienceLevel: ExperienceLevel,
    ) {
        _member.update {
            it.copy(
                fullName = fullName,
                phone = phone,
                heightCm = heightCm,
                weightKg = weightKg,
                unitSystem = unitSystem,
                fitnessGoal = goal,
                experienceLevel = experienceLevel,
            )
        }
    }

    override suspend fun updateBranch(branch: GymBranch) {
        _member.update { it.copy(branch = branch) }
    }

    override suspend fun updateTrainer(trainer: Trainer?) {
        _member.update { it.copy(assignedTrainer = trainer) }
        if (trainer != null && scenarioController.scenario.value == DemoScenario.NO_TRAINER) {
            scenarioController.setScenario(DemoScenario.NORMAL)
        }
    }

    override suspend fun updateNotifications(settings: NotificationSettings) {
        _member.update { it.copy(notifications = settings) }
    }

    override suspend fun updatePrivacy(settings: PrivacySettings) {
        _member.update { it.copy(privacy = settings) }
    }

    override suspend fun signOutToOnboarding() {
        _member.update { it.copy(onboardingCompleted = false) }
    }
}

@Singleton
class FakeWorkoutRepository @Inject constructor(
    private val scenarioController: DemoScenarioController,
) : WorkoutRepository {

    private val _plans = MutableStateFlow(WorkoutFixtures.plans)
    private val _history = MutableStateFlow(SampleFixtures.workoutHistory)

    override val history: Flow<List<WorkoutSessionRecord>> = _history.asStateFlow()

    override val planState: Flow<UiDataState<List<WorkoutPlanItem>>> =
        combine(_plans, scenarioController.scenario) { plans, scenario ->
            when (scenario) {
                DemoScenario.LOADING -> UiDataState.Loading
                DemoScenario.ERROR -> UiDataState.Error(
                    message = "Could not load your training plan. Tap retry to reconnect."
                )
                DemoScenario.NO_NETWORK -> UiDataState.Success(plans, isOffline = true)
                DemoScenario.NO_WORKOUT -> UiDataState.Success(emptyList())
                else -> UiDataState.Success(plans)
            }
        }

    override suspend fun recordSession(summary: ActiveWorkoutSummary, plan: WorkoutPlanItem) {
        val record = WorkoutSessionRecord(
            id = "hist-${UUID.randomUUID().toString().take(8)}",
            workoutId = plan.id,
            workoutTitle = summary.workoutTitle,
            completedDateLabel = "Just now",
            durationMinutes = (summary.durationSeconds / 60).coerceAtLeast(1),
            caloriesBurned = summary.caloriesBurned,
            totalSetsCompleted = summary.completedSets,
            totalVolumeKg = summary.totalVolumeKg,
            category = plan.category,
        )
        _history.update { listOf(record) + it }
        _plans.update { current ->
            current.map {
                if (it.id == plan.id) it.copy(isCompletedThisWeek = true) else it
            }
        }
    }
}

@Singleton
class FakeDietRepository @Inject constructor(
    private val scenarioController: DemoScenarioController,
) : DietRepository {

    private val _snapshot = MutableStateFlow(SampleFixtures.dietSnapshot)

    override val dietState: Flow<UiDataState<DietDailySnapshot>> =
        combine(_snapshot, scenarioController.scenario) { snapshot, scenario ->
            when (scenario) {
                DemoScenario.LOADING -> UiDataState.Loading
                DemoScenario.ERROR -> UiDataState.Error(
                    message = "Failed to load today's nutrition guidance. Please retry."
                )
                DemoScenario.NO_NETWORK -> UiDataState.Success(snapshot, isOffline = true)
                DemoScenario.NO_DIET -> UiDataState.Success(
                    snapshot.copy(
                        meals = emptyList(),
                        targets = snapshot.targets.copy(
                            assignedByTrainer = null,
                            trainerGuidance = "No nutrition guide has been assigned yet. Log your own meals or request a plan from your branch coach.",
                        ),
                    )
                )
                else -> UiDataState.Success(snapshot)
            }
        }

    override suspend fun toggleMealLogged(mealId: String) {
        _snapshot.update { current ->
            current.copy(
                meals = current.meals.map { meal ->
                    if (meal.id == mealId) meal.copy(isLogged = !meal.isLogged) else meal
                }
            )
        }
    }

    override suspend fun adjustWater(delta: Int) {
        _snapshot.update { current ->
            current.copy(waterLoggedGlasses = (current.waterLoggedGlasses + delta).coerceIn(0, 16))
        }
    }

    override suspend fun addCustomMeal(
        slot: MealSlot,
        title: String,
        kcal: Int,
        protein: Int,
        carbs: Int,
        fats: Int,
    ) {
        val meal = MealEntry(
            id = "custom-${UUID.randomUUID().toString().take(8)}",
            slot = slot,
            timeLabel = "Logged now",
            title = title.trim(),
            summary = "Member-logged meal (sample data)",
            trainerNote = null,
            isLogged = true,
            isMemberCustom = true,
            foods = listOf(
                FoodItem(
                    id = "fd-custom-${UUID.randomUUID().toString().take(6)}",
                    name = title.trim(),
                    portion = "1 serving",
                    kcal = kcal.coerceAtLeast(0),
                    proteinGrams = protein.coerceAtLeast(0),
                    carbsGrams = carbs.coerceAtLeast(0),
                    fatsGrams = fats.coerceAtLeast(0),
                    fiberGrams = 0,
                    tags = listOf("Member Logged"),
                    prepNote = "Manually added by member.",
                    substitutions = emptyList(),
                )
            ),
        )
        _snapshot.update { current ->
            current.copy(meals = current.meals + meal)
        }
    }

    override suspend fun applySubstitution(mealId: String, foodId: String, substitutionId: String) {
        _snapshot.update { current ->
            current.copy(
                meals = current.meals.map { meal ->
                    if (meal.id != mealId) meal
                    else meal.copy(
                        foods = meal.foods.map { food ->
                            val sub = food.substitutions.firstOrNull { it.id == substitutionId }
                            if (food.id != foodId || sub == null) food
                            else food.copy(
                                name = sub.name,
                                portion = sub.portion,
                                kcal = (food.kcal + sub.kcalDelta).coerceAtLeast(0),
                                proteinGrams = (food.proteinGrams + sub.proteinDelta).coerceAtLeast(0),
                                prepNote = "Swapped per coach suggestion: ${sub.note}",
                            )
                        }
                    )
                }
            )
        }
    }

    override suspend fun deleteCustomMeal(mealId: String) {
        _snapshot.update { current ->
            current.copy(meals = current.meals.filterNot { it.id == mealId && it.isMemberCustom })
        }
    }
}

@Singleton
class FakeProgressRepository @Inject constructor(
    private val scenarioController: DemoScenarioController,
) : ProgressRepository {

    private val _snapshot = MutableStateFlow(SampleFixtures.progressSnapshot)

    override val progressState: Flow<UiDataState<ProgressSnapshot>> =
        combine(_snapshot, scenarioController.scenario) { snapshot, scenario ->
            when (scenario) {
                DemoScenario.LOADING -> UiDataState.Loading
                DemoScenario.ERROR -> UiDataState.Error(
                    message = "Unable to refresh your progress metrics. Please try again."
                )
                DemoScenario.NO_NETWORK -> UiDataState.Success(snapshot, isOffline = true)
                else -> UiDataState.Success(snapshot)
            }
        }

    override suspend fun logWeight(weightKg: Float, dateLabel: String) {
        _snapshot.update { current ->
            val point = WeightPoint(
                id = "w-${UUID.randomUUID().toString().take(6)}",
                dateLabel = dateLabel,
                weightKg = weightKg,
            )
            current.copy(
                currentWeightKg = weightKg,
                weightHistory = (current.weightHistory + point).takeLast(12),
            )
        }
    }

    override suspend fun logMeasurement(measurementId: String, valueCm: Float) {
        _snapshot.update { current ->
            current.copy(
                measurements = current.measurements.map {
                    if (it.id == measurementId) {
                        it.copy(previousCm = it.currentCm, currentCm = valueCm, updatedLabel = "Just now")
                    } else it
                }
            )
        }
    }

    override suspend fun addSampleProgressPhoto(poseLabel: String, note: String) {
        val photo = ProgressPhoto(
            id = "p-${UUID.randomUUID().toString().take(6)}",
            dateLabel = "Today",
            poseLabel = poseLabel,
            note = note.ifBlank { "Private local check-in" },
            isPrivate = true,
        )
        _snapshot.update { it.copy(photos = listOf(photo) + it.photos) }
    }

    override suspend fun togglePhotoPrivacy(photoId: String) {
        _snapshot.update { current ->
            current.copy(
                photos = current.photos.map {
                    if (it.id == photoId) it.copy(isPrivate = !it.isPrivate) else it
                }
            )
        }
    }
}
