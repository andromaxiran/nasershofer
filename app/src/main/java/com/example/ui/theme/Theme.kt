package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val NaserLightColorScheme = lightColorScheme(
    primary = BenzAmberDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE5B4),
    onPrimaryContainer = Color(0xFF422006),
    secondary = PersianTurquoise,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCDEEEB),
    onSecondaryContainer = Color(0xFF06373A),
    tertiary = ZagrosTerracotta,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    error = DangerRed,
    onError = Color.White,
    outline = Color(0xFFD5B88E)
)

private val NaserDarkColorScheme = darkColorScheme(
    primary = BenzAmber,
    onPrimary = LapisNavy,
    primaryContainer = Color(0xFF6B3E00),
    onPrimaryContainer = Color(0xFFFFE3B3),
    secondary = PersianTurquoiseLight,
    onSecondary = Color(0xFF032122),
    secondaryContainer = PersianTealDark,
    onSecondaryContainer = Color(0xFFBAF0EC),
    tertiary = Color(0xFFE9856E),
    onTertiary = Color(0xFF3E1006),
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    outline = Color(0xFF385A75)
)

val NaserShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NaserShoferTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) NaserDarkColorScheme else NaserLightColorScheme
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = NaserShapes,
            content = content
        )
    }
}
