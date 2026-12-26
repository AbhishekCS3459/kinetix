package com.example.myapplication.core.model

import androidx.compose.runtime.Immutable

enum class FitnessGoal(val label: String, val subtitle: String) {
    BUILD_MUSCLE("Build Muscle", "Progressive overload & hypertrophy focus"),
    FAT_LOSS("Fat Loss", "High-output conditioning & calorie deficit"),
    STRENGTH("Pure Strength", "Heavy compound lifts & power development"),
    ENDURANCE("Endurance & Core", "Stamina blocks, mobility & core stability"),
}

enum class ExperienceLevel(val label: String, val description: String) {
    BEGINNER("Beginner", "0–2 workouts/week · Technique & consistency"),
    INTERMEDIATE("Intermediate", "3–4 workouts/week · Structured progression"),
    ADVANCED("Advanced", "5+ workouts/week · High-volume performance"),
}

enum class UnitSystem(val label: String, val weightUnit: String, val lengthUnit: String) {
    METRIC("Metric (kg / cm)", "kg", "cm"),
    IMPERIAL("Imperial (lb / in)", "lb", "in"),
}

enum class DietPreference(val label: String) {
    NO_RESTRICTION("Balanced / All"),
    VEGETARIAN("Vegetarian"),
    VEGAN("Vegan"),
    HIGH_PROTEIN("High Protein"),
    PESCATARIAN("Pescatarian"),
    GLUTEN_FREE("Gluten Free"),
}

enum class MembershipStatus(val label: String) {
    ACTIVE("Active"),
    PENDING("Pending Approval"),
    EXPIRING_SOON("Expiring Soon"),
}

@Immutable
data class GymBranch(
    val id: String,
    val gymName: String,
    val branchName: String,
    val address: String,
    val distanceLabel: String,
    val openHours: String,
    val amenities: List<String>,
)

@Immutable
data class Trainer(
    val id: String,
    val name: String,
    val specialty: String,
    val experienceYears: Int,
    val bio: String,
    val branchId: String,
    val rating: Float,
    val photoKey: String,
)

@Immutable
data class TrainerNote(
    val id: String,
    val trainerName: String,
    val timestampLabel: String,
    val category: String,
    val message: String,
)

@Immutable
data class NotificationSettings(
    val workoutReminders: Boolean = true,
    val mealReminders: Boolean = true,
    val trainerMessages: Boolean = true,
    val restTimerAlerts: Boolean = true,
    val reminderTimeLabel: String = "07:00 AM",
)

@Immutable
data class PrivacySettings(
    val progressPhotosPrivate: Boolean = true,
    val shareAdherenceWithTrainer: Boolean = true,
    val allowPhotoConsent: Boolean = false,
)

@Immutable
data class MemberProfile(
    val id: String,
    val memberCode: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val age: Int,
    val heightCm: Int,
    val weightKg: Float,
    val unitSystem: UnitSystem,
    val fitnessGoal: FitnessGoal,
    val experienceLevel: ExperienceLevel,
    val dietPreferences: Set<DietPreference>,
    val allergies: List<String>,
    val branch: GymBranch,
    val membershipPlanName: String,
    val membershipStatus: MembershipStatus,
    val membershipRenewalDate: String,
    val daysRemaining: Int,
    val assignedTrainer: Trainer?,
    val weeklyWorkoutTarget: Int = 5,
    val weeklyMinutesTarget: Int = 180,
    val notifications: NotificationSettings = NotificationSettings(),
    val privacy: PrivacySettings = PrivacySettings(),
    val onboardingCompleted: Boolean = false,
)
