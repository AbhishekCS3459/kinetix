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
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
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
import com.example.myapplication.core.designsystem.KinetixSecondaryButton
import com.example.myapplication.core.designsystem.KinetixShapes
import com.example.myapplication.core.designsystem.KinetixSpacing
import com.example.myapplication.core.designsystem.KinetixTheme
import com.example.myapplication.core.designsystem.SegmentedPillTabs
import com.example.myapplication.core.designsystem.StatusBadge
import com.example.myapplication.core.designsystem.onboardingSlideTint
import com.example.myapplication.core.designsystem.trainerArtworkRes
import com.example.myapplication.core.model.ExperienceLevel
import com.example.myapplication.core.model.FitnessGoal
import com.example.myapplication.core.model.UnitSystem

@Composable
fun OnboardingRouteScreen(
    onFinished: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showQrDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.isCompleted) {
        if (state.isCompleted) onFinished()
    }

    if (state.step == OnboardingStep.WELCOME) {
        WelcomeCarouselScreen(
            onSlideChange = viewModel::setWelcomeSlide,
            onGetStarted = viewModel::goToNextStep,
            onSignIn = viewModel::jumpToSignIn,
        )
        return
    }

    val ctaText = when {
        state.step == OnboardingStep.JOIN && !state.isJoinCodeMode -> stringResource(R.string.action_sign_in)
        state.step == OnboardingStep.SUMMARY -> "Enter Kinetix"
        else -> stringResource(R.string.action_continue)
    }

    OnboardingStepLayout(
        stepNumber = state.step.number,
        totalSteps = 7,
        ctaText = ctaText,
        ctaEnabled = state.isCurrentStepValid,
        onBack = viewModel::goToPreviousStep,
        onNext = viewModel::goToNextStep,
    ) {
        AnimatedContent(
            targetState = state.step,
            transitionSpec = {
                (slideInHorizontally(tween(KinetixMotion.StandardMs)) { it / 8 } + fadeIn(tween(180)))
                    .togetherWith(slideOutHorizontally(tween(KinetixMotion.StandardMs)) { -it / 8 } + fadeOut(tween(150)))
            },
            label = "ob_step",
        ) { step ->
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                when (step) {
                    OnboardingStep.JOIN -> JoinStepContent(
                        state = state,
                        onModeChange = viewModel::setJoinCodeMode,
                        onJoinCodeChange = viewModel::updateJoinCode,
                        onEmailChange = viewModel::updateEmail,
                        onPasswordChange = viewModel::updatePassword,
                        onOpenQr = { showQrDialog = true },
                    )
                    OnboardingStep.CONFIRM_GYM -> ConfirmGymStepContent(
                        state = state,
                        onToggleSearch = viewModel::toggleBranchSearch,
                        onSearchChange = viewModel::updateBranchSearch,
                        onSelectBranch = viewModel::selectBranch,
                    )
                    OnboardingStep.GOAL -> GoalStepContent(
                        state = state,
                        onGoalSelect = viewModel::selectGoal,
                        onLevelSelect = viewModel::selectLevel,
                    )
                    OnboardingStep.ABOUT_YOU -> AboutYouStepContent(
                        state = state,
                        onNameChange = viewModel::updateFullName,
                        onPhoneChange = viewModel::updatePhone,
                        onAgeChange = viewModel::updateAge,
                        onHeightChange = viewModel::updateHeight,
                        onWeightChange = viewModel::updateWeight,
                        onUnitChange = viewModel::updateUnitSystem,
                    )
                    OnboardingStep.DIET -> DietStepContent(
                        state = state,
                        onEatingStyleSelect = viewModel::selectEatingStyle,
                        onHighProteinToggle = viewModel::toggleHighProtein,
                        onGlutenFreeToggle = viewModel::toggleGlutenFree,
                        onNoAllergiesToggle = viewModel::toggleNoAllergies,
                        onCommonAllergyToggle = viewModel::toggleCommonAllergy,
                        onAllergyInputChange = viewModel::updateAllergyInput,
                        onAddCustomAllergy = viewModel::addCustomAllergy,
                        onRemoveAllergy = viewModel::removeAllergy,
                        onConsentToggle = viewModel::setDisclaimerAccepted,
                    )
                    OnboardingStep.COACH_MEMBERSHIP -> CoachMembershipStepContent(
                        state = state,
                        onSelectTrainer = viewModel::selectTrainer,
                    )
                    OnboardingStep.SUMMARY -> SummaryStepContent(
                        state = state,
                        onEditStep = viewModel::jumpToStep,
                    )
                    OnboardingStep.WELCOME -> Unit
                }
            }
        }
    }

    if (showQrDialog) {
        QrScanConfirmDialog(
            onDismiss = { showQrDialog = false },
            onScanned = { code ->
                viewModel.onQrCodeScanned(code)
                showQrDialog = false
            },
        )
    }
}

/**
 * Single reusable layout shell for Steps 1–7 with step counter, progress bar, IME padding,
 * and sticky primary button disabled until valid.
 */
@Composable
private fun OnboardingStepLayout(
    stepNumber: Int,
    totalSteps: Int,
    ctaText: String,
    ctaEnabled: Boolean,
    onBack: () -> Unit,
    onNext: () -> Unit,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KinetixColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(KinetixSpacing.MinTouchTarget)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = KinetixColors.TextPrimary)
            }
            Column(modifier = Modifier.weight(1f).padding(horizontal = 8.dp)) {
                Text(
                    text = "Step $stepNumber of $totalSteps",
                    style = MaterialTheme.typography.labelSmall,
                    color = KinetixColors.TextMuted,
                )
                Spacer(modifier = Modifier.height(5.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                    repeat(totalSteps) { idx ->
                        val active = idx < stepNumber
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(KinetixShapes.Chip)
                                .background(if (active) KinetixColors.PrimaryBlue else Color.White.copy(alpha = 0.12f)),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = KinetixSpacing.ScreenHorizontal, vertical = 12.dp),
        ) {
            content()
            Spacer(modifier = Modifier.height(20.dp))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(KinetixColors.Surface)
                .padding(horizontal = KinetixSpacing.ScreenHorizontal, vertical = 14.dp),
        ) {
            KinetixPrimaryButton(
                text = ctaText,
                enabled = ctaEnabled,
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
        Triple(R.drawable.img_workout_lower, R.string.onboarding_slide_3_title, R.string.onboarding_slide_3_desc),
    )
    val pagerState = rememberPagerState(pageCount = { slides.size })
    LaunchedEffect(pagerState.currentPage) { onSlideChange(pagerState.currentPage) }

    Box(modifier = Modifier.fillMaxSize().background(KinetixColors.Background)) {
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxWidth().fillMaxSize(0.68f)) { page ->
            val (imageRes, titleRes, _) = slides[page]
            Box(modifier = Modifier.fillMaxSize()) {
                AsyncImage(
                    model = imageRes,
                    contentDescription = stringResource(titleRes),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier.fillMaxSize().background(
                        Brush.linearGradient(
                            colors = listOf(
                                KinetixColors.Purple.copy(alpha = 0.24f),
                                KinetixColors.Magenta.copy(alpha = 0.16f),
                                KinetixColors.PrimaryBlue.copy(alpha = 0.22f),
                            )
                        )
                    ),
                )
                Box(modifier = Modifier.fillMaxSize().background(onboardingSlideTint(page)))
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KinetixBrandMark(compact = true)
            TextButton(
                onClick = onSignIn,
                modifier = Modifier.clip(KinetixShapes.Chip).background(KinetixColors.ChipSurface).border(0.75.dp, KinetixColors.BorderStrong, KinetixShapes.Chip),
            ) {
                Text(stringResource(R.string.action_sign_in), style = MaterialTheme.typography.labelLarge, color = KinetixColors.TextPrimary)
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clip(KinetixShapes.SheetTop)
                .background(KinetixColors.Background)
                .border(0.75.dp, KinetixColors.BorderSubtle, KinetixShapes.SheetTop)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                repeat(slides.size) { idx ->
                    val active = pagerState.currentPage == idx
                    val width by animateDpAsState(if (active) 28.dp else 8.dp, tween(KinetixMotion.FastMs), label = "dot_$idx")
                    Box(modifier = Modifier.height(7.dp).width(width).clip(CircleShape).background(if (active) KinetixColors.PrimaryBlue else Color.White.copy(alpha = 0.28f)))
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            AnimatedContent(
                targetState = pagerState.currentPage,
                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
                label = "welcome_copy",
            ) { page ->
                val (_, titleRes, descRes) = slides[page]
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(titleRes), style = MaterialTheme.typography.headlineLarge, color = KinetixColors.TextPrimary, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(stringResource(descRes), style = MaterialTheme.typography.bodyMedium, color = KinetixColors.TextMuted, textAlign = TextAlign.Center)
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Branch Coaches", "Smart Macros", "Live Timer").forEach { label ->
                    Text(
                        label,
                        style = MaterialTheme.typography.labelSmall,
                        color = KinetixColors.TextSecondary,
                        modifier = Modifier.clip(KinetixShapes.Chip).background(KinetixColors.Surface).padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            GetStartedPillButton(text = stringResource(R.string.action_get_started), onClick = onGetStarted, modifier = Modifier.fillMaxWidth(0.9f))
            Spacer(modifier = Modifier.height(10.dp))
            TextButton(onClick = onSignIn) {
                Text("Already a member? Sign in", style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextSecondary)
            }
        }
    }
}

@Composable
private fun JoinStepContent(
    state: OnboardingUiState,
    onModeChange: (Boolean) -> Unit,
    onJoinCodeChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onOpenQr: () -> Unit,
) {
    Text("Join your gym", style = MaterialTheme.typography.headlineMedium)
    Text("Enter your branch invite code, scan the desk QR, or sign in to an existing account.", style = MaterialTheme.typography.bodyMedium, color = KinetixColors.TextMuted)
    SegmentedPillTabs(
        items = listOf(true, false),
        selectedItem = state.isJoinCodeMode,
        labelProvider = { if (it) "Join Code" else "Sign In" },
        onSelect = onModeChange,
    )
    if (state.isJoinCodeMode) {
        KinetixTextField(
            value = state.joinCode,
            onValueChange = onJoinCodeChange,
            label = "Branch Join Code",
            placeholder = "e.g. KX-IND-2026",
            imeAction = ImeAction.Done,
            errorText = state.joinError,
        )
        KinetixSecondaryButton(
            text = "Scan Branch QR Code",
            leadingIcon = Icons.Rounded.QrCodeScanner,
            onClick = onOpenQr,
            modifier = Modifier.fillMaxWidth(),
        )
    } else {
        KinetixTextField(
            value = state.email,
            onValueChange = onEmailChange,
            label = "Email Address",
            placeholder = "name@domain.com",
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
            errorText = state.joinError,
        )
        OutlinedTextField(
            value = state.password,
            onValueChange = onPasswordChange,
            label = { Text("Password") },
            placeholder = { Text("Enter password", color = KinetixColors.TextMuted) },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            shape = KinetixShapes.Button,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            colors = kinetixTextFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun ConfirmGymStepContent(
    state: OnboardingUiState,
    onToggleSearch: (Boolean) -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectBranch: (String) -> Unit,
) {
    Text("Confirm your branch", style = MaterialTheme.typography.headlineMedium)
    val selected = state.selectedBranch
    if (selected != null && !state.showBranchSearch) {
        KinetixCard(borderColor = KinetixColors.PrimaryBlue) {
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = KinetixColors.BlueText)
                Column(modifier = Modifier.weight(1f)) {
                    Text(selected.gymName, style = MaterialTheme.typography.labelSmall, color = KinetixColors.Violet)
                    Text(selected.branchName, style = MaterialTheme.typography.titleLarge)
                    Text(selected.address, style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(selected.openHours, style = MaterialTheme.typography.labelSmall, color = KinetixColors.Success)
                }
                Icon(Icons.Rounded.CheckCircle, contentDescription = "Confirmed", tint = KinetixColors.PrimaryBlue)
            }
        }
        TextButton(onClick = { onToggleSearch(true) }) {
            Text("Not your branch? Search locations", color = KinetixColors.BlueText)
        }
    } else {
        OutlinedTextField(
            value = state.branchSearchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Search branch or area", color = KinetixColors.TextMuted) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = KinetixColors.TextMuted) },
            singleLine = true,
            shape = KinetixShapes.Button,
            colors = kinetixTextFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
        state.filteredBranches.forEach { branch ->
            val isSel = branch.id == state.selectedBranchId
            KinetixCard(
                borderColor = if (isSel) KinetixColors.PrimaryBlue else Color.Transparent,
                onClick = { onSelectBranch(branch.id) },
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(branch.branchName, style = MaterialTheme.typography.titleMedium)
                        Text("${branch.address} · ${branch.distanceLabel}", style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
                    }
                    if (isSel) Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = KinetixColors.PrimaryBlue)
                }
            }
        }
    }
}

@Composable
private fun GoalStepContent(
    state: OnboardingUiState,
    onGoalSelect: (FitnessGoal) -> Unit,
    onLevelSelect: (ExperienceLevel) -> Unit,
) {
    Text("Your goal & level", style = MaterialTheme.typography.headlineMedium)
    FitnessGoal.entries.forEach { goal ->
        val selected = state.selectedGoal == goal
        val icon = when (goal) {
            FitnessGoal.BUILD_MUSCLE -> Icons.Rounded.FitnessCenter
            FitnessGoal.FAT_LOSS -> Icons.Rounded.LocalFireDepartment
            FitnessGoal.STRENGTH -> Icons.Rounded.Bolt
            FitnessGoal.ENDURANCE -> Icons.AutoMirrored.Rounded.DirectionsRun
        }
        SelectableOptionCard(
            icon = icon,
            title = goal.label,
            subtitle = goal.subtitle,
            selected = selected,
            onClick = { onGoalSelect(goal) },
        )
    }
    Spacer(modifier = Modifier.height(6.dp))
    Text("Experience level", style = MaterialTheme.typography.titleLarge)
    ExperienceLevel.entries.forEach { level ->
        val selected = state.selectedLevel == level
        val icon = when (level) {
            ExperienceLevel.BEGINNER -> Icons.Rounded.SelfImprovement
            ExperienceLevel.INTERMEDIATE -> Icons.Rounded.FitnessCenter
            ExperienceLevel.ADVANCED -> Icons.Rounded.WorkspacePremium
        }
        SelectableOptionCard(
            icon = icon,
            title = level.label,
            subtitle = level.description,
            selected = selected,
            onClick = { onLevelSelect(level) },
        )
    }
}

@Composable
private fun SelectableOptionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    KinetixCard(
        containerColor = if (selected) KinetixColors.PrimaryBlue.copy(alpha = 0.14f) else KinetixColors.Surface,
        borderColor = if (selected) KinetixColors.PrimaryBlue else Color.Transparent,
        onClick = onClick,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(if (selected) KinetixColors.PrimaryBlue.copy(alpha = 0.25f) else KinetixColors.CardElevated),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = if (selected) KinetixColors.BlueText else KinetixColors.TextSecondary, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
            }
            if (selected) Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = KinetixColors.PrimaryBlue)
        }
    }
}

@Composable
private fun AboutYouStepContent(
    state: OnboardingUiState,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onAgeChange: (String) -> Unit,
    onHeightChange: (String) -> Unit,
    onWeightChange: (String) -> Unit,
    onUnitChange: (UnitSystem) -> Unit,
) {
    Text("About you", style = MaterialTheme.typography.headlineMedium)
    SegmentedPillTabs(
        items = UnitSystem.entries,
        selectedItem = state.unitSystem,
        labelProvider = { if (it == UnitSystem.METRIC) "Metric (kg / cm)" else "Imperial (lb / in)" },
        onSelect = onUnitChange,
    )
    KinetixTextField(state.fullName, onNameChange, "Full Name", "Your full name", imeAction = ImeAction.Next, errorText = state.nameError)
    KinetixTextField(state.phone, onPhoneChange, "Phone Number", "10-digit mobile number", KeyboardType.Phone, imeAction = ImeAction.Next, errorText = state.phoneError)
    Text("Why we ask: phone connects your branch check-in alerts; age and weight estimate daily energy and training targets.", style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        KinetixTextField(state.ageText, onAgeChange, "Age", "yrs", KeyboardType.Number, Modifier.weight(1f), imeAction = ImeAction.Next, errorText = state.ageError)
        KinetixTextField(state.heightText, onHeightChange, "Height (${state.unitSystem.lengthUnit})", "value", KeyboardType.Decimal, Modifier.weight(1f), imeAction = ImeAction.Next, errorText = state.heightError)
        KinetixTextField(state.weightText, onWeightChange, "Weight (${state.unitSystem.weightUnit})", "value", KeyboardType.Decimal, Modifier.weight(1f), imeAction = ImeAction.Done, errorText = state.weightError)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DietStepContent(
    state: OnboardingUiState,
    onEatingStyleSelect: (EatingStyle) -> Unit,
    onHighProteinToggle: (Boolean) -> Unit,
    onGlutenFreeToggle: (Boolean) -> Unit,
    onNoAllergiesToggle: (Boolean) -> Unit,
    onCommonAllergyToggle: (String) -> Unit,
    onAllergyInputChange: (String) -> Unit,
    onAddCustomAllergy: () -> Unit,
    onRemoveAllergy: (String) -> Unit,
    onConsentToggle: (Boolean) -> Unit,
) {
    Text("Diet & allergies", style = MaterialTheme.typography.headlineMedium)
    Text("Eating style (choose one)", style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        EatingStyle.entries.forEach { style ->
            FilterChip(
                selected = state.eatingStyle == style,
                onClick = { onEatingStyleSelect(style) },
                label = { Text(style.label) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = KinetixColors.PrimaryBlue.copy(alpha = 0.25f), selectedLabelColor = KinetixColors.TextPrimary),
            )
        }
    }
    Text("Optional preferences", style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = state.highProteinOptional, onClick = { onHighProteinToggle(!state.highProteinOptional) }, label = { Text("High protein") })
        FilterChip(selected = state.glutenFreeOptional, onClick = { onGlutenFreeToggle(!state.glutenFreeOptional) }, label = { Text("Gluten free") })
    }
    Text("Allergies", style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        FilterChip(selected = state.noAllergies, onClick = { onNoAllergiesToggle(!state.noAllergies) }, label = { Text("No allergies") })
        COMMON_ALLERGIES.forEach { item ->
            FilterChip(selected = item in state.allergies, onClick = { onCommonAllergyToggle(item) }, label = { Text(item) })
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        KinetixTextField(state.allergyInput, onAllergyInputChange, "Custom allergy", "e.g. Sesame", imeAction = ImeAction.Done, modifier = Modifier.weight(1f))
        IconButton(onClick = onAddCustomAllergy, modifier = Modifier.padding(top = 6.dp).size(48.dp).clip(KinetixShapes.Button).background(KinetixColors.PrimaryBlue)) {
            Icon(Icons.Rounded.Add, contentDescription = "Add allergy", tint = KinetixColors.TextPrimary)
        }
    }
    if (state.allergies.isNotEmpty()) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            state.allergies.forEach { item ->
                FilterChip(
                    selected = true,
                    onClick = { onRemoveAllergy(item) },
                    label = { Text(item) },
                    trailingIcon = { Icon(Icons.Rounded.Close, contentDescription = "Remove $item", modifier = Modifier.size(16.dp)) },
                )
            }
        }
    }
    // Single nutrition disclaimer directly beside unchecked consent checkbox
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(KinetixShapes.Card)
            .background(KinetixColors.Surface)
            .clickable { onConsentToggle(!state.acceptedNutritionDisclaimer) }
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(
            checked = state.acceptedNutritionDisclaimer,
            onCheckedChange = onConsentToggle,
            colors = CheckboxDefaults.colors(checkedColor = KinetixColors.PrimaryBlue),
        )
        Text(
            stringResource(R.string.diet_disclaimer),
            style = MaterialTheme.typography.bodySmall,
            color = KinetixColors.TextSecondary,
        )
    }
}

@Composable
private fun CoachMembershipStepContent(
    state: OnboardingUiState,
    onSelectTrainer: (String?) -> Unit,
) {
    Text("Coach & membership", style = MaterialTheme.typography.headlineMedium)
    state.trainers.forEach { trainer ->
        val selected = trainer.id == state.selectedTrainerId
        KinetixCard(
            borderColor = if (selected) KinetixColors.PrimaryBlue else Color.Transparent,
            onClick = { onSelectTrainer(trainer.id) },
        ) {
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AsyncImage(
                    model = trainerArtworkRes(trainer.photoKey),
                    contentDescription = trainer.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(64.dp).clip(RoundedCornerShape(14.dp)),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(trainer.name, style = MaterialTheme.typography.titleMedium)
                    Text(trainer.specialty, style = MaterialTheme.typography.bodySmall, color = KinetixColors.BlueText)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(trainer.bio, style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted, maxLines = 2)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = KinetixColors.Warning, modifier = Modifier.size(14.dp))
                        Text("${trainer.rating} · ${trainer.experienceYears} yrs exp", style = MaterialTheme.typography.labelSmall, color = KinetixColors.TextSecondary)
                    }
                }
                if (selected) Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = KinetixColors.PrimaryBlue)
            }
        }
    }
    KinetixCard(
        borderColor = if (state.selectedTrainerId == null) KinetixColors.BlueText else Color.Transparent,
        onClick = { onSelectTrainer(null) },
    ) {
        Text("Choose later", style = MaterialTheme.typography.titleMedium)
        Text("You can select or change your coach anytime in Profile.", style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
    }
    // Read-only membership status
    KinetixCard {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("Membership", style = MaterialTheme.typography.labelSmall, color = KinetixColors.TextMuted)
                Text("Kinetix Pro · Annual", style = MaterialTheme.typography.titleMedium)
            }
            StatusBadge("Active", Icons.Rounded.CheckCircle, KinetixColors.Success)
        }
    }
}

@Composable
private fun SummaryStepContent(
    state: OnboardingUiState,
    onEditStep: (OnboardingStep) -> Unit,
) {
    Text("Review your setup", style = MaterialTheme.typography.headlineMedium)
    Text("Tap Edit on any row to make a change before entering Kinetix.", style = MaterialTheme.typography.bodyMedium, color = KinetixColors.TextMuted)
    SummaryRow("Branch", state.selectedBranch?.branchName ?: "Not selected") { onEditStep(OnboardingStep.CONFIRM_GYM) }
    SummaryRow("Goal & Level", "${state.selectedGoal.label} · ${state.selectedLevel.label}") { onEditStep(OnboardingStep.GOAL) }
    SummaryRow("Profile", "${state.fullName} · ${state.ageText} yrs · ${state.heightText} ${state.unitSystem.lengthUnit} · ${state.weightText} ${state.unitSystem.weightUnit}") { onEditStep(OnboardingStep.ABOUT_YOU) }
    val allergyText = if (state.noAllergies) "No allergies" else if (state.allergies.isEmpty()) "None listed" else state.allergies.joinToString()
    SummaryRow("Diet", "${state.eatingStyle.label} · $allergyText") { onEditStep(OnboardingStep.DIET) }
    SummaryRow("Coach", state.selectedTrainer?.name ?: "Choose later") { onEditStep(OnboardingStep.COACH_MEMBERSHIP) }
}

@Composable
private fun SummaryRow(label: String, value: String, onEdit: () -> Unit) {
    KinetixCard {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(modifier = Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = KinetixColors.TextMuted)
                Text(value, style = MaterialTheme.typography.titleSmall)
            }
            TextButton(onClick = onEdit) {
                Text("Edit", color = KinetixColors.BlueText)
            }
        }
    }
}

@Composable
private fun QrScanConfirmDialog(onDismiss: () -> Unit, onScanned: (String) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = KinetixColors.Surface,
        title = { Text("Scan Branch QR", color = KinetixColors.TextPrimary) },
        text = { Text("Point your camera at the front-desk check-in code to link your home branch automatically.", color = KinetixColors.TextSecondary) },
        confirmButton = {
            TextButton(onClick = { onScanned("KX-IND-2026") }) {
                Text("Use Front-Desk Code", color = KinetixColors.BlueText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = KinetixColors.TextMuted) }
        },
    )
}

@Composable
internal fun KinetixTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    modifier: Modifier = Modifier,
    imeAction: ImeAction = ImeAction.Next,
    errorText: String? = null,
) {
    val focusManager = LocalFocusManager.current
    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            placeholder = { Text(placeholder, color = KinetixColors.TextMuted) },
            isError = errorText != null,
            singleLine = true,
            shape = KinetixShapes.Button,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            colors = kinetixTextFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
        if (errorText != null) {
            Text(errorText, style = MaterialTheme.typography.labelSmall, color = KinetixColors.Error, modifier = Modifier.padding(start = 4.dp, top = 3.dp))
        }
    }
}

@Composable
internal fun kinetixTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = KinetixColors.TextPrimary,
    unfocusedTextColor = KinetixColors.TextPrimary,
    focusedContainerColor = KinetixColors.Card,
    unfocusedContainerColor = KinetixColors.Surface,
    focusedBorderColor = KinetixColors.PrimaryBlue,
    unfocusedBorderColor = KinetixColors.BorderSubtle,
    errorBorderColor = KinetixColors.Error,
    focusedLabelColor = KinetixColors.BlueText,
    unfocusedLabelColor = KinetixColors.TextMuted,
    cursorColor = KinetixColors.PrimaryBlue,
)

@Preview(showBackground = true, backgroundColor = 0xFF0D0D12)
@Composable
private fun WelcomeOnboardingPreview() {
    KinetixTheme {
        WelcomeCarouselScreen(onSlideChange = {}, onGetStarted = {}, onSignIn = {})
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0D0D12)
@Composable
private fun OnboardingJoinStepPreview() {
    KinetixTheme {
        OnboardingStepLayout(
            stepNumber = 1,
            totalSteps = 7,
            ctaText = "Continue",
            ctaEnabled = false,
            onBack = {},
            onNext = {},
        ) {
            JoinStepContent(
                state = OnboardingUiState(step = OnboardingStep.JOIN),
                onModeChange = {},
                onJoinCodeChange = {},
                onEmailChange = {},
                onPasswordChange = {},
                onOpenQr = {},
            )
        }
    }
}
