package com.majs.wisespend.ui.theme

import androidx.compose.ui.graphics.Color

// Your Custom Core Palette
val NavyBackground = Color(0xFF14213D)
val AmberAccent = Color(0xFFFCA311)
val TextWhite = Color(0xFFFFFFFF)
val TextGray = Color(0xFFE5E5E5)

// Functional Colors (Income/Expense/Debts)
val ExpenseRed = Color(0xFFEF5350)
val IncomeGreen = Color(0xFF66BB6A)

// The "Glassy" Effect Colors
// We use pure white, but drop the opacity (alpha) super low.
val GlassSurface = Color(0xFFFFFFFF).copy(alpha = 0.05f)
val GlassBorder = Color(0xFFFFFFFF).copy(alpha = 0.1f)