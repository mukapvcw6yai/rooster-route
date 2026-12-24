package com.merhafo7.sezkot.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val RoosterColorScheme = lightColorScheme(
    primary = Sage,
    onPrimary = TextOnAccent,
    primaryContainer = SageDeep,
    onPrimaryContainer = TextOnAccent,
    secondary = Terracotta,
    onSecondary = TextOnAccent,
    secondaryContainer = TerracottaDeep,
    onSecondaryContainer = TextOnAccent,
    tertiary = WoodMud,
    onTertiary = TextOnAccent,
    background = CreamBase,
    onBackground = TextPrimary,
    surface = SurfaceCream,
    onSurface = TextPrimary,
    surfaceVariant = TraySand,
    onSurfaceVariant = TextSecondary,
    outline = BorderSoft,
    outlineVariant = FieldLine,
    error = DangerRed,
    onError = TextOnAccent
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RoosterColorScheme,
        typography = AppTypography,
        content = content
    )
}
