package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Neon Majlis Luxury Dark Palette
val ObsidianBg = Color(0xFF0D0914)
val MidnightSurface = Color(0xFF171124)
val ElevatedPlum = Color(0xFF221936)
val CardGlass = Color(0xCC1E1630)
val DividerPlum = Color(0xFF31254B)

val CoralPrimary = Color(0xFFFF3B7F)
val CoralGlow = Color(0xFFFF6E9E)
val SunsetAccent = Color(0xFFFF7A45)
val AmethystSecondary = Color(0xFF9D4EDD)
val DeepViolet = Color(0xFF5B21B6)
val GoldCoin = Color(0xFFFFB800)
val GoldSoft = Color(0xFFFFE082)
val CyanPk = Color(0xFF00D4FF)
val LiveCrimson = Color(0xFFFF2E54)
val MintOnline = Color(0xFF22E58B)

val TextPrimary = Color(0xFFFAF7FF)
val TextSecondary = Color(0xFFB9AECB)
val TextMuted = Color(0xFF7D7194)

val BrandGradient = Brush.linearGradient(
    colors = listOf(CoralPrimary, SunsetAccent)
)

val PurplePinkGradient = Brush.linearGradient(
    colors = listOf(AmethystSecondary, CoralPrimary)
)

val GoldGradient = Brush.linearGradient(
    colors = listOf(Color(0xFFFF9F1C), GoldCoin, GoldSoft)
)

val RoomThemeGradients = listOf(
    listOf(Color(0xFF3D0C3A), Color(0xFF120A1E)),
    listOf(Color(0xFF1E1B4B), Color(0xFF0E0B1A)),
    listOf(Color(0xFF4C1D42), Color(0xFF1A0E24)),
    listOf(Color(0xFF0F2D46), Color(0xFF0B1120)),
    listOf(Color(0xFF3F1D2E), Color(0xFF140D1B)),
    listOf(Color(0xFF2D1B4E), Color(0xFF0D0916))
)
