package com.manikandan.applock.ui.theme

import androidx.compose.ui.graphics.Color

// Dark Scheme Colors (Default)
val DarkBackground = Color(0xFF0B1120)
val DarkSurface = Color(0xFF111827)
val DarkSurfaceVariant = Color(0xFF1E293B)
val DarkPrimary = Color(0xFF14B8A6) // Teal Accent
val DarkOnPrimary = Color(0xFF042F2E)
val DarkSecondary = Color(0xFF38BDF8)
val DarkOnBackground = Color(0xFFF8FAFC)
val DarkOnSurface = Color(0xFFF8FAFC)
val DarkOnSurfaceVariant = Color(0xFF94A3B8)
val DarkOutline = Color(0xFF334155)
val DarkError = Color(0xFFF43F5E)

// Light Scheme Colors
val LightBackground = Color(0xFFF8FAFC)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFF1F5F9)
val LightPrimary = Color(0xFF0F766E)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightOnBackground = Color(0xFF0F172A)
val LightOnSurface = Color(0xFF0F172A)
val LightOnSurfaceVariant = Color(0xFF475569)
val LightOutline = Color(0xFFCBD5E1)
val LightError = Color(0xFFE11D48)

// Semantic Status Helpers
val ActiveGreen = Color(0xFF10B981)
val WarningAmber = Color(0xFFF59E0B)
val LockedTint = Color(0xFF14B8A6)
val UnlockedTint = Color(0xFF64748B)

data class AppSemanticColors(
    val activeGreen: Color = ActiveGreen,
    val warningAmber: Color = WarningAmber,
    val lockedTint: Color = LockedTint,
    val unlockedTint: Color = UnlockedTint
)
