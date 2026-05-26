package com.majs.wisespend.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val WiseSpendColorScheme = darkColorScheme(
    background = NavyBackground,
    surface = NavyBackground, // The base layer behind the glass
    primary = AmberAccent,
    onPrimary = NavyBackground, // Text on top of Amber buttons
    onBackground = TextWhite,
    onSurface = TextGray,
    error = ExpenseRed
)

@Composable
fun WiseSpendTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = WiseSpendColorScheme,
        // We can add custom Typography here later if you want a specific font
        content = content
    )
}