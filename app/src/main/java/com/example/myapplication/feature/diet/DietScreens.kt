package com.example.myapplication.feature.diet

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myapplication.R
import com.example.myapplication.core.designsystem.EmptyStateCard
import com.example.myapplication.core.designsystem.ErrorStateCard
import com.example.myapplication.core.designsystem.KinetixCard
import com.example.myapplication.core.designsystem.KinetixColors
import com.example.myapplication.core.designsystem.KinetixPrimaryButton
import com.example.myapplication.core.designsystem.KinetixShapes
import com.example.myapplication.core.designsystem.KinetixSpacing
import com.example.myapplication.core.designsystem.MacroProgressBar
import com.example.myapplication.core.designsystem.MetricStyleLarge
import com.example.myapplication.core.designsystem.MetricStyleSmall
import com.example.myapplication.core.designsystem.NonMedicalDisclaimerBanner
import com.example.myapplication.core.designsystem.OfflineBanner
import com.example.myapplication.core.designsystem.ScreenLoadingSkeleton
import com.example.myapplication.core.designsystem.StatusBadge
import com.example.myapplication.core.model.MealEntry
import com.example.myapplication.core.model.MealSlot
import com.example.myapplication.feature.onboarding.KinetixTextField
import com.example.myapplication.feature.workout.TopBackBar

@Composable
fun DietRouteScreen(
    viewModel: DietViewModel,
    onOpenMealDetail: (String) -> Unit,
    onOpenLogMeal: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KinetixColors.Background),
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
                ErrorStateCard(message = state.errorMessage.orEmpty(), onRetry = viewModel::retry)
            }
            else -> {
                val snapshot = state.snapshot ?: return@Column
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = KinetixSpacing.ScreenHorizontal,
                        end = KinetixSpacing.ScreenHorizontal,
                        top = 12.dp,
                        bottom = KinetixSpacing.BottomNavClearance,
                    ),
                    verticalArrangement = Arrangement.spacedBy(KinetixSpacing.lg),
                ) {
                    item(key = "header") {
                        Column(modifier = Modifier.statusBarsPadding()) {
                            Text(stringResource(R.string.diet_title), style = MaterialTheme.typography.displaySmall)
                        }
                    }

                    if (state.isOffline) {
                        item(key = "offline") { OfflineBanner(onRetry = viewModel::retry) }
                    }

                    // Clearly separated Trainer Targets vs Member Logged totals
                    item(key = "totals") {
                        KinetixCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top,
                            ) {
                                Column {
                                    Text(stringResource(R.string.diet_member_logged), style = MaterialTheme.typography.labelSmall, color = KinetixColors.Success)
                                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("${snapshot.loggedKcal}", style = MetricStyleLarge)
                                        Text("kcal", style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted, modifier = Modifier.padding(bottom = 4.dp))
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(stringResource(R.string.diet_trainer_targets), style = MaterialTheme.typography.labelSmall, color = KinetixColors.Violet)
                                    Text("${snapshot.targets.caloriesKcal} kcal", style = MaterialTheme.typography.titleMedium, color = KinetixColors.TextPrimary)
                                    Text(
                                        snapshot.targets.assignedByTrainer ?: "Self-tracked",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = KinetixColors.TextMuted,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            MacroProgressBar("Protein", snapshot.loggedProtein, snapshot.targets.proteinGrams, "g", KinetixColors.Success)
                            Spacer(modifier = Modifier.height(8.dp))
                            MacroProgressBar("Carbs", snapshot.loggedCarbs, snapshot.targets.carbsGrams, "g", KinetixColors.PrimaryBlue)
                            Spacer(modifier = Modifier.height(8.dp))
                            MacroProgressBar("Fats", snapshot.loggedFats, snapshot.targets.fatsGrams, "g", KinetixColors.Magenta)
                            Spacer(modifier = Modifier.height(14.dp))

                            // Water tracker row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(KinetixShapes.Button)
                                    .background(KinetixColors.Surface)
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = KinetixColors.BlueText, modifier = Modifier.size(20.dp))
                                    Column {
                                        Text("Hydration", style = MaterialTheme.typography.titleSmall)
                                        Text("${snapshot.waterLoggedGlasses} / ${snapshot.targets.waterGlasses} glasses", style = MetricStyleSmall, color = KinetixColors.TextMuted)
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    IconButton(
                                        onClick = { viewModel.adjustWater(-1) },
                                        modifier = Modifier.size(40.dp).clip(CircleShape).background(KinetixColors.Card),
                                    ) {
                                        Icon(Icons.Rounded.Remove, contentDescription = "Remove glass of water", tint = KinetixColors.TextPrimary)
                                    }
                                    IconButton(
                                        onClick = { viewModel.adjustWater(1) },
                                        modifier = Modifier.size(40.dp).clip(CircleShape).background(KinetixColors.PrimaryBlue),
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = "Add glass of water", tint = KinetixColors.TextPrimary)
                                    }
                                }
                            }
                        }
                    }

                    // Coach guidance note
                    item(key = "guidance") {
                        KinetixCard(
                            containerColor = KinetixColors.Purple.copy(alpha = 0.12f),
                            borderColor = KinetixColors.Purple.copy(alpha = 0.35f),
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(Icons.Rounded.TipsAndUpdates, contentDescription = null, tint = KinetixColors.Violet)
                                Column {
                                    Text(snapshot.targets.assignedByTrainer ?: "Coach Note", style = MaterialTheme.typography.titleSmall)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(snapshot.targets.trainerGuidance, style = MaterialTheme.typography.bodyMedium, color = KinetixColors.TextSecondary)
                                }
                            }
                        }
                    }

                    // Action row
                    item(key = "timeline_header") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Daily Meal Timeline", style = MaterialTheme.typography.titleLarge)
                            KinetixPrimaryButton(
                                text = stringResource(R.string.diet_add_meal),
                                leadingIcon = Icons.Rounded.Add,
                                onClick = onOpenLogMeal,
                            )
                        }
                    }

                    if (snapshot.meals.isEmpty()) {
                        item(key = "no_diet") {
                            EmptyStateCard(
                                icon = Icons.Rounded.Restaurant,
                                title = stringResource(R.string.diet_no_plan_title),
                                description = stringResource(R.string.diet_no_plan_desc),
                                accentColor = KinetixColors.Magenta,
                                actionLabel = stringResource(R.string.diet_add_meal),
                                onAction = onOpenLogMeal,
                            )
                        }
                    } else {
                        items(snapshot.meals, key = { it.id }) { meal ->
                            MealTimelineCard(
                                meal = meal,
                                onToggleLogged = { viewModel.toggleMealLogged(meal.id) },
                                onOpenDetail = { onOpenMealDetail(meal.id) },
                                onDelete = if (meal.isMemberCustom) {
                                    { viewModel.deleteCustomMeal(meal.id) }
                                } else null,
                            )
                        }
                    }

                    item(key = "disclaimer_footer") {
                        NonMedicalDisclaimerBanner(modifier = Modifier.padding(top = 8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun MealTimelineCard(
    meal: MealEntry,
    onToggleLogged: () -> Unit,
    onOpenDetail: () -> Unit,
    onDelete: (() -> Unit)?,
) {
    KinetixCard(
        containerColor = if (meal.isLogged) KinetixColors.Card else KinetixColors.Surface,
        borderColor = if (meal.isLogged) KinetixColors.Success.copy(alpha = 0.4f) else KinetixColors.BorderSubtle,
        onClick = onOpenDetail,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (meal.isLogged) KinetixColors.Success else KinetixColors.CardElevated)
                    .clickable(onClick = onToggleLogged),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = if (meal.isLogged) "Unmark meal logged" else "Mark meal logged",
                    tint = if (meal.isLogged) KinetixColors.Background else KinetixColors.TextMuted,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("${meal.slot.label} · ${meal.timeLabel}", style = MaterialTheme.typography.labelSmall, color = KinetixColors.Violet)
                    if (meal.isLogged) {
                        StatusBadge("Logged", Icons.Rounded.Check, KinetixColors.Success)
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(meal.title, style = MaterialTheme.typography.titleMedium)
                Text(meal.summary, style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "${meal.totalKcal} kcal · P ${meal.totalProtein}g · C ${meal.totalCarbs}g · F ${meal.totalFats}g",
                        style = MetricStyleSmall,
                        color = KinetixColors.TextSecondary,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (onDelete != null) {
                            IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete custom meal", tint = KinetixColors.Error, modifier = Modifier.size(18.dp))
                            }
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = KinetixColors.TextMuted)
                    }
                }
            }
        }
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KinetixColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        TopBackBar(title = meal?.slot?.label ?: "Meal Detail", onBack = onBack)
        if (meal == null) {
            Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                EmptyStateCard(Icons.Rounded.Restaurant, "Meal not found", "Return to your nutrition guide.", actionLabel = "Back", onAction = onBack)
            }
            return@Column
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(KinetixSpacing.ScreenHorizontal),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(meal.title, style = MaterialTheme.typography.headlineMedium)
            Text(meal.summary, style = MaterialTheme.typography.bodyMedium, color = KinetixColors.TextMuted)
            NonMedicalDisclaimerBanner()

            KinetixCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    MacroPill("Calories", "${meal.totalKcal} kcal", KinetixColors.Magenta)
                    MacroPill("Protein", "${meal.totalProtein}g", KinetixColors.Success)
                    MacroPill("Carbs", "${meal.totalCarbs}g", KinetixColors.PrimaryBlue)
                    MacroPill("Fats", "${meal.totalFats}g", KinetixColors.Violet)
                }
            }

            if (!meal.trainerNote.isNullOrBlank()) {
                KinetixCard(
                    containerColor = KinetixColors.Purple.copy(alpha = 0.12f),
                    borderColor = KinetixColors.Purple.copy(alpha = 0.35f),
                ) {
                    Text("Trainer Note", style = MaterialTheme.typography.titleSmall, color = KinetixColors.Violet)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(meal.trainerNote, style = MaterialTheme.typography.bodyMedium, color = KinetixColors.TextSecondary)
                }
            }

            Text("Foods & Substitutions", style = MaterialTheme.typography.titleLarge)
            meal.foods.forEach { food ->
                KinetixCard(onClick = { onOpenFood(meal.id, food.id) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(food.name, style = MaterialTheme.typography.titleMedium)
                            Text(food.portion, style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("${food.kcal} kcal · ${food.proteinGrams}g protein", style = MetricStyleSmall, color = KinetixColors.Success)
                            if (food.substitutions.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                StatusBadge("${food.substitutions.size} swap options", Icons.Rounded.SwapHoriz, KinetixColors.BlueText)
                            }
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = KinetixColors.TextMuted)
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(KinetixColors.Surface)
                .padding(horizontal = KinetixSpacing.ScreenHorizontal, vertical = 12.dp),
        ) {
            KinetixPrimaryButton(
                text = if (meal.isLogged) "Unmark as Logged" else "Mark Meal Logged",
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
fun FoodDetailRouteScreen(
    mealId: String,
    foodId: String,
    viewModel: DietViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val food = state.snapshot?.meals?.firstOrNull { it.id == mealId }?.foods?.firstOrNull { it.id == foodId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KinetixColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        TopBackBar(title = "Food Detail", onBack = onBack)
        if (food == null) {
            Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                EmptyStateCard(Icons.Rounded.Restaurant, "Food item not found", "Return to meal details.", actionLabel = "Back", onAction = onBack)
            }
            return@Column
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(KinetixSpacing.ScreenHorizontal),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(food.name, style = MaterialTheme.typography.headlineMedium)
            Text(food.portion, style = MaterialTheme.typography.bodyMedium, color = KinetixColors.Violet)

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                food.tags.forEach { tag ->
                    Text(
                        tag,
                        style = MaterialTheme.typography.labelSmall,
                        color = KinetixColors.TextPrimary,
                        modifier = Modifier
                            .clip(KinetixShapes.Chip)
                            .background(KinetixColors.Card)
                            .border(0.75.dp, KinetixColors.BorderSubtle, KinetixShapes.Chip)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            KinetixCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    MacroPill("kcal", "${food.kcal}", KinetixColors.Magenta)
                    MacroPill("Protein", "${food.proteinGrams}g", KinetixColors.Success)
                    MacroPill("Carbs", "${food.carbsGrams}g", KinetixColors.PrimaryBlue)
                    MacroPill("Fats", "${food.fatsGrams}g", KinetixColors.Violet)
                }
            }

            KinetixCard {
                Text("Prep Note", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(4.dp))
                Text(food.prepNote, style = MaterialTheme.typography.bodyMedium, color = KinetixColors.TextSecondary)
            }

            if (food.substitutions.isNotEmpty()) {
                Text(stringResource(R.string.diet_substitutions), style = MaterialTheme.typography.titleLarge)
                food.substitutions.forEach { sub ->
                    KinetixCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(sub.name, style = MaterialTheme.typography.titleMedium)
                                Text("${sub.portion} · ${sub.note}", style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "Δ ${sub.kcalDelta} kcal · Δ ${sub.proteinDelta}g protein",
                                    style = MetricStyleSmall,
                                    color = KinetixColors.BlueText,
                                )
                            }
                            KinetixPrimaryButton(
                                text = "Swap",
                                onClick = {
                                    viewModel.applySubstitution(mealId, foodId, sub.id)
                                    onBack()
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LogMealRouteScreen(
    viewModel: DietViewModel,
    onBack: () -> Unit,
) {
    val form by viewModel.logForm.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.resetLogForm()
    }
    LaunchedEffect(form.saved) {
        if (form.saved) onBack()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KinetixColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        TopBackBar(title = "Log Custom Meal", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(KinetixSpacing.ScreenHorizontal),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            NonMedicalDisclaimerBanner()
            Text("Meal slot", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MealSlot.entries.forEach { slot ->
                    FilterChip(
                        selected = form.slot == slot,
                        onClick = { viewModel.updateLogSlot(slot) },
                        label = { Text(slot.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = KinetixColors.Card,
                            labelColor = KinetixColors.TextSecondary,
                            selectedContainerColor = KinetixColors.PrimaryBlue.copy(alpha = 0.24f),
                            selectedLabelColor = KinetixColors.TextPrimary,
                        ),
                    )
                }
            }
            KinetixTextField(form.title, viewModel::updateLogTitle, "Meal name", "e.g. Greek Yogurt Parfait")
            KinetixTextField(form.kcalText, viewModel::updateLogKcal, "Calories (kcal)", "320", KeyboardType.Number)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KinetixTextField(form.proteinText, viewModel::updateLogProtein, "Protein (g)", "24", KeyboardType.Number, Modifier.weight(1f))
                KinetixTextField(form.carbsText, viewModel::updateLogCarbs, "Carbs (g)", "30", KeyboardType.Number, Modifier.weight(1f))
                KinetixTextField(form.fatsText, viewModel::updateLogFats, "Fats (g)", "10", KeyboardType.Number, Modifier.weight(1f))
            }
            if (form.validationError != null) {
                Text(form.validationError.orEmpty(), style = MaterialTheme.typography.bodySmall, color = KinetixColors.Error)
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(KinetixColors.Surface)
                .padding(horizontal = KinetixSpacing.ScreenHorizontal, vertical = 12.dp),
        ) {
            KinetixPrimaryButton(
                text = "Save Meal Log",
                onClick = viewModel::submitCustomMeal,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun MacroPill(label: String, value: String, tint: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MetricStyleSmall, color = tint)
        Text(label, style = MaterialTheme.typography.labelSmall, color = KinetixColors.TextMuted)
    }
}
