package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DealBazarLightColors = lightColorScheme(
  primary = EmeraldPrimary,
  onPrimary = EmeraldOnPrimary,
  primaryContainer = EmeraldContainer,
  onPrimaryContainer = EmeraldOnContainer,
  secondary = SaffronSecondary,
  onSecondary = SaffronOnSecondary,
  secondaryContainer = SaffronContainer,
  onSecondaryContainer = SaffronOnContainer,
  tertiary = SlateTealTertiary,
  onTertiary = SlateTealOnTertiary,
  tertiaryContainer = SlateTealContainer,
  onTertiaryContainer = SlateTealOnContainer,
  background = IvoryBackground,
  onBackground = CharcoalOnBackground,
  surface = WarmSurface,
  onSurface = CharcoalOnBackground,
  surfaceVariant = WarmSurfaceVariant,
  onSurfaceVariant = MutedOnSurfaceVariant,
  outline = SandOutline,
  outlineVariant = SandOutlineVariant,
  error = ErrorCrimson,
  onError = EmeraldOnPrimary,
  errorContainer = ErrorContainerLight,
  onErrorContainer = OnErrorContainerLight,
)

private val DealBazarDarkColors = darkColorScheme(
  primary = EmeraldPrimaryDark,
  onPrimary = EmeraldOnPrimaryDark,
  primaryContainer = EmeraldContainerDark,
  onPrimaryContainer = EmeraldOnContainerDark,
  secondary = SaffronSecondaryDark,
  onSecondary = SaffronOnSecondaryDark,
  secondaryContainer = SaffronContainerDark,
  onSecondaryContainer = SaffronOnContainerDark,
  tertiary = SlateTealTertiaryDark,
  onTertiary = SlateTealOnTertiaryDark,
  tertiaryContainer = SlateTealContainerDark,
  onTertiaryContainer = SlateTealOnContainerDark,
  background = PineBackgroundDark,
  onBackground = IvoryOnBackgroundDark,
  surface = PineSurfaceDark,
  onSurface = IvoryOnBackgroundDark,
  surfaceVariant = PineSurfaceVariantDark,
  onSurfaceVariant = MutedOnSurfaceVariantDark,
  outline = PineOutlineDark,
  outlineVariant = PineOutlineVariantDark,
  error = ErrorCrimsonDark,
  onError = EmeraldOnPrimaryDark,
  errorContainer = ErrorContainerDark,
  onErrorContainer = OnErrorContainerDark,
)

val DealBazarShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun DealBazarTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DealBazarDarkColors else DealBazarLightColors

  MaterialTheme(
    colorScheme = colorScheme,
    typography = DealBazarTypography,
    shapes = DealBazarShapes,
    content = content,
  )
}
