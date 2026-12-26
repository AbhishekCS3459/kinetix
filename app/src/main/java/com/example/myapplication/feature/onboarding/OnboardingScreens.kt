package com.example.myapplication.feature.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.myapplication.R
import com.example.myapplication.core.designsystem.GetStartedPillButton
import com.example.myapplication.core.designsystem.KinetixBrandMark
import com.example.myapplication.core.designsystem.KinetixCard
import com.example.myapplication.core.designsystem.KinetixColors
import com.example.myapplication.core.designsystem.KinetixMotion
import com.example.myapplication.core.designsystem.KinetixPrimaryButton
import com.example.myapplication.core.designsystem.KinetixShapes
import com.example.myapplication.core.designsystem.KinetixSpacing
import com.example.myapplication.core.designsystem.KinetixTheme
import com.example.myapplication.core.designsystem.NonMedicalDisclaimerBanner
import com.example.myapplication.core.designsystem.SegmentedPillTabs
import com.example.myapplication.core.designsystem.StatusBadge
import com.example.myapplication.core.designsystem.onboardingSlideTint
import com.example.myapplication.core.designsystem.trainerArtworkRes
import com.example.myapplication.core.model.DietPreference
import com.example.myapplication.core.model.ExperienceLevel
import com.example.myapplication.core.model.FitnessGoal
import com.example.myapplication.core.model.UnitSystem

@Composable
fun OnboardingRouteScreen(
    onFinished: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.isCompleted) {
        if (state.isCompleted) onFinished()
    }

    OnboardingScreenContent(
        state = state,
        onSlideChange = viewModel::setWelcomeSlide,
        onJumpToSignIn = viewModel::jumpToSignIn,
        onBack = viewModel::goToPreviousStep,
        onNext = viewModel::goToNextStep,
        onJoinCodeModeChange = viewModel::setJoinCodeMode,
        onJoinCodeChange = viewModel::updateJoinCode,
        onEmailChange = viewModel::updateEmail,
        onNameChange = viewModel::updateFullName,
        onPhoneChange = viewModel::updatePhone,
        onAgeChange = viewModel::updateAge,
        onHeightChange = viewModel::updateHeight,
        onWeightChange = viewModel::updateWeight,
        onUnitChange = viewModel::updateUnitSystem,
        onGoalSelect = viewModel::selectGoal,
        onLevelSelect = viewModel::selectLevel,
        onDietPrefToggle = viewModel::toggleDietPreference,
        onAllergyInputChange = viewModel::updateAllergyInput,
        onAddAllergy = viewModel::addAllergy,
        onRemoveAllergy = viewModel::removeAllergy,
        onDisclaimerToggle = viewModel::setDisclaimerAccepted,
        onBranchSearchChange = viewModel::updateBranchSearch,
        onBranchSelect = viewModel::selectBranch,
        onTrainerSelect = viewModel::selectTrainer,
        onMembershipPendingToggle = viewModel::setMembershipPending,
    )
}

@Composable
private fun OnboardingScreenContent(
    state: OnboardingUiState,
    onSlideChange: (Int) -> Unit,
    onJumpToSignIn: () -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onJoinCodeModeChange: (Boolean) -> Unit,
    onJoinCodeChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onAgeChange: (String) -> Unit,
    onHeightChange: (String) -> Unit,
    onWeightChange: (String) -> Unit,
    onUnitChange: (UnitSystem) -> Unit,
    onGoalSelect: (FitnessGoal) -> Unit,
    onLevelSelect: (ExperienceLevel) -> Unit,
    onDietPrefToggle: (DietPreference) -> Unit,
    onAllergyInputChange: (String) -> Unit,
    onAddAllergy: () -> Unit,
    onRemoveAllergy: (String) -> Unit,
    onDisclaimerToggle: (Boolean) -> Unit,
    onBranchSearchChange: (String) -> Unit,
    onBranchSelect: (String) -> Unit,
    onTrainerSelect: (String?) -> Unit,
    onMembershipPendingToggle: (Boolean) -> Unit,
) {
    if (state.step == OnboardingStep.WELCOME) {
        WelcomeCarouselScreen(
            onSlideChange = onSlideChange,
            onGetStarted = onNext,
            onSignIn = onJumpToSignIn,
        )
        return
    }

    val steps = OnboardingStep.entries.drop(1)
    val stepIndex = steps.indexOf(state.step).coerceAtLeast(0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KinetixColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Top header with back + animated progress bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(KinetixSpacing.MinTouchTarget),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.action_back),
                    tint = KinetixColors.TextPrimary,
                )
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                steps.forEachIndexed { idx, _ ->
                    val active = idx <= stepIndex
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(KinetixShapes.Chip)
                            .background(
                                if (active) KinetixColors.PrimaryBlue else Color.White.copy(alpha = 0.12f)
                            ),
                    )
                }
            }
            Spacer(modifier = Modifier.width(48.dp))
        }

        AnimatedContent(
            targetState = state.step,
            transitionSpec = {
                (slideInHorizontally(tween(KinetixMotion.TransitionMs)) { it / 5 } + fadeIn(tween(220)))
                    .togetherWith(slideOutHorizontally(tween(KinetixMotion.TransitionMs)) { -it / 5 } + fadeOut(tween(180)))
            },
            label = "onboarding_step",
            modifier = Modifier.weight(1f),
        ) { step ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = KinetixSpacing.ScreenHorizontal, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                when (step) {
                    OnboardingStep.AUTH_JOIN -> AuthJoinStep(state, onJoinCodeModeChange, onJoinCodeChange, onEmailChange)
                    OnboardingStep.GOAL -> GoalStep(state, onGoalSelect, onLevelSelect)
                    OnboardingStep.PROFILE -> BasicProfileStep(state, onNameChange, onPhoneChange, onAgeChange, onHeightChange, onWeightChange, onUnitChange)
                    OnboardingStep.DIET_PREFS -> DietPrefsStep(state, onDietPrefToggle, onAllergyInputChange, onAddAllergy, onRemoveAllergy, onDisclaimerToggle)
                    OnboardingStep.GYM_BRANCH -> BranchStep(state, onBranchSearchChange, onBranchSelect)
                    OnboardingStep.TRAINER_MEMBERSHIP -> TrainerMembershipStep(state, onTrainerSelect, onMembershipPendingToggle)
                    OnboardingStep.WELCOME -> Unit
                }

                if (state.validationError != null) {
                    Text(
                        text = state.validationError,
                        style = MaterialTheme.typography.bodySmall,
                        color = KinetixColors.Error,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(KinetixShapes.Button)
                            .background(KinetixColors.Error.copy(alpha = 0.12f))
                            .padding(12.dp),
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // Bottom primary action bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(KinetixColors.Surface)
                .border(0.75.dp, KinetixColors.BorderSubtle)
                .padding(horizontal = KinetixSpacing.ScreenHorizontal, vertical = 14.dp),
        ) {
            KinetixPrimaryButton(
                text = if (state.step == OnboardingStep.TRAINER_MEMBERSHIP) {
                    "Enter Kinetix"
                } else {
                    stringResource(R.string.action_continue)
                },
                onClick = onNext,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun WelcomeCarouselScreen(
    onSlideChange: (Int) -> Unit,
    onGetStarted: () -> Unit,
    onSignIn: () -> Unit,
) {
    val slides = listOf(
        Triple(R.drawable.img_trainer_studio, R.string.onboarding_slide_1_title, R.string.onboarding_slide_1_desc),
        Triple(R.drawable.img_workout_strength, R.string.onboarding_slide_2_title, R.string.onboarding_slide_2_desc),
        Triple(R.drawable.img_workout_mobility, R.string.onboarding_slide_3_title, R.string.onboarding_slide_3_desc),
    )
    val pagerState = rememberPagerState(pageCount = { slides.size })

    LaunchedEffect(pagerState.currentPage) {
        onSlideChange(pagerState.currentPage)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(KinetixColors.Background),
    ) {
        // Full-bleed studio image pager
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxSize(0.66f),
        ) { page ->
            val (imageRes, titleRes, _) = slides[page]
            Box(modifier = Modifier.fillMaxSize()) {
                AsyncImage(
                    model = imageRes,
                    contentDescription = stringResource(titleRes),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(onboardingSlideTint(page)),
                )
            }
        }

        // Top brand + Sign In pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KinetixBrandMark(compact = true)
            TextButton(
                onClick = onSignIn,
                modifier = Modifier
                    .clip(KinetixShapes.Chip)
                    .background(KinetixColors.ChipSurface)
                    .border(0.75.dp, KinetixColors.BorderStrong, KinetixShapes.Chip),
            ) {
                Text(
                    text = stringResource(R.string.action_sign_in),
                    style = MaterialTheme.typography.labelLarge,
                    color = KinetixColors.TextPrimary,
                )
            }
        }

        // Curved dark bottom panel
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clip(KinetixShapes.SheetTop)
                .background(KinetixColors.Background)
                .border(0.75.dp, KinetixColors.BorderSubtle, KinetixShapes.SheetTop)
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Animated page indicator dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(slides.size) { idx ->
                    val active = pagerState.currentPage == idx
                    val width by animateDpAsState(
                        targetValue = if (active) 28.dp else 8.dp,
                        animationSpec = tween(KinetixMotion.FastMs),
                        label = "dot_w_$idx",
                    )
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(width)
                            .clip(CircleShape)
                            .background(if (active) KinetixColors.PrimaryBlue else Color.White.copy(alpha = 0.28f)),
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            AnimatedContent(
                targetState = pagerState.currentPage,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
                label = "welcome_copy",
            ) { page ->
                val (_, titleRes, descRes) = slides[page]
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(titleRes),
                        style = MaterialTheme.typography.headlineLarge,
                        color = KinetixColors.TextPrimary,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(descRes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = KinetixColors.TextMuted,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            GetStartedPillButton(
                text = stringResource(R.string.action_get_started),
                onClick = onGetStarted,
                modifier = Modifier.fillMaxWidth(0.86f),
            )

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(onClick = onSignIn) {
                Text(
                    text = "Already a member? Sign in",
                    style = MaterialTheme.typography.bodySmall,
                    color = KinetixColors.TextSecondary,
                )
            }
        }
    }
}

@Composable
private fun AuthJoinStep(
    state: OnboardingUiState,
    onModeChange: (Boolean) -> Unit,
    onJoinCodeChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
) {
    Text("Join your gym branch", style = MaterialTheme.typography.headlineMedium)
    Text(
        "Use a branch join code or sign in with your registered email. No real account is created in this UI demo.",
        style = MaterialTheme.typography.bodyMedium,
        color = KinetixColors.TextMuted,
    )
    SegmentedPillTabs(
        items = listOf(true, false),
        selectedItem = state.isJoinCodeMode,
        labelProvider = { if (it) "Join Code" else "Member Sign In" },
        onSelect = onModeChange,
    )
    if (state.isJoinCodeMode) {
        KinetixTextField(
            value = state.joinCode,
            onValueChange = onJoinCodeChange,
            label = "Branch Join Code",
            placeholder = "e.g. KX-IND-2026",
        )
        Text(
            "Sample code pre-filled for instant preview.",
            style = MaterialTheme.typography.bodySmall,
            color = KinetixColors.TextMuted,
        )
    } else {
        KinetixTextField(
            value = state.email,
            onValueChange = onEmailChange,
            label = "Email Address",
            placeholder = "you@example.com",
            keyboardType = KeyboardType.Email,
        )
    }
}

@Composable
private fun GoalStep(
    state: OnboardingUiState,
    onGoalSelect: (FitnessGoal) -> Unit,
    onLevelSelect: (ExperienceLevel) -> Unit,
) {
    Text("What's your primary goal?", style = MaterialTheme.typography.headlineMedium)
    Text(
        "We'll tailor your sample workouts and nutrition guidance around it.",
        style = MaterialTheme.typography.bodyMedium,
        color = KinetixColors.TextMuted,
    )
    FitnessGoal.entries.forEach { goal ->
        val selected = state.selectedGoal == goal
        KinetixCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = if (selected) KinetixColors.PrimaryBlue.copy(alpha = 0.16f) else KinetixColors.Card,
            borderColor = if (selected) KinetixColors.PrimaryBlue else KinetixColors.BorderSubtle,
            onClick = { onGoalSelect(goal) },
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(goal.label, style = MaterialTheme.typography.titleMedium)
                    Text(goal.subtitle, style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
                }
                if (selected) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = KinetixColors.PrimaryBlue)
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(6.dp))
    Text("Experience Level", style = MaterialTheme.typography.titleLarge)
    ExperienceLevel.entries.forEach { level ->
        val selected = state.selectedLevel == level
        KinetixCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = if (selected) KinetixColors.Purple.copy(alpha = 0.18f) else KinetixColors.Card,
            borderColor = if (selected) KinetixColors.Purple else KinetixColors.BorderSubtle,
            onClick = { onLevelSelect(level) },
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(level.label, style = MaterialTheme.typography.titleMedium)
                    Text(level.description, style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
                }
                if (selected) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = KinetixColors.Violet)
                }
            }
        }
    }
}

@Composable
private fun BasicProfileStep(
    state: OnboardingUiState,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onAgeChange: (String) -> Unit,
    onHeightChange: (String) -> Unit,
    onWeightChange: (String) -> Unit,
    onUnitChange: (UnitSystem) -> Unit,
) {
    Text("Tell us about you", style = MaterialTheme.typography.headlineMedium)
    SegmentedPillTabs(
        items = UnitSystem.entries,
        selectedItem = state.unitSystem,
        labelProvider = { if (it == UnitSystem.METRIC) "Metric (kg/cm)" else "Imperial (lb/in)" },
        onSelect = onUnitChange,
    )
    KinetixTextField(state.fullName, onNameChange, "Full Name", "Your name")
    KinetixTextField(state.phone, onPhoneChange, "Phone Number", "10-digit number", KeyboardType.Phone)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        KinetixTextField(state.ageText, onAgeChange, "Age", "27", KeyboardType.Number, Modifier.weight(1f))
        KinetixTextField(state.heightText, onHeightChange, "Height (cm)", "178", KeyboardType.Number, Modifier.weight(1f))
        KinetixTextField(state.weightText, onWeightChange, "Weight (${state.unitSystem.weightUnit})", "74.6", KeyboardType.Decimal, Modifier.weight(1f))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DietPrefsStep(
    state: OnboardingUiState,
    onPrefToggle: (DietPreference) -> Unit,
    onAllergyInputChange: (String) -> Unit,
    onAddAllergy: () -> Unit,
    onRemoveAllergy: (String) -> Unit,
    onDisclaimerToggle: (Boolean) -> Unit,
) {
    Text("Diet preferences & allergies", style = MaterialTheme.typography.headlineMedium)
    NonMedicalDisclaimerBanner()

    Text("Dietary style", style = MaterialTheme.typography.titleMedium)
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        DietPreference.entries.forEach { pref ->
            val selected = pref in state.dietPreferences
            FilterChip(
                selected = selected,
                onClick = { onPrefToggle(pref) },
                label = { Text(pref.label) },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = KinetixColors.Card,
                    labelColor = KinetixColors.TextSecondary,
                    selectedContainerColor = KinetixColors.PrimaryBlue.copy(alpha = 0.24f),
                    selectedLabelColor = KinetixColors.TextPrimary,
                ),
            )
        }
    }

    Text("Allergies or foods to avoid", style = MaterialTheme.typography.titleMedium)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        KinetixTextField(
            value = state.allergyInput,
            onValueChange = onAllergyInputChange,
            label = "Add allergy",
            placeholder = "e.g. Shellfish",
            modifier = Modifier.weight(1f),
        )
        IconButton(
            onClick = onAddAllergy,
            modifier = Modifier
                .padding(top = 6.dp)
                .size(48.dp)
                .clip(KinetixShapes.Button)
                .background(KinetixColors.PrimaryBlue),
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Add allergy", tint = KinetixColors.TextPrimary)
        }
    }
    if (state.allergies.isNotEmpty()) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            state.allergies.forEach { allergy ->
                FilterChip(
                    selected = true,
                    onClick = { onRemoveAllergy(allergy) },
                    label = { Text(allergy) },
                    trailingIcon = {
                        Icon(Icons.Rounded.Close, contentDescription = "Remove $allergy", modifier = Modifier.size(16.dp))
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = KinetixColors.Magenta.copy(alpha = 0.20f),
                        selectedLabelColor = KinetixColors.TextPrimary,
                    ),
                )
            }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(KinetixShapes.Button)
            .background(KinetixColors.Surface)
            .clickable { onDisclaimerToggle(!state.acceptedGuidanceDisclaimer) }
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(
            checked = state.acceptedGuidanceDisclaimer,
            onCheckedChange = onDisclaimerToggle,
            colors = CheckboxDefaults.colors(checkedColor = KinetixColors.PrimaryBlue),
        )
        Text(
            "I understand nutrition plans are general guidance from gym professionals, not medical advice.",
            style = MaterialTheme.typography.bodySmall,
            color = KinetixColors.TextSecondary,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BranchStep(
    state: OnboardingUiState,
    onSearchChange: (String) -> Unit,
    onSelect: (String) -> Unit,
) {
    Text("Confirm gym & branch", style = MaterialTheme.typography.headlineMedium)
    OutlinedTextField(
        value = state.branchSearchQuery,
        onValueChange = onSearchChange,
        placeholder = { Text("Search branch or neighborhood", color = KinetixColors.TextMuted) },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = KinetixColors.TextMuted) },
        singleLine = true,
        shape = KinetixShapes.Button,
        colors = kinetixTextFieldColors(),
        modifier = Modifier.fillMaxWidth(),
    )

    state.filteredBranches.forEach { branch ->
        val selected = branch.id == state.selectedBranchId
        KinetixCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = if (selected) KinetixColors.PrimaryBlue.copy(alpha = 0.14f) else KinetixColors.Card,
            borderColor = if (selected) KinetixColors.PrimaryBlue else KinetixColors.BorderSubtle,
            onClick = { onSelect(branch.id) },
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(branch.gymName, style = MaterialTheme.typography.labelSmall, color = KinetixColors.Violet)
                    Text(branch.branchName, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = KinetixColors.TextMuted, modifier = Modifier.size(14.dp))
                        Text("${branch.address} · ${branch.distanceLabel}", style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
                    }
                    Text(branch.openHours, style = MaterialTheme.typography.bodySmall, color = KinetixColors.Success)
                }
                if (selected) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = KinetixColors.PrimaryBlue)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                branch.amenities.forEach { amenity ->
                    Text(
                        text = amenity,
                        style = MaterialTheme.typography.labelSmall,
                        color = KinetixColors.TextSecondary,
                        modifier = Modifier
                            .clip(KinetixShapes.Chip)
                            .background(KinetixColors.Surface)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun TrainerMembershipStep(
    state: OnboardingUiState,
    onTrainerSelect: (String?) -> Unit,
    onPendingToggle: (Boolean) -> Unit,
) {
    Text("Coach & membership", style = MaterialTheme.typography.headlineMedium)
    Text(
        "Choose a preferred coach at ${state.selectedBranch?.branchName ?: "your branch"}, or proceed without one for now.",
        style = MaterialTheme.typography.bodyMedium,
        color = KinetixColors.TextMuted,
    )

    state.trainers.forEach { trainer ->
        val selected = trainer.id == state.selectedTrainerId
        KinetixCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = if (selected) KinetixColors.Purple.copy(alpha = 0.16f) else KinetixColors.Card,
            borderColor = if (selected) KinetixColors.Purple else KinetixColors.BorderSubtle,
            onClick = { onTrainerSelect(trainer.id) },
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AsyncImage(
                    model = trainerArtworkRes(trainer.photoKey),
                    contentDescription = trainer.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(14.dp)),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(trainer.name, style = MaterialTheme.typography.titleMedium)
                    Text(trainer.specialty, style = MaterialTheme.typography.bodySmall, color = KinetixColors.BlueText)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = KinetixColors.Warning, modifier = Modifier.size(14.dp))
                        Text("${trainer.rating} · ${trainer.experienceYears} yrs exp", style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
                    }
                }
                if (selected) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = KinetixColors.Violet)
                }
            }
        }
    }

    KinetixCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = if (state.selectedTrainerId == null) KinetixColors.CardElevated else KinetixColors.Surface,
        borderColor = if (state.selectedTrainerId == null) KinetixColors.Warning else KinetixColors.BorderSubtle,
        onClick = { onTrainerSelect(null) },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(Icons.Rounded.PersonOff, contentDescription = null, tint = KinetixColors.Warning)
            Column(modifier = Modifier.weight(1f)) {
                Text("Continue without a trainer", style = MaterialTheme.typography.titleSmall)
                Text("Shows the \"No trainer\" state; you can add one anytime in Profile.", style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
            }
        }
    }

    // Membership confirmation card
    KinetixCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = KinetixColors.Surface,
        borderColor = if (state.simulateMembershipPending) KinetixColors.Warning.copy(alpha = 0.5f) else KinetixColors.Success.copy(alpha = 0.45f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Kinetix Pro · Annual", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(6.dp))
                StatusBadge(
                    label = if (state.simulateMembershipPending) "Pending Approval" else "Active Sample Pass",
                    icon = if (state.simulateMembershipPending) Icons.Rounded.PendingActions else Icons.Rounded.CheckCircle,
                    accentColor = if (state.simulateMembershipPending) KinetixColors.Warning else KinetixColors.Success,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Pending", style = MaterialTheme.typography.labelSmall, color = KinetixColors.TextMuted)
                Switch(
                    checked = state.simulateMembershipPending,
                    onCheckedChange = onPendingToggle,
                    colors = SwitchDefaults.colors(checkedTrackColor = KinetixColors.Warning),
                )
            }
        }
    }
}

@Composable
internal fun KinetixTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder, color = KinetixColors.TextMuted) },
        singleLine = true,
        shape = KinetixShapes.Button,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = kinetixTextFieldColors(),
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
internal fun kinetixTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = KinetixColors.TextPrimary,
    unfocusedTextColor = KinetixColors.TextPrimary,
    focusedContainerColor = KinetixColors.Card,
    unfocusedContainerColor = KinetixColors.Surface,
    focusedBorderColor = KinetixColors.PrimaryBlue,
    unfocusedBorderColor = KinetixColors.BorderSubtle,
    focusedLabelColor = KinetixColors.BlueText,
    unfocusedLabelColor = KinetixColors.TextMuted,
    cursorColor = KinetixColors.PrimaryBlue,
)

@Preview(showBackground = true, backgroundColor = 0xFF0D0D12)
@Composable
private fun WelcomeOnboardingPreview() {
    KinetixTheme {
        WelcomeCarouselScreen(
            onSlideChange = {},
            onGetStarted = {},
            onSignIn = {},
        )
    }
}
