package com.depositsaathi.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Teal,
    onPrimary = Color.White,
    primaryContainer = TealContainer,
    onPrimaryContainer = OnTealContainer,
    secondary = Saffron,
    onSecondary = Color.White,
    secondaryContainer = SaffronContainer,
    onSecondaryContainer = OnSaffronContainer,
    background = Background,
    surface = Background,
    surfaceVariant = CardSurface,
    surfaceContainerHighest = CardSurface,
    error = ErrorRed,
)

@Composable
fun DepositSaathiTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColors, typography = DepositSaathiTypography, content = content)
}
