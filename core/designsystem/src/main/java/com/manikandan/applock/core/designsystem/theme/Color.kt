package com.manikandan.applock.core.designsystem.theme

import androidx.compose.ui.graphics.Color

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
