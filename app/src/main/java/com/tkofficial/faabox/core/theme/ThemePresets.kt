package com.tkofficial.faabox.core.theme

import androidx.compose.ui.graphics.Color

enum class ThemePreset(
    val id: String,
    val labelEn: String,
    val labelBn: String,
    val isDark: Boolean,
    val swatchColor: Color
) {
    EMERALD_SOFT("emerald_soft", "Emerald Soft", "এমেরাল্ড সফট", true, Color(0xFF20D6A0)),
    PURE_WHITE("pure_white", "Pure White", "পিওর হোয়াইট", false, Color(0xFF10B981)),
    OBSIDIAN_BLACK("obsidian_black", "Obsidian Black", "অবসিডিয়ান ব্ল্যাক", true, Color(0xFFE5E7EB)),
    OCEAN_BLUE("ocean_blue", "Ocean Blue", "ওশান ব্লু", true, Color(0xFF399BFF)),
    ROYAL_PINK("royal_pink", "Royal Pink", "রয়্যাল পিঙ্ক", true, Color(0xFFF06AAE)),
    VIOLET_AURA("violet_aura", "Violet Aura", "ভায়োলেট অরা", true, Color(0xFF9A78FF)),
    SUNSET_CORAL("sunset_coral", "Sunset Coral", "সানসেট কোরাল", true, Color(0xFFFF7A59)),
    SILVER_FROST("silver_frost", "Silver Frost", "সিলভার ফ্রস্ট", false, Color(0xFF475569)),
    SYSTEM("system", "System", "সিস্টেম", true, Color(0xFF20D6A0));

    companion object {
        fun fromId(id: String?): ThemePreset =
            entries.firstOrNull { it.id == id } ?: EMERALD_SOFT
    }
}

data class FaaBoxPalette(
    val background: Color,
    val surface: Color,
    val elevatedCard: Color,
    val glassFill: Color,
    val glassBorder: Color,
    val specularHighlight: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val accentSecondary: Color,
    val onAccent: Color,
    val danger: Color,
    val warning: Color,
    val success: Color,
    val scrim: Color,
    val isDark: Boolean
)

fun paletteForPreset(
    preset: ThemePreset,
    systemIsDark: Boolean,
    customAccent: Long? = null
): FaaBoxPalette {
    val effective = if (preset == ThemePreset.SYSTEM) {
        if (systemIsDark) ThemePreset.EMERALD_SOFT else ThemePreset.PURE_WHITE
    } else {
        preset
    }

    val base = when (effective) {
        ThemePreset.EMERALD_SOFT, ThemePreset.SYSTEM -> FaaBoxPalette(
            background = Color(0xFF080B10),
            surface = Color(0xFF111722),
            elevatedCard = Color(0xFF172131),
            glassFill = Color(0xB8121B28),
            glassBorder = Color(0x24FFFFFF),
            specularHighlight = Color(0x18FFFFFF),
            textPrimary = Color(0xFFF6F8FC),
            textSecondary = Color(0xFFAAB4C4),
            accent = Color(0xFF20D6A0),
            accentSecondary = Color(0xFF399BFF),
            onAccent = Color(0xFF032118),
            danger = Color(0xFFFF6B7A),
            warning = Color(0xFFFFC857),
            success = Color(0xFF20D6A0),
            scrim = Color(0xD906090D),
            isDark = true
        )
        ThemePreset.PURE_WHITE -> FaaBoxPalette(
            background = Color(0xFFF6F8FB),
            surface = Color(0xFFFFFFFF),
            elevatedCard = Color(0xFFEEF2F7),
            glassFill = Color(0xD9FFFFFF),
            glassBorder = Color(0x1A0F172A),
            specularHighlight = Color(0x66FFFFFF),
            textPrimary = Color(0xFF0F172A),
            textSecondary = Color(0xFF475569),
            accent = Color(0xFF059669),
            accentSecondary = Color(0xFF2563EB),
            onAccent = Color(0xFFFFFFFF),
            danger = Color(0xFFDC2626),
            warning = Color(0xFFD97706),
            success = Color(0xFF059669),
            scrim = Color(0xCC0F172A),
            isDark = false
        )
        ThemePreset.OBSIDIAN_BLACK -> FaaBoxPalette(
            background = Color(0xFF030305),
            surface = Color(0xFF0C0D12),
            elevatedCard = Color(0xFF15171F),
            glassFill = Color(0xCC0E0F14),
            glassBorder = Color(0x1FFFFFFF),
            specularHighlight = Color(0x14FFFFFF),
            textPrimary = Color(0xFFF8FAFC),
            textSecondary = Color(0xFF9CA3AF),
            accent = Color(0xFFE5E7EB),
            accentSecondary = Color(0xFF38BDF8),
            onAccent = Color(0xFF090A0D),
            danger = Color(0xFFF87171),
            warning = Color(0xFFFBBF24),
            success = Color(0xFF34D399),
            scrim = Color(0xE0000000),
            isDark = true
        )
        ThemePreset.OCEAN_BLUE -> FaaBoxPalette(
            background = Color(0xFF050C18),
            surface = Color(0xFF0B182C),
            elevatedCard = Color(0xFF122642),
            glassFill = Color(0xBD0D1E36),
            glassBorder = Color(0x286CB4FF),
            specularHighlight = Color(0x2088CCFF),
            textPrimary = Color(0xFFF1F7FF),
            textSecondary = Color(0xFF9BB4D4),
            accent = Color(0xFF399BFF),
            accentSecondary = Color(0xFF22D3EE),
            onAccent = Color(0xFF03172B),
            danger = Color(0xFFFF7083),
            warning = Color(0xFFFFC857),
            success = Color(0xFF2DD4BF),
            scrim = Color(0xD9030812),
            isDark = true
        )
        ThemePreset.ROYAL_PINK -> FaaBoxPalette(
            background = Color(0xFF100710),
            surface = Color(0xFF1C0E1D),
            elevatedCard = Color(0xFF29142B),
            glassFill = Color(0xBD210F23),
            glassBorder = Color(0x29F06AAE),
            specularHighlight = Color(0x1FFCA5D2),
            textPrimary = Color(0xFFFFF5FA),
            textSecondary = Color(0xFFC9AAC0),
            accent = Color(0xFFF06AAE),
            accentSecondary = Color(0xFFA855F7),
            onAccent = Color(0xFF290618),
            danger = Color(0xFFFF6B6B),
            warning = Color(0xFFFBBF24),
            success = Color(0xFF34D399),
            scrim = Color(0xD90A040A),
            isDark = true
        )
        ThemePreset.VIOLET_AURA -> FaaBoxPalette(
            background = Color(0xFF090714),
            surface = Color(0xFF141028),
            elevatedCard = Color(0xFF1F193B),
            glassFill = Color(0xBD17122E),
            glassBorder = Color(0x299A78FF),
            specularHighlight = Color(0x1EC4B5FD),
            textPrimary = Color(0xFFF6F3FF),
            textSecondary = Color(0xFFB5A9D6),
            accent = Color(0xFF9A78FF),
            accentSecondary = Color(0xFFF06AAE),
            onAccent = Color(0xFF160B33),
            danger = Color(0xFFFF6B81),
            warning = Color(0xFFFBBF24),
            success = Color(0xFF2DD4BF),
            scrim = Color(0xD906040E),
            isDark = true
        )
        ThemePreset.SUNSET_CORAL -> FaaBoxPalette(
            background = Color(0xFF120808),
            surface = Color(0xFF1F1010),
            elevatedCard = Color(0xFF2D1717),
            glassFill = Color(0xBD241212),
            glassBorder = Color(0x29FF7A59),
            specularHighlight = Color(0x1EFFB09C),
            textPrimary = Color(0xFFFFF7F4),
            textSecondary = Color(0xFFCFAEA7),
            accent = Color(0xFFFF7A59),
            accentSecondary = Color(0xFFFFC857),
            onAccent = Color(0xFF2A0C04),
            danger = Color(0xFFFF5E6C),
            warning = Color(0xFFFFD166),
            success = Color(0xFF34D399),
            scrim = Color(0xD90B0404),
            isDark = true
        )
        ThemePreset.SILVER_FROST -> FaaBoxPalette(
            background = Color(0xFFE9EEF3),
            surface = Color(0xFFF7F9FC),
            elevatedCard = Color(0xFFDFE6EE),
            glassFill = Color(0xCCF4F7FB),
            glassBorder = Color(0x26334155),
            specularHighlight = Color(0x80FFFFFF),
            textPrimary = Color(0xFF111827),
            textSecondary = Color(0xFF4B5563),
            accent = Color(0xFF334155),
            accentSecondary = Color(0xFF0284C7),
            onAccent = Color(0xFFF8FAFC),
            danger = Color(0xFFDC2626),
            warning = Color(0xFFD97706),
            success = Color(0xFF059669),
            scrim = Color(0xC20F172A),
            isDark = false
        )
    }

    return if (customAccent != null) {
        val accentColor = Color(customAccent)
        val luminance = (0.299f * accentColor.red + 0.587f * accentColor.green + 0.114f * accentColor.blue)
        base.copy(
            accent = accentColor,
            onAccent = if (luminance > 0.58f) Color(0xFF080B10) else Color(0xFFFFFFFF)
        )
    } else {
        base
    }
}
