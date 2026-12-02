package com.nutritrack.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.nutritrack.app.domain.model.ThemeMode

data class NeumorphicPalette(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceSecondary: Color,
    val surfaceElevated: Color,
    val surfaceInset: Color,
    val lightShadow: Color,
    val darkShadow: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val accent: Color,
    val accentSecondary: Color,
    val warmAccent: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
    val borderHighlight: Color
)

private val LightNeumorphicPalette = NeumorphicPalette(
    isDark = false,
    background = Color(0xFFE9EDF2),
    surface = Color(0xFFEDF1F5),
    surfaceSecondary = Color(0xFFE4E9EF),
    surfaceElevated = Color(0xFFF3F6F9),
    surfaceInset = Color(0xFFE0E6EE),
    lightShadow = Color(0xFFFFFFFF),
    darkShadow = Color(0xFFC4CCD7),
    primaryText = Color(0xFF202833),
    secondaryText = Color(0xFF748091),
    accent = Color(0xFF35A98A),
    accentSecondary = Color(0xFF5599D5),
    warmAccent = Color(0xFFE8A85A),
    success = Color(0xFF35A98A),
    warning = Color(0xFFE6A34A),
    error = Color(0xFFD96C72),
    borderHighlight = Color(0x99FFFFFF)
)

private val DarkNeumorphicPalette = NeumorphicPalette(
    isDark = true,
    background = Color(0xFF171B23),
    surface = Color(0xFF1D232D),
    surfaceSecondary = Color(0xFF202733),
    surfaceElevated = Color(0xFF242C38),
    surfaceInset = Color(0xFF12161D),
    lightShadow = Color(0xFF2C3545),
    darkShadow = Color(0xFF0B0E13),
    primaryText = Color(0xFFF1F4F8),
    secondaryText = Color(0xFFA0AAB8),
    accent = Color(0xFF55C9A5),
    accentSecondary = Color(0xFF76AFE8),
    warmAccent = Color(0xFFEAB66F),
    success = Color(0xFF55C9A5),
    warning = Color(0xFFE9AE5C),
    error = Color(0xFFE47B82),
    borderHighlight = Color(0x26FFFFFF)
)

val LocalNeumorphicColors = staticCompositionLocalOf { LightNeumorphicPalette }

private val LightColors = lightColorScheme(
    primary = Color(0xFF35A98A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD5F3EA),
    onPrimaryContainer = Color(0xFF0E3E31),
    secondary = Color(0xFF5599D5),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCEBF8),
    onSecondaryContainer = Color(0xFF133654),
    tertiary = Color(0xFFE8A85A),
    onTertiary = Color(0xFF2E1B00),
    tertiaryContainer = Color(0xFFFAECD8),
    background = Color(0xFFE9EDF2),
    surface = Color(0xFFEDF1F5),
    surfaceVariant = Color(0xFFE4E9EF),
    onBackground = Color(0xFF202833),
    onSurface = Color(0xFF202833),
    onSurfaceVariant = Color(0xFF748091),
    outline = Color(0xFFCBD4E0),
    error = Color(0xFFD96C72)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF55C9A5),
    onPrimary = Color(0xFF082920),
    primaryContainer = Color(0xFF19453B),
    onPrimaryContainer = Color(0xFFCBF5E6),
    secondary = Color(0xFF76AFE8),
    onSecondary = Color(0xFF092540),
    secondaryContainer = Color(0xFF1A344D),
    onSecondaryContainer = Color(0xFFD9ECFC),
    tertiary = Color(0xFFEAB66F),
    onTertiary = Color(0xFF382300),
    tertiaryContainer = Color(0xFF4D3816),
    background = Color(0xFF171B23),
    surface = Color(0xFF1D232D),
    surfaceVariant = Color(0xFF202733),
    onBackground = Color(0xFFF1F4F8),
    onSurface = Color(0xFFF1F4F8),
    onSurfaceVariant = Color(0xFFA0AAB8),
    outline = Color(0xFF333D4D),
    error = Color(0xFFE47B82)
)

object NutriRadii {
    val Small = 16.dp
    val Standard = 22.dp
    val Large = 28.dp
    val Button = 18.dp
}

val NutriShapes = Shapes(
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp)
)

@Composable
fun NutriTrackTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val dark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val palette = if (dark) DarkNeumorphicPalette else LightNeumorphicPalette
    CompositionLocalProvider(LocalNeumorphicColors provides palette) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            shapes = NutriShapes,
            content = content
        )
    }
}
