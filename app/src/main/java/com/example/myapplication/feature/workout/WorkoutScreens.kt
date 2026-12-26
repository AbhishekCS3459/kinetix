package com.example.myapplication.feature.workout

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.size.Size
import com.example.myapplication.R
import com.example.myapplication.core.data.WorkoutFixtures
import com.example.myapplication.core.designsystem.EmptyStateCard
import com.example.myapplication.core.designsystem.ErrorStateCard
import com.example.myapplication.core.designsystem.InfoChip
import com.example.myapplication.core.designsystem.KinetixCard
import com.example.myapplication.core.designsystem.KinetixColors
import com.example.myapplication.core.designsystem.KinetixPrimaryButton
import com.example.myapplication.core.designsystem.KinetixSecondaryButton
import com.example.myapplication.core.designsystem.KinetixShapes
import com.example.myapplication.core.designsystem.KinetixSpacing
import com.example.myapplication.core.designsystem.KinetixTheme
import com.example.myapplication.core.designsystem.MetricStyleMedium
import com.example.myapplication.core.designsystem.MetricStyleSmall
import com.example.myapplication.core.designsystem.OfflineBanner
import com.example.myapplication.core.designsystem.ScreenLoadingSkeleton
import com.example.myapplication.core.designsystem.SectionHeader
import com.example.myapplication.core.designsystem.SegmentedPillTabs
import com.example.myapplication.core.designsystem.StatusBadge
import com.example.myapplication.core.designsystem.workoutArtworkRes
import com.example.myapplication.core.designsystem.workoutLightingSheen
import com.example.myapplication.core.designsystem.workoutTintOverlay
import com.example.myapplication.core.model.ActiveWorkoutSummary
import com.example.myapplication.core.model.Exercise
import com.example.myapplication.core.model.ExercisePhase
import com.example.myapplication.core.model.LoggedSet
import com.example.myapplication.core.model.PersonalRecord
import com.example.myapplication.core.model.ScheduleDayStatus
import com.example.myapplication.core.model.TrainingProgramSummary
import com.example.myapplication.core.model.WorkoutPlanItem
import com.example.myapplication.core.model.WorkoutSessionRecord
import java.util.Locale

@Composable
fun WorkoutHubRouteScreen(
    viewModel: WorkoutViewModel,
    onOpenWorkoutDetail: (String) -> Unit,
    onStartWorkout: (String) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Status bar inset pinned on the root container so scrolling content never passes under system clock/battery.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KinetixColors.Background)
            .statusBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = KinetixSpacing.ScreenHorizontal, vertical = 12.dp),
        ) {
            Text(
                text = stringResource(R.string.workout_title),
                style = MaterialTheme.typography.displaySmall,
                color = KinetixColors.TextPrimary,
            )
            Spacer(modifier = Modifier.height(12.dp))
            SegmentedPillTabs(
                items = WorkoutHubTab.entries,
                selectedItem = state.selectedTab,
                labelProvider = { it.label },
                onSelect = viewModel::selectTab,
            )
        }

        when {
            state.isLoading -> ScreenLoadingSkeleton()
            state.errorMessage != null -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(KinetixSpacing.ScreenHorizontal),
                contentAlignment = Alignment.Center,
            ) {
                ErrorStateCard(message = state.errorMessage.orEmpty(), onRetry = viewModel::retry)
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = KinetixSpacing.ScreenHorizontal,
                        end = KinetixSpacing.ScreenHorizontal,
                        top = 6.dp,
                        bottom = KinetixSpacing.BottomNavClearance,
                    ),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    if (state.isOffline) {
                        item(key = "offline", contentType = "banner") {
                            OfflineBanner(onRetry = viewModel::retry)
                        }
                    }

                    when (state.selectedTab) {
                        WorkoutHubTab.PLAN -> {
                            if (state.plans.isEmpty()) {
                                item(key = "no_workout", contentType = "empty") {
                                    EmptyStateCard(
                                        icon = Icons.Rounded.FitnessCenter,
                                        title = stringResource(R.string.workout_no_plan_title),
                                        description = stringResource(R.string.workout_no_plan_desc),
                                    )
                                }
                            } else {
                                val todayPlan = state.plans.firstOrNull { it.isScheduledToday } ?: state.plans.first()
                                val upcoming = state.plans.filterNot { it.id == todayPlan.id }

                                item(key = "program_summary", contentType = "summary") {
                                    PlanSummaryCard(summary = state.programSummary)
                                }

                                item(key = "week_strip", contentType = "week_strip") {
                                    PlanWeekStrip(
                                        plans = state.plans,
                                        selectedDay = state.selectedDateOfMonth,
                                        onSelectDay = {
                                            viewModel.selectDate(it)
                                            viewModel.selectTab(WorkoutHubTab.SCHEDULE)
                                        },
                                    )
                                }

                                item(key = "today_hero", contentType = "hero") {
                                    TodayWorkoutPlanHero(
                                        workout = todayPlan,
                                        hasStarted = state.hasStartedToday,
                                        onOpenDetail = { onOpenWorkoutDetail(todayPlan.id) },
                                        onStart = { onStartWorkout(todayPlan.id) },
                                    )
                                }

                                item(key = "upcoming_header", contentType = "header") {
                                    SectionHeader(title = "Other Sessions This Week")
                                }

                                items(upcoming, key = { it.id }, contentType = { "compact_row" }) { plan ->
                                    CompactWorkoutRow(
                                        workout = plan,
                                        onClick = { onOpenWorkoutDetail(plan.id) },
                                    )
                                }

                                item(key = "weekly_coach_note", contentType = "note") {
                                    WeeklyCoachNoteCard(
                                        coachName = state.programSummary.coachName,
                                        note = state.programSummary.weeklyCoachNote,
                                    )
                                }
                            }
                        }

                        WorkoutHubTab.SCHEDULE -> {
                            item(key = "schedule_mode", contentType = "toggle") {
                                SegmentedPillTabs(
                                    items = ScheduleViewMode.entries,
                                    selectedItem = state.scheduleMode,
                                    labelProvider = { it.label },
                                    onSelect = viewModel::selectScheduleMode,
                                )
                            }

                            item(key = "calendar_view", contentType = "calendar") {
                                if (state.scheduleMode == ScheduleViewMode.WEEK) {
                                    PlanWeekStrip(
                                        plans = state.plans,
                                        selectedDay = state.selectedDateOfMonth,
                                        onSelectDay = viewModel::selectDate,
                                    )
                                } else {
                                    MonthScheduleGrid(
                                        plans = state.plans,
                                        selectedDay = state.selectedDateOfMonth,
                                        onSelectDay = viewModel::selectDate,
                                    )
                                }
                            }

                            item(key = "selected_day_detail", contentType = "day_detail") {
                                val matching = state.plans.firstOrNull { it.dayOfMonth == state.selectedDateOfMonth }
                                SelectedDayDetailCard(
                                    dayOfMonth = state.selectedDateOfMonth,
                                    workout = matching,
                                    onOpenDetail = { if (matching != null) onOpenWorkoutDetail(matching.id) },
                                    onStart = { if (matching != null) onStartWorkout(matching.id) },
                                )
                            }
                        }

                        WorkoutHubTab.HISTORY -> {
                            item(key = "history_summary", contentType = "summary") {
                                HistorySummaryRow(
                                    history = state.history,
                                    streakDays = state.streakDays,
                                )
                            }

                            item(key = "pr_header", contentType = "header") {
                                SectionHeader(title = "Personal Records")
                            }

                            item(key = "pr_card", contentType = "prs") {
                                PersonalRecordsCard(records = state.personalRecords)
                            }

                            item(key = "past_header", contentType = "header") {
                                SectionHeader(title = "Past Sessions")
                            }

                            if (state.history.isEmpty()) {
                                item(key = "empty_history", contentType = "empty") {
                                    EmptyStateCard(
                                        icon = Icons.Rounded.History,
                                        title = stringResource(R.string.workout_empty_history_title),
                                        description = stringResource(R.string.workout_empty_history_desc),
                                    )
                                }
                            } else {
                                items(state.history, key = { it.id }, contentType = { "history_row" }) { record ->
                                    HistoryRecordCard(record)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlanSummaryCard(summary: TrainingProgramSummary) {
    val ratio = summary.completedThisWeek.toFloat() / summary.targetThisWeek.coerceAtLeast(1)
    val animated by animateFloatAsState(ratio.coerceIn(0f, 1f), tween(500), label = "wk_prog")

    KinetixCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(summary.programName, style = MaterialTheme.typography.titleLarge)
                Text(summary.coachName, style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
            }
            StatusBadge("Week ${summary.currentWeek} of ${summary.totalWeeks}", Icons.Rounded.FitnessCenter, KinetixColors.BlueText)
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Weekly progress", style = MaterialTheme.typography.labelSmall, color = KinetixColors.TextMuted)
            Text("${summary.completedThisWeek} / ${summary.targetThisWeek} workouts", style = MetricStyleSmall, color = KinetixColors.Success)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(KinetixShapes.Chip)
                .background(Color.White.copy(alpha = 0.08f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animated)
                    .height(6.dp)
                    .clip(KinetixShapes.Chip)
                    .background(KinetixColors.PrimaryGradient),
            )
        }
    }
}

@Composable
private fun PlanWeekStrip(
    plans: List<WorkoutPlanItem>,
    selectedDay: Int,
    onSelectDay: (Int) -> Unit,
) {
    val weekDays = listOf(
        Triple("M", 21, ScheduleDayStatus.DONE),
        Triple("T", 22, plans.firstOrNull { it.dayOfMonth == 22 }?.dayStatus ?: ScheduleDayStatus.DONE),
        Triple("W", 23, ScheduleDayStatus.REST),
        Triple("T", 24, plans.firstOrNull { it.dayOfMonth == 24 }?.dayStatus ?: ScheduleDayStatus.MISSED),
        Triple("F", 25, plans.firstOrNull { it.dayOfMonth == 25 }?.dayStatus ?: ScheduleDayStatus.DONE),
        Triple("S", 26, ScheduleDayStatus.TODAY),
        Triple("S", 27, ScheduleDayStatus.UPCOMING),
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(KinetixShapes.Card)
            .background(KinetixColors.Surface)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        weekDays.forEach { (short, dayNum, status) ->
            val selected = dayNum == selectedDay
            val bg = when {
                selected -> KinetixColors.PrimaryBlue.copy(alpha = 0.22f)
                status == ScheduleDayStatus.TODAY -> KinetixColors.CardElevated
                else -> Color.Transparent
            }
            val border = when {
                selected -> KinetixColors.PrimaryBlue
                status == ScheduleDayStatus.TODAY -> KinetixColors.BorderStrong
                else -> Color.Transparent
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 62.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(bg)
                    .border(if (border != Color.Transparent) 1.dp else 0.dp, border, RoundedCornerShape(14.dp))
                    .clickable(role = Role.Button) { onSelectDay(dayNum) }
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(short, style = MaterialTheme.typography.labelSmall, color = if (selected) KinetixColors.BlueText else KinetixColors.TextMuted)
                Text("$dayNum", style = MetricStyleSmall)
                StatusDot(status)
            }
        }
    }
}

@Composable
private fun StatusDot(status: ScheduleDayStatus) {
    when (status) {
        ScheduleDayStatus.DONE -> Icon(Icons.Rounded.Check, contentDescription = "Done", tint = KinetixColors.Success, modifier = Modifier.size(13.dp))
        ScheduleDayStatus.TODAY -> Box(Modifier.size(6.dp).clip(CircleShape).background(KinetixColors.PrimaryBlue))
        ScheduleDayStatus.UPCOMING -> Box(Modifier.size(5.dp).clip(CircleShape).background(KinetixColors.Violet))
        ScheduleDayStatus.MISSED -> Icon(Icons.Rounded.ErrorOutline, contentDescription = "Missed", tint = KinetixColors.Error, modifier = Modifier.size(13.dp))
        ScheduleDayStatus.REST -> Box(Modifier.size(width = 8.dp, height = 2.dp).clip(KinetixShapes.Chip).background(KinetixColors.TextMuted.copy(alpha = 0.5f)))
    }
}

@Composable
private fun TodayWorkoutPlanHero(
    workout: WorkoutPlanItem,
    hasStarted: Boolean,
    onOpenDetail: () -> Unit,
    onStart: () -> Unit,
) {
    val context = LocalContext.current
    val request = remember(workout.artKey) {
        ImageRequest.Builder(context)
            .data(workoutArtworkRes(workout.artKey))
            .size(Size(960, 640))
            .build()
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(274.dp)
            .clip(KinetixShapes.CardLarge)
            .clickable(role = Role.Button, onClick = onOpenDetail),
    ) {
        AsyncImage(
            model = request,
            contentDescription = workout.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(modifier = Modifier.fillMaxSize().background(workoutLightingSheen(workout.artKey)))
        Box(modifier = Modifier.fillMaxSize().background(workoutTintOverlay(workout.artKey)))

        // "Today" shown exactly once on the hero card
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StatusBadge("Today", Icons.Rounded.PlayArrow, KinetixColors.BlueText)
            Box(
                modifier = Modifier
                    .clip(KinetixShapes.Chip)
                    .background(KinetixColors.ChipSurface)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(workout.difficulty.label, style = MaterialTheme.typography.labelSmall, color = KinetixColors.TextPrimary)
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(18.dp),
        ) {
            Text(workout.title, style = MaterialTheme.typography.headlineSmall, color = KinetixColors.TextPrimary)
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                "${workout.durationMinutes} min · ${workout.estimatedKcal} kcal · ${workout.exercises.size} exercises",
                style = MaterialTheme.typography.bodySmall,
                color = KinetixColors.TextSecondary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Target: ${workout.targetMuscles}  •  ${workout.equipmentSummary}",
                style = MaterialTheme.typography.labelSmall,
                color = KinetixColors.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(14.dp))
            KinetixPrimaryButton(
                text = if (hasStarted) "Resume Workout" else stringResource(R.string.action_start_workout),
                leadingIcon = Icons.Rounded.PlayArrow,
                onClick = onStart,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun CompactWorkoutRow(
    workout: WorkoutPlanItem,
    onClick: () -> Unit,
) {
    val context = LocalContext.current
    val request = remember(workout.artKey) {
        ImageRequest.Builder(context)
            .data(workoutArtworkRes(workout.artKey))
            .size(Size(220, 220))
            .build()
    }
    KinetixCard(
        contentPadding = PaddingValues(12.dp),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(14.dp)),
            ) {
                AsyncImage(
                    model = request,
                    contentDescription = workout.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(modifier = Modifier.fillMaxSize().background(workoutLightingSheen(workout.artKey)))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(workout.dayLabel, style = MaterialTheme.typography.labelSmall, color = KinetixColors.TextMuted)
                Text(workout.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "${workout.durationMinutes} min · ${workout.exercises.size} exercises",
                    style = MaterialTheme.typography.bodySmall,
                    color = KinetixColors.TextMuted,
                )
            }
            val (badgeColor, icon) = when (workout.dayStatus) {
                ScheduleDayStatus.DONE -> KinetixColors.Success to Icons.Rounded.CheckCircle
                ScheduleDayStatus.MISSED -> KinetixColors.Error to Icons.Rounded.ErrorOutline
                ScheduleDayStatus.TODAY -> KinetixColors.BlueText to Icons.Rounded.PlayArrow
                ScheduleDayStatus.UPCOMING -> KinetixColors.Violet to Icons.Rounded.Schedule
                ScheduleDayStatus.REST -> KinetixColors.TextMuted to Icons.Rounded.Schedule
            }
            StatusBadge(workout.dayStatus.label, icon, badgeColor)
        }
    }
}

@Composable
private fun WeeklyCoachNoteCard(coachName: String, note: String) {
    KinetixCard {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Rounded.TipsAndUpdates, contentDescription = null, tint = KinetixColors.Violet, modifier = Modifier.size(20.dp))
            Column {
                Text("Coach Note · $coachName", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(4.dp))
                Text(note, style = MaterialTheme.typography.bodyMedium, color = KinetixColors.TextSecondary)
            }
        }
    }
}

@Composable
private fun MonthScheduleGrid(
    plans: List<WorkoutPlanItem>,
    selectedDay: Int,
    onSelectDay: (Int) -> Unit,
) {
    val planDays = remember(plans) { plans.associateBy { it.dayOfMonth } }
    KinetixCard {
        Text("December 2026", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            listOf("M", "T", "W", "T", "F", "S", "S").forEach { d ->
                Text(d, style = MaterialTheme.typography.labelSmall, color = KinetixColors.TextMuted, modifier = Modifier.width(36.dp), textAlign = TextAlign.Center)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        // Dec 1, 2026 is Tuesday (1 leading blank cell in Mon-start grid)
        val cells = listOf<Int?>(null) + (1..31).toList()
        cells.chunked(7).forEach { week ->
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceAround) {
                for (i in 0 until 7) {
                    val day = week.getOrNull(i)
                    if (day == null) {
                        Spacer(modifier = Modifier.size(38.dp))
                    } else {
                        val status = when {
                            day == 26 -> ScheduleDayStatus.TODAY
                            planDays.containsKey(day) -> planDays[day]!!.dayStatus
                            day < 26 && day % 3 != 0 -> ScheduleDayStatus.DONE
                            day < 26 -> ScheduleDayStatus.REST
                            else -> ScheduleDayStatus.REST
                        }
                        val isSelected = day == selectedDay
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isSelected -> KinetixColors.PrimaryBlue
                                        status == ScheduleDayStatus.TODAY -> KinetixColors.CardElevated
                                        else -> Color.Transparent
                                    }
                                )
                                .clickable { onSelectDay(day) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "$day",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) KinetixColors.TextPrimary else KinetixColors.TextSecondary,
                                )
                                if (!isSelected && status != ScheduleDayStatus.REST) {
                                    Box(
                                        modifier = Modifier
                                            .size(4.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when (status) {
                                                    ScheduleDayStatus.DONE -> KinetixColors.Success
                                                    ScheduleDayStatus.MISSED -> KinetixColors.Error
                                                    ScheduleDayStatus.TODAY -> KinetixColors.BlueText
                                                    else -> KinetixColors.Violet
                                                }
                                            ),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectedDayDetailCard(
    dayOfMonth: Int,
    workout: WorkoutPlanItem?,
    onOpenDetail: () -> Unit,
    onStart: () -> Unit,
) {
    if (workout == null) {
        EmptyStateCard(
            icon = Icons.Rounded.Schedule,
            title = "Dec $dayOfMonth · Rest & Recovery",
            description = "No scheduled gym session. Aim for light walking, stretching, and solid sleep.",
        )
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            CompactWorkoutRow(workout = workout, onClick = onOpenDetail)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KinetixPrimaryButton(
                    text = if (workout.dayStatus == ScheduleDayStatus.DONE) "Repeat Workout" else stringResource(R.string.action_start_workout),
                    leadingIcon = Icons.Rounded.PlayArrow,
                    onClick = onStart,
                    modifier = Modifier.weight(1f),
                )
                KinetixSecondaryButton(
                    text = stringResource(R.string.action_view_details),
                    onClick = onOpenDetail,
                    modifier = Modifier.weight(0.8f),
                )
            }
        }
    }
}

@Composable
private fun HistorySummaryRow(history: List<WorkoutSessionRecord>, streakDays: Int) {
    val totalMin = history.sumOf { it.durationMinutes }
    val totalKcal = history.sumOf { it.caloriesBurned }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        MetricMiniBox("Sessions", "${history.size}", Modifier.weight(1f))
        MetricMiniBox("Minutes", "$totalMin", Modifier.weight(1f))
        MetricMiniBox("Streak", "${streakDays}d", Modifier.weight(1f))
        MetricMiniBox("kcal", "$totalKcal", Modifier.weight(1f))
    }
}

@Composable
private fun PersonalRecordsCard(records: List<PersonalRecord>) {
    KinetixCard(contentPadding = PaddingValues(0.dp)) {
        records.forEachIndexed { idx, pr ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = KinetixColors.Warning, modifier = Modifier.size(18.dp))
                    Column {
                        Text(pr.exerciseName, style = MaterialTheme.typography.titleSmall)
                        Text(pr.dateLabel, style = MaterialTheme.typography.labelSmall, color = KinetixColors.TextMuted)
                    }
                }
                Text(pr.valueLabel, style = MetricStyleSmall, color = KinetixColors.Success)
            }
            if (idx < records.lastIndex) {
                HorizontalDivider(thickness = 0.5.dp, color = KinetixColors.Separator, modifier = Modifier.padding(start = 44.dp))
            }
        }
    }
}

@Composable
private fun HistoryRecordCard(record: WorkoutSessionRecord) {
    KinetixCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(record.workoutTitle, style = MaterialTheme.typography.titleMedium)
                Text(record.completedDateLabel, style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
            }
            StatusBadge(record.category.label, Icons.Rounded.CheckCircle, KinetixColors.Success)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            InfoChip(Icons.Rounded.Schedule, "${record.durationMinutes} min", KinetixColors.BlueText)
            InfoChip(Icons.Rounded.LocalFireDepartment, "${record.caloriesBurned} kcal", KinetixColors.MagentaText)
            InfoChip(Icons.Rounded.FitnessCenter, "${record.totalSetsCompleted} sets", KinetixColors.Violet)
        }
    }
}

@Composable
fun WorkoutDetailRouteScreen(
    workoutId: String,
    viewModel: WorkoutViewModel,
    onBack: () -> Unit,
    onStartWorkout: (String) -> Unit,
    onOpenExercise: (String, String) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val workout = state.plans.firstOrNull { it.id == workoutId }

    if (workout == null) {
        Box(
            modifier = Modifier.fillMaxSize().background(KinetixColors.Background).padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            EmptyStateCard(Icons.Rounded.FitnessCenter, "Workout unavailable", "Return to the training plan to pick another session.", actionLabel = "Go Back", onAction = onBack)
        }
        return
    }

    val grouped = remember(workout.exercises) {
        workout.exercises.groupBy { it.phase }
    }

    Column(modifier = Modifier.fillMaxSize().background(KinetixColors.Background)) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "hero") {
                Box(modifier = Modifier.fillMaxWidth().height(250.dp)) {
                    AsyncImage(
                        model = workoutArtworkRes(workout.artKey),
                        contentDescription = workout.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(modifier = Modifier.fillMaxSize().background(workoutLightingSheen(workout.artKey)))
                    Box(modifier = Modifier.fillMaxSize().background(workoutTintOverlay(workout.artKey)))
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .statusBarsPadding()
                            .padding(8.dp)
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(KinetixColors.ChipSurface),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = KinetixColors.TextPrimary)
                    }
                    Column(modifier = Modifier.align(Alignment.BottomStart).padding(KinetixSpacing.lg)) {
                        Text("${workout.category.label} · ${workout.difficulty.label}", style = MaterialTheme.typography.labelMedium, color = KinetixColors.TextSecondary)
                        Text(workout.title, style = MaterialTheme.typography.headlineLarge)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "${workout.durationMinutes} min · ${workout.estimatedKcal} kcal · ${workout.exercises.size} exercises",
                            style = MaterialTheme.typography.bodySmall,
                            color = KinetixColors.TextSecondary,
                        )
                    }
                }
            }

            item(key = "coach_note") {
                KinetixCard(modifier = Modifier.padding(horizontal = KinetixSpacing.ScreenHorizontal)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Rounded.TipsAndUpdates, contentDescription = null, tint = KinetixColors.Violet)
                        Column {
                            Text(workout.coachName, style = MaterialTheme.typography.titleSmall)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(workout.coachNote, style = MaterialTheme.typography.bodyMedium, color = KinetixColors.TextSecondary)
                        }
                    }
                }
            }

            ExercisePhase.entries.forEach { phase ->
                val list = grouped[phase].orEmpty()
                if (list.isNotEmpty()) {
                    item(key = "phase_${phase.name}") {
                        SectionHeader(
                            title = phase.label,
                            modifier = Modifier.padding(horizontal = KinetixSpacing.ScreenHorizontal),
                        )
                    }
                    items(list, key = { it.id }) { ex ->
                        val weightLabel = if (ex.targetWeightKg > 0f) " · ${formatWeight(ex.targetWeightKg)} kg" else " · Bodyweight"
                        KinetixCard(
                            modifier = Modifier.padding(horizontal = KinetixSpacing.ScreenHorizontal),
                            onClick = { onOpenExercise(workout.id, ex.id) },
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ex.name, style = MaterialTheme.typography.titleMedium)
                                    Text("${ex.muscleGroup} · ${ex.equipment}", style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        "${ex.sets} × ${ex.targetReps}$weightLabel · Rest ${ex.restSeconds}s",
                                        style = MetricStyleSmall,
                                        color = KinetixColors.BlueText,
                                    )
                                }
                                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = KinetixColors.TextMuted)
                            }
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(KinetixColors.Surface)
                .navigationBarsPadding()
                .padding(horizontal = KinetixSpacing.ScreenHorizontal, vertical = 12.dp),
        ) {
            KinetixPrimaryButton(
                text = stringResource(R.string.action_start_workout),
                leadingIcon = Icons.Rounded.PlayArrow,
                onClick = { onStartWorkout(workout.id) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun ExerciseDetailRouteScreen(
    workoutId: String,
    exerciseId: String,
    viewModel: WorkoutViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val exercise = state.plans.firstOrNull { it.id == workoutId }?.exercises?.firstOrNull { it.id == exerciseId }

    Column(
        modifier = Modifier.fillMaxSize().background(KinetixColors.Background).statusBarsPadding().navigationBarsPadding(),
    ) {
        TopBackBar(title = "Exercise Guide", onBack = onBack)
        if (exercise == null) {
            Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                EmptyStateCard(Icons.Rounded.FitnessCenter, "Exercise not found", "Return to workout details.", actionLabel = "Back", onAction = onBack)
            }
            return@Column
        }
        ExerciseDetailBody(exercise)
    }
}

@Composable
private fun ExerciseDetailBody(exercise: Exercise) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(KinetixSpacing.ScreenHorizontal),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(190.dp).clip(KinetixShapes.CardLarge)) {
            AsyncImage(
                model = workoutArtworkRes(exercise.artKey),
                contentDescription = exercise.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(modifier = Modifier.fillMaxSize().background(workoutLightingSheen(exercise.artKey)))
            Box(modifier = Modifier.fillMaxSize().background(workoutTintOverlay(exercise.artKey)))
            Column(modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                Text("${exercise.phase.label} · ${exercise.muscleGroup}", style = MaterialTheme.typography.labelMedium, color = KinetixColors.TextSecondary)
                Text(exercise.name, style = MaterialTheme.typography.headlineMedium)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricMiniBox("Sets", "${exercise.sets}", Modifier.weight(1f))
            MetricMiniBox("Reps", exercise.targetReps, Modifier.weight(1f))
            MetricMiniBox("Rest", "${exercise.restSeconds}s", Modifier.weight(1f))
        }

        KinetixCard {
            Text("Equipment", style = MaterialTheme.typography.labelMedium, color = KinetixColors.TextMuted)
            Text(exercise.equipment, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(12.dp))
            Text("Form Cues", style = MaterialTheme.typography.titleSmall, color = KinetixColors.BlueText)
            Spacer(modifier = Modifier.height(6.dp))
            exercise.formCues.forEachIndexed { idx, cue ->
                Row(modifier = Modifier.padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${idx + 1}.", style = MetricStyleSmall, color = KinetixColors.Violet)
                    Text(cue, style = MaterialTheme.typography.bodyMedium, color = KinetixColors.TextSecondary)
                }
            }
        }

        KinetixCard {
            Text("Coach Tip", style = MaterialTheme.typography.titleSmall, color = KinetixColors.Success)
            Spacer(modifier = Modifier.height(4.dp))
            Text(exercise.coachTip, style = MaterialTheme.typography.bodyMedium, color = KinetixColors.TextPrimary)
        }
    }
}

@Composable
fun ActiveSessionRouteScreen(
    workoutId: String,
    viewModel: WorkoutViewModel,
    onBack: () -> Unit,
    onFinished: (ActiveWorkoutSummary) -> Unit,
) {
    val session by viewModel.activeSession.collectAsStateWithLifecycle()

    LaunchedEffect(workoutId) {
        viewModel.startSession(workoutId)
    }

    val workout = session.workout
    if (workout == null) {
        ScreenLoadingSkeleton(modifier = Modifier.background(KinetixColors.Background).fillMaxSize().statusBarsPadding())
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().background(KinetixColors.Background).statusBarsPadding().navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = KinetixColors.TextPrimary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(workout.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                Text(
                    "Elapsed ${formatSeconds(session.elapsedSeconds)} · ${session.completedSets}/${session.totalSets} sets",
                    style = MaterialTheme.typography.bodySmall,
                    color = KinetixColors.BlueText,
                )
            }
            IconButton(onClick = viewModel::togglePause, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = if (session.isTimerPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                    contentDescription = if (session.isTimerPaused) "Resume timer" else "Pause timer",
                    tint = KinetixColors.TextPrimary,
                )
            }
        }

        AnimatedVisibility(visible = session.restSecondsRemaining > 0) {
            RestTimerBanner(
                secondsRemaining = session.restSecondsRemaining,
                totalSeconds = session.restTotalSeconds.coerceAtLeast(1),
                onSkip = viewModel::skipRest,
                modifier = Modifier.padding(horizontal = KinetixSpacing.ScreenHorizontal, vertical = 6.dp),
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(KinetixSpacing.ScreenHorizontal),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            items(workout.exercises, key = { it.id }) { exercise ->
                val sets = session.setsByExercise[exercise.id].orEmpty()
                ActiveExerciseCard(
                    exercise = exercise,
                    sets = sets,
                    onToggleSet = { idx -> viewModel.toggleSetCompleted(exercise.id, idx) },
                    onAdjustWeight = { idx, delta -> viewModel.adjustSetWeight(exercise.id, idx, delta) },
                    onAdjustReps = { idx, delta -> viewModel.adjustSetReps(exercise.id, idx, delta) },
                )
            }
            item { Spacer(modifier = Modifier.height(12.dp)) }
        }

        Box(
            modifier = Modifier.fillMaxWidth().background(KinetixColors.Surface).padding(horizontal = KinetixSpacing.ScreenHorizontal, vertical = 12.dp),
        ) {
            KinetixPrimaryButton(
                text = "Finish Workout (${session.completedSets}/${session.totalSets})",
                leadingIcon = Icons.Rounded.CheckCircle,
                containerColor = if (session.completedSets > 0) KinetixColors.Success else KinetixColors.PrimaryBlue,
                onClick = {
                    val summary = viewModel.finishSession()
                    if (summary != null) onFinished(summary)
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun RestTimerBanner(
    secondsRemaining: Int,
    totalSeconds: Int,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val progress by animateFloatAsState(secondsRemaining.toFloat() / totalSeconds.toFloat(), tween(300), label = "rest_progress")

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(KinetixShapes.Card)
            .background(KinetixColors.Purple.copy(alpha = 0.20f))
            .border(1.dp, KinetixColors.Violet.copy(alpha = 0.55f), KinetixShapes.Card)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(modifier = Modifier.size(46.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(Color.White.copy(alpha = 0.14f), 0f, 360f, false, style = Stroke(5.dp.toPx(), cap = StrokeCap.Round))
                drawArc(
                    brush = Brush.linearGradient(listOf(KinetixColors.PrimaryBlue, KinetixColors.Magenta)),
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(5.dp.toPx(), cap = StrokeCap.Round),
                )
            }
            Text("${secondsRemaining}s", style = MetricStyleSmall)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text("Rest Timer", style = MaterialTheme.typography.titleSmall)
            Text("Breathe & recover before next set", style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextSecondary)
        }
        KinetixSecondaryButton(text = stringResource(R.string.action_skip), leadingIcon = Icons.Rounded.SkipNext, onClick = onSkip)
    }
}

@Composable
private fun ActiveExerciseCard(
    exercise: Exercise,
    sets: List<LoggedSet>,
    onToggleSet: (Int) -> Unit,
    onAdjustWeight: (Int, Float) -> Unit,
    onAdjustReps: (Int, Int) -> Unit,
) {
    KinetixCard {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(exercise.name, style = MaterialTheme.typography.titleMedium)
                Text("${exercise.phase.label} · Target ${exercise.targetReps} reps", style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
            }
            Text("${sets.count { it.completed }}/${sets.size}", style = MetricStyleSmall, color = KinetixColors.Success)
        }
        Spacer(modifier = Modifier.height(10.dp))
        sets.forEach { set ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(KinetixShapes.Button)
                    .background(if (set.completed) KinetixColors.Success.copy(alpha = 0.12f) else KinetixColors.CardElevated)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("S${set.setIndex + 1}", style = MetricStyleSmall, color = KinetixColors.TextMuted, modifier = Modifier.width(24.dp))
                CompactStepper("${formatWeight(set.weightKg)}kg", { onAdjustWeight(set.setIndex, -2.5f) }, { onAdjustWeight(set.setIndex, 2.5f) }, Modifier.weight(1f))
                CompactStepper("${set.reps}r", { onAdjustReps(set.setIndex, -1) }, { onAdjustReps(set.setIndex, 1) }, Modifier.weight(0.9f))
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (set.completed) KinetixColors.Success else KinetixColors.Surface)
                        .clickable { onToggleSet(set.setIndex) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.Check,
                        contentDescription = if (set.completed) "Mark set incomplete" else "Complete set",
                        tint = if (set.completed) KinetixColors.Background else KinetixColors.TextSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactStepper(label: String, onMinus: () -> Unit, onPlus: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.clip(RoundedCornerShape(10.dp)).background(KinetixColors.Surface).padding(horizontal = 2.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(onClick = onMinus, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Rounded.Remove, contentDescription = "Decrease", tint = KinetixColors.TextSecondary, modifier = Modifier.size(16.dp))
        }
        Text(label, style = MetricStyleSmall, maxLines = 1)
        IconButton(onClick = onPlus, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Rounded.Add, contentDescription = "Increase", tint = KinetixColors.TextSecondary, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
fun SessionSummaryRouteScreen(
    workoutTitle: String,
    durationSeconds: Int,
    caloriesBurned: Int,
    completedSets: Int,
    totalSets: Int,
    totalVolumeKg: Int,
    personalRecords: Int,
    onDone: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().background(KinetixColors.Background).statusBarsPadding().navigationBarsPadding().padding(KinetixSpacing.ScreenHorizontal),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(modifier = Modifier.size(88.dp).clip(CircleShape).background(KinetixColors.AccentGradient), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = KinetixColors.TextPrimary, modifier = Modifier.size(44.dp))
        }
        Spacer(modifier = Modifier.height(18.dp))
        Text(stringResource(R.string.workout_summary_title), style = MaterialTheme.typography.headlineLarge)
        Text(workoutTitle, style = MaterialTheme.typography.titleMedium, color = KinetixColors.Violet)
        Spacer(modifier = Modifier.height(24.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricMiniBox("Duration", formatSeconds(durationSeconds), Modifier.weight(1f))
            MetricMiniBox("Calories", "$caloriesBurned kcal", Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricMiniBox("Sets", "$completedSets / $totalSets", Modifier.weight(1f))
            MetricMiniBox("Volume", "$totalVolumeKg kg", Modifier.weight(1f))
        }
        if (personalRecords > 0) {
            Spacer(modifier = Modifier.height(14.dp))
            StatusBadge("$personalRecords New Personal Record", Icons.Rounded.EmojiEvents, KinetixColors.Success)
        }
        Spacer(modifier = Modifier.height(30.dp))
        KinetixPrimaryButton(text = stringResource(R.string.action_done), onClick = onDone, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun MetricMiniBox(label: String, value: String, modifier: Modifier = Modifier) {
    KinetixCard(modifier = modifier, contentPadding = PaddingValues(12.dp)) {
        Text(value, style = MetricStyleMedium, maxLines = 1)
        Text(label, style = MaterialTheme.typography.labelSmall, color = KinetixColors.TextMuted, maxLines = 1)
    }
}

@Composable
internal fun TopBackBar(title: String, onBack: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = KinetixColors.TextPrimary)
        }
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
    }
}

private fun formatSeconds(total: Int): String =
    String.format(Locale.US, "%02d:%02d", total / 60, total % 60)

private fun formatWeight(weight: Float): String =
    if (weight % 1f == 0f) weight.toInt().toString() else String.format(Locale.US, "%.1f", weight)

@Preview(showBackground = true, backgroundColor = 0xFF0D0D12)
@Composable
private fun WorkoutPlanPreview() {
    KinetixTheme {
        Surface(color = KinetixColors.Background) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                PlanSummaryCard(WorkoutFixtures.programSummary)
                TodayWorkoutPlanHero(WorkoutFixtures.plans.first(), false, {}, {})
                CompactWorkoutRow(WorkoutFixtures.plans[2], {})
            }
        }
    }
}
