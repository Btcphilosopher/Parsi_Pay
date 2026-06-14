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

private val DarkColorScheme =
  darkColorScheme(
    primary = LightBlueDark,
    secondary = DeepBlueDark,
    tertiary = TetherGreen,
    background = DarkBackground,
    surface = DarkSurface,
    onPrimary = SoftWhite,
    onSecondary = SoftWhite,
    onBackground = SoftWhite,
    onSurface = SoftWhite
  )

private val LightColorScheme =
  lightColorScheme(
    primary = DeepBlue,
    secondary = LightBlue,
    tertiary = TetherGreen,
    background = LightGrayBg,
    surface = SoftWhite,
    onPrimary = SoftWhite,
    onSecondary = SoftWhite,
    onBackground = androidx.compose.ui.graphics.Color.Black,
  )

@Composable
fun ParsipayTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Disable dynamic colors to keep Parsipay branding consistent
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      darkTheme -> DarkColorScheme
      else -> {
        // Let's create the light color scheme inline to ensure no unresolved 'Color.Black' without import
        lightColorScheme(
          primary = DeepBlue,
          secondary = LightBlue,
          tertiary = TetherGreen,
          background = LightGrayBg,
          surface = SoftWhite,
          onPrimary = SoftWhite,
          onSecondary = SoftWhite,
          onBackground = androidx.compose.ui.graphics.Color(0xFF0F172A),
          onSurface = androidx.compose.ui.graphics.Color(0xFF1E293B)
        )
      }
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
