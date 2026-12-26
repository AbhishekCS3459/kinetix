package com.example.myapplication.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.R
import com.example.myapplication.core.designsystem.KinetixColors
import com.example.myapplication.core.designsystem.KinetixMotion
import com.example.myapplication.core.designsystem.KinetixShapes

enum class TopLevelDestination(
    val route: Any,
    val labelRes: Int,
    val icon: ImageVector,
) {
    HOME(HomeRoute, R.string.nav_home, Icons.Rounded.Home),
    WORKOUT(WorkoutRoute, R.string.nav_workout, Icons.Rounded.FitnessCenter),
    DIET(DietRoute, R.string.nav_diet, Icons.Rounded.Restaurant),
    PROGRESS(ProgressRoute, R.string.nav_progress, Icons.Rounded.Insights),
    PROFILE(ProfileRoute, R.string.nav_profile, Icons.Rounded.Person),
}

/**
 * Quiet Apple-inspired floating Liquid Glass pill tab bar.
 * Monochrome inactive labels, subtle white capsule on active item, zero heavy glow.
 */
@Composable
fun FloatingBottomBar(
    currentDestination: TopLevelDestination,
    onNavigate: (TopLevelDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 16.dp,
                    shape = KinetixShapes.BottomDock,
                    ambientColor = Color.Black.copy(alpha = 0.5f),
                    spotColor = Color.Black.copy(alpha = 0.5f),
                )
                .clip(KinetixShapes.BottomDock)
                .background(KinetixColors.GlassSurface)
                .border(0.5.dp, KinetixColors.BorderStrong, KinetixShapes.BottomDock)
                .padding(horizontal = 6.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TopLevelDestination.entries.forEach { dest ->
                val isSelected = dest == currentDestination
                val pillColor by animateColorAsState(
                    targetValue = if (isSelected) Color.White.copy(alpha = 0.11f) else Color.Transparent,
                    animationSpec = tween(KinetixMotion.FastMs),
                    label = "nav_pill_${dest.name}",
                )
                val tint by animateColorAsState(
                    targetValue = if (isSelected) KinetixColors.TextPrimary else KinetixColors.TextMuted,
                    animationSpec = tween(KinetixMotion.FastMs),
                    label = "nav_tint_${dest.name}",
                )
                val interactionSource = remember { MutableInteractionSource() }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 50.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(pillColor)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            role = Role.Tab,
                        ) { onNavigate(dest) }
                        .semantics { selected = isSelected }
                        .padding(vertical = 6.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Icon(
                        imageVector = dest.icon,
                        contentDescription = stringResource(dest.labelRes),
                        tint = if (isSelected) KinetixColors.BlueText else tint,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = stringResource(dest.labelRes),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = tint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
