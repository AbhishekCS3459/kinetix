package com.example.myapplication.core.model

import androidx.compose.runtime.Immutable

enum class MealSlot(val label: String) {
    BREAKFAST("Breakfast"),
    MID_MORNING("Mid-Morning"),
    LUNCH("Lunch"),
    PRE_WORKOUT("Pre-Workout"),
    DINNER("Dinner"),
    SNACK("Snack"),
}

@Immutable
data class FoodSubstitution(
    val id: String,
    val name: String,
    val portion: String,
    val note: String,
    val kcalDelta: Int,
    val proteinDelta: Int,
)

@Immutable
data class FoodItem(
    val id: String,
    val name: String,
    val portion: String,
    val kcal: Int,
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatsGrams: Int,
    val fiberGrams: Int,
    val tags: List<String>,
    val prepNote: String,
    val substitutions: List<FoodSubstitution>,
)

@Immutable
data class MealEntry(
    val id: String,
    val slot: MealSlot,
    val timeLabel: String,
    val title: String,
    val summary: String,
    val foods: List<FoodItem>,
    val trainerNote: String?,
    val isLogged: Boolean,
    val isMemberCustom: Boolean = false,
) {
    val totalKcal: Int get() = foods.sumOf { it.kcal }
    val totalProtein: Int get() = foods.sumOf { it.proteinGrams }
    val totalCarbs: Int get() = foods.sumOf { it.carbsGrams }
    val totalFats: Int get() = foods.sumOf { it.fatsGrams }
}

@Immutable
data class DietTargets(
    val caloriesKcal: Int,
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatsGrams: Int,
    val waterGlasses: Int,
    val assignedByTrainer: String?,
    val updatedLabel: String,
    val trainerGuidance: String,
)

@Immutable
data class DietDailySnapshot(
    val targets: DietTargets,
    val meals: List<MealEntry>,
    val waterLoggedGlasses: Int,
) {
    val loggedMeals: List<MealEntry> get() = meals.filter { it.isLogged }
    val loggedKcal: Int get() = loggedMeals.sumOf { it.totalKcal }
    val loggedProtein: Int get() = loggedMeals.sumOf { it.totalProtein }
    val loggedCarbs: Int get() = loggedMeals.sumOf { it.totalCarbs }
    val loggedFats: Int get() = loggedMeals.sumOf { it.totalFats }
}

@Immutable
data class WeightPoint(
    val id: String,
    val dateLabel: String,
    val weightKg: Float,
)

@Immutable
data class BodyMeasurement(
    val id: String,
    val label: String,
    val currentCm: Float,
    val previousCm: Float,
    val updatedLabel: String,
)

@Immutable
data class AdherencePoint(
    val id: String,
    val dayLabel: String,
    val workoutMinutes: Int,
    val dietAdherencePercent: Int,
    val hitTarget: Boolean,
)

@Immutable
data class ProgressPhoto(
    val id: String,
    val dateLabel: String,
    val poseLabel: String,
    val note: String,
    val isPrivate: Boolean = true,
)

@Immutable
data class ProgressSnapshot(
    val currentWeightKg: Float,
    val startWeightKg: Float,
    val targetWeightKg: Float,
    val weightHistory: List<WeightPoint>,
    val measurements: List<BodyMeasurement>,
    val weeklyAdherence: List<AdherencePoint>,
    val photos: List<ProgressPhoto>,
    val currentStreakDays: Int,
    val longestStreakDays: Int,
    val monthlySessions: Int,
    val dietAdherenceAvgPercent: Int,
)

/**
 * Demo scenario controller to inspect every required UI state without a backend.
 */
enum class DemoScenario(val label: String, val description: String) {
    NORMAL("Full Demo", "Complete sample data across all screens"),
    LOADING("Loading", "Shows shimmer loading skeletons"),
    ERROR("Error / Retry", "Simulates a recoverable fetch failure"),
    NO_NETWORK("No Network", "Displays offline indicator banner"),
    NO_WORKOUT("No Workout", "No training plan assigned yet"),
    NO_DIET("No Diet", "No nutrition plan assigned yet"),
    NO_TRAINER("No Trainer", "Member has no assigned coach"),
    MEMBERSHIP_PENDING("Membership Pending", "Branch membership awaiting approval"),
}

sealed interface UiDataState<out T> {
    data object Loading : UiDataState<Nothing>
    data class Error(val message: String, val isOffline: Boolean = false) : UiDataState<Nothing>
    data class Success<T>(val data: T, val isOffline: Boolean = false) : UiDataState<T>
}
