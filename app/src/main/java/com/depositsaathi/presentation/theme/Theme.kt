package com.depositsaathi.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary         = SaffronOrange,
    onPrimary       = OnPrimary,
    secondary       = DeepTeal,
    background      = LightCream,
    error           = ErrorRed,
)

@Composable
fun DepositSaathiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography  = DepositSaathiTypography,
        content     = content,
    )
}
