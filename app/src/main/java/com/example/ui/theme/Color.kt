package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Obsidian Dark Palette
val ObsidianCanvas = Color(0xFF0B0E14)
val ObsidianSurface = Color(0xFF131722)
val ObsidianSurfaceElevated = Color(0xFF1B2130)
val ObsidianBorder = Color(0xFF262E40)
val CobaltAccentDark = Color(0xFF3B82F6)
val EmeraldProDark = Color(0xFF10B981)
val AmberWarnDark = Color(0xFFF59E0B)
val TextPrimaryDark = Color(0xFFF8FAFC)
val TextSecondaryDark = Color(0xFF94A3B8)
val DangerDark = Color(0xFFEF4444)

// Pearl Light Palette
val PearlCanvas = Color(0xFFF8FAFC)
val PearlSurface = Color(0xFFFFFFFF)
val PearlSurfaceElevated = Color(0xFFEEF2F7)
val PearlBorder = Color(0xFFE2E8F0)
val CobaltAccentLight = Color(0xFF2563EB)
val EmeraldProLight = Color(0xFF059669)
val TextPrimaryLight = Color(0xFF0F172A)
val TextSecondaryLight = Color(0xFF475569)
val DangerLight = Color(0xFFDC2626)

data class AppThemePresetInfo(
    val id: String,
    val title: String,
    val subtitle: String,
    val previewColor: Color
)

val APP_THEME_PRESETS = listOf(
    AppThemePresetInfo("obsidian_tech", "Obsidian Tech", "Classic sleek dark/light cobalt", Color(0xFF3B82F6)),
    AppThemePresetInfo("cyber_matrix", "Cyber Matrix", "Futuristic cyan & neon tech UI", Color(0xFF0284C7)),
    AppThemePresetInfo("royal_saffron", "Festive Saffron", "Warm Diwali gold & saffron glow", Color(0xFFEA580C)),
    AppThemePresetInfo("violet_aurora", "Aurora Studio", "Deep indigo & studio violet", Color(0xFF7C3AED)),
    AppThemePresetInfo("crimson_pro", "Crimson Pro", "Sharp graphite & crimson accent", Color(0xFFE11D48)),
    AppThemePresetInfo("emerald_carbon", "Emerald Carbon", "Carbon slate & mint emerald", Color(0xFF059669))
)
