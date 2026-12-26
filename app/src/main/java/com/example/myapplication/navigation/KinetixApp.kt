package com.example.myapplication.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.myapplication.core.designsystem.KinetixColors
import com.example.myapplication.core.designsystem.KinetixMotion
import com.example.myapplication.feature.diet.DietRouteScreen
import com.example.myapplication.feature.diet.DietViewModel
import com.example.myapplication.feature.diet.FoodDetailRouteScreen
import com.example.myapplication.feature.diet.LogMealRouteScreen
import com.example.myapplication.feature.diet.MealDetailRouteScreen
import com.example.myapplication.feature.home.HomeRouteScreen
import com.example.myapplication.feature.onboarding.OnboardingRouteScreen
import com.example.myapplication.feature.profile.ProfileRouteScreen
import com.example.myapplication.feature.progress.ProgressRouteScreen
import com.example.myapplication.feature.workout.ActiveSessionRouteScreen
import com.example.myapplication.feature.workout.ExerciseDetailRouteScreen
import com.example.myapplication.feature.workout.SessionSummaryRouteScreen
import com.example.myapplication.feature.workout.WorkoutDetailRouteScreen
import com.example.myapplication.feature.workout.WorkoutHubRouteScreen
import com.example.myapplication.feature.workout.WorkoutViewModel

@Composable
fun KinetixApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val topLevelTab: TopLevelDestination? = when {
        currentDestination?.hasRoute<HomeRoute>() == true -> TopLevelDestination.HOME
        currentDestination?.hasRoute<WorkoutRoute>() == true -> TopLevelDestination.WORKOUT
        currentDestination?.hasRoute<DietRoute>() == true -> TopLevelDestination.DIET
        currentDestination?.hasRoute<ProgressRoute>() == true -> TopLevelDestination.PROGRESS
        currentDestination?.hasRoute<ProfileRoute>() == true -> TopLevelDestination.PROFILE
        else -> null
    }

    // Shared ViewModels scoped cleanly to the App NavHost for instant transitions between nested details
    val workoutViewModel: WorkoutViewModel = hiltViewModel()
    val dietViewModel: DietViewModel = hiltViewModel()

    fun navigateTopLevel(dest: TopLevelDestination) {
        navController.navigate(dest.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(KinetixColors.Background),
    ) {
        NavHost(
            navController = navController,
            startDestination = OnboardingRoute,
            enterTransition = {
                fadeIn(tween(KinetixMotion.FastMs)) +
                    slideInHorizontally(tween(KinetixMotion.StandardMs)) { it / 18 }
            },
            exitTransition = {
                fadeOut(tween(KinetixMotion.FastMs))
            },
            popEnterTransition = {
                fadeIn(tween(KinetixMotion.FastMs))
            },
            popExitTransition = {
                fadeOut(tween(KinetixMotion.FastMs)) +
                    slideOutHorizontally(tween(KinetixMotion.StandardMs)) { it / 18 }
            },
        ) {
            composable<OnboardingRoute> {
                OnboardingRouteScreen(
                    onFinished = {
                        navController.navigate(HomeRoute) {
                            popUpTo<OnboardingRoute> { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                )
            }

            composable<HomeRoute> {
                HomeRouteScreen(
                    onOpenWorkoutDetail = { id -> navController.navigate(WorkoutDetailRoute(id)) },
                    onStartWorkout = { id -> navController.navigate(ActiveSessionRoute(id)) },
                    onOpenDiet = { navigateTopLevel(TopLevelDestination.DIET) },
                    onOpenLogMeal = { navController.navigate(LogMealRoute) },
                    onOpenProgress = { navigateTopLevel(TopLevelDestination.PROGRESS) },
                    onOpenProfile = { navigateTopLevel(TopLevelDestination.PROFILE) },
                )
            }

            composable<WorkoutRoute> {
                WorkoutHubRouteScreen(
                    viewModel = workoutViewModel,
                    onOpenWorkoutDetail = { id -> navController.navigate(WorkoutDetailRoute(id)) },
                    onStartWorkout = { id -> navController.navigate(ActiveSessionRoute(id)) },
                )
            }

            composable<WorkoutDetailRoute> { entry ->
                val args = entry.toRoute<WorkoutDetailRoute>()
                WorkoutDetailRouteScreen(
                    workoutId = args.workoutId,
                    viewModel = workoutViewModel,
                    onBack = { navController.popBackStack() },
                    onStartWorkout = { id -> navController.navigate(ActiveSessionRoute(id)) },
                    onOpenExercise = { wId, eId -> navController.navigate(ExerciseDetailRoute(wId, eId)) },
                )
            }

            composable<ExerciseDetailRoute> { entry ->
                val args = entry.toRoute<ExerciseDetailRoute>()
                ExerciseDetailRouteScreen(
                    workoutId = args.workoutId,
                    exerciseId = args.exerciseId,
                    viewModel = workoutViewModel,
                    onBack = { navController.popBackStack() },
                )
            }

            composable<ActiveSessionRoute> { entry ->
                val args = entry.toRoute<ActiveSessionRoute>()
                ActiveSessionRouteScreen(
                    workoutId = args.workoutId,
                    viewModel = workoutViewModel,
                    onBack = { navController.popBackStack() },
                    onFinished = { summary ->
                        navController.navigate(
                            SessionSummaryRoute(
                                workoutTitle = summary.workoutTitle,
                                durationSeconds = summary.durationSeconds,
                                caloriesBurned = summary.caloriesBurned,
                                completedSets = summary.completedSets,
                                totalSets = summary.totalSets,
                                totalVolumeKg = summary.totalVolumeKg,
                                personalRecords = summary.personalRecords,
                            )
                        ) {
                            popUpTo<ActiveSessionRoute> { inclusive = true }
                        }
                    },
                )
            }

            composable<SessionSummaryRoute> { entry ->
                val args = entry.toRoute<SessionSummaryRoute>()
                SessionSummaryRouteScreen(
                    workoutTitle = args.workoutTitle,
                    durationSeconds = args.durationSeconds,
                    caloriesBurned = args.caloriesBurned,
                    completedSets = args.completedSets,
                    totalSets = args.totalSets,
                    totalVolumeKg = args.totalVolumeKg,
                    personalRecords = args.personalRecords,
                    onDone = {
                        workoutViewModel.clearActiveSession()
                        navController.navigate(WorkoutRoute) {
                            popUpTo<HomeRoute> { saveState = false }
                            launchSingleTop = true
                        }
                    },
                )
            }

            composable<DietRoute> {
                DietRouteScreen(
                    viewModel = dietViewModel,
                    onOpenMealDetail = { id -> navController.navigate(MealDetailRoute(id)) },
                    onOpenLogMeal = { navController.navigate(LogMealRoute) },
                )
            }

            composable<MealDetailRoute> { entry ->
                val args = entry.toRoute<MealDetailRoute>()
                MealDetailRouteScreen(
                    mealId = args.mealId,
                    viewModel = dietViewModel,
                    onBack = { navController.popBackStack() },
                    onOpenFood = { mId, fId -> navController.navigate(FoodDetailRoute(mId, fId)) },
                )
            }

            composable<FoodDetailRoute> { entry ->
                val args = entry.toRoute<FoodDetailRoute>()
                FoodDetailRouteScreen(
                    mealId = args.mealId,
                    foodId = args.foodId,
                    viewModel = dietViewModel,
                    onBack = { navController.popBackStack() },
                )
            }

            composable<LogMealRoute> {
                LogMealRouteScreen(
                    viewModel = dietViewModel,
                    onBack = { navController.popBackStack() },
                )
            }

            composable<ProgressRoute> {
                ProgressRouteScreen()
            }

            composable<ProfileRoute> {
                ProfileRouteScreen(
                    onReplayOnboarding = {
                        navController.navigate(OnboardingRoute) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                )
            }
        }

        if (topLevelTab != null) {
            FloatingBottomBar(
                currentDestination = topLevelTab,
                onNavigate = ::navigateTopLevel,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}
