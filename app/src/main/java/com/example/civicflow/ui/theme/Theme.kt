package com.example.civicflow.ui.theme

import android.app.Activity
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

private val ColorScheme = lightColorScheme(
    primary = NavyP,
    onPrimary = Color.White,
    primaryContainer = BlueLight,
    onPrimaryContainer = NavyD,
    secondary = BlueMedium,
    onSecondary = Color.White,
    background = BlueSurface,
    onBackground = TextPrimary,
    surface = CardBg,
    onSurface = TextPrimary,
    outline = BorderColor,
    error = CriticalRed,
    onError = Color.White
)

@Composable
fun SutraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ColorScheme,
        typography = Typography,
        content = content
    )
}