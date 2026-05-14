package com.example.project.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val MedicalColorScheme = lightColorScheme(
    primary = MedPrimary,
    onPrimary = Color.White,
    background = MedBackground,
    surface = MedCardBG,
    onBackground = MedTextMain,
    onSurface = MedTextMain,
    secondaryContainer = MedSecondary,
    onSecondaryContainer = MedPrimary
)

@Composable
fun ProjectTheme(
    darkTheme: Boolean = false, // Light theme by default as per the new design
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MedicalColorScheme,
        typography = Typography,
        content = content
    )
}
