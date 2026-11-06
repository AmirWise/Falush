package com.example.ui.theme

import androidx.compose.ui.graphics.Color

enum class ColorPaletteTheme(
    val id: String,
    val titleFa: String,
    val subtitleFa: String,
    val previewPrimaryLight: Color,
    val previewSecondaryLight: Color,
    val previewBgLight: Color
) {
    SHIRAZ_TURQUOISE(
        id = "shiraz_turquoise",
        titleFa = "فیروزهٔ شیراز",
        subtitleFa = "فیروزه‌ای مدرن با طلایی ملایم و پس‌زمینهٔ روشن",
        previewPrimaryLight = Color(0xFF0E7C7B),
        previewSecondaryLight = Color(0xFFD4A359),
        previewBgLight = Color(0xFFF6F8F7)
    ),
    NAJAF_LAPIS(
        id = "najaf_lapis",
        titleFa = "لاجوردی کاشان",
        subtitleFa = "آبی لاجوردی عمیق با نقره‌ای و کهربایی",
        previewPrimaryLight = Color(0xFF28559A),
        previewSecondaryLight = Color(0xFFD99B26),
        previewBgLight = Color(0xFFF5F7FB)
    ),
    PERSIAN_SAFFRON(
        id = "persian_saffron",
        titleFa = "زعفرانی و اناری",
        subtitleFa = "گرم، صمیمی و الهام‌گرفته از هنر مینیاتور",
        previewPrimaryLight = Color(0xFFB83B2B),
        previewSecondaryLight = Color(0xFFD98A2B),
        previewBgLight = Color(0xFFFCF7F4)
    ),
    CYPRESS_GARDEN(
        id = "cypress_garden",
        titleFa = "سروستان (سبز یشمی)",
        subtitleFa = "سبز آرامش‌بخش باغ‌های ایرانی و طلایی",
        previewPrimaryLight = Color(0xFF1F6E50),
        previewSecondaryLight = Color(0xFFC89D42),
        previewBgLight = Color(0xFFF4F8F5)
    ),
    ROYAL_AMETHYST(
        id = "royal_amethyst",
        titleFa = "ارغوانی شاهانه",
        subtitleFa = "مدرن، لوکس و چشم‌نواز با کنتراست بالا",
        previewPrimaryLight = Color(0xFF6B3FA0),
        previewSecondaryLight = Color(0xFFD49B4B),
        previewBgLight = Color(0xFFF8F5FB)
    );

    companion object {
        fun fromId(id: String): ColorPaletteTheme =
            entries.find { it.id == id } ?: SHIRAZ_TURQUOISE
    }
}
