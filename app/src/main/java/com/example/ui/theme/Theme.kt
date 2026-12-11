package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
  primary = NavyPrimary,
  onPrimary = Color.White,
  primaryContainer = NavyContainer,
  onPrimaryContainer = OnNavyContainer,
  secondary = OrangeAccent,
  onSecondary = Color.White,
  secondaryContainer = OrangeContainer,
  onSecondaryContainer = OnOrangeContainer,
  tertiary = EmeraldSuccess,
  onTertiary = Color.White,
  tertiaryContainer = EmeraldContainer,
  onTertiaryContainer = OnEmeraldContainer,
  background = LightBackground,
  onBackground = LightOnSurface,
  surface = LightSurface,
  onSurface = LightOnSurface,
  surfaceVariant = LightSurfaceVariant,
  onSurfaceVariant = LightOnSurfaceVariant,
  outline = LightOutline,
  error = RoseDanger,
  onError = Color.White,
  errorContainer = RoseContainer,
  onErrorContainer = OnRoseContainer,
)

private val DarkColorScheme = darkColorScheme(
  primary = DarkNavyPrimary,
  onPrimary = Color(0xFF061A33),
  primaryContainer = NavySecondary,
  onPrimaryContainer = Color(0xFFE2EEFF),
  secondary = DarkOrangeAccent,
  onSecondary = Color(0xFF3A1200),
  secondaryContainer = Color(0xFF5A2506),
  onSecondaryContainer = OrangeContainer,
  tertiary = Color(0xFF2DD4BF),
  onTertiary = Color(0xFF022C22),
  tertiaryContainer = Color(0xFF0F4C45),
  onTertiaryContainer = EmeraldContainer,
  background = DarkBackground,
  onBackground = DarkOnSurface,
  surface = DarkSurface,
  onSurface = DarkOnSurface,
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = DarkOnSurfaceVariant,
  outline = DarkOutline,
  error = Color(0xFFFCA5A5),
  onError = Color(0xFF450A0A),
  errorContainer = Color(0xFF7F1D1D),
  onErrorContainer = RoseContainer,
)

val AppShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun KreditMotorTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    shapes = AppShapes,
    content = content,
  )
}
