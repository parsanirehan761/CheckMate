package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class TaskoraExtendedColors(
    val gridLine: Color,
    val sketchBorder: Color,
    val paperSurface: Color,
    val secondarySurface: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val accentBlue: Color,
    val accentBlueSoft: Color,
    val accentOrange: Color,
    val accentOrangeSoft: Color,
    val accentGreen: Color,
    val accentGreenSoft: Color,
    val accentRed: Color,
    val accentRedSoft: Color,
    val isDark: Boolean
)

val LightTaskoraColors = TaskoraExtendedColors(
    gridLine = GridLineLight,
    sketchBorder = SketchBorderLight,
    paperSurface = PaperSurfaceLight,
    secondarySurface = SecondarySurfaceLight,
    inkPrimary = InkPrimaryLight,
    inkSecondary = InkSecondaryLight,
    accentBlue = AccentBlue,
    accentBlueSoft = AccentBlueSoft,
    accentOrange = AccentOrange,
    accentOrangeSoft = AccentOrangeSoft,
    accentGreen = AccentGreen,
    accentGreenSoft = AccentGreenSoft,
    accentRed = AccentRed,
    accentRedSoft = AccentRedSoft,
    isDark = false
)

val DarkTaskoraColors = TaskoraExtendedColors(
    gridLine = GridLineDark,
    sketchBorder = SketchBorderDark,
    paperSurface = PaperSurfaceDark,
    secondarySurface = SecondarySurfaceDark,
    inkPrimary = InkPrimaryDark,
    inkSecondary = InkSecondaryDark,
    accentBlue = Color(0xFF7CA0C7),
    accentBlueSoft = AccentBlueDarkSoft,
    accentOrange = Color(0xFFE5A46C),
    accentOrangeSoft = AccentOrangeDarkSoft,
    accentGreen = Color(0xFF96B89A),
    accentGreenSoft = AccentGreenDarkSoft,
    accentRed = Color(0xFFDE8B84),
    accentRedSoft = AccentRedDarkSoft,
    isDark = true
)

val LocalTaskoraColors = staticCompositionLocalOf { LightTaskoraColors }

private val TaskoraLightColorScheme = lightColorScheme(
    primary = AccentBlue,
    onPrimary = PaperSurfaceLight,
    primaryContainer = AccentBlueSoft,
    onPrimaryContainer = Color(0xFF1B3049),
    secondary = AccentOrange,
    onSecondary = PaperSurfaceLight,
    secondaryContainer = AccentOrangeSoft,
    onSecondaryContainer = Color(0xFF4F2C0D),
    tertiary = AccentGreen,
    onTertiary = PaperSurfaceLight,
    tertiaryContainer = AccentGreenSoft,
    onTertiaryContainer = Color(0xFF1F3822),
    error = AccentRed,
    onError = PaperSurfaceLight,
    errorContainer = AccentRedSoft,
    onErrorContainer = Color(0xFF531A15),
    background = PaperBgLight,
    onBackground = InkPrimaryLight,
    surface = PaperSurfaceLight,
    onSurface = InkPrimaryLight,
    surfaceVariant = SecondarySurfaceLight,
    onSurfaceVariant = InkSecondaryLight,
    outline = SketchBorderLight,
    outlineVariant = GridLineLight
)

private val TaskoraDarkColorScheme = darkColorScheme(
    primary = Color(0xFF7CA0C7),
    onPrimary = Color(0xFF132233),
    primaryContainer = AccentBlueDarkSoft,
    onPrimaryContainer = Color(0xFFD6E4F3),
    secondary = Color(0xFFE5A46C),
    onSecondary = Color(0xFF331C08),
    secondaryContainer = AccentOrangeDarkSoft,
    onSecondaryContainer = Color(0xFFF6DDC4),
    tertiary = Color(0xFF96B89A),
    onTertiary = Color(0xFF132415),
    tertiaryContainer = AccentGreenDarkSoft,
    onTertiaryContainer = Color(0xFFD6E8D8),
    error = Color(0xFFDE8B84),
    onError = Color(0xFF381411),
    errorContainer = AccentRedDarkSoft,
    onErrorContainer = Color(0xFFF6DCD9),
    background = PaperBgDark,
    onBackground = InkPrimaryDark,
    surface = PaperSurfaceDark,
    onSurface = InkPrimaryDark,
    surfaceVariant = SecondarySurfaceDark,
    onSurfaceVariant = InkSecondaryDark,
    outline = SketchBorderDark,
    outlineVariant = GridLineDark
)

val TaskoraShapes = Shapes(
    extraSmall = RoundedCornerShape(3.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(16.dp)
)

object TaskoraTheme {
    val colors: TaskoraExtendedColors
        @Composable get() = LocalTaskoraColors.current
}

@Composable
fun TaskoraAppTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) TaskoraDarkColorScheme else TaskoraLightColorScheme
    val extendedColors = if (darkTheme) DarkTaskoraColors else LightTaskoraColors

    CompositionLocalProvider(LocalTaskoraColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = TaskoraTypography,
            shapes = TaskoraShapes,
            content = content
        )
    }
}
