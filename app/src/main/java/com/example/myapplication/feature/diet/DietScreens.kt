package com.example.myapplication.feature.diet

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myapplication.R
import com.example.myapplication.core.data.DietFixtures
import com.example.myapplication.core.designsystem.EmptyStateCard
import com.example.myapplication.core.designsystem.ErrorStateCard
import com.example.myapplication.core.designsystem.KinetixCard
import com.example.myapplication.core.designsystem.KinetixColors
import com.example.myapplication.core.designsystem.KinetixPrimaryButton
import com.example.myapplication.core.designsystem.KinetixSecondaryButton
import com.example.myapplication.core.designsystem.KinetixShapes
import com.example.myapplication.core.designsystem.KinetixSpacing
import com.example.myapplication.core.designsystem.KinetixTheme
import com.example.myapplication.core.designsystem.MacroProgressBar
import com.example.myapplication.core.designsystem.MetricStyleMedium
import com.example.myapplication.core.designsystem.MetricStyleSmall
import com.example.myapplication.core.designsystem.NonMedicalDisclaimerBanner
import com.example.myapplication.core.designsystem.OfflineBanner
import com.example.myapplication.core.designsystem.ScreenLoadingSkeleton
import com.example.myapplication.core.designsystem.SectionHeader
import com.example.myapplication.core.designsystem.StatusBadge
import com.example.myapplication.core.model.DietDailySnapshot
import com.example.myapplication.core.model.MealEntry
import com.example.myapplication.core.model.MealSlot
import com.example.myapplication.feature.onboarding.KinetixTextField
import com.example.myapplication.feature.onboarding.kinetixTextFieldColors
import com.example.myapplication.feature.workout.TopBackBar
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DietRouteScreen(
    viewModel: DietViewModel,
    onOpenMealDetail: (String) -> Unit,
    onOpenLogMeal: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val form by viewModel.logForm.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showLogSheet by remember { mutableStateOf(false) }

    LaunchedEffect(state.feedbackMessage) {
        val msg = state.feedbackMessage
        if (msg != null) {
            val result = snackbarHostState.showSnackbar(
                message = msg,
                actionLabel = if (state.lastUndoAction != null) "Undo" else null,
                duration = SnackbarDuration.Short,
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.undoLastAction()
            } else {
                viewModel.consumeFeedback()
            }
        }
    }

    LaunchedEffect(form.saved) {
        if (form.saved && showLogSheet) {
            showLogSheet = false
            viewModel.resetLogForm()
        }
    }

    // Status bar inset pinned on root container so content never scrolls beneath clock/battery.
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(KinetixColors.Background)
            .statusBarsPadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Fixed header keeping "+ Log Meal" always reachable while scrolling without covering content.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = KinetixSpacing.ScreenHorizontal, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(R.string.diet_title), style = MaterialTheme.typography.displaySmall)
                KinetixPrimaryButton(
                    text = "Log Meal",
                    leadingIcon = Icons.Rounded.Add,
                    onClick = {
                        viewModel.resetLogForm()
                        showLogSheet = true
                    },
                )
            }

            when {
                state.isLoading -> ScreenLoadingSkeleton()
                state.errorMessage != null -> Box(
                    modifier = Modifier.fillMaxSize().padding(KinetixSpacing.ScreenHorizontal),
                    contentAlignment = Alignment.Center,
                ) {
                    ErrorStateCard(message = state.errorMessage.orEmpty(), onRetry = viewModel::retry)
                }
                else -> {
                    val snapshot = state.snapshot ?: return@Column
                    val nextMealId = snapshot.meals.firstOrNull { !it.isLogged && it.id !in state.skippedMealIds }?.id

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = KinetixSpacing.ScreenHorizontal,
                            end = KinetixSpacing.ScreenHorizontal,
                            top = 4.dp,
                            bottom = KinetixSpacing.BottomNavClearance,
                        ),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        if (state.isOffline) {
                            item(key = "offline", contentType = "banner") {
                                OfflineBanner(onRetry = viewModel::retry)
                            }
                        }

                        // 1. Date selector
                        item(key = "date_selector", contentType = "dates") {
                            DietDateSelector(
                                days = state.days,
                                selectedDayId = state.selectedDayId,
                                onSelectDay = viewModel::selectDay,
                            )
                        }

                        // 2. Compact summary with calorie ring + macros + labelled Trainer Target
                        item(key = "summary", contentType = "summary") {
                            DietSummaryCard(snapshot = snapshot)
                        }

                        // 3. Water tracker with visual glasses, one tap add, Undo
                        item(key = "water", contentType = "water") {
                            WaterTrackerCard(
                                logged = snapshot.waterLoggedGlasses,
                                target = snapshot.targets.waterGlasses,
                                onAdd = { viewModel.adjustWater(1) },
                                onUndo = { viewModel.adjustWater(-1) },
                            )
                        }

                        // 4. Collapsible coach note
                        item(key = "coach_note", contentType = "note") {
                            CollapsibleCoachNote(
                                trainerName = snapshot.targets.assignedByTrainer ?: "Coach Note",
                                message = snapshot.targets.trainerGuidance,
                                expanded = state.isCoachNoteExpanded,
                                onToggle = viewModel::toggleCoachNote,
                            )
                        }

                        // 5. Meal timeline
                        item(key = "meals_header", contentType = "header") {
                            SectionHeader(title = "Today's Meals")
                        }

                        if (snapshot.meals.isEmpty()) {
                            item(key = "no_diet", contentType = "empty") {
                                EmptyStateCard(
                                    icon = Icons.Rounded.Restaurant,
                                    title = stringResource(R.string.diet_no_plan_title),
                                    description = stringResource(R.string.diet_no_plan_desc),
                                    actionLabel = stringResource(R.string.diet_add_meal),
                                    onAction = {
                                        viewModel.resetLogForm()
                                        showLogSheet = true
                                    },
                                )
                            }
                        } else {
                            items(snapshot.meals, key = { it.id }, contentType = { "meal_row" }) { meal ->
                                val status = when {
                                    meal.isLogged -> MealVisualState.LOGGED
                                    meal.id in state.skippedMealIds -> MealVisualState.SKIPPED
                                    meal.id == nextMealId -> MealVisualState.NEXT
                                    else -> MealVisualState.UPCOMING
                                }
                                CompactMealCard(
                                    meal = meal,
                                    status = status,
                                    onToggleLogged = { viewModel.toggleMealLogged(meal.id) },
                                    onSkip = { viewModel.skipMeal(meal.id) },
                                    onOpenDetail = { onOpenMealDetail(meal.id) },
                                    onDelete = if (meal.isMemberCustom) {
                                        { viewModel.deleteCustomMeal(meal.id) }
                                    } else null,
                                )
                            }
                        }

                        // 6. Weekly adherence chart
                        item(key = "adherence_chart", contentType = "chart") {
                            WeeklyDietAdherenceChart(days = state.weeklyAdherence)
                        }

                        // 7. Health disclaimer as final item, fully visible above opaque bottom bar
                        item(key = "disclaimer", contentType = "disclaimer") {
                            NonMedicalDisclaimerBanner(modifier = Modifier.padding(top = 4.dp, bottom = 12.dp))
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 104.dp, start = 16.dp, end = 16.dp),
        )
    }

    if (showLogSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showLogSheet = false },
            sheetState = sheetState,
            containerColor = KinetixColors.Surface,
        ) {
            LogMealSheetContent(
                form = form,
                onSlotChange = viewModel::updateLogSlot,
                onSearchChange = viewModel::updateSearchQuery,
                onSelectQuickFood = viewModel::selectQuickFood,
                onServingDelta = viewModel::updateServings,
                onTitleChange = viewModel::updateLogTitle,
                onKcalChange = viewModel::updateLogKcal,
                onProteinChange = viewModel::updateLogProtein,
                onCarbsChange = viewModel::updateLogCarbs,
                onFatsChange = viewModel::updateLogFats,
                onSave = viewModel::submitCustomMeal,
            )
        }
    }
}

private enum class MealVisualState { LOGGED, NEXT, UPCOMING, SKIPPED }

@Composable
private fun DietDateSelector(
    days: List<DietDayChip>,
    selectedDayId: String,
    onSelectDay: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(KinetixShapes.Card)
            .background(KinetixColors.Surface)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        days.forEach { day ->
            val selected = day.id == selectedDayId
            Column(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) KinetixColors.PrimaryBlue else Color.Transparent)
                    .clickable(role = Role.Button) { onSelectDay(day.id) }
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    day.dayShort,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) KinetixColors.TextPrimary else KinetixColors.TextMuted,
                )
                Text(
                    day.dayNumber,
                    style = MetricStyleSmall,
                    color = if (selected) KinetixColors.TextPrimary else KinetixColors.TextSecondary,
                )
            }
        }
    }
}

@Composable
private fun DietSummaryCard(snapshot: DietDailySnapshot) {
    val fmt = remember { NumberFormat.getIntegerInstance(Locale.US) }
    val target = snapshot.targets.caloriesKcal.coerceAtLeast(1)
    val eaten = snapshot.loggedKcal
    val remaining = (target - eaten).coerceAtLeast(0)
    val ratio by animateFloatAsState((eaten.toFloat() / target).coerceIn(0f, 1f), tween(550), label = "kcal_ring")

    KinetixCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Box(modifier = Modifier.size(104.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 9.dp.toPx()
                    drawArc(Color.White.copy(alpha = 0.08f), 0f, 360f, false, style = Stroke(stroke, cap = StrokeCap.Round))
                    drawArc(
                        brush = Brush.linearGradient(listOf(KinetixColors.PrimaryBlue, KinetixColors.Magenta)),
                        startAngle = -90f,
                        sweepAngle = 360f * ratio,
                        useCenter = false,
                        style = Stroke(stroke, cap = StrokeCap.Round),
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(fmt.format(remaining), style = MetricStyleMedium)
                    Text("left", style = MaterialTheme.typography.labelSmall, color = KinetixColors.TextMuted)
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${fmt.format(eaten)} eaten", style = MaterialTheme.typography.titleSmall)
                    Text("Trainer Target: ${fmt.format(target)}", style = MaterialTheme.typography.labelSmall, color = KinetixColors.Violet)
                }
                MacroProgressBar("Protein", snapshot.loggedProtein, snapshot.targets.proteinGrams, "g", KinetixColors.Success)
                MacroProgressBar("Carbs", snapshot.loggedCarbs, snapshot.targets.carbsGrams, "g", KinetixColors.BlueText)
                MacroProgressBar("Fat", snapshot.loggedFats, snapshot.targets.fatsGrams, "g", KinetixColors.Magenta)
            }
        }
    }
}

@Composable
private fun WaterTrackerCard(
    logged: Int,
    target: Int,
    onAdd: () -> Unit,
    onUndo: () -> Unit,
) {
    KinetixCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = KinetixColors.BlueText, modifier = Modifier.size(20.dp))
                Text("Water · $logged / $target glasses", style = MaterialTheme.typography.titleSmall)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(
                    onClick = onUndo,
                    enabled = logged > 0,
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(KinetixColors.CardElevated),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Undo water", tint = KinetixColors.TextPrimary, modifier = Modifier.size(18.dp))
                }
                IconButton(
                    onClick = onAdd,
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(KinetixColors.PrimaryBlue),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add glass of water", tint = KinetixColors.TextPrimary, modifier = Modifier.size(18.dp))
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(target.coerceAtMost(12)) { idx ->
                val filled = idx < logged
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(18.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (filled) KinetixColors.PrimaryBlue else Color.White.copy(alpha = 0.08f))
                        .clickable { if (!filled) onAdd() },
                )
            }
        }
    }
}

@Composable
private fun CollapsibleCoachNote(
    trainerName: String,
    message: String,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    KinetixCard(onClick = onToggle) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.TipsAndUpdates, contentDescription = null, tint = KinetixColors.Violet, modifier = Modifier.size(18.dp))
                Text("Coach Note · $trainerName", style = MaterialTheme.typography.titleSmall)
            }
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (expanded) "Collapse note" else "Expand note",
                tint = KinetixColors.TextMuted,
            )
        }
        AnimatedVisibility(visible = expanded) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = KinetixColors.TextSecondary,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

@Composable
private fun CompactMealCard(
    meal: MealEntry,
    status: MealVisualState,
    onToggleLogged: () -> Unit,
    onSkip: () -> Unit,
    onOpenDetail: () -> Unit,
    onDelete: (() -> Unit)?,
) {
    val accent = when (status) {
        MealVisualState.LOGGED -> KinetixColors.Success
        MealVisualState.NEXT -> KinetixColors.BlueText
        MealVisualState.SKIPPED -> KinetixColors.Warning
        MealVisualState.UPCOMING -> KinetixColors.TextMuted
    }

    KinetixCard(
        contentPadding = PaddingValues(14.dp),
        borderColor = if (status == MealVisualState.NEXT) KinetixColors.PrimaryBlue.copy(alpha = 0.55f) else Color.Transparent,
        onClick = onOpenDetail,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Display-sized food visual badge
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (status == MealVisualState.LOGGED) Icons.Rounded.Check else Icons.Rounded.Fastfood,
                    contentDescription = meal.title,
                    tint = accent,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("${meal.slot.label} · ${meal.timeLabel}", style = MaterialTheme.typography.labelSmall, color = KinetixColors.TextMuted)
                    val label = when (status) {
                        MealVisualState.LOGGED -> "Logged"
                        MealVisualState.NEXT -> "Next"
                        MealVisualState.SKIPPED -> "Skipped"
                        MealVisualState.UPCOMING -> "Upcoming"
                    }
                    StatusBadge(label, if (status == MealVisualState.LOGGED) Icons.Rounded.Check else Icons.Rounded.Restaurant, accent)
                }
                Text(meal.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "${meal.totalKcal} kcal · P ${meal.totalProtein}g · C ${meal.totalCarbs}g · F ${meal.totalFats}g",
                    style = MetricStyleSmall,
                    color = KinetixColors.TextSecondary,
                )
            }
            if (onDelete != null) {
                IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = KinetixColors.Error, modifier = Modifier.size(18.dp))
                }
            }
        }
        if (status == MealVisualState.NEXT) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KinetixPrimaryButton(
                    text = "Mark as eaten",
                    leadingIcon = Icons.Rounded.Check,
                    onClick = onToggleLogged,
                    modifier = Modifier.weight(1f),
                )
                KinetixSecondaryButton(
                    text = "Skip",
                    onClick = onSkip,
                )
            }
        }
    }
}

@Composable
private fun WeeklyDietAdherenceChart(days: List<Pair<String, Int>>) {
    KinetixCard {
        Text("Weekly Adherence", style = MaterialTheme.typography.titleMedium)
        Text("Percent of daily calorie & protein goal hit", style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
        Spacer(modifier = Modifier.height(14.dp))
        Canvas(modifier = Modifier.fillMaxWidth().height(92.dp)) {
            val slotW = size.width / days.size
            val barW = slotW * 0.48f
            days.forEachIndexed { idx, (_, pct) ->
                val x = idx * slotW + (slotW - barW) / 2f
                val h = ((pct / 100f) * size.height).coerceAtLeast(6.dp.toPx())
                drawRoundRect(
                    color = if (pct >= 80) KinetixColors.Success else Color.White.copy(alpha = 0.14f),
                    topLeft = Offset(x, size.height - h),
                    size = Size(barW, h),
                    cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            days.forEach { (label, pct) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(label, style = MaterialTheme.typography.labelSmall, color = KinetixColors.TextPrimary)
                    Text(if (pct > 0) "$pct%" else "–", style = MaterialTheme.typography.labelSmall, color = KinetixColors.TextMuted)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LogMealSheetContent(
    form: LogMealFormState,
    onSlotChange: (MealSlot) -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectQuickFood: (com.example.myapplication.core.data.QuickFoodOption) -> Unit,
    onServingDelta: (Float) -> Unit,
    onTitleChange: (String) -> Unit,
    onKcalChange: (String) -> Unit,
    onProteinChange: (String) -> Unit,
    onCarbsChange: (String) -> Unit,
    onFatsChange: (String) -> Unit,
    onSave: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Log Meal", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(
            value = form.searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Search quick foods...", color = KinetixColors.TextMuted) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = KinetixColors.TextMuted) },
            singleLine = true,
            shape = KinetixShapes.Button,
            colors = kinetixTextFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            form.filteredFoods.take(6).forEach { food ->
                FilterChip(
                    selected = form.selectedQuickFood?.id == food.id,
                    onClick = { onSelectQuickFood(food) },
                    label = { Text("${food.name} · ${food.kcal}") },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = KinetixColors.Card,
                        labelColor = KinetixColors.TextSecondary,
                        selectedContainerColor = KinetixColors.PrimaryBlue.copy(alpha = 0.25f),
                        selectedLabelColor = KinetixColors.TextPrimary,
                    ),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Servings: ${String.format(Locale.US, "%.1f", form.servings)}×", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KinetixSecondaryButton(text = "-0.5", onClick = { onServingDelta(-0.5f) })
                KinetixSecondaryButton(text = "+0.5", onClick = { onServingDelta(0.5f) })
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            MealSlot.entries.forEach { slot ->
                FilterChip(
                    selected = form.slot == slot,
                    onClick = { onSlotChange(slot) },
                    label = { Text(slot.label) },
                )
            }
        }
        KinetixTextField(form.title, onTitleChange, "Meal name", "Custom entry")
        KinetixTextField(form.kcalText, onKcalChange, "Calories (kcal)", "320", KeyboardType.Number)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KinetixTextField(form.proteinText, onProteinChange, "Protein (g)", "24", KeyboardType.Number, Modifier.weight(1f))
            KinetixTextField(form.carbsText, onCarbsChange, "Carbs (g)", "30", KeyboardType.Number, Modifier.weight(1f))
            KinetixTextField(form.fatsText, onFatsChange, "Fat (g)", "10", KeyboardType.Number, Modifier.weight(1f))
        }
        if (form.validationError != null) {
            Text(form.validationError, style = MaterialTheme.typography.bodySmall, color = KinetixColors.Error)
        }
        KinetixPrimaryButton(text = "Save Meal", onClick = onSave, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(14.dp))
    }
}

@Composable
fun MealDetailRouteScreen(
    mealId: String,
    viewModel: DietViewModel,
    onBack: () -> Unit,
    onOpenFood: (String, String) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val meal = state.snapshot?.meals?.firstOrNull { it.id == mealId }

    Column(modifier = Modifier.fillMaxSize().background(KinetixColors.Background).statusBarsPadding().navigationBarsPadding()) {
        TopBackBar(title = meal?.slot?.label ?: "Meal Detail", onBack = onBack)
        if (meal == null) {
            Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                EmptyStateCard(Icons.Rounded.Restaurant, "Meal not found", "Return to your nutrition guide.", actionLabel = "Back", onAction = onBack)
            }
            return@Column
        }

        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(KinetixSpacing.ScreenHorizontal), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(meal.title, style = MaterialTheme.typography.headlineMedium)
            Text(meal.summary, style = MaterialTheme.typography.bodyMedium, color = KinetixColors.TextMuted)
            KinetixCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    MacroPill("kcal", "${meal.totalKcal}", KinetixColors.Magenta)
                    MacroPill("Protein", "${meal.totalProtein}g", KinetixColors.Success)
                    MacroPill("Carbs", "${meal.totalCarbs}g", KinetixColors.BlueText)
                    MacroPill("Fat", "${meal.totalFats}g", KinetixColors.Violet)
                }
            }
            if (!meal.trainerNote.isNullOrBlank()) {
                KinetixCard {
                    Text("Trainer Note", style = MaterialTheme.typography.titleSmall, color = KinetixColors.Violet)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(meal.trainerNote, style = MaterialTheme.typography.bodyMedium, color = KinetixColors.TextSecondary)
                }
            }
            Text("Ingredients, Allergens & Swaps", style = MaterialTheme.typography.titleLarge)
            meal.foods.forEach { food ->
                KinetixCard(onClick = { onOpenFood(meal.id, food.id) }) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(food.name, style = MaterialTheme.typography.titleMedium)
                            Text(food.portion, style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
                            Text("${food.kcal} kcal · ${food.proteinGrams}g P · Tags: ${food.tags.joinToString()}", style = MetricStyleSmall, color = KinetixColors.Success)
                            if (food.substitutions.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                StatusBadge("${food.substitutions.size} trainer-approved swaps", Icons.Rounded.SwapHoriz, KinetixColors.BlueText)
                            }
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = KinetixColors.TextMuted)
                    }
                }
            }
            NonMedicalDisclaimerBanner(modifier = Modifier.padding(top = 6.dp))
        }
        Box(modifier = Modifier.fillMaxWidth().background(KinetixColors.Surface).padding(horizontal = KinetixSpacing.ScreenHorizontal, vertical = 12.dp)) {
            KinetixPrimaryButton(
                text = if (meal.isLogged) "Unmark as Logged" else "Mark as eaten",
                leadingIcon = Icons.Rounded.Check,
                containerColor = if (meal.isLogged) KinetixColors.CardElevated else KinetixColors.Success,
                onClick = { viewModel.toggleMealLogged(meal.id) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FoodDetailRouteScreen(mealId: String, foodId: String, viewModel: DietViewModel, onBack: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val food = state.snapshot?.meals?.firstOrNull { it.id == mealId }?.foods?.firstOrNull { it.id == foodId }
    Column(modifier = Modifier.fillMaxSize().background(KinetixColors.Background).statusBarsPadding().navigationBarsPadding()) {
        TopBackBar(title = "Ingredient & Swaps", onBack = onBack)
        if (food == null) {
            Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                EmptyStateCard(Icons.Rounded.Restaurant, "Item not found", "Return to meal details.", actionLabel = "Back", onAction = onBack)
            }
            return@Column
        }
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(KinetixSpacing.ScreenHorizontal), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(food.name, style = MaterialTheme.typography.headlineMedium)
            Text(food.portion, style = MaterialTheme.typography.bodyMedium, color = KinetixColors.Violet)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                food.tags.forEach { tag ->
                    StatusBadge(tag, Icons.Rounded.Fastfood, KinetixColors.TextSecondary)
                }
            }
            KinetixCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    MacroPill("kcal", "${food.kcal}", KinetixColors.Magenta)
                    MacroPill("Protein", "${food.proteinGrams}g", KinetixColors.Success)
                    MacroPill("Carbs", "${food.carbsGrams}g", KinetixColors.BlueText)
                    MacroPill("Fat", "${food.fatsGrams}g", KinetixColors.Violet)
                }
            }
            if (food.substitutions.isNotEmpty()) {
                Text("Trainer-Approved Substitutions", style = MaterialTheme.typography.titleLarge)
                food.substitutions.forEach { sub ->
                    KinetixCard {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(sub.name, style = MaterialTheme.typography.titleMedium)
                                Text("${sub.portion} · ${sub.note}", style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
                                Text("Δ ${sub.kcalDelta} kcal · Δ ${sub.proteinDelta}g P", style = MetricStyleSmall, color = KinetixColors.BlueText)
                            }
                            KinetixPrimaryButton(text = "Swap", onClick = {
                                viewModel.applySubstitution(mealId, foodId, sub.id)
                                onBack()
                            })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LogMealRouteScreen(viewModel: DietViewModel, onBack: () -> Unit) {
    val form by viewModel.logForm.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.resetLogForm() }
    LaunchedEffect(form.saved) { if (form.saved) onBack() }

    Column(modifier = Modifier.fillMaxSize().background(KinetixColors.Background).statusBarsPadding().navigationBarsPadding()) {
        TopBackBar(title = "Log Meal", onBack = onBack)
        LogMealSheetContent(
            form = form,
            onSlotChange = viewModel::updateLogSlot,
            onSearchChange = viewModel::updateSearchQuery,
            onSelectQuickFood = viewModel::selectQuickFood,
            onServingDelta = viewModel::updateServings,
            onTitleChange = viewModel::updateLogTitle,
            onKcalChange = viewModel::updateLogKcal,
            onProteinChange = viewModel::updateLogProtein,
            onCarbsChange = viewModel::updateLogCarbs,
            onFatsChange = viewModel::updateLogFats,
            onSave = viewModel::submitCustomMeal,
        )
    }
}

@Composable
private fun MacroPill(label: String, value: String, tint: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MetricStyleSmall, color = tint)
        Text(label, style = MaterialTheme.typography.labelSmall, color = KinetixColors.TextMuted)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0D0D12)
@Composable
private fun DietSummaryPreview() {
    KinetixTheme {
        Surface(color = KinetixColors.Background) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                DietSummaryCard(DietFixtures.dailySnapshot)
                WaterTrackerCard(6, 10, {}, {})
                CompactMealCard(DietFixtures.dailySnapshot.meals[3], MealVisualState.NEXT, {}, {}, {}, null)
            }
        }
    }
}
