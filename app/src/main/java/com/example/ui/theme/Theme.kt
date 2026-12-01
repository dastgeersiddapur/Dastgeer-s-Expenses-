package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val ObsidianDarkColorScheme = darkColorScheme(
    primary = EmeraldSalary,
    onPrimary = ObsidianBackground,
    primaryContainer = EmeraldSalaryContainer,
    onPrimaryContainer = EmeraldSalary,
    secondary = ElectricSky,
    onSecondary = ObsidianBackground,
    secondaryContainer = ElevatedCardSurface,
    onSecondaryContainer = ElectricSky,
    tertiary = IndigoInvestment,
    onTertiary = ObsidianBackground,
    tertiaryContainer = IndigoInvestmentContainer,
    onTertiaryContainer = IndigoInvestment,
    error = CoralExpense,
    onError = ObsidianBackground,
    errorContainer = CoralExpenseContainer,
    onErrorContainer = CoralExpense,
    background = ObsidianBackground,
    onBackground = TextPrimary,
    surface = MidnightSurface,
    onSurface = TextPrimary,
    surfaceVariant = ElevatedCardSurface,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBackground,
    surfaceContainerLow = MidnightSurface,
    surfaceContainer = ElevatedCardSurface,
    surfaceContainerHigh = HighSurface,
    surfaceContainerHighest = HighSurface,
    outline = SubtleOutline,
    outlineVariant = SubtleOutline.copy(alpha = 0.6f)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun DastgeersExpensesTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = false
                insetsController.isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = ObsidianDarkColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
