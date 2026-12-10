package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private fun darkSchemeForPreset(presetId: String): ColorScheme = when (presetId) {
    "cyber_matrix" -> darkColorScheme(
        primary = Color(0xFF0284C7),
        onPrimary = Color.White,
        primaryContainer = Color(0xFF0C3B54),
        onPrimaryContainer = Color(0xFFE0F2FE),
        secondary = Color(0xFF94A3B8),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFF102230),
        onSecondaryContainer = Color(0xFFF0F9FF),
        tertiary = Color(0xFF10B981),
        onTertiary = Color.White,
        background = Color(0xFF050A0F),
        onBackground = Color(0xFFF0F9FF),
        surface = Color(0xFF0B141D),
        onSurface = Color(0xFFF0F9FF),
        surfaceVariant = Color(0xFF132230),
        onSurfaceVariant = Color(0xFF8FB3C9),
        outline = Color(0xFF1E364B),
        outlineVariant = Color(0xFF1E364B),
        error = DangerDark,
        onError = Color.White
    )
    "royal_saffron" -> darkColorScheme(
        primary = Color(0xFFEA580C),
        onPrimary = Color.White,
        primaryContainer = Color(0xFF4A2008),
        onPrimaryContainer = Color(0xFFFFEDD5),
        secondary = Color(0xFFD6B59C),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFF281D14),
        onSecondaryContainer = Color(0xFFFFF7ED),
        tertiary = Color(0xFFF59E0B),
        onTertiary = Color.White,
        background = Color(0xFF110C08),
        onBackground = Color(0xFFFFF7ED),
        surface = Color(0xFF1A130D),
        onSurface = Color(0xFFFFF7ED),
        surfaceVariant = Color(0xFF261C14),
        onSurfaceVariant = Color(0xFFD6B59C),
        outline = Color(0xFF3E2D1F),
        outlineVariant = Color(0xFF3E2D1F),
        error = DangerDark,
        onError = Color.White
    )
    "violet_aurora" -> darkColorScheme(
        primary = Color(0xFF7C3AED),
        onPrimary = Color.White,
        primaryContainer = Color(0xFF2E1B5E),
        onPrimaryContainer = Color(0xFFEDE9FE),
        secondary = Color(0xFFA5A3C2),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFF1D1A30),
        onSecondaryContainer = Color(0xFFF5F3FF),
        tertiary = Color(0xFF38BDF8),
        onTertiary = Color.White,
        background = Color(0xFF090812),
        onBackground = Color(0xFFF5F3FF),
        surface = Color(0xFF121022),
        onSurface = Color(0xFFF5F3FF),
        surfaceVariant = Color(0xFF1C1833),
        onSurfaceVariant = Color(0xFFA5A3C2),
        outline = Color(0xFF2F2952),
        outlineVariant = Color(0xFF2F2952),
        error = DangerDark,
        onError = Color.White
    )
    "crimson_pro" -> darkColorScheme(
        primary = Color(0xFFE11D48),
        onPrimary = Color.White,
        primaryContainer = Color(0xFF4C1123),
        onPrimaryContainer = Color(0xFFFFE4E6),
        secondary = Color(0xFFC4A1AC),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFF24181C),
        onSecondaryContainer = Color(0xFFFFF1F2),
        tertiary = Color(0xFFF59E0B),
        onTertiary = Color.White,
        background = Color(0xFF0F0A0C),
        onBackground = Color(0xFFFFF1F2),
        surface = Color(0xFF181014),
        onSurface = Color(0xFFFFF1F2),
        surfaceVariant = Color(0xFF24181E),
        onSurfaceVariant = Color(0xFFC4A1AC),
        outline = Color(0xFF3A252D),
        outlineVariant = Color(0xFF3A252D),
        error = DangerDark,
        onError = Color.White
    )
    "emerald_carbon" -> darkColorScheme(
        primary = Color(0xFF059669),
        onPrimary = Color.White,
        primaryContainer = Color(0xFF093B2C),
        onPrimaryContainer = Color(0xFFD1FAE5),
        secondary = Color(0xFF94B5A7),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFF14241D),
        onSecondaryContainer = Color(0xFFECFDF5),
        tertiary = Color(0xFF38BDF8),
        onTertiary = Color.White,
        background = Color(0xFF070D0A),
        onBackground = Color(0xFFECFDF5),
        surface = Color(0xFF0E1813),
        onSurface = Color(0xFFECFDF5),
        surfaceVariant = Color(0xFF16261E),
        onSurfaceVariant = Color(0xFF94B5A7),
        outline = Color(0xFF233B30),
        outlineVariant = Color(0xFF233B30),
        error = DangerDark,
        onError = Color.White
    )
    else -> darkColorScheme(
        primary = CobaltAccentDark,
        onPrimary = Color.White,
        primaryContainer = Color(0xFF1D355E),
        onPrimaryContainer = Color(0xFFDBEAFE),
        secondary = TextSecondaryDark,
        onSecondary = Color.White,
        secondaryContainer = ObsidianSurfaceElevated,
        onSecondaryContainer = TextPrimaryDark,
        tertiary = EmeraldProDark,
        onTertiary = Color.White,
        background = ObsidianCanvas,
        onBackground = TextPrimaryDark,
        surface = ObsidianSurface,
        onSurface = TextPrimaryDark,
        surfaceVariant = ObsidianSurfaceElevated,
        onSurfaceVariant = TextSecondaryDark,
        outline = ObsidianBorder,
        outlineVariant = ObsidianBorder,
        error = DangerDark,
        onError = Color.White
    )
}

private fun lightSchemeForPreset(presetId: String): ColorScheme = when (presetId) {
    "cyber_matrix" -> lightColorScheme(
        primary = Color(0xFF0284C7),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFE0F2FE),
        onPrimaryContainer = Color(0xFF075985),
        secondary = Color(0xFF475569),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFEFF6FF),
        onSecondaryContainer = Color(0xFF0F172A),
        tertiary = Color(0xFF059669),
        onTertiary = Color.White,
        background = Color(0xFFF4F9FC),
        onBackground = Color(0xFF0C1A24),
        surface = Color.White,
        onSurface = Color(0xFF0C1A24),
        surfaceVariant = Color(0xFFE8F1F8),
        onSurfaceVariant = Color(0xFF476273),
        outline = Color(0xFFCDE0EC),
        outlineVariant = Color(0xFFCDE0EC),
        error = DangerLight,
        onError = Color.White
    )
    "royal_saffron" -> lightColorScheme(
        primary = Color(0xFFC2410C),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFEDD5),
        onPrimaryContainer = Color(0xFF7C2D12),
        secondary = Color(0xFF785A46),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFEF3C7),
        onSecondaryContainer = Color(0xFF291A0E),
        tertiary = Color(0xFFD97706),
        onTertiary = Color.White,
        background = Color(0xFFFFFBF5),
        onBackground = Color(0xFF291A0E),
        surface = Color.White,
        onSurface = Color(0xFF291A0E),
        surfaceVariant = Color(0xFFFEF3E2),
        onSurfaceVariant = Color(0xFF785A46),
        outline = Color(0xFFF3D9B8),
        outlineVariant = Color(0xFFF3D9B8),
        error = DangerLight,
        onError = Color.White
    )
    "violet_aurora" -> lightColorScheme(
        primary = Color(0xFF6D28D9),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFEDE9FE),
        onPrimaryContainer = Color(0xFF4C1D95),
        secondary = Color(0xFF5B5675),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFF5F3FF),
        onSecondaryContainer = Color(0xFF18142B),
        tertiary = Color(0xFF0284C7),
        onTertiary = Color.White,
        background = Color(0xFFFAF8FF),
        onBackground = Color(0xFF18142B),
        surface = Color.White,
        onSurface = Color(0xFF18142B),
        surfaceVariant = Color(0xFFF1EDFC),
        onSurfaceVariant = Color(0xFF5B5675),
        outline = Color(0xFFE0D9F5),
        outlineVariant = Color(0xFFE0D9F5),
        error = DangerLight,
        onError = Color.White
    )
    "crimson_pro" -> lightColorScheme(
        primary = Color(0xFFBE123C),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFE4E6),
        onPrimaryContainer = Color(0xFF881337),
        secondary = Color(0xFF6B4F57),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFFF1F2),
        onSecondaryContainer = Color(0xFF221217),
        tertiary = Color(0xFFD97706),
        onTertiary = Color.White,
        background = Color(0xFFFFF9FA),
        onBackground = Color(0xFF221217),
        surface = Color.White,
        onSurface = Color(0xFF221217),
        surfaceVariant = Color(0xFFFCEEEF),
        onSurfaceVariant = Color(0xFF6B4F57),
        outline = Color(0xFFF1D5DA),
        outlineVariant = Color(0xFFF1D5DA),
        error = DangerLight,
        onError = Color.White
    )
    "emerald_carbon" -> lightColorScheme(
        primary = Color(0xFF047857),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFD1FAE5),
        onPrimaryContainer = Color(0xFF064E3B),
        secondary = Color(0xFF4A6659),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFECFDF5),
        onSecondaryContainer = Color(0xFF0C1F17),
        tertiary = Color(0xFF0284C7),
        onTertiary = Color.White,
        background = Color(0xFFF5FBF8),
        onBackground = Color(0xFF0C1F17),
        surface = Color.White,
        onSurface = Color(0xFF0C1F17),
        surfaceVariant = Color(0xFFE8F5EE),
        onSurfaceVariant = Color(0xFF4A6659),
        outline = Color(0xFFCDE4D8),
        outlineVariant = Color(0xFFCDE4D8),
        error = DangerLight,
        onError = Color.White
    )
    else -> lightColorScheme(
        primary = CobaltAccentLight,
        onPrimary = Color.White,
        primaryContainer = Color(0xFFDBEAFE),
        onPrimaryContainer = Color(0xFF1E3A8A),
        secondary = TextSecondaryLight,
        onSecondary = Color.White,
        secondaryContainer = PearlSurfaceElevated,
        onSecondaryContainer = TextPrimaryLight,
        tertiary = EmeraldProLight,
        onTertiary = Color.White,
        background = PearlCanvas,
        onBackground = TextPrimaryLight,
        surface = PearlSurface,
        onSurface = TextPrimaryLight,
        surfaceVariant = PearlSurfaceElevated,
        onSurfaceVariant = TextSecondaryLight,
        outline = PearlBorder,
        outlineVariant = PearlBorder,
        error = DangerLight,
        onError = Color.White
    )
}

private val ShreeJiShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun ShreeJiTheme(
    darkTheme: Boolean = true,
    themePresetId: String = "obsidian_tech",
    content: @Composable () -> Unit
) {
    val scheme = if (darkTheme) darkSchemeForPreset(themePresetId) else lightSchemeForPreset(themePresetId)
    MaterialTheme(
        colorScheme = scheme,
        typography = ShreeJiTypography,
        shapes = ShreeJiShapes,
        content = content
    )
}
