package com.example.myapplication.core.designsystem

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.myapplication.R

@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    height: Dp = 100.dp,
) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translate by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmer_x",
    )

    val brush = Brush.linearGradient(
        colors = listOf(
            KinetixColors.Surface,
            KinetixColors.CardElevated,
            KinetixColors.Surface,
        ),
        start = Offset(translate, 0f),
        end = Offset(translate + 260f, 160f),
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(KinetixShapes.Card)
            .background(brush),
    )
}

@Composable
fun ScreenLoadingSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = KinetixSpacing.ScreenHorizontal, vertical = KinetixSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(KinetixSpacing.lg),
    ) {
        ShimmerBox(height = 36.dp, modifier = Modifier.fillMaxWidth(0.45f))
        ShimmerBox(height = 200.dp)
        ShimmerBox(height = 140.dp)
        ShimmerBox(height = 110.dp)
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    accentColor: Color = KinetixColors.TextSecondary,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    KinetixCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = KinetixColors.Surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = KinetixSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                color = KinetixColors.TextPrimary,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = KinetixColors.TextMuted,
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(16.dp))
                KinetixPrimaryButton(
                    text = actionLabel,
                    onClick = onAction,
                )
            }
        }
    }
}

@Composable
fun ErrorStateCard(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    KinetixCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = KinetixColors.Surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = KinetixSpacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = KinetixColors.Error,
                modifier = Modifier.size(34.dp),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.state_error_title),
                style = MaterialTheme.typography.titleLarge,
                color = KinetixColors.TextPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = KinetixColors.TextMuted,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(18.dp))
            KinetixPrimaryButton(
                text = stringResource(R.string.action_retry),
                leadingIcon = Icons.Rounded.Refresh,
                onClick = onRetry,
            )
        }
    }
}

@Composable
fun OfflineBanner(
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(KinetixShapes.Button)
            .background(KinetixColors.Surface)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.CloudOff,
            contentDescription = null,
            tint = KinetixColors.Warning,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = stringResource(R.string.offline_banner_message),
            style = MaterialTheme.typography.bodySmall,
            color = KinetixColors.TextSecondary,
            modifier = Modifier.weight(1f),
        )
        if (onRetry != null) {
            Text(
                text = stringResource(R.string.action_retry),
                style = MaterialTheme.typography.labelLarge,
                color = KinetixColors.BlueText,
            )
        }
    }
}

/**
 * Calm footnote-style guidance disclaimer — no heavy colored alert box cluttering the screen.
 */
@Composable
fun NonMedicalDisclaimerBanner(
    modifier: Modifier = Modifier,
) {
    Text(
        text = stringResource(R.string.diet_disclaimer),
        style = MaterialTheme.typography.bodySmall,
        color = KinetixColors.TextMuted,
        modifier = modifier.fillMaxWidth(),
    )
}
