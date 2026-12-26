package com.example.myapplication.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myapplication.core.designsystem.ErrorStateCard
import com.example.myapplication.core.designsystem.KinetixColors
import com.example.myapplication.core.designsystem.KinetixSpacing
import com.example.myapplication.core.designsystem.OfflineBanner
import com.example.myapplication.core.designsystem.ScreenLoadingSkeleton
import com.example.myapplication.core.model.AppNotification
import com.example.myapplication.feature.onboarding.KinetixTextField
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeRouteScreen(
    onOpenWorkoutDetail: (String) -> Unit,
    onStartWorkout: (String) -> Unit,
    onOpenDiet: () -> Unit,
    onOpenLogMeal: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenProfile: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showNotificationsDialog by remember { mutableStateOf(false) }
    var showLogWeightDialog by remember { mutableStateOf(false) }
    var showMessageCoachDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.feedbackMessage) {
        val msg = state.feedbackMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeFeedback()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(KinetixColors.Background)
            .statusBarsPadding(),
    ) {
        when {
            state.isLoading -> ScreenLoadingSkeleton(modifier = Modifier.statusBarsPadding())
            state.errorMessage != null -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(KinetixSpacing.ScreenHorizontal),
                contentAlignment = Alignment.Center,
            ) {
                ErrorStateCard(
                    message = state.errorMessage.orEmpty(),
                    onRetry = viewModel::retry,
                )
            }
            else -> {
                val member = state.member ?: return@Box
                val extras = state.extras ?: return@Box
                val firstName = member.fullName.substringBefore(" ")
                val initials = member.fullName
                    .split(" ")
                    .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                    .take(2)
                    .joinToString("")
                    .ifBlank { "KX" }
                val unreadCount = extras.notifications.count { it.isUnread }

                PullToRefreshBox(
                    isRefreshing = state.isRefreshing,
                    onRefresh = viewModel::refresh,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = KinetixSpacing.ScreenHorizontal,
                            end = KinetixSpacing.ScreenHorizontal,
                            top = 12.dp,
                            bottom = KinetixSpacing.BottomNavClearance,
                        ),
                        verticalArrangement = Arrangement.spacedBy(24.dp),
                    ) {
                        // 1. Header
                        item(key = "header", contentType = "header") {
                            HomeHeaderSection(
                                firstName = firstName,
                                dateLabel = extras.dateLabel,
                                initials = initials,
                                unreadCount = unreadCount,
                                onNotificationsClick = { showNotificationsDialog = true },
                                onAvatarClick = onOpenProfile,
                            )
                        }

                        if (state.isOffline) {
                            item(key = "offline", contentType = "banner") {
                                OfflineBanner(onRetry = viewModel::retry)
                            }
                        }

                        // 2. Week strip
                        item(key = "week_strip", contentType = "week_strip") {
                            WeekStripSection(
                                days = extras.weekDays,
                                selectedDayId = state.selectedDayId,
                                onSelectDay = { viewModel.selectDay(it.id) },
                            )
                        }

                        // 3. Today's workout hero
                        item(key = "todays_workout", contentType = "hero") {
                            TodaysWorkoutHeroSection(
                                workout = state.todaysWorkout,
                                hasStarted = extras.hasStartedTodaysWorkout,
                                onOpenDetail = onOpenWorkoutDetail,
                                onStartOrResume = { id ->
                                    viewModel.markWorkoutStarted()
                                    onStartWorkout(id)
                                },
                            )
                        }

                        // 4. Quick actions
                        item(key = "quick_actions", contentType = "quick_actions") {
                            QuickActionsSection(
                                isCheckedIn = extras.isCheckedInToday,
                                checkInLabel = extras.checkInTimeLabel,
                                onLogMeal = onOpenLogMeal,
                                onAddWater = viewModel::addWater,
                                onLogWeight = { showLogWeightDialog = true },
                                onCheckIn = viewModel::toggleCheckIn,
                            )
                        }

                        // 5. Activity rings
                        state.progress?.let { progress ->
                            item(key = "activity_rings", contentType = "rings") {
                                ActivityRingsSection(
                                    minutesDone = state.weeklyMinutesDone,
                                    minutesTarget = member.weeklyMinutesTarget,
                                    sessionsDone = state.weeklySessionsDone,
                                    sessionsTarget = member.weeklyWorkoutTarget,
                                    streakDays = progress.currentStreakDays,
                                    onSeeAll = onOpenProgress,
                                )
                            }
                        }

                        // 6. Nutrition (calories, protein, carbs, fat, water left)
                        item(key = "nutrition", contentType = "nutrition") {
                            NutritionOverviewSection(
                                diet = state.diet,
                                onOpenDiet = onOpenDiet,
                            )
                        }

                        // 7. Today's next meal with "Mark as eaten"
                        item(key = "next_meal", contentType = "meal") {
                            NextMealSection(
                                nextMeal = state.nextMeal,
                                onMarkEaten = viewModel::markMealEaten,
                                onOpenDiet = onOpenDiet,
                            )
                        }

                        // 8. Trainer note card with Message action
                        item(key = "trainer_note", contentType = "trainer_note") {
                            TrainerNoteSection(
                                note = state.latestTrainerNote,
                                onMessageCoach = { showMessageCoachDialog = true },
                                onAssignCoach = onOpenProfile,
                            )
                        }

                        // 9. Upcoming session / class with Book or Cancel
                        item(key = "upcoming_class", contentType = "class") {
                            UpcomingClassSection(
                                upcomingClass = extras.upcomingClass,
                                onToggleBook = viewModel::toggleClassBooking,
                            )
                        }

                        // 10. Progress snapshot with sparkline + monthly delta
                        state.progress?.let { progress ->
                            item(key = "progress_snapshot", contentType = "progress") {
                                ProgressSnapshotSection(
                                    progress = progress,
                                    monthChangeKg = extras.weightChangeThisMonthKg,
                                    onOpenProgress = onOpenProgress,
                                )
                            }
                        }

                        // 11. Gym card: branch, hours, membership expiry, announcement
                        item(key = "gym_card", contentType = "gym_card") {
                            GymBranchCardSection(
                                member = member,
                                announcement = extras.announcement,
                                onOpenProfile = onOpenProfile,
                            )
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 92.dp, start = 16.dp, end = 16.dp),
        )
    }

    if (showNotificationsDialog) {
        val list = state.extras?.notifications.orEmpty()
        NotificationsDialog(
            notifications = list,
            onDismiss = { showNotificationsDialog = false },
            onMarkAllRead = {
                viewModel.markAllNotificationsRead()
                showNotificationsDialog = false
            },
        )
    }

    if (showLogWeightDialog) {
        QuickWeightDialog(
            currentWeight = state.progress?.currentWeightKg ?: 74.6f,
            onDismiss = { showLogWeightDialog = false },
            onSave = {
                viewModel.logWeight(it)
                showLogWeightDialog = false
            },
        )
    }

    if (showMessageCoachDialog) {
        MessageCoachDialog(
            coachName = state.latestTrainerNote?.trainerName ?: "Coach",
            onDismiss = { showMessageCoachDialog = false },
            onSend = {
                viewModel.sendTrainerMessage(it)
                showMessageCoachDialog = false
            },
        )
    }
}

@Composable
private fun NotificationsDialog(
    notifications: List<AppNotification>,
    onDismiss: () -> Unit,
    onMarkAllRead: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = KinetixColors.Surface,
        title = { Text("Notifications", color = KinetixColors.TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                notifications.take(4).forEachIndexed { idx, item ->
                    Column {
                        Text(
                            text = item.title + if (item.isUnread) " •" else "",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (item.isUnread) KinetixColors.BlueText else KinetixColors.TextPrimary,
                        )
                        Text(item.body, style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextSecondary)
                        Text(item.timeLabel, style = MaterialTheme.typography.labelSmall, color = KinetixColors.TextMuted)
                    }
                    if (idx < notifications.take(4).lastIndex) {
                        HorizontalDivider(thickness = 0.5.dp, color = KinetixColors.Separator)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onMarkAllRead) { Text("Mark all read", color = KinetixColors.BlueText) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = KinetixColors.TextMuted) }
        },
    )
}

@Composable
private fun QuickWeightDialog(
    currentWeight: Float,
    onDismiss: () -> Unit,
    onSave: (Float) -> Unit,
) {
    var input by remember { mutableStateOf(String.format(Locale.US, "%.1f", currentWeight)) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = KinetixColors.Surface,
        title = { Text("Log Weight", color = KinetixColors.TextPrimary) },
        text = { KinetixTextField(input, { input = it.take(5) }, "Weight (kg)", "74.4", KeyboardType.Decimal) },
        confirmButton = {
            TextButton(onClick = { input.toFloatOrNull()?.let(onSave) }) {
                Text("Save", color = KinetixColors.BlueText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = KinetixColors.TextMuted) }
        },
    )
}

@Composable
private fun MessageCoachDialog(
    coachName: String,
    onDismiss: () -> Unit,
    onSend: (String) -> Unit,
) {
    var text by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = KinetixColors.Surface,
        title = { Text("Message $coachName", color = KinetixColors.TextPrimary) },
        text = { KinetixTextField(text, { text = it }, "Your message", "Ask about form, weight or recovery") },
        confirmButton = {
            TextButton(onClick = { if (text.isNotBlank()) onSend(text) }) {
                Text("Send", color = KinetixColors.BlueText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = KinetixColors.TextMuted) }
        },
    )
}
