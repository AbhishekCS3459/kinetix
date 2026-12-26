package com.example.myapplication.core.designsystem

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DoubleArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.myapplication.R
import com.example.myapplication.core.model.WorkoutArtKey

@Composable
fun KinetixBrandMark(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(if (compact) 26.dp else 30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(KinetixColors.PrimaryBlue),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.DoubleArrow,
                contentDescription = null,
                tint = KinetixColors.TextPrimary,
                modifier = Modifier.size(if (compact) 15.dp else 17.dp),
            )
        }
        Text(
            text = stringResource(R.string.app_name),
            style = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            color = KinetixColors.TextPrimary,
        )
    }
}

/**
 * Clean opaque elevated surface with zero harsh outlines (Apple content-layer card).
 */
@Composable
fun KinetixCard(
    modifier: Modifier = Modifier,
    containerColor: Color = KinetixColors.Surface,
    borderColor: Color = Color.Transparent,
    contentPadding: PaddingValues = PaddingValues(KinetixSpacing.xl),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && pressed) 0.985f else 1f,
        animationSpec = KinetixMotion.PressSpring,
        label = "card_scale",
    )

    val cardModifier = modifier
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clip(KinetixShapes.Card)
        .background(containerColor)
        .let {
            if (borderColor != Color.Transparent) {
                it.border(0.75.dp, borderColor, KinetixShapes.Card)
            } else it
        }
        .let {
            if (onClick != null) {
                it.clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick,
                )
            } else it
        }
        .padding(contentPadding)

    Column(modifier = cardModifier, content = content)
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = KinetixColors.TextPrimary,
        )
        if (actionLabel != null && onAction != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = KinetixColors.BlueText,
                modifier = Modifier
                    .clip(KinetixShapes.Chip)
                    .clickable(role = Role.Button, onClick = onAction)
                    .padding(start = 10.dp, top = 6.dp, bottom = 6.dp, end = 0.dp),
            )
        }
    }
}

@Composable
fun KinetixPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    containerColor: Color = KinetixColors.PrimaryBlue,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = KinetixMotion.PressSpring,
        label = "btn_scale",
    )

    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = KinetixShapes.Button,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = KinetixColors.TextPrimary,
            disabledContainerColor = KinetixColors.CardElevated,
            disabledContentColor = KinetixColors.TextMuted,
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        modifier = modifier
            .defaultMinSize(minHeight = KinetixSpacing.MinTouchTarget)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun KinetixSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = KinetixShapes.Button,
        border = BorderStroke(0.75.dp, KinetixColors.BorderStrong),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = KinetixColors.Surface,
            contentColor = KinetixColors.TextPrimary,
            disabledContentColor = KinetixColors.TextMuted,
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        modifier = modifier.defaultMinSize(minHeight = KinetixSpacing.MinTouchTarget),
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun GetStartedPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = KinetixMotion.PressSpring,
        label = "get_started_scale",
    )

    Row(
        modifier = modifier
            .defaultMinSize(minWidth = 220.dp, minHeight = 56.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(KinetixShapes.Chip)
            .background(KinetixColors.PrimaryBlue)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(start = 8.dp, end = 24.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(KinetixColors.TextPrimary),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.DoubleArrow,
                contentDescription = null,
                tint = KinetixColors.PrimaryBlue,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.SemiBold,
            color = KinetixColors.TextPrimary,
        )
    }
}

/**
 * Quiet Apple-style segmented control (elevated pill thumb on dark track).
 */
@Composable
fun <T> SegmentedPillTabs(
    items: List<T>,
    selectedItem: T,
    labelProvider: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(KinetixShapes.Chip)
            .background(KinetixColors.Surface)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        items.forEach { item ->
            val isSelected = item == selectedItem
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) KinetixColors.CardElevated else Color.Transparent,
                animationSpec = tween(KinetixMotion.FastMs),
                label = "tab_bg",
            )
            val txtColor by animateColorAsState(
                targetValue = if (isSelected) KinetixColors.TextPrimary else KinetixColors.TextMuted,
                animationSpec = tween(KinetixMotion.FastMs),
                label = "tab_txt",
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 36.dp)
                    .clip(KinetixShapes.Chip)
                    .background(bgColor)
                    .clickable(role = Role.Tab) { onSelect(item) }
                    .semantics { selected = isSelected }
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = labelProvider(item),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    color = txtColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun InfoChip(
    icon: ImageVector,
    text: String,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(KinetixShapes.Chip)
            .background(KinetixColors.CardElevated)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(13.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = KinetixColors.TextPrimary,
            maxLines = 1,
        )
    }
}

@Composable
fun StatusBadge(
    label: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(KinetixShapes.Chip)
            .background(accentColor.copy(alpha = 0.14f))
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(12.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = accentColor,
            maxLines = 1,
        )
    }
}

/**
 * Understated caption used at screen footers rather than loud badges in headers.
 */
@Composable
fun SampleDataFootnote(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.sample_data_footer),
        style = MaterialTheme.typography.bodySmall,
        color = KinetixColors.TextMuted.copy(alpha = 0.72f),
        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        modifier = modifier,
    )
}

/**
 * Clean editorial hero card matching Apple Fitness+: photography takes center stage,
 * crisp title and a single metadata line sit cleanly at the bottom over a smooth dark scrim.
 */
@Composable
fun MediaInfoCard(
    eyebrow: String,
    title: String,
    exerciseCount: Int,
    kcal: Int,
    minutes: Int,
    artKey: WorkoutArtKey,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 200.dp,
    badge: (@Composable () -> Unit)? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = KinetixMotion.PressSpring,
        label = "media_card_scale",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(KinetixShapes.CardLarge)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
    ) {
        AsyncImage(
            model = workoutArtworkRes(artKey),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(workoutTintOverlay(artKey)),
        )

        if (badge != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp),
            ) {
                badge()
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
        ) {
            Text(
                text = eyebrow.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = KinetixColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = KinetixColors.TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.media_meta_line, minutes, kcal, exerciseCount),
                style = MaterialTheme.typography.bodySmall,
                color = KinetixColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

data class RingMetric(
    val label: String,
    val valueText: String,
    val progress: Float,
    val startColor: Color,
    val endColor: Color,
)

@Composable
fun ConcentricProgressRings(
    rings: List<RingMetric>,
    modifier: Modifier = Modifier,
    ringSize: Dp = 116.dp,
    strokeWidth: Dp = 9.dp,
) {
    val animatedFractions = rings.map { ring ->
        val animated by animateFloatAsState(
            targetValue = ring.progress.coerceIn(0f, 1f),
            animationSpec = tween(durationMillis = 600),
            label = "ring_${ring.label}",
        )
        animated
    }

    val summaryDesc = rings.joinToString(", ") { "${it.label} ${it.valueText}" }

    Row(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = summaryDesc
        },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Canvas(modifier = Modifier.size(ringSize)) {
            val strokePx = strokeWidth.toPx()
            val gapPx = 4.dp.toPx()
            rings.forEachIndexed { index, ring ->
                val inset = (strokePx / 2f) + index * (strokePx + gapPx)
                val arcSize = Size(
                    width = size.width - inset * 2f,
                    height = size.height - inset * 2f,
                )
                val topLeft = Offset(inset, inset)
                drawArc(
                    color = Color.White.copy(alpha = 0.08f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
                drawArc(
                    brush = Brush.linearGradient(listOf(ring.startColor, ring.endColor)),
                    startAngle = -90f,
                    sweepAngle = 360f * animatedFractions[index],
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            rings.forEach { ring ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(ring.endColor),
                        )
                        Text(
                            text = ring.label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = KinetixColors.TextSecondary,
                        )
                    }
                    val parts = ring.valueText.split("/", limit = 2)
                    if (parts.size == 2) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = parts[0],
                                style = MetricStyleSmall,
                                color = KinetixColors.TextPrimary,
                            )
                            Text(
                                text = "/${parts[1]}",
                                style = MaterialTheme.typography.labelSmall,
                                color = KinetixColors.TextMuted,
                                modifier = Modifier.padding(bottom = 1.dp),
                            )
                        }
                    } else {
                        Text(
                            text = ring.valueText,
                            style = MetricStyleSmall,
                            color = KinetixColors.TextPrimary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MacroProgressBar(
    label: String,
    logged: Int,
    target: Int,
    unit: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val ratio = if (target > 0) (logged.toFloat() / target.toFloat()).coerceIn(0f, 1f) else 0f
    val animatedRatio by animateFloatAsState(
        targetValue = ratio,
        animationSpec = tween(durationMillis = 480),
        label = "macro_$label",
    )

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = KinetixColors.TextSecondary,
            )
            Text(
                text = "$logged / $target$unit",
                style = MetricStyleSmall,
                color = KinetixColors.TextPrimary,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(KinetixShapes.Chip)
                .background(Color.White.copy(alpha = 0.08f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedRatio)
                    .height(6.dp)
                    .clip(KinetixShapes.Chip)
                    .background(color),
            )
        }
    }
}

/**
 * Calm iOS Settings-style grouped row with monochrome subtle leading icon and 0.5dp inset divider.
 */
@Composable
fun SettingsListRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    iconTint: Color = KinetixColors.TextSecondary,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    showDivider: Boolean = true,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 56.dp)
                .let {
                    if (onClick != null) it.clickable(role = Role.Button, onClick = onClick) else it
                }
                .padding(horizontal = KinetixSpacing.lg, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(21.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = KinetixColors.TextPrimary,
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = KinetixColors.TextMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (trailing != null) {
                trailing()
            } else if (onClick != null) {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = KinetixColors.TextMuted,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        if (showDivider) {
            HorizontalDivider(
                thickness = 0.5.dp,
                color = KinetixColors.Separator,
                modifier = Modifier.padding(start = 52.dp),
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0D0D12)
@Composable
private fun KinetixComponentsPreview() {
    KinetixTheme {
        Surface(color = KinetixColors.Background) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                SegmentedPillTabs(
                    items = listOf("Plan", "Schedule", "History"),
                    selectedItem = "Plan",
                    labelProvider = { it },
                    onSelect = {},
                )
                MediaInfoCard(
                    eyebrow = "Hypertrophy",
                    title = "Upper Body Power",
                    exerciseCount = 4,
                    kcal = 410,
                    minutes = 48,
                    artKey = WorkoutArtKey.STRENGTH,
                    onClick = {},
                )
            }
        }
    }
}
