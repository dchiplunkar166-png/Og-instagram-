package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val GrandHotelFontFamily = FontFamily(
    Font(R.font.grand_hotel, FontWeight.Normal)
)

val PlusJakartaFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

fun ogTypography(textScale: Float = 1f): Typography = Typography(
    displaySmall = TextStyle(
        fontFamily = GrandHotelFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = (34 * textScale).sp,
        lineHeight = (40 * textScale).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = (22 * textScale).sp,
        lineHeight = (28 * textScale).sp
    ),
    titleLarge = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = (18 * textScale).sp,
        lineHeight = (24 * textScale).sp
    ),
    titleMedium = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = (15 * textScale).sp,
        lineHeight = (20 * textScale).sp
    ),
    bodyLarge = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = (14 * textScale).sp,
        lineHeight = (20 * textScale).sp
    ),
    bodyMedium = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = (13 * textScale).sp,
        lineHeight = (18 * textScale).sp
    ),
    labelLarge = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = (13 * textScale).sp,
        lineHeight = (18 * textScale).sp
    ),
    labelSmall = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = (11 * textScale).sp,
        lineHeight = (14 * textScale).sp
    )
)
