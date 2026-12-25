package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class ThemeMode(val id: String, val labelFa: String) {
    SYSTEM("system", "سیستم"),
    LIGHT("light", "روشن"),
    DARK("dark", "تاریک");

    companion object {
        fun fromId(id: String): ThemeMode = entries.find { it.id == id } ?: SYSTEM
    }
}

@Immutable
data class EditorialExtendedColors(
    val paperBackground: Color,
    val cardSurface: Color,
    val elevatedSurface: Color,
    val dockSurface: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val accentTurquoise: Color,
    val accentTurquoiseSoft: Color,
    val accentGold: Color,
    val accentTerracotta: Color,
    val hairlineBorder: Color,
    val isDark: Boolean,
    val palette: ColorPaletteTheme,
    val isLiquidGlass: Boolean = true
) {
    val glassSurface: Color
        get() = if (isDark) cardSurface.copy(alpha = 0.72f) else cardSurface.copy(alpha = 0.76f)
    val glassDockSurface: Color
        get() = if (isDark) dockSurface.copy(alpha = 0.58f) else dockSurface.copy(alpha = 0.64f)
    val glassHighlightBorder: Color
        get() = if (isDark) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.82f)
    val glassEdgeRim: Color
        get() = if (isDark) accentTurquoise.copy(alpha = 0.30f) else accentTurquoise.copy(alpha = 0.22f)
}

val LocalEditorialColors = staticCompositionLocalOf {
    buildExtendedColors(ColorPaletteTheme.SHIRAZ_TURQUOISE, isDark = false)
}

val ModernAppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

fun buildExtendedColors(
    palette: ColorPaletteTheme,
    isDark: Boolean,
    isLiquidGlass: Boolean = true
): EditorialExtendedColors {
    val base = when (palette) {
        ColorPaletteTheme.SHIRAZ_TURQUOISE -> if (!isDark) {
            EditorialExtendedColors(
                paperBackground = Color(0xFFF6F8F7),
                cardSurface = Color(0xFFFFFFFF),
                elevatedSurface = Color(0xFFEEF4F2),
                dockSurface = Color(0xF5FFFFFF),
                inkPrimary = Color(0xFF141B1A),
                inkSecondary = Color(0xFF5A6966),
                accentTurquoise = Color(0xFF0E7C7B),
                accentTurquoiseSoft = Color(0xFFD8F0EE),
                accentGold = Color(0xFFC5923E),
                accentTerracotta = Color(0xFFD9534F),
                hairlineBorder = Color(0x1E0E7C7B),
                isDark = false,
                palette = palette
            )
        } else {
            EditorialExtendedColors(
                paperBackground = Color(0xFF0B1111),
                cardSurface = Color(0xFF131C1C),
                elevatedSurface = Color(0xFF1B2828),
                dockSurface = Color(0xF2172222),
                inkPrimary = Color(0xFFECF2F1),
                inkSecondary = Color(0xFF8FA3A0),
                accentTurquoise = Color(0xFF38B2AC),
                accentTurquoiseSoft = Color(0xFF163A38),
                accentGold = Color(0xFFE0B362),
                accentTerracotta = Color(0xFFE57373),
                hairlineBorder = Color(0x2638B2AC),
                isDark = true,
                palette = palette
            )
        }

        ColorPaletteTheme.NAJAF_LAPIS -> if (!isDark) {
            EditorialExtendedColors(
                paperBackground = Color(0xFFF5F7FB),
                cardSurface = Color(0xFFFFFFFF),
                elevatedSurface = Color(0xFFECF1F9),
                dockSurface = Color(0xF5FFFFFF),
                inkPrimary = Color(0xFF131926),
                inkSecondary = Color(0xFF596579),
                accentTurquoise = Color(0xFF28559A),
                accentTurquoiseSoft = Color(0xFFDCE6F7),
                accentGold = Color(0xFFC98B27),
                accentTerracotta = Color(0xFFD64550),
                hairlineBorder = Color(0x1E28559A),
                isDark = false,
                palette = palette
            )
        } else {
            EditorialExtendedColors(
                paperBackground = Color(0xFF0B0E17),
                cardSurface = Color(0xFF131826),
                elevatedSurface = Color(0xFF1C2438),
                dockSurface = Color(0xF2161D2E),
                inkPrimary = Color(0xFFEDF1F8),
                inkSecondary = Color(0xFF8D9AB2),
                accentTurquoise = Color(0xFF5B8DEF),
                accentTurquoiseSoft = Color(0xFF1A2B4C),
                accentGold = Color(0xFFE4AE53),
                accentTerracotta = Color(0xFFEF6F6C),
                hairlineBorder = Color(0x265B8DEF),
                isDark = true,
                palette = palette
            )
        }

        ColorPaletteTheme.PERSIAN_SAFFRON -> if (!isDark) {
            EditorialExtendedColors(
                paperBackground = Color(0xFFFCF7F4),
                cardSurface = Color(0xFFFFFFFF),
                elevatedSurface = Color(0xFFF7ECE6),
                dockSurface = Color(0xF5FFFFFF),
                inkPrimary = Color(0xFF211614),
                inkSecondary = Color(0xFF6E5853),
                accentTurquoise = Color(0xFFB83B2B),
                accentTurquoiseSoft = Color(0xFFFADFD9),
                accentGold = Color(0xFFD1821F),
                accentTerracotta = Color(0xFFB83B2B),
                hairlineBorder = Color(0x1EB83B2B),
                isDark = false,
                palette = palette
            )
        } else {
            EditorialExtendedColors(
                paperBackground = Color(0xFF140D0B),
                cardSurface = Color(0xFF1F1512),
                elevatedSurface = Color(0xFF2C1E1A),
                dockSurface = Color(0xF2241815),
                inkPrimary = Color(0xFFF6ECE9),
                inkSecondary = Color(0xFFA8928D),
                accentTurquoise = Color(0xFFEF6C57),
                accentTurquoiseSoft = Color(0xFF3E1F1A),
                accentGold = Color(0xFFF0A84B),
                accentTerracotta = Color(0xFFEF6C57),
                hairlineBorder = Color(0x26EF6C57),
                isDark = true,
                palette = palette
            )
        }

        ColorPaletteTheme.CYPRESS_GARDEN -> if (!isDark) {
            EditorialExtendedColors(
                paperBackground = Color(0xFFF4F8F5),
                cardSurface = Color(0xFFFFFFFF),
                elevatedSurface = Color(0xFFE9F2EC),
                dockSurface = Color(0xF5FFFFFF),
                inkPrimary = Color(0xFF131D17),
                inkSecondary = Color(0xFF566B5E),
                accentTurquoise = Color(0xFF1F6E50),
                accentTurquoiseSoft = Color(0xFFD7EFE4),
                accentGold = Color(0xFFB88E35),
                accentTerracotta = Color(0xFFC94A4A),
                hairlineBorder = Color(0x1E1F6E50),
                isDark = false,
                palette = palette
            )
        } else {
            EditorialExtendedColors(
                paperBackground = Color(0xFF0A120E),
                cardSurface = Color(0xFF121F18),
                elevatedSurface = Color(0xFF1A2C23),
                dockSurface = Color(0xF215241C),
                inkPrimary = Color(0xFFEAF3EE),
                inkSecondary = Color(0xFF8AA395),
                accentTurquoise = Color(0xFF48BB78),
                accentTurquoiseSoft = Color(0xFF173A28),
                accentGold = Color(0xFFDDB053),
                accentTerracotta = Color(0xFFE56B6F),
                hairlineBorder = Color(0x2648BB78),
                isDark = true,
                palette = palette
            )
        }

        ColorPaletteTheme.ROYAL_AMETHYST -> if (!isDark) {
            EditorialExtendedColors(
                paperBackground = Color(0xFFF8F6FB),
                cardSurface = Color(0xFFFFFFFF),
                elevatedSurface = Color(0xFFF0EBF8),
                dockSurface = Color(0xF5FFFFFF),
                inkPrimary = Color(0xFF1B1424),
                inkSecondary = Color(0xFF645875),
                accentTurquoise = Color(0xFF6B3FA0),
                accentTurquoiseSoft = Color(0xFFE8DDF7),
                accentGold = Color(0xFFC68E3F),
                accentTerracotta = Color(0xFFD1495B),
                hairlineBorder = Color(0x1E6B3FA0),
                isDark = false,
                palette = palette
            )
        } else {
            EditorialExtendedColors(
                paperBackground = Color(0xFF100B16),
                cardSurface = Color(0xFF1A1324),
                elevatedSurface = Color(0xFF251B33),
                dockSurface = Color(0xF21E162B),
                inkPrimary = Color(0xFFF2ECF9),
                inkSecondary = Color(0xFF9C8FB0),
                accentTurquoise = Color(0xFFA374D5),
                accentTurquoiseSoft = Color(0xFF2D1E42),
                accentGold = Color(0xFFE5B165),
                accentTerracotta = Color(0xFFEC6B7E),
                hairlineBorder = Color(0x26A374D5),
                isDark = true,
                palette = palette
            )
        }
    }
    return base.copy(isLiquidGlass = isLiquidGlass)
}

@Composable
fun FaleHafezTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    colorPalette: ColorPaletteTheme = ColorPaletteTheme.SHIRAZ_TURQUOISE,
    selectedFont: PersianFontOption = PersianFontOption.VAZIRMATN,
    fontScale: Float = 1.0f,
    isLiquidGlassEnabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDarkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val extendedColors = androidx.compose.runtime.remember(colorPalette, useDarkTheme, isLiquidGlassEnabled) {
        buildExtendedColors(
            palette = colorPalette,
            isDark = useDarkTheme,
            isLiquidGlass = isLiquidGlassEnabled
        )
    }

    val colorScheme = androidx.compose.runtime.remember(extendedColors, useDarkTheme) {
        if (useDarkTheme) {
            darkColorScheme(
                primary = extendedColors.accentTurquoise,
                onPrimary = extendedColors.paperBackground,
                primaryContainer = extendedColors.accentTurquoiseSoft,
                onPrimaryContainer = extendedColors.inkPrimary,
                secondary = extendedColors.accentGold,
                onSecondary = extendedColors.paperBackground,
                tertiary = extendedColors.accentTerracotta,
                background = extendedColors.paperBackground,
                onBackground = extendedColors.inkPrimary,
                surface = extendedColors.cardSurface,
                onSurface = extendedColors.inkPrimary,
                surfaceVariant = extendedColors.elevatedSurface,
                onSurfaceVariant = extendedColors.inkSecondary,
                outline = extendedColors.hairlineBorder,
                outlineVariant = extendedColors.hairlineBorder
            )
        } else {
            lightColorScheme(
                primary = extendedColors.accentTurquoise,
                onPrimary = Color.White,
                primaryContainer = extendedColors.accentTurquoiseSoft,
                onPrimaryContainer = extendedColors.inkPrimary,
                secondary = extendedColors.accentGold,
                onSecondary = extendedColors.inkPrimary,
                tertiary = extendedColors.accentTerracotta,
                background = extendedColors.paperBackground,
                onBackground = extendedColors.inkPrimary,
                surface = extendedColors.cardSurface,
                onSurface = extendedColors.inkPrimary,
                surfaceVariant = extendedColors.elevatedSurface,
                onSurfaceVariant = extendedColors.inkSecondary,
                outline = extendedColors.hairlineBorder,
                outlineVariant = extendedColors.hairlineBorder
            )
        }
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        LaunchedEffect(useDarkTheme, view) {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !useDarkTheme
                controller.isAppearanceLightNavigationBars = !useDarkTheme
            }
        }
    }

    val typography = remember(selectedFont, fontScale) {
        buildEditorialTypography(selectedFont = selectedFont, fontScale = fontScale)
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalEditorialColors provides extendedColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = ModernAppShapes,
            content = content
        )
    }
}
