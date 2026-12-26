package com.mustafaajami.tasaly.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp

val MidnightBg = Color(0xFF0B1020)
val DeepSurface = Color(0xFF141B33)
val CardSurface = Color(0xFF1C2544)
val ElevatedSurface = Color(0xFF253158)

val ElectricCyan = Color(0xFF22D3EE)
val VibrantPurple = Color(0xFF8B5CF6)
val SunsetOrange = Color(0xFFFF7A45)
val EmeraldGreen = Color(0xFF10B981)
val GoldAccent = Color(0xFFFBBF24)
val CoralRed = Color(0xFFEF4444)

private val TasalyDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = Color(0xFF042029),
    secondary = VibrantPurple,
    onSecondary = Color.White,
    tertiary = GoldAccent,
    onTertiary = Color(0xFF241A00),
    background = MidnightBg,
    onBackground = Color(0xFFF8FAFC),
    surface = DeepSurface,
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = CardSurface,
    onSurfaceVariant = Color(0xFFCBD5E1),
    error = CoralRed,
    onError = Color.White,
    outline = Color(0xFF334168)
)

private val TasalyTypography = Typography(
    headlineLarge = TextStyle(
        fontSize = 30.sp,
        fontWeight = FontWeight.ExtraBold,
        lineHeight = 38.sp
    ),
    headlineMedium = TextStyle(
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 32.sp
    ),
    titleLarge = TextStyle(
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontSize = 17.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 24.sp
    ),
    bodyLarge = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 20.sp
    )
)

@Composable
fun TasalyTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = TasalyDarkColorScheme,
            typography = TasalyTypography,
            content = content
        )
    }
}
