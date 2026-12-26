package com.example.myapplication.navigation

import kotlinx.serialization.Serializable

// Top-level onboarding flow
@Serializable
data object OnboardingRoute

// Bottom navigation tab routes
@Serializable
data object HomeRoute

@Serializable
data object WorkoutRoute

@Serializable
data object DietRoute

@Serializable
data object ProgressRoute

@Serializable
data object ProfileRoute

// Workout nested routes
@Serializable
data class WorkoutDetailRoute(val workoutId: String)

@Serializable
data class ExerciseDetailRoute(val workoutId: String, val exerciseId: String)

@Serializable
data class ActiveSessionRoute(val workoutId: String)

@Serializable
data class SessionSummaryRoute(
    val workoutTitle: String,
    val durationSeconds: Int,
    val caloriesBurned: Int,
    val completedSets: Int,
    val totalSets: Int,
    val totalVolumeKg: Int,
    val personalRecords: Int,
)

// Diet nested routes
@Serializable
data class MealDetailRoute(val mealId: String)

@Serializable
data class FoodDetailRoute(val mealId: String, val foodId: String)

@Serializable
data object LogMealRoute
