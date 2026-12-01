package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Instagram-inspired pure dark & clean light palette with electric purple-violet-blue accents
val PureBlack = Color(0xFF000000)
val SurfaceDark = Color(0xFF121212)
val CardDark = Color(0xFF1C1C1E)
val BorderDark = Color(0xFF262626)

val PureWhite = Color(0xFFFFFFFF)
val SurfaceLight = Color(0xFFFAFAFA)
val CardLight = Color(0xFFF2F2F7)
val BorderLight = Color(0xFFDBDBDB)

val TextPrimaryDark = Color(0xFFFFFFFF)
val TextSecondaryDark = Color(0xFFA8A8A8)

val TextPrimaryLight = Color(0xFF121212)
val TextSecondaryLight = Color(0xFF737373)

// Brand & Social Accents
val IgBlue = Color(0xFF0095F6)
val ElectricPurple = Color(0xFF8A3FFC)
val ElectricViolet = Color(0xFFA855F7)
val ElectricBlue = Color(0xFF3B82F6)
val IgMagenta = Color(0xFFE1306C)
val IgAmber = Color(0xFFFCAF45)
val LikeRed = Color(0xFFFF3040)
val CloseFriendsGreen = Color(0xFF1ED760)
val WarningAmber = Color(0xFFF59E0B)

val OgStoryGradient = listOf(
    IgAmber,
    IgMagenta,
    ElectricPurple,
    ElectricBlue
)

val OgPurpleBlueGradient = listOf(
    ElectricPurple,
    ElectricViolet,
    ElectricBlue
)

fun ogBrandBrush(): Brush = Brush.linearGradient(colors = OgStoryGradient)
fun ogPurpleBlueBrush(): Brush = Brush.linearGradient(colors = OgPurpleBlueGradient)
fun closeFriendsBrush(): Brush = Brush.linearGradient(listOf(CloseFriendsGreen, Color(0xFF10B981)))
