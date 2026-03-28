package com.offlinepe.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = AppColors.White,
    onPrimary = AppColors.Black,
    secondary = AppColors.Blue,
    background = AppColors.Black,
    surface = AppColors.Surface,
    onBackground = AppColors.White,
    onSurface = AppColors.White,
    error = AppColors.Red,
)

@Composable
fun OfflinePeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
