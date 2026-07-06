package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

enum class ThemeMode {
    LIGHT,
    DARK,
    NEON
}

private val LightThemeColorScheme = lightColorScheme(
    primary = LightPrimary,
    secondary = LightSecondary,
    tertiary = Pink40,
    background = LightBg,
    surface = LightSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F)
)

private val DarkThemeColorScheme = darkColorScheme(
    primary = DarkPrimary,
    secondary = DarkSecondary,
    tertiary = Pink80,
    background = DarkBg,
    surface = DarkSurface,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onBackground = Color(0xFFE3E2E6),
    onSurface = Color(0xFFE3E2E6)
)

private val NeonThemeColorScheme = darkColorScheme(
    primary = NeonCyan,
    secondary = NeonPink,
    tertiary = NeonPurple,
    background = NeonBlack,
    surface = NeonObsidian,
    onPrimary = Color.Black,
    onSecondary = Color.White,
    onBackground = NeonGlowText,
    onSurface = Color.White
)

@Composable
fun MyApplicationTheme(
  themeMode: ThemeMode = ThemeMode.NEON,
  content: @Composable () -> Unit,
) {
  val colorScheme = when (themeMode) {
      ThemeMode.LIGHT -> LightThemeColorScheme
      ThemeMode.DARK -> DarkThemeColorScheme
      ThemeMode.NEON -> NeonThemeColorScheme
  }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
