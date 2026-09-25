package com.example.phive.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Equifidy Brand Colors (from official Logo gradient)
val EquifidyPurple = Color(0xFF7C3AED)
val EquifidyPurpleLight = Color(0xFF8B5CF6)
val EquifidyPurpleContainer = Color(0xFFF3E8FF)

val EquifidyOrange = Color(0xFFFB923C)
val EquifidyOrangeDark = Color(0xFFF97316)
val EquifidyOrangeContainer = Color(0xFFFFEDD5)

val EquifidyPink = Color(0xFFF43F5E)
val EquifidyPinkLight = Color(0xFFFDA4AF)
val EquifidyPinkContainer = Color(0xFFFFE4E6)

val EquifidyDark = Color(0xFF0B0F19)
val EquifidyDarkSurface = Color(0xFF131B2E)
val EquifidyDarkCard = Color(0xFF1A2338)

// Brand styling palette aligned with Equifidy identity
val DarkBlue = Color(0xFF7C3AED)
val RedGlow = Color(0xFFF43F5E)
val SoftBlue = Color(0xFFF3E8FF)

val LightBackground = Color(0xFFF8FAFC)
val SurfaceCard = Color(0xFFFFFFFF)
val TextPrimary = Color(0xFF0F172A)
val TextSecondary = Color(0xFF64748B)
val TextMuted = Color(0xFF94A3B8)
val BorderLight = Color(0xFFE2E8F0)

val GreenSuccess = Color(0xFF10B981)
val GreenSuccessBg = Color(0xFFD1FAE5)
val GoldLeaderboard = Color(0xFFF59E0B)
val SilverLeaderboard = Color(0xFF94A3B8)
val BronzeLeaderboard = Color(0xFFD97706)

// Equifidy Signature Gradient (Purple -> Orange -> Pink)
val EquifidyGradient = Brush.horizontalGradient(
    colors = listOf(
        Color(0xFF7C3AED),
        Color(0xFFFB923C),
        Color(0xFFF43F5E)
    )
)

val EquifidyGradientVertical = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF7C3AED),
        Color(0xFFFB923C),
        Color(0xFFF43F5E)
    )
)

val AvatarColors = listOf(
    Color(0xFF7C3AED),
    Color(0xFFF97316),
    Color(0xFFF43F5E),
    Color(0xFF0284C7),
    Color(0xFF10B981),
    Color(0xFF8B5CF6)
)
