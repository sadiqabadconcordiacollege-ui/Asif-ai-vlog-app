package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SaathiDarkColorScheme = darkColorScheme(
    primary = SaathiEmerald,
    onPrimary = SaathiOnEmerald,
    primaryContainer = SaathiEmeraldContainer,
    onPrimaryContainer = SaathiEmeraldBright,
    secondary = SaathiBrass,
    onSecondary = SaathiOnBrass,
    secondaryContainer = SaathiBrassContainer,
    onSecondaryContainer = SaathiBrassBright,
    tertiary = SaathiCoral,
    onTertiary = SaathiOnCoral,
    tertiaryContainer = SaathiCoralContainer,
    onTertiaryContainer = SaathiCoral,
    background = SaathiBackground,
    onBackground = SaathiTextPrimary,
    surface = SaathiSurface,
    onSurface = SaathiTextPrimary,
    surfaceVariant = SaathiSurfaceVariant,
    onSurfaceVariant = SaathiTextSecondary,
    surfaceContainerLowest = SaathiBackground,
    surfaceContainerLow = SaathiSurface,
    surfaceContainer = SaathiSurfaceVariant,
    surfaceContainerHigh = SaathiSurfaceHigh,
    surfaceContainerHighest = SaathiSurfaceHighest,
    outline = SaathiOutline,
    outlineVariant = SaathiOutlineSubtle,
    error = SaathiDanger,
    onError = SaathiTextPrimary,
    errorContainer = SaathiDangerContainer,
    onErrorContainer = SaathiDanger,
)

private val SaathiShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun PakistanSaathiTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = SaathiDarkColorScheme,
        typography = SaathiTypography,
        shapes = SaathiShapes,
        content = content,
    )
}
