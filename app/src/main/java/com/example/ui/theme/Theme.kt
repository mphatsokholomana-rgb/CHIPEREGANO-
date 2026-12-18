package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val ChipereganoColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = NavyDark,
    primaryContainer = TealPrimary,
    onPrimaryContainer = MintText,
    secondary = TealBright,
    onSecondary = PureWhite,
    secondaryContainer = NavyCard,
    onSecondaryContainer = PureWhite,
    tertiary = GoldSoft,
    onTertiary = NavyDark,
    background = NavyBackground,
    onBackground = PureWhite,
    surface = NavyCard,
    onSurface = PureWhite,
    surfaceVariant = NavyDark,
    onSurfaceVariant = MutedIceBlue,
    outline = GoldSoft,
    outlineVariant = GoldBorder,
    error = DangerRed,
    onError = PureWhite,
)

@Composable
fun ChipereganoTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = ChipereganoColorScheme,
        typography = ChipereganoTypography,
        content = content,
    )
}
