package com.example.myapplication.core.model

import androidx.compose.runtime.Immutable

enum class WorkoutCategory(val label: String) {
    STRENGTH("Strength"),
    HIIT("HIIT"),
    MOBILITY("Mobility"),
    HYPERTROPHY("Hypertrophy"),
    CONDITIONING("Conditioning"),
}

enum class WorkoutArtKey {
    STRENGTH,
    HIIT,
    LOWER,
    MOBILITY,
}

enum class ExercisePhase(val label: String) {
    WARM_UP("Warm-up"),
    MAIN("Main Set"),
    COOL_DOWN("Cool-down"),
}

enum class ScheduleDayStatus(val label: String) {
    DONE("Done"),
    TODAY("Today"),
    UPCOMING("Upcoming"),
    MISSED("Missed"),
    REST("Rest"),
}

@Immutable
data class Exercise(
    val id: String,
    val name: String,
    val muscleGroup: String,
    val equipment: String,
    val phase: ExercisePhase = ExercisePhase.MAIN,
    val sets: Int,
    val targetReps: String,
    val targetWeightKg: Float,
    val restSeconds: Int,
    val formCues: List<String>,
    val coachTip: String,
    val artKey: WorkoutArtKey,
)

@Immutable
data class WorkoutPlanItem(
    val id: String,
    val dayLabel: String,
    val dayOfMonth: Int,
    val dayStatus: ScheduleDayStatus,
    val title: String,
    val subtitle: String,
    val targetMuscles: String,
    val equipmentSummary: String,
    val category: WorkoutCategory,
    val durationMinutes: Int,
    val estimatedKcal: Int,
    val difficulty: ExperienceLevel,
    val coachName: String,
    val coachNote: String,
    val artKey: WorkoutArtKey,
    val exercises: List<Exercise>,
    val isScheduledToday: Boolean = false,
    val isCompletedThisWeek: Boolean = false,
)

@Immutable
data class TrainingProgramSummary(
    val programName: String,
    val coachName: String,
    val currentWeek: Int,
    val totalWeeks: Int,
    val completedThisWeek: Int,
    val targetThisWeek: Int,
    val weeklyCoachNote: String,
)

@Immutable
data class PersonalRecord(
    val id: String,
    val exerciseName: String,
    val valueLabel: String,
    val dateLabel: String,
)

@Immutable
data class LoggedSet(
    val exerciseId: String,
    val setIndex: Int,
    val weightKg: Float,
    val reps: Int,
    val completed: Boolean,
)

@Immutable
data class WorkoutSessionRecord(
    val id: String,
    val workoutId: String,
    val workoutTitle: String,
    val completedDateLabel: String,
    val durationMinutes: Int,
    val caloriesBurned: Int,
    val totalSetsCompleted: Int,
    val totalVolumeKg: Int,
    val category: WorkoutCategory,
)

@Immutable
data class ActiveWorkoutSummary(
    val workoutId: String,
    val workoutTitle: String,
    val durationSeconds: Int,
    val caloriesBurned: Int,
    val completedSets: Int,
    val totalSets: Int,
    val totalVolumeKg: Int,
    val personalRecords: Int,
)
