package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val RoutineeLightColorScheme = lightColorScheme(
    primary = RoutineeTeal,
    onPrimary = Color.White,
    primaryContainer = RoutineeTealSoft,
    onPrimaryContainer = RoutineeTealDark,
    secondary = BudgetPurpleStart,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDE9FE),
    onSecondaryContainer = Color(0xFF4C1D95),
    tertiary = RoutineeAmber,
    onTertiary = Color.White,
    tertiaryContainer = RoutineeAmberSoft,
    onTertiaryContainer = Color(0xFF78350F),
    background = RoutineeCanvas,
    onBackground = RoutineeInkPrimary,
    surface = RoutineeCardWhite,
    onSurface = RoutineeInkPrimary,
    surfaceVariant = Color(0xFFEEF2F0),
    onSurfaceVariant = RoutineeInkSecondary,
    outline = RoutineeCardBorder,
    outlineVariant = RoutineeDivider,
    error = RoutineeRed,
    onError = Color.White,
    errorContainer = RoutineeRedSoft,
    onErrorContainer = Color(0xFF991B1B)
)

val RoutineeShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun RoutineeTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RoutineeLightColorScheme,
        typography = RoutineeTypography,
        shapes = RoutineeShapes,
        content = content
    )
}
