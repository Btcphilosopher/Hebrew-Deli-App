package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.graphics.Color

private val DarkColorScheme =
  darkColorScheme(
    primary = AntiqueGold,
    secondary = OliveGreenLight,
    tertiary = JerusalemStone,
    background = ClassicNavyDark,
    surface = ClassicNavy,
    onPrimary = ClassicNavyDark,
    onSecondary = Color.White,
    onBackground = CreamWhite,
    onSurface = SoftCream
  )

private val LightColorScheme =
  lightColorScheme(
    primary = ClassicNavy,
    secondary = OliveGreen,
    tertiary = AntiqueGold,
    background = CreamWhite,
    surface = SoftCream,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = ClassicNavy,
    onBackground = ClassicNavy,
    onSurface = ClassicNavy
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is disabled to preserve premium brand colors
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
