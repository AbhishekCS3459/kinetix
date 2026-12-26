package com.example.myapplication.feature.home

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.size.Size
import com.example.myapplication.core.data.SampleFixtures
import com.example.myapplication.core.data.WorkoutFixtures
import com.example.myapplication.core.designsystem.ConcentricProgressRings
import com.example.myapplication.core.designsystem.EmptyStateCard
import com.example.myapplication.core.designsystem.KinetixCard
import com.example.myapplication.core.designsystem.KinetixColors
import com.example.myapplication.core.designsystem.KinetixPrimaryButton
import com.example.myapplication.core.designsystem.KinetixSecondaryButton
import com.example.myapplication.core.designsystem.KinetixShapes
import com.example.myapplication.core.designsystem.KinetixTheme
import com.example.myapplication.core.designsystem.MetricStyleLarge
import com.example.myapplication.core.designsystem.MetricStyleMedium
import com.example.myapplication.core.designsystem.MetricStyleSmall
import com.example.myapplication.core.designsystem.RingMetric
import com.example.myapplication.core.designsystem.SectionHeader
import com.example.myapplication.core.designsystem.StatusBadge
import com.example.myapplication.core.designsystem.trainerArtworkRes
import com.example.myapplication.core.designsystem.workoutArtworkRes
import com.example.myapplication.core.model.DietDailySnapshot
import com.example.myapplication.core.model.GymAnnouncement
import com.example.myapplication.core.model.MealEntry
import com.example.myapplication.core.model.MemberProfile
import com.example.myapplication.core.model.MembershipStatus
import com.example.myapplication.core.model.ProgressSnapshot
import com.example.myapplication.core.model.TrainerNote
import com.example.myapplication.core.model.UpcomingClass
import com.example.myapplication.core.model.WeekDayItem
import com.example.myapplication.core.model.WeekDayState
import com.example.myapplication.core.model.WeightPoint
import com.example.myapplication.core.model.WorkoutPlanItem
import java.text.NumberFormat
import java.util.Locale

// 1. Header
@Composable
fun HomeHeaderSection(
    firstName: String,
    dateLabel: String,
    initials: String,
    unreadCount: Int,
    onNotificationsClick: () -> Unit,
    onAvatarClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = dateLabel.uppercase(Locale.US),
                style = MaterialTheme.typography.labelSmall,
                color = KinetixColors.TextMuted,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Hi $firstName",
                style = MaterialTheme.typography.displaySmall,
                color = KinetixColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(KinetixColors.Surface)
                    .clickable(role = Role.Button, onClick = onNotificationsClick),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Notifications,
                    contentDescription = if (unreadCount > 0) "Notifications, $unreadCount unread" else "Notifications",
                    tint = KinetixColors.TextPrimary,
                    modifier = Modifier.size(21.dp),
                )
                if (unreadCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-6).dp, y = 6.dp)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(KinetixColors.Magenta)
                            .border(1.5.dp, KinetixColors.Background, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (unreadCount > 9) "9+" else unreadCount.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = KinetixColors.TextPrimary,
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(KinetixColors.PrimaryGradient)
                    .clickable(role = Role.Button, onClick = onAvatarClick),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = KinetixColors.TextPrimary,
                )
            }
        }
    }
}

// 2. Week strip
@Composable
fun WeekStripSection(
    days: List<WeekDayItem>,
    selectedDayId: String?,
    onSelectDay: (WeekDayItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedDay = days.firstOrNull { it.id == selectedDayId } ?: days.firstOrNull { it.state == WeekDayState.TODAY }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(KinetixShapes.Card)
                .background(KinetixColors.Surface)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            days.forEach { day ->
                val isSelected = day.id == selectedDay?.id
                val bg = when {
                    day.state == WeekDayState.TODAY -> KinetixColors.PrimaryBlue.copy(alpha = 0.22f)
                    isSelected -> KinetixColors.CardElevated
                    else -> Color.Transparent
                }
                val border = when {
                    day.state == WeekDayState.TODAY -> KinetixColors.PrimaryBlue
                    isSelected -> KinetixColors.BorderStrong
                    else -> Color.Transparent
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 62.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(bg)
                        .border(if (border != Color.Transparent) 1.dp else 0.dp, border, RoundedCornerShape(14.dp))
                        .clickable(role = Role.Button) { onSelectDay(day) }
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = day.dayShort,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (day.state == WeekDayState.TODAY) KinetixColors.BlueText else KinetixColors.TextMuted,
                    )
                    Text(
                        text = day.dayNumber,
                        style = MetricStyleSmall,
                        color = KinetixColors.TextPrimary,
                    )
                    when (day.state) {
                        WeekDayState.DONE -> Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Done",
                            tint = KinetixColors.Success,
                            modifier = Modifier.size(13.dp),
                        )
                        WeekDayState.TODAY -> Box(
                            modifier = Modifier.size(6.dp).clip(CircleShape).background(KinetixColors.PrimaryBlue)
                        )
                        WeekDayState.PLANNED -> Box(
                            modifier = Modifier.size(5.dp).clip(CircleShape).background(KinetixColors.Violet)
                        )
                        WeekDayState.REST -> Box(
                            modifier = Modifier.size(width = 8.dp, height = 2.dp).clip(KinetixShapes.Chip).background(KinetixColors.TextMuted.copy(alpha = 0.5f))
                        )
                    }
                }
            }
        }
        selectedDay?.let {
            Text(
                text = it.label,
                style = MaterialTheme.typography.bodySmall,
                color = KinetixColors.TextMuted,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}

// 3. Today's workout hero (brighter athlete photo with purple/pink/blue lighting)
@Composable
fun TodaysWorkoutHeroSection(
    workout: WorkoutPlanItem?,
    hasStarted: Boolean,
    onOpenDetail: (String) -> Unit,
    onStartOrResume: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(title = "Today's Workout")
        if (workout == null) {
            EmptyStateCard(
                icon = Icons.Rounded.Schedule,
                title = "No workout assigned today",
                description = "Your branch coach hasn't scheduled a session yet.",
            )
        } else {
            val imageRequest = remember(workout.artKey) {
                ImageRequest.Builder(context)
                    .data(workoutArtworkRes(workout.artKey))
                    .size(Size(960, 640))
                    .build()
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(236.dp)
                    .clip(KinetixShapes.CardLarge)
                    .clickable(role = Role.Button) { onOpenDetail(workout.id) },
            ) {
                AsyncImage(
                    model = imageRequest,
                    contentDescription = workout.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                // Bright, futuristic studio lighting sheen preserving athlete clarity
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    KinetixColors.Purple.copy(alpha = 0.24f),
                                    KinetixColors.Magenta.copy(alpha = 0.14f),
                                    KinetixColors.PrimaryBlue.copy(alpha = 0.22f),
                                ),
                            )
                        ),
                )
                // Bottom legibility scrim only so athlete stays bright
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Transparent,
                                    KinetixColors.Background.copy(alpha = 0.88f),
                                )
                            )
                        ),
                )

                // Level badge top-left
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp)
                        .clip(KinetixShapes.Chip)
                        .background(KinetixColors.ChipSurface)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = workout.difficulty.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = KinetixColors.TextPrimary,
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                ) {
                    Text(
                        text = workout.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = KinetixColors.TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${workout.durationMinutes} min · ${workout.estimatedKcal} kcal · ${workout.exercises.size} exercises",
                        style = MaterialTheme.typography.bodySmall,
                        color = KinetixColors.TextSecondary,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    KinetixPrimaryButton(
                        text = if (hasStarted) "Resume Workout" else "Start Workout",
                        leadingIcon = Icons.Rounded.PlayArrow,
                        onClick = { onStartOrResume(workout.id) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

// 4. Quick actions
@Composable
fun QuickActionsSection(
    isCheckedIn: Boolean,
    checkInLabel: String?,
    onLogMeal: () -> Unit,
    onAddWater: () -> Unit,
    onLogWeight: () -> Unit,
    onCheckIn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        QuickActionTile(
            icon = Icons.Rounded.Restaurant,
            label = "Log meal",
            tint = KinetixColors.MagentaText,
            onClick = onLogMeal,
            modifier = Modifier.weight(1f),
        )
        QuickActionTile(
            icon = Icons.Rounded.WaterDrop,
            label = "+1 water",
            tint = KinetixColors.BlueText,
            onClick = onAddWater,
            modifier = Modifier.weight(1f),
        )
        QuickActionTile(
            icon = Icons.Rounded.MonitorWeight,
            label = "Weight",
            tint = KinetixColors.Violet,
            onClick = onLogWeight,
            modifier = Modifier.weight(1f),
        )
        QuickActionTile(
            icon = if (isCheckedIn) Icons.Rounded.CheckCircle else Icons.Rounded.QrCodeScanner,
            label = if (isCheckedIn) (checkInLabel ?: "Checked in") else "Check-in",
            tint = if (isCheckedIn) KinetixColors.Success else KinetixColors.TextPrimary,
            highlighted = isCheckedIn,
            onClick = onCheckIn,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    highlighted: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .defaultMinSize(minHeight = 76.dp)
            .clip(KinetixShapes.Card)
            .background(if (highlighted) KinetixColors.Success.copy(alpha = 0.14f) else KinetixColors.Surface)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(21.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (highlighted) KinetixColors.Success else KinetixColors.TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// 5. Activity rings
@Composable
fun ActivityRingsSection(
    minutesDone: Int,
    minutesTarget: Int,
    sessionsDone: Int,
    sessionsTarget: Int,
    streakDays: Int,
    onSeeAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(title = "Activity", actionLabel = "See All", onAction = onSeeAll)
        KinetixCard(onClick = onSeeAll) {
            ConcentricProgressRings(
                ringSize = 104.dp,
                strokeWidth = 8.dp,
                rings = listOf(
                    RingMetric(
                        label = "Minutes",
                        valueText = "$minutesDone/${minutesTarget}m",
                        progress = minutesDone.toFloat() / minutesTarget.coerceAtLeast(1),
                        startColor = KinetixColors.PrimaryBlue,
                        endColor = KinetixColors.BlueText,
                    ),
                    RingMetric(
                        label = "Sessions",
                        valueText = "$sessionsDone/$sessionsTarget",
                        progress = sessionsDone.toFloat() / sessionsTarget.coerceAtLeast(1),
                        startColor = KinetixColors.Purple,
                        endColor = KinetixColors.Magenta,
                    ),
                    RingMetric(
                        label = "Streak",
                        valueText = "$streakDays days",
                        progress = (streakDays / 7f).coerceIn(0f, 1f),
                        startColor = KinetixColors.Success,
                        endColor = KinetixColors.Success,
                    ),
                ),
            )
        }
    }
}

// 6. Nutrition: calories, protein, carbs, fat, water — showing what is LEFT
@Composable
fun NutritionOverviewSection(
    diet: DietDailySnapshot?,
    onOpenDiet: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fmt = remember { NumberFormat.getIntegerInstance(Locale.US) }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(title = "Nutrition", actionLabel = "See All", onAction = onOpenDiet)
        if (diet == null) {
            EmptyStateCard(
                icon = Icons.Rounded.Restaurant,
                title = "No diet plan assigned",
                description = "Log meals manually or ask your coach for targets.",
                actionLabel = "Log meal",
                onAction = onOpenDiet,
            )
        } else {
            val kcalLeft = (diet.targets.caloriesKcal - diet.loggedKcal).coerceAtLeast(0)
            val proteinLeft = (diet.targets.proteinGrams - diet.loggedProtein).coerceAtLeast(0)
            val carbsLeft = (diet.targets.carbsGrams - diet.loggedCarbs).coerceAtLeast(0)
            val fatLeft = (diet.targets.fatsGrams - diet.loggedFats).coerceAtLeast(0)
            val waterLeft = (diet.targets.waterGlasses - diet.waterLoggedGlasses).coerceAtLeast(0)

            KinetixCard(onClick = onOpenDiet) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Column {
                        Text("CALORIES LEFT", style = MaterialTheme.typography.labelSmall, color = KinetixColors.TextMuted)
                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(fmt.format(kcalLeft), style = MetricStyleLarge)
                            Text("kcal", style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted, modifier = Modifier.padding(bottom = 5.dp))
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "${fmt.format(diet.loggedKcal)} eaten",
                            style = MaterialTheme.typography.bodySmall,
                            color = KinetixColors.TextSecondary,
                        )
                        Text(
                            "of ${fmt.format(diet.targets.caloriesKcal)} goal",
                            style = MaterialTheme.typography.labelSmall,
                            color = KinetixColors.TextMuted,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    MacroLeftTile("Protein", "${proteinLeft}g left", diet.loggedProtein.toFloat() / diet.targets.proteinGrams.coerceAtLeast(1), KinetixColors.Success, Modifier.weight(1f))
                    MacroLeftTile("Carbs", "${carbsLeft}g left", diet.loggedCarbs.toFloat() / diet.targets.carbsGrams.coerceAtLeast(1), KinetixColors.BlueText, Modifier.weight(1f))
                    MacroLeftTile("Fat", "${fatLeft}g left", diet.loggedFats.toFloat() / diet.targets.fatsGrams.coerceAtLeast(1), KinetixColors.Magenta, Modifier.weight(1f))
                    MacroLeftTile("Water", "${waterLeft} gl left", diet.waterLoggedGlasses.toFloat() / diet.targets.waterGlasses.coerceAtLeast(1), KinetixColors.Purple, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun MacroLeftTile(
    label: String,
    leftText: String,
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val animated by animateFloatAsState(progress.coerceIn(0f, 1f), tween(450), label = "ml_$label")
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = KinetixColors.TextMuted, maxLines = 1)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(KinetixShapes.Chip)
                .background(Color.White.copy(alpha = 0.08f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animated)
                    .height(5.dp)
                    .clip(KinetixShapes.Chip)
                    .background(color),
            )
        }
        Text(leftText, style = MaterialTheme.typography.labelSmall, color = KinetixColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

// 7. Today's meals: next meal with "Mark as eaten"
@Composable
fun NextMealSection(
    nextMeal: MealEntry?,
    onMarkEaten: (String) -> Unit,
    onOpenDiet: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(title = "Next Meal", actionLabel = "See All", onAction = onOpenDiet)
        if (nextMeal == null) {
            KinetixCard(onClick = onOpenDiet) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = KinetixColors.Success)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("All meals logged today", style = MaterialTheme.typography.titleSmall)
                        Text("Great consistency hitting your plan.", style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
                    }
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = KinetixColors.TextMuted)
                }
            }
        } else {
            KinetixCard(onClick = onOpenDiet) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "${nextMeal.slot.label} · ${nextMeal.timeLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = KinetixColors.Violet,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(nextMeal.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${nextMeal.totalKcal} kcal · ${nextMeal.totalProtein}g protein",
                            style = MaterialTheme.typography.bodySmall,
                            color = KinetixColors.TextMuted,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                KinetixPrimaryButton(
                    text = "Mark as eaten",
                    leadingIcon = Icons.Rounded.Check,
                    containerColor = KinetixColors.CardElevated,
                    onClick = { onMarkEaten(nextMeal.id) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

// 8. Trainer note: own card with Message action
@Composable
fun TrainerNoteSection(
    note: TrainerNote?,
    onMessageCoach: () -> Unit,
    onAssignCoach: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(title = "Trainer Note")
        if (note == null) {
            EmptyStateCard(
                icon = Icons.Rounded.PersonOff,
                title = "No trainer assigned",
                description = "Pick a branch coach to get daily guidance and notes.",
                actionLabel = "Select Coach",
                onAction = onAssignCoach,
            )
        } else {
            val avatarRequest = remember {
                ImageRequest.Builder(context)
                    .data(trainerArtworkRes("studio"))
                    .size(Size(160, 160))
                    .build()
            }
            KinetixCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    AsyncImage(
                        model = avatarRequest,
                        contentDescription = note.trainerName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(44.dp).clip(CircleShape),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(note.trainerName, style = MaterialTheme.typography.titleSmall)
                        Text("${note.category} · ${note.timestampLabel}", style = MaterialTheme.typography.labelSmall, color = KinetixColors.TextMuted)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = note.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = KinetixColors.TextSecondary,
                )
                Spacer(modifier = Modifier.height(12.dp))
                KinetixSecondaryButton(
                    text = "Message Coach",
                    leadingIcon = Icons.AutoMirrored.Rounded.Message,
                    onClick = onMessageCoach,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

// 9. Upcoming session / class with Book or Cancel
@Composable
fun UpcomingClassSection(
    upcomingClass: UpcomingClass,
    onToggleBook: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(title = "Upcoming Class")
        KinetixCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(upcomingClass.timeLabel, style = MaterialTheme.typography.labelSmall, color = KinetixColors.BlueText)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(upcomingClass.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${upcomingClass.trainerName} · ${upcomingClass.spotsLeft} spots left",
                        style = MaterialTheme.typography.bodySmall,
                        color = KinetixColors.TextMuted,
                    )
                }
                Spacer(modifier = Modifier.size(12.dp))
                if (upcomingClass.isBooked) {
                    KinetixSecondaryButton(
                        text = "Cancel",
                        onClick = onToggleBook,
                    )
                } else {
                    KinetixPrimaryButton(
                        text = "Book",
                        onClick = onToggleBook,
                    )
                }
            }
            if (upcomingClass.isBooked) {
                Spacer(modifier = Modifier.height(10.dp))
                StatusBadge("Booked for today", Icons.Rounded.CheckCircle, KinetixColors.Success)
            }
        }
    }
}

// 10. Progress snapshot with sparkline + monthly change
@Composable
fun ProgressSnapshotSection(
    progress: ProgressSnapshot,
    monthChangeKg: Float,
    onOpenProgress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val deltaText = if (monthChangeKg <= 0f) {
        "${String.format(Locale.US, "%.1f", monthChangeKg)} kg this month"
    } else {
        "+${String.format(Locale.US, "%.1f", monthChangeKg)} kg this month"
    }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(title = "Progress", actionLabel = "See All", onAction = onOpenProgress)
        KinetixCard(onClick = onOpenProgress) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column {
                    Text("Weight", style = MaterialTheme.typography.labelSmall, color = KinetixColors.TextMuted)
                    Text("${String.format(Locale.US, "%.1f", progress.currentWeightKg)} kg", style = MetricStyleMedium)
                    Text(deltaText, style = MaterialTheme.typography.labelSmall, color = KinetixColors.Success)
                }
                WeightSparkline(
                    points = progress.weightHistory,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                )
            }
        }
    }
}

@Composable
private fun WeightSparkline(points: List<WeightPoint>, modifier: Modifier = Modifier) {
    if (points.size < 2) return
    val minW = points.minOf { it.weightKg } - 0.5f
    val maxW = points.maxOf { it.weightKg } + 0.5f
    val range = (maxW - minW).coerceAtLeast(1f)

    Canvas(modifier = modifier) {
        val stepX = size.width / (points.size - 1)
        val path = Path()
        points.forEachIndexed { idx, pt ->
            val x = idx * stepX
            val y = size.height - ((pt.weightKg - minW) / range) * size.height
            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
            path = path,
            brush = Brush.horizontalGradient(listOf(KinetixColors.PrimaryBlue, KinetixColors.Success)),
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
        )
        val last = points.last()
        val lastY = size.height - ((last.weightKg - minW) / range) * size.height
        drawCircle(color = KinetixColors.Success, radius = 4.dp.toPx(), center = Offset(size.width, lastY))
    }
}

// 11. Gym card: branch, open hours, membership expiry, one announcement
@Composable
fun GymBranchCardSection(
    member: MemberProfile,
    announcement: GymAnnouncement,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isPending = member.membershipStatus == MembershipStatus.PENDING
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(title = "Your Gym", actionLabel = "Details", onAction = onOpenProfile)
        KinetixCard(contentPadding = PaddingValues(0.dp), onClick = onOpenProfile) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = KinetixColors.BlueText)
                Column(modifier = Modifier.weight(1f)) {
                    Text("${member.branch.gymName} · ${member.branch.branchName}", style = MaterialTheme.typography.titleSmall)
                    Text(member.branch.openHours, style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isPending) "Membership pending approval" else "${member.membershipPlanName} · Expires ${member.membershipRenewalDate}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isPending) KinetixColors.Warning else KinetixColors.Success,
                    )
                }
                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = KinetixColors.TextMuted)
            }
            HorizontalDivider(thickness = 0.5.dp, color = KinetixColors.Separator, modifier = Modifier.padding(start = 52.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(Icons.Rounded.Campaign, contentDescription = null, tint = KinetixColors.Violet, modifier = Modifier.size(20.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("${announcement.tag} · ${announcement.title}", style = MaterialTheme.typography.titleSmall)
                    Text(announcement.body, style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0D0D12)
@Composable
private fun HomeSectionsPreview() {
    KinetixTheme {
        Surface(color = KinetixColors.Background) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                HomeHeaderSection(
                    firstName = "Aarav",
                    dateLabel = "Saturday, Dec 26",
                    initials = "AM",
                    unreadCount = 2,
                    onNotificationsClick = {},
                    onAvatarClick = {},
                )
                QuickActionsSection(
                    isCheckedIn = false,
                    checkInLabel = null,
                    onLogMeal = {},
                    onAddWater = {},
                    onLogWeight = {},
                    onCheckIn = {},
                )
                TodaysWorkoutHeroSection(
                    workout = WorkoutFixtures.plans.first(),
                    hasStarted = false,
                    onOpenDetail = {},
                    onStartOrResume = {},
                )
                NutritionOverviewSection(
                    diet = SampleFixtures.dietSnapshot,
                    onOpenDiet = {},
                )
            }
        }
    }
}
