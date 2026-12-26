package com.example.myapplication.core.designsystem

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.myapplication.R
import com.example.myapplication.core.model.WorkoutArtKey

@DrawableRes
fun workoutArtworkRes(artKey: WorkoutArtKey): Int = when (artKey) {
    WorkoutArtKey.STRENGTH -> R.drawable.img_workout_strength
    WorkoutArtKey.HIIT -> R.drawable.img_trainer_studio
    WorkoutArtKey.LOWER -> R.drawable.img_workout_lower
    WorkoutArtKey.MOBILITY -> R.drawable.img_workout_mobility
}

@DrawableRes
fun trainerArtworkRes(photoKey: String): Int = when (photoKey) {
    "mobility" -> R.drawable.img_workout_mobility
    "lower" -> R.drawable.img_workout_lower
    "hiit" -> R.drawable.img_workout_strength
    else -> R.drawable.img_trainer_studio
}

/**
 * Distinct purple / pink / blue studio lighting sheen per workout type while keeping
 * athletes bright and crisp above the bottom legibility scrim.
 */
fun workoutLightingSheen(artKey: WorkoutArtKey): Brush = when (artKey) {
    WorkoutArtKey.STRENGTH -> Brush.linearGradient(
        colors = listOf(
            KinetixColors.PrimaryBlue.copy(alpha = 0.24f),
            KinetixColors.Purple.copy(alpha = 0.16f),
            Color.Transparent,
        )
    )
    WorkoutArtKey.HIIT -> Brush.linearGradient(
        colors = listOf(
            KinetixColors.Magenta.copy(alpha = 0.28f),
            KinetixColors.Violet.copy(alpha = 0.18f),
            Color.Transparent,
        )
    )
    WorkoutArtKey.LOWER -> Brush.linearGradient(
        colors = listOf(
            KinetixColors.Purple.copy(alpha = 0.26f),
            KinetixColors.PrimaryBlue.copy(alpha = 0.20f),
            Color.Transparent,
        )
    )
    WorkoutArtKey.MOBILITY -> Brush.linearGradient(
        colors = listOf(
            KinetixColors.PrimaryBlue.copy(alpha = 0.20f),
            KinetixColors.Success.copy(alpha = 0.14f),
            Color.Transparent,
        )
    )
}

fun workoutTintOverlay(artKey: WorkoutArtKey): Brush = Brush.verticalGradient(
    colors = listOf(
        Color.Transparent,
        KinetixColors.Background.copy(alpha = 0.12f),
        KinetixColors.Background.copy(alpha = 0.88f),
    )
)

fun onboardingSlideTint(index: Int): Brush = Brush.verticalGradient(
    colors = listOf(
        KinetixColors.Background.copy(alpha = 0.28f),
        Color.Transparent,
        KinetixColors.Background.copy(alpha = 0.55f),
        KinetixColors.Background,
    )
)
