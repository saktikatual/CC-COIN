package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CCCoinDarkColorScheme = darkColorScheme(
  primary = NeonCyan,
  onPrimary = DeepBlack,
  primaryContainer = NeonCyanDim,
  onPrimaryContainer = NeonCyan,
  secondary = ElectricPurple,
  onSecondary = TextPrimary,
  secondaryContainer = ElectricPurpleDim,
  onSecondaryContainer = TextPrimary,
  tertiary = CoinGold,
  onTertiary = DeepBlack,
  background = DeepBlack,
  onBackground = TextPrimary,
  surface = DarkNavy,
  onSurface = TextPrimary,
  surfaceVariant = GlassNavy,
  onSurfaceVariant = TextSecondary,
  surfaceContainer = DarkNavy,
  surfaceContainerHigh = GlassNavy,
  surfaceContainerHighest = ElevatedNavy,
  outline = GlassBorder,
  outlineVariant = PurpleBorder,
  error = NeonRed,
  onError = TextPrimary,
)

val CCCoinShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun CCCoinTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = CCCoinDarkColorScheme,
    typography = Typography,
    shapes = CCCoinShapes,
    content = content,
  )
}
