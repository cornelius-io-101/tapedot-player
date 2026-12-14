package com.example.tapedot.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.tapedot.R

val Ndot82 = FontFamily(
    Font(R.font.ndot_82, FontWeight.Normal)
)

val TapedotTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = Ndot82,
        fontWeight = FontWeight.Normal,
        fontSize = 30.sp,
        letterSpacing = 1.5.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = Ndot82,
        fontWeight = FontWeight.Normal,
        fontSize = 24.sp,
        letterSpacing = 1.2.sp
    ),
    titleLarge = TextStyle(
        fontFamily = Ndot82,
        fontWeight = FontWeight.Normal,
        fontSize = 20.sp,
        letterSpacing = 1.sp
    ),
    titleMedium = TextStyle(
        fontFamily = Ndot82,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        letterSpacing = 0.8.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 13.sp
    ),
    labelMedium = TextStyle(
        fontFamily = Ndot82,
        fontSize = 12.sp,
        letterSpacing = 0.8.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 11.sp
    )
)
