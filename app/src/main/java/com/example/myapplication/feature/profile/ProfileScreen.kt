package com.example.myapplication.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SportsGymnastics
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.myapplication.R
import com.example.myapplication.core.designsystem.ErrorStateCard
import com.example.myapplication.core.designsystem.KinetixCard
import com.example.myapplication.core.designsystem.KinetixColors
import com.example.myapplication.core.designsystem.KinetixSecondaryButton
import com.example.myapplication.core.designsystem.KinetixSpacing
import com.example.myapplication.core.designsystem.OfflineBanner
import com.example.myapplication.core.designsystem.SampleDataFootnote
import com.example.myapplication.core.designsystem.ScreenLoadingSkeleton
import com.example.myapplication.core.designsystem.SettingsListRow
import com.example.myapplication.core.designsystem.StatusBadge
import com.example.myapplication.core.designsystem.trainerArtworkRes
import com.example.myapplication.core.model.DemoScenario
import com.example.myapplication.core.model.FitnessGoal
import com.example.myapplication.core.model.GymBranch
import com.example.myapplication.core.model.MemberProfile
import com.example.myapplication.core.model.MembershipStatus
import com.example.myapplication.core.model.Trainer
import com.example.myapplication.feature.onboarding.KinetixTextField

@Composable
fun ProfileRouteScreen(
    onReplayOnboarding: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var showEditDialog by remember { mutableStateOf(false) }
    var showGoalDialog by remember { mutableStateOf(false) }
    var showBranchDialog by remember { mutableStateOf(false) }
    var showTrainerDialog by remember { mutableStateOf(false) }
    var showScenarioDialog by remember { mutableStateOf(false) }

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
                val member = state.member ?: return@Column
                val initials = member.fullName
                    .split(" ")
                    .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                    .take(2)
                    .joinToString("")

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
                        Text(
                            text = stringResource(R.string.profile_title),
                            style = MaterialTheme.typography.displaySmall,
                            modifier = Modifier.statusBarsPadding(),
                        )
                    }

                    if (state.isOffline) {
                        item(key = "offline") { OfflineBanner(onRetry = viewModel::retry) }
                    }

                    // Member identity card
                    item(key = "identity") {
                        KinetixCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(62.dp)
                                        .clip(CircleShape)
                                        .background(KinetixColors.PrimaryGradient),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        initials,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(member.fullName, style = MaterialTheme.typography.titleLarge)
                                    Text("${member.memberCode} · ${member.email}", style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    val isPending = member.membershipStatus == MembershipStatus.PENDING
                                    StatusBadge(
                                        label = member.membershipStatus.label,
                                        icon = if (isPending) Icons.Rounded.PendingActions else Icons.Rounded.CheckCircle,
                                        accentColor = if (isPending) KinetixColors.Warning else KinetixColors.Success,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            KinetixSecondaryButton(
                                text = "Edit Personal Details",
                                leadingIcon = Icons.Rounded.Edit,
                                onClick = { showEditDialog = true },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }

                    // Gym, Branch, Membership, Goal & Trainer
                    item(key = "club_group") {
                        KinetixCard(
                            contentPadding = PaddingValues(0.dp),
                            containerColor = KinetixColors.Card,
                        ) {
                            SettingsListRow(
                                icon = Icons.Rounded.Flag,
                                title = "Fitness Goal",
                                subtitle = "${member.fitnessGoal.label} · ${member.experienceLevel.label}",
                                iconTint = KinetixColors.BlueText,
                                onClick = { showGoalDialog = true },
                            )
                            SettingsListRow(
                                icon = Icons.Rounded.LocationOn,
                                title = member.branch.gymName,
                                subtitle = "${member.branch.branchName} · ${member.branch.openHours}",
                                iconTint = KinetixColors.Violet,
                                onClick = { showBranchDialog = true },
                            )
                            SettingsListRow(
                                icon = Icons.Rounded.Badge,
                                title = member.membershipPlanName,
                                subtitle = if (member.membershipStatus == MembershipStatus.PENDING) {
                                    "Awaiting front-desk verification at ${member.branch.branchName}"
                                } else {
                                    "${member.daysRemaining} days left · Renews ${member.membershipRenewalDate}"
                                },
                                iconTint = if (member.membershipStatus == MembershipStatus.PENDING) KinetixColors.Warning else KinetixColors.Success,
                                showDivider = false,
                            )
                        }
                    }

                    // Assigned Trainer Card
                    item(key = "trainer_card") {
                        val trainer = member.assignedTrainer
                        KinetixCard(onClick = { showTrainerDialog = true }) {
                            if (trainer != null) {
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
                                        Text("Assigned Coach", style = MaterialTheme.typography.labelSmall, color = KinetixColors.Violet)
                                        Text(trainer.name, style = MaterialTheme.typography.titleMedium)
                                        Text(trainer.specialty, style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
                                    }
                                    Text("Change", style = MaterialTheme.typography.labelMedium, color = KinetixColors.BlueText)
                                }
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Icon(Icons.Rounded.PersonOff, contentDescription = null, tint = KinetixColors.Warning, modifier = Modifier.size(28.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("No trainer assigned", style = MaterialTheme.typography.titleMedium)
                                        Text("Tap to pick a coach from your branch.", style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
                                    }
                                    Text("Assign", style = MaterialTheme.typography.labelMedium, color = KinetixColors.BlueText)
                                }
                            }
                        }
                    }

                    // Notifications & Privacy
                    item(key = "prefs_group") {
                        KinetixCard(
                            contentPadding = PaddingValues(0.dp),
                            containerColor = KinetixColors.Card,
                        ) {
                            SettingsListRow(
                                icon = Icons.Rounded.Notifications,
                                title = "Workout Reminders",
                                subtitle = "Daily at ${member.notifications.reminderTimeLabel}",
                                iconTint = KinetixColors.BlueText,
                                trailing = {
                                    Switch(
                                        checked = member.notifications.workoutReminders,
                                        onCheckedChange = {
                                            viewModel.updateNotifications(member.notifications.copy(workoutReminders = it))
                                        },
                                        colors = SwitchDefaults.colors(checkedTrackColor = KinetixColors.PrimaryBlue),
                                    )
                                },
                            )
                            SettingsListRow(
                                icon = Icons.Rounded.Restaurant,
                                title = "Meal Reminders",
                                subtitle = "Gentle check-in nudges for logged meals",
                                iconTint = KinetixColors.MagentaText,
                                trailing = {
                                    Switch(
                                        checked = member.notifications.mealReminders,
                                        onCheckedChange = {
                                            viewModel.updateNotifications(member.notifications.copy(mealReminders = it))
                                        },
                                        colors = SwitchDefaults.colors(checkedTrackColor = KinetixColors.PrimaryBlue),
                                    )
                                },
                            )
                            SettingsListRow(
                                icon = Icons.Rounded.PrivacyTip,
                                title = "Private Progress Photos",
                                subtitle = "Locked to device unless you explicitly consent",
                                iconTint = KinetixColors.Success,
                                trailing = {
                                    Switch(
                                        checked = member.privacy.progressPhotosPrivate,
                                        onCheckedChange = {
                                            viewModel.updatePrivacy(member.privacy.copy(progressPhotosPrivate = it))
                                        },
                                        colors = SwitchDefaults.colors(checkedTrackColor = KinetixColors.Success),
                                    )
                                },
                                showDivider = false,
                            )
                        }
                    }

                    // Demo State Switcher (calm inset card)
                    item(key = "demo_switcher") {
                        KinetixCard(onClick = { showScenarioDialog = true }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(Icons.Rounded.Tune, contentDescription = null, tint = KinetixColors.BlueText)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(stringResource(R.string.profile_demo_states), style = MaterialTheme.typography.titleMedium)
                                    Text(state.currentScenario.label, style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
                                }
                                StatusBadge("Switch", Icons.Rounded.AutoAwesome, KinetixColors.BlueText)
                            }
                        }
                    }

                    item(key = "sample_footer") {
                        SampleDataFootnote(modifier = Modifier.padding(horizontal = 4.dp))
                    }

                    item(key = "replay") {
                        KinetixSecondaryButton(
                            text = stringResource(R.string.profile_sign_out),
                            leadingIcon = Icons.AutoMirrored.Rounded.Logout,
                            onClick = { viewModel.replayOnboarding(onReplayOnboarding) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }

    val currentMember = state.member
    if (showEditDialog && currentMember != null) {
        EditProfileDialog(
            member = currentMember,
            onDismiss = { showEditDialog = false },
            onSave = { name, phone, height, weight ->
                viewModel.updateProfileDetails(
                    fullName = name,
                    phone = phone,
                    heightCm = height,
                    weightKg = weight,
                    unitSystem = currentMember.unitSystem,
                    goal = currentMember.fitnessGoal,
                    level = currentMember.experienceLevel,
                )
                showEditDialog = false
            },
        )
    }

    if (showGoalDialog && currentMember != null) {
        GoalPickerDialog(
            selected = currentMember.fitnessGoal,
            onDismiss = { showGoalDialog = false },
            onSelect = { goal ->
                viewModel.updateProfileDetails(
                    fullName = currentMember.fullName,
                    phone = currentMember.phone,
                    heightCm = currentMember.heightCm,
                    weightKg = currentMember.weightKg,
                    unitSystem = currentMember.unitSystem,
                    goal = goal,
                    level = currentMember.experienceLevel,
                )
                showGoalDialog = false
            },
        )
    }

    if (showBranchDialog) {
        BranchPickerDialog(
            branches = state.branches,
            selectedId = currentMember?.branch?.id,
            onDismiss = { showBranchDialog = false },
            onSelect = {
                viewModel.selectBranch(it)
                showBranchDialog = false
            },
        )
    }

    if (showTrainerDialog) {
        TrainerPickerDialog(
            trainers = state.trainers,
            selectedId = currentMember?.assignedTrainer?.id,
            onDismiss = { showTrainerDialog = false },
            onSelect = {
                viewModel.selectTrainer(it)
                showTrainerDialog = false
            },
        )
    }

    if (showScenarioDialog) {
        ScenarioSwitcherDialog(
            current = state.currentScenario,
            onDismiss = { showScenarioDialog = false },
            onSelect = {
                viewModel.setScenario(it)
                showScenarioDialog = false
            },
        )
    }
}

@Composable
private fun EditProfileDialog(
    member: MemberProfile,
    onDismiss: () -> Unit,
    onSave: (String, String, Int, Float) -> Unit,
) {
    var name by remember { mutableStateOf(member.fullName) }
    var phone by remember { mutableStateOf(member.phone) }
    var height by remember { mutableStateOf(member.heightCm.toString()) }
    var weight by remember { mutableStateOf(member.weightKg.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = KinetixColors.Surface,
        title = { Text("Edit Profile", color = KinetixColors.TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                KinetixTextField(name, { name = it }, "Full Name", "Your name")
                KinetixTextField(phone, { phone = it.filter { c -> c.isDigit() }.take(12) }, "Phone", "Phone number", KeyboardType.Phone)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KinetixTextField(height, { height = it.filter { c -> c.isDigit() }.take(3) }, "Height (cm)", "178", KeyboardType.Number, Modifier.weight(1f))
                    KinetixTextField(weight, { weight = it.take(5) }, "Weight (kg)", "74.6", KeyboardType.Decimal, Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    name.ifBlank { member.fullName },
                    phone.ifBlank { member.phone },
                    height.toIntOrNull() ?: member.heightCm,
                    weight.toFloatOrNull() ?: member.weightKg,
                )
            }) {
                Text("Save", color = KinetixColors.BlueText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = KinetixColors.TextMuted) }
        },
    )
}

@Composable
private fun GoalPickerDialog(selected: FitnessGoal, onDismiss: () -> Unit, onSelect: (FitnessGoal) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = KinetixColors.Surface,
        title = { Text("Select Fitness Goal", color = KinetixColors.TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FitnessGoal.entries.forEach { goal ->
                    KinetixCard(
                        containerColor = if (goal == selected) KinetixColors.PrimaryBlue.copy(alpha = 0.2f) else KinetixColors.Card,
                        borderColor = if (goal == selected) KinetixColors.PrimaryBlue else KinetixColors.BorderSubtle,
                        onClick = { onSelect(goal) },
                    ) {
                        Text(goal.label, style = MaterialTheme.typography.titleSmall)
                        Text(goal.subtitle, style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = KinetixColors.TextMuted) }
        },
    )
}

@Composable
private fun BranchPickerDialog(branches: List<GymBranch>, selectedId: String?, onDismiss: () -> Unit, onSelect: (GymBranch) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = KinetixColors.Surface,
        title = { Text("Switch Home Branch", color = KinetixColors.TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                branches.forEach { branch ->
                    KinetixCard(
                        containerColor = if (branch.id == selectedId) KinetixColors.PrimaryBlue.copy(alpha = 0.2f) else KinetixColors.Card,
                        borderColor = if (branch.id == selectedId) KinetixColors.PrimaryBlue else KinetixColors.BorderSubtle,
                        onClick = { onSelect(branch) },
                    ) {
                        Text(branch.branchName, style = MaterialTheme.typography.titleSmall)
                        Text("${branch.address} · ${branch.distanceLabel}", style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = KinetixColors.TextMuted) }
        },
    )
}

@Composable
private fun TrainerPickerDialog(trainers: List<Trainer>, selectedId: String?, onDismiss: () -> Unit, onSelect: (Trainer?) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = KinetixColors.Surface,
        title = { Text("Choose Coach", color = KinetixColors.TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                trainers.forEach { tr ->
                    KinetixCard(
                        containerColor = if (tr.id == selectedId) KinetixColors.Purple.copy(alpha = 0.2f) else KinetixColors.Card,
                        borderColor = if (tr.id == selectedId) KinetixColors.Purple else KinetixColors.BorderSubtle,
                        onClick = { onSelect(tr) },
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.SportsGymnastics, contentDescription = null, tint = KinetixColors.Violet)
                            Column {
                                Text(tr.name, style = MaterialTheme.typography.titleSmall)
                                Text(tr.specialty, style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
                            }
                        }
                    }
                }
                KinetixCard(
                    containerColor = if (selectedId == null) KinetixColors.Warning.copy(alpha = 0.14f) else KinetixColors.Surface,
                    onClick = { onSelect(null) },
                ) {
                    Text("No trainer (unassign)", style = MaterialTheme.typography.titleSmall, color = KinetixColors.Warning)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = KinetixColors.TextMuted) }
        },
    )
}

@Composable
private fun ScenarioSwitcherDialog(current: DemoScenario, onDismiss: () -> Unit, onSelect: (DemoScenario) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = KinetixColors.Surface,
        title = { Text("Preview App States", color = KinetixColors.TextPrimary) },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(DemoScenario.entries.size, key = { DemoScenario.entries[it].name }) { idx ->
                    val scenario = DemoScenario.entries[idx]
                    val active = scenario == current
                    KinetixCard(
                        containerColor = if (active) KinetixColors.PrimaryBlue.copy(alpha = 0.2f) else KinetixColors.Card,
                        borderColor = if (active) KinetixColors.PrimaryBlue else KinetixColors.BorderSubtle,
                        onClick = { onSelect(scenario) },
                    ) {
                        Text(scenario.label, style = MaterialTheme.typography.titleSmall)
                        Text(scenario.description, style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = KinetixColors.TextMuted) }
        },
    )
}
