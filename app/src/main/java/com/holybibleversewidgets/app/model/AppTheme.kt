package com.holybibleversewidgets.app.model

import androidx.compose.ui.graphics.Color

enum class AppTheme(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val isDark: Boolean,
    val backgroundHex: Long,
    val surfaceHex: Long,
    val surfaceVariantHex: Long,
    val primaryHex: Long,
    val onPrimaryHex: Long,
    val textPrimaryHex: Long,
    val textSecondaryHex: Long,
    val gradientStartHex: Long,
    val gradientEndHex: Long,
    val accentHex: Long,
    val borderHex: Long
) {
    WARM_PARCHMENT(
        id = "warm_parchment",
        displayName = "Warm Parchment",
        subtitle = "Ivory & antique gold",
        isDark = false,
        backgroundHex = 0xFFFAF5EB,
        surfaceHex = 0xFFFFFDF9,
        surfaceVariantHex = 0xFFEFE5D3,
        primaryHex = 0xFF8C6226,
        onPrimaryHex = 0xFFFFFFFF,
        textPrimaryHex = 0xFF261B12,
        textSecondaryHex = 0xFF665444,
        gradientStartHex = 0xFFFDF8EE,
        gradientEndHex = 0xFFECE0C8,
        accentHex = 0xFFB3863C,
        borderHex = 0xFFE0D1B8
    ),
    MIDNIGHT_SANCTUARY(
        id = "midnight_sanctuary",
        displayName = "Midnight Sanctuary",
        subtitle = "Deep navy & starlight gold",
        isDark = true,
        backgroundHex = 0xFF0C1322,
        surfaceHex = 0xFF141F33,
        surfaceVariantHex = 0xFF1E2E4A,
        primaryHex = 0xFFE2BE74,
        onPrimaryHex = 0xFF141C2B,
        textPrimaryHex = 0xFFF6F0E4,
        textSecondaryHex = 0xFFA9B8CF,
        gradientStartHex = 0xFF0E182B,
        gradientEndHex = 0xFF1E304F,
        accentHex = 0xFFEBCA82,
        borderHex = 0xFF2B3E5E
    ),
    OLIVE_GROVE(
        id = "olive_grove",
        displayName = "Olive Grove",
        subtitle = "Soft sage & forest moss",
        isDark = false,
        backgroundHex = 0xFFF2F5EE,
        surfaceHex = 0xFFFCFDFB,
        surfaceVariantHex = 0xFFE1EAD9,
        primaryHex = 0xFF3D5E41,
        onPrimaryHex = 0xFFFFFFFF,
        textPrimaryHex = 0xFF1B2B1D,
        textSecondaryHex = 0xFF4F6652,
        gradientStartHex = 0xFFF4F8F0,
        gradientEndHex = 0xFFD9E6D4,
        accentHex = 0xFF5A7F5E,
        borderHex = 0xFFC6D8BF
    ),
    STILL_WATERS(
        id = "still_waters",
        displayName = "Still Waters",
        subtitle = "Misty alabaster & serene teal",
        isDark = false,
        backgroundHex = 0xFFEEF5F7,
        surfaceHex = 0xFFFBFEFF,
        surfaceVariantHex = 0xFFD9E9EF,
        primaryHex = 0xFF215E73,
        onPrimaryHex = 0xFFFFFFFF,
        textPrimaryHex = 0xFF132830,
        textSecondaryHex = 0xFF486672,
        gradientStartHex = 0xFFF1F8FA,
        gradientEndHex = 0xFFCFE3EB,
        accentHex = 0xFF367B91,
        borderHex = 0xFFB9D5DF
    ),
    ROYAL_CEDAR(
        id = "royal_cedar",
        displayName = "Royal Cedar",
        subtitle = "Rich mahogany & warm bronze",
        isDark = true,
        backgroundHex = 0xFF170F0E,
        surfaceHex = 0xFF241715,
        surfaceVariantHex = 0xFF352320,
        primaryHex = 0xFFE0A972,
        onPrimaryHex = 0xFF1E1210,
        textPrimaryHex = 0xFFF8EFE7,
        textSecondaryHex = 0xFFCBB4A6,
        gradientStartHex = 0xFF1D1211,
        gradientEndHex = 0xFF3B2420,
        accentHex = 0xFFE8B682,
        borderHex = 0xFF4D332D
    );

    val background: Color get() = Color(backgroundHex)
    val surface: Color get() = Color(surfaceHex)
    val surfaceVariant: Color get() = Color(surfaceVariantHex)
    val primary: Color get() = Color(primaryHex)
    val onPrimary: Color get() = Color(onPrimaryHex)
    val textPrimary: Color get() = Color(textPrimaryHex)
    val textSecondary: Color get() = Color(textSecondaryHex)
    val gradientStart: Color get() = Color(gradientStartHex)
    val gradientEnd: Color get() = Color(gradientEndHex)
    val accent: Color get() = Color(accentHex)
    val border: Color get() = Color(borderHex)

    companion object {
        fun fromId(id: String?): AppTheme =
            entries.firstOrNull { it.id == id } ?: WARM_PARCHMENT
    }
}
