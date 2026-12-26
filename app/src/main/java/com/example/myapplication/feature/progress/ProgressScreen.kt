package com.example.myapplication.feature.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myapplication.R
import com.example.myapplication.core.designsystem.ErrorStateCard
import com.example.myapplication.core.designsystem.KinetixCard
import com.example.myapplication.core.designsystem.KinetixColors
import com.example.myapplication.core.designsystem.KinetixPrimaryButton
import com.example.myapplication.core.designsystem.KinetixSecondaryButton
import com.example.myapplication.core.designsystem.KinetixSpacing
import com.example.myapplication.core.designsystem.MetricStyleLarge
import com.example.myapplication.core.designsystem.MetricStyleMedium
import com.example.myapplication.core.designsystem.MetricStyleSmall
import com.example.myapplication.core.designsystem.OfflineBanner
import com.example.myapplication.core.designsystem.ScreenLoadingSkeleton
import com.example.myapplication.core.designsystem.SegmentedPillTabs
import com.example.myapplication.core.designsystem.StatusBadge
import com.example.myapplication.core.model.AdherencePoint
import com.example.myapplication.core.model.BodyMeasurement
import com.example.myapplication.core.model.ProgressPhoto
import com.example.myapplication.core.model.WeightPoint
import com.example.myapplication.feature.onboarding.KinetixTextField
import java.util.Locale

@Composable
fun ProgressRouteScreen(
    viewModel: ProgressViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showLogWeightDialog by remember { mutableStateOf(false) }
    var editingMeasurement by remember { mutableStateOf<BodyMeasurement?>(null) }
    var showAddPhotoDialog by remember { mutableStateOf(false) }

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
                            Text(stringResource(R.string.progress_title), style = MaterialTheme.typography.displaySmall)
                            Spacer(modifier = Modifier.height(14.dp))
                            SegmentedPillTabs(
                                items = ProgressTab.entries,
                                selectedItem = state.selectedTab,
                                labelProvider = { it.label },
                                onSelect = viewModel::selectTab,
                            )
                        }
                    }

                    if (state.isOffline) {
                        item(key = "offline") { OfflineBanner(onRetry = viewModel::retry) }
                    }

                    when (state.selectedTab) {
                        ProgressTab.OVERVIEW -> {
                            item(key = "weight_card") {
                                KinetixCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        Column {
                                            Text("Current Weight", style = MaterialTheme.typography.labelSmall, color = KinetixColors.TextMuted)
                                            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text(String.format(Locale.US, "%.1f", snapshot.currentWeightKg), style = MetricStyleLarge)
                                                Text("kg", style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted, modifier = Modifier.padding(bottom = 4.dp))
                                            }
                                            Text(
                                                "Start ${snapshot.startWeightKg} kg → Target ${snapshot.targetWeightKg} kg",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = KinetixColors.Success,
                                            )
                                        }
                                        KinetixPrimaryButton(
                                            text = stringResource(R.string.progress_log_weight),
                                            leadingIcon = Icons.Rounded.Add,
                                            onClick = { showLogWeightDialog = true },
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(18.dp))
                                    WeightTrendChart(points = snapshot.weightHistory)
                                }
                            }

                            item(key = "stats_row") {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    ProgressStatCard("Streak", "${snapshot.currentStreakDays}d", "Best ${snapshot.longestStreakDays}d", KinetixColors.MagentaText, Modifier.weight(1f))
                                    ProgressStatCard("Sessions", "${snapshot.monthlySessions}", "This month", KinetixColors.BlueText, Modifier.weight(1f))
                                    ProgressStatCard("Adherence", "${snapshot.dietAdherenceAvgPercent}%", "7-day avg", KinetixColors.Success, Modifier.weight(1f))
                                }
                            }

                            item(key = "adherence_chart") {
                                KinetixCard {
                                    Text("Weekly Consistency & Diet Adherence", style = MaterialTheme.typography.titleMedium)
                                    Text("Workout minutes (bars) · Diet % target met", style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
                                    Spacer(modifier = Modifier.height(16.dp))
                                    AdherenceBarChart(points = snapshot.weeklyAdherence)
                                }
                            }
                        }

                        ProgressTab.MEASURES -> {
                            items(snapshot.measurements, key = { it.id }) { m ->
                                val delta = m.currentCm - m.previousCm
                                val deltaLabel = if (delta >= 0) "+${String.format(Locale.US, "%.1f", delta)} cm" else "${String.format(Locale.US, "%.1f", delta)} cm"
                                KinetixCard(onClick = { editingMeasurement = m }) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                            Icon(Icons.Rounded.Straighten, contentDescription = null, tint = KinetixColors.Violet)
                                            Column {
                                                Text(m.label, style = MaterialTheme.typography.titleMedium)
                                                Text("Updated ${m.updatedLabel}", style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
                                            }
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("${String.format(Locale.US, "%.1f", m.currentCm)} cm", style = MetricStyleMedium)
                                            Text(deltaLabel, style = MetricStyleSmall, color = KinetixColors.BlueText)
                                        }
                                    }
                                }
                            }
                        }

                        ProgressTab.PHOTOS -> {
                            if (!state.privacy.allowPhotoConsent) {
                                item(key = "consent_gate") {
                                    KinetixCard(
                                        containerColor = KinetixColors.Surface,
                                        borderColor = KinetixColors.Purple.copy(alpha = 0.45f),
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 12.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(62.dp)
                                                    .clip(RoundedCornerShape(18.dp))
                                                    .background(KinetixColors.Purple.copy(alpha = 0.18f)),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(Icons.Rounded.Shield, contentDescription = null, tint = KinetixColors.Violet, modifier = Modifier.size(30.dp))
                                            }
                                            Spacer(modifier = Modifier.height(14.dp))
                                            Text(stringResource(R.string.progress_photos_consent_title), style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(stringResource(R.string.progress_photos_consent_desc), style = MaterialTheme.typography.bodyMedium, color = KinetixColors.TextMuted, textAlign = TextAlign.Center)
                                            Spacer(modifier = Modifier.height(18.dp))
                                            KinetixPrimaryButton(
                                                text = stringResource(R.string.progress_enable_photos),
                                                leadingIcon = Icons.Rounded.VerifiedUser,
                                                onClick = viewModel::grantPhotoConsent,
                                                modifier = Modifier.fillMaxWidth(),
                                            )
                                        }
                                    }
                                }
                            } else {
                                item(key = "photo_actions") {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        StatusBadge("Private Vault", Icons.Rounded.Lock, KinetixColors.Success)
                                        KinetixPrimaryButton(
                                            text = "Add Check-In",
                                            leadingIcon = Icons.Rounded.PhotoCamera,
                                            onClick = { showAddPhotoDialog = true },
                                        )
                                    }
                                }
                                items(snapshot.photos, key = { it.id }) { photo ->
                                    PrivatePhotoCard(
                                        photo = photo,
                                        onTogglePrivacy = { viewModel.togglePhotoPrivacy(photo.id) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLogWeightDialog) {
        WeightInputDialog(
            initialWeight = state.snapshot?.currentWeightKg ?: 74.6f,
            onDismiss = { showLogWeightDialog = false },
            onSave = {
                viewModel.logWeight(it)
                showLogWeightDialog = false
            },
        )
    }

    editingMeasurement?.let { m ->
        MeasurementInputDialog(
            measurement = m,
            onDismiss = { editingMeasurement = null },
            onSave = {
                viewModel.logMeasurement(m.id, it)
                editingMeasurement = null
            },
        )
    }

    if (showAddPhotoDialog) {
        AddSamplePhotoDialog(
            onDismiss = { showAddPhotoDialog = false },
            onSave = { pose, note ->
                viewModel.addSamplePhoto(pose, note)
                showAddPhotoDialog = false
            },
        )
    }
}

@Composable
private fun WeightTrendChart(points: List<WeightPoint>) {
    if (points.size < 2) return
    val minW = points.minOf { it.weightKg } - 0.8f
    val maxW = points.maxOf { it.weightKg } + 0.8f
    val range = (maxW - minW).coerceAtLeast(1f)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
        ) {
            val stepX = size.width / (points.size - 1)
            val linePath = Path()
            val fillPath = Path()

            points.forEachIndexed { idx, pt ->
                val x = idx * stepX
                val y = size.height - ((pt.weightKg - minW) / range) * size.height
                if (idx == 0) {
                    linePath.moveTo(x, y)
                    fillPath.moveTo(x, size.height)
                    fillPath.lineTo(x, y)
                } else {
                    linePath.lineTo(x, y)
                    fillPath.lineTo(x, y)
                }
            }
            fillPath.lineTo(size.width, size.height)
            fillPath.close()

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(KinetixColors.PrimaryBlue.copy(alpha = 0.35f), Color.Transparent)
                ),
            )
            drawPath(
                path = linePath,
                brush = Brush.horizontalGradient(listOf(KinetixColors.PrimaryBlue, KinetixColors.Magenta)),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
            )
            points.forEachIndexed { idx, pt ->
                val x = idx * stepX
                val y = size.height - ((pt.weightKg - minW) / range) * size.height
                drawCircle(color = KinetixColors.Background, radius = 6.dp.toPx(), center = Offset(x, y))
                drawCircle(color = KinetixColors.BlueText, radius = 3.5.dp.toPx(), center = Offset(x, y))
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            points.forEach { pt ->
                Text(pt.dateLabel, style = MaterialTheme.typography.labelSmall, color = KinetixColors.TextMuted)
            }
        }
    }
}

@Composable
private fun AdherenceBarChart(points: List<AdherencePoint>) {
    val maxMin = (points.maxOfOrNull { it.workoutMinutes } ?: 60).coerceAtLeast(30)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
        ) {
            val slotW = size.width / points.size
            val barW = slotW * 0.52f
            points.forEachIndexed { idx, pt ->
                val x = idx * slotW + (slotW - barW) / 2f
                val h = ((pt.workoutMinutes.toFloat() / maxMin) * size.height).coerceAtLeast(10.dp.toPx())
                drawRoundRect(
                    color = if (pt.hitTarget) KinetixColors.PrimaryBlue else Color.White.copy(alpha = 0.14f),
                    topLeft = Offset(x, size.height - h),
                    size = Size(barW, h),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            points.forEach { pt ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(pt.dayLabel, style = MaterialTheme.typography.labelMedium, color = if (pt.hitTarget) KinetixColors.TextPrimary else KinetixColors.TextMuted)
                    Text("${pt.dietAdherencePercent}%", style = MaterialTheme.typography.labelSmall, color = KinetixColors.Success)
                }
            }
        }
    }
}

@Composable
private fun ProgressStatCard(label: String, value: String, sub: String, tint: Color, modifier: Modifier = Modifier) {
    KinetixCard(modifier = modifier, containerColor = KinetixColors.Card) {
        Text(value, style = MetricStyleMedium, color = tint)
        Text(label, style = MaterialTheme.typography.labelMedium, color = KinetixColors.TextPrimary)
        Text(sub, style = MaterialTheme.typography.labelSmall, color = KinetixColors.TextMuted)
    }
}

@Composable
private fun PrivatePhotoCard(photo: ProgressPhoto, onTogglePrivacy: () -> Unit) {
    KinetixCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(KinetixColors.AccentGradient)
                    .border(0.75.dp, KinetixColors.BorderStrong, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.PhotoCamera, contentDescription = null, tint = KinetixColors.TextPrimary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(photo.poseLabel, style = MaterialTheme.typography.titleMedium)
                Text(photo.dateLabel, style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
                Text(photo.note, style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                StatusBadge(
                    label = if (photo.isPrivate) "Private only" else "Shared with coach",
                    icon = if (photo.isPrivate) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                    accentColor = if (photo.isPrivate) KinetixColors.Success else KinetixColors.Warning,
                )
            }
            KinetixSecondaryButton(
                text = if (photo.isPrivate) "Share" else "Lock",
                onClick = onTogglePrivacy,
            )
        }
    }
}

@Composable
private fun WeightInputDialog(initialWeight: Float, onDismiss: () -> Unit, onSave: (Float) -> Unit) {
    var text by remember { mutableStateOf(String.format(Locale.US, "%.1f", initialWeight)) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = KinetixColors.Surface,
        title = { Text("Log Current Weight", color = KinetixColors.TextPrimary) },
        text = { KinetixTextField(text, { text = it.take(5) }, "Weight (kg)", "74.2", KeyboardType.Decimal) },
        confirmButton = {
            TextButton(onClick = { text.toFloatOrNull()?.let(onSave) }) {
                Text("Save", color = KinetixColors.BlueText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = KinetixColors.TextMuted) }
        },
    )
}

@Composable
private fun MeasurementInputDialog(measurement: BodyMeasurement, onDismiss: () -> Unit, onSave: (Float) -> Unit) {
    var text by remember { mutableStateOf(String.format(Locale.US, "%.1f", measurement.currentCm)) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = KinetixColors.Surface,
        title = { Text("Update ${measurement.label}", color = KinetixColors.TextPrimary) },
        text = { KinetixTextField(text, { text = it.take(5) }, "${measurement.label} (cm)", "80.0", KeyboardType.Decimal) },
        confirmButton = {
            TextButton(onClick = { text.toFloatOrNull()?.let(onSave) }) {
                Text("Save", color = KinetixColors.BlueText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = KinetixColors.TextMuted) }
        },
    )
}

@Composable
private fun AddSamplePhotoDialog(onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var pose by remember { mutableStateOf("Front Pose") }
    var note by remember { mutableStateOf("Morning check-in · Sample placeholder") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = KinetixColors.Surface,
        title = { Text("Add Private Check-In", color = KinetixColors.TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Demo mode stores a placeholder entry locally as private by default.", style = MaterialTheme.typography.bodySmall, color = KinetixColors.TextMuted)
                KinetixTextField(pose, { pose = it }, "Pose label", "Front Pose")
                KinetixTextField(note, { note = it }, "Private note", "Lighting, mood...")
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(pose.ifBlank { "Front Pose" }, note) }) {
                Text("Add Private", color = KinetixColors.Success)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = KinetixColors.TextMuted) }
        },
    )
}
