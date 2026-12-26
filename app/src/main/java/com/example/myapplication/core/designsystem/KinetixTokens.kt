package com.example.myapplication.core.designsystem

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Calm dark design tokens inspired by Apple HIG Dark Mode + Liquid Glass restraint:
 * - One primary interactive accent (PrimaryBlue).
 * - Secondary hues (Purple, Violet, Magenta, Success) reserved strictly for data viz & semantics.
 * - Opaque elevated surfaces separated by space and hairline dividers — never glass or neon borders.
 */
object KinetixColors {
    // Two-tier dark surface hierarchy (Apple base / elevated)
    val Background = Color(0xFF0D0D12)     // Base canvas
    val Surface = Color(0xFF17171F)        // Grouped inset lists & cards
    val Card = Color(0xFF1C1C26)           // Elevated featured card
    val CardElevated = Color(0xFF262632)   // Interactive fill / muted button

    // Single primary interactive accent
    val PrimaryBlue = Color(0xFF4169F5)
    val PrimaryBluePressed = Color(0xFF3356D4)
    val BlueText = Color(0xFF7FA0FF)       // ~6.9:1 on Surface

    // Data visualization & semantic colors only
    val Purple = Color(0xFF8151F5)
    val Violet = Color(0xFFB04CF4)
    val Magenta = Color(0xFFF044A6)
    val MagentaText = Color(0xFFFF88C9)
    val Success = Color(0xFF42D9A0)        // ~10.1:1 on Surface
    val Warning = Color(0xFFF5B841)
    val Error = Color(0xFFFF6B8A)

    // Accessible Dark Mode labels
    val TextPrimary = Color(0xFFF5F5F7)    // ~16.2:1 on Surface
    val TextSecondary = Color(0xFFC8C8D4)  // ~10.7:1 on Surface
    val TextMuted = Color(0xFFA5A5B2)      // ~7.0:1 on Surface (upgraded for AA/AAA legibility)

    // Ultra-subtle hairline separators (Apple 0.5px separator feel)
    val Separator = Color.White.copy(alpha = 0.08f)
    val BorderSubtle = Color.White.copy(alpha = 0.06f)
    val BorderStrong = Color.White.copy(alpha = 0.14f)

    // Functional floating layer only (bottom tab bar & overlays over imagery)
    val GlassSurface = Color(0xFF16161E).copy(alpha = 0.90f)
    val ChipSurface = Color(0xFF0D0D12).copy(alpha = 0.62f)

    val AccentGradient = Brush.linearGradient(
        colors = listOf(PrimaryBlue, Purple, Magenta)
    )

    val PrimaryGradient = Brush.linearGradient(
        colors = listOf(PrimaryBlue, Purple)
    )
}

object KinetixSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val sectionGap = 28.dp
    val ScreenHorizontal = 20.dp
    val BottomNavClearance = 112.dp
    val MinTouchTarget = 48.dp
}

object KinetixShapes {
    val Button = RoundedCornerShape(14.dp)
    val ButtonLarge = RoundedCornerShape(16.dp)
    val Card = RoundedCornerShape(20.dp)
    val CardLarge = RoundedCornerShape(24.dp)
    val Chip = RoundedCornerShape(999.dp)
    val BottomDock = RoundedCornerShape(32.dp)
    val SheetTop = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
}

object KinetixMotion {
    const val FastMs = 160
    const val StandardMs = 260
    const val TransitionMs = 300
    val PressSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow,
    )
}
