package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontLoadingStrategy
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

// 100% Local Offline Persian Font System.
// Every TTF file in app/src/main/res/font/ is verified to contain complete Persian/Arabic glyphs.
enum class PersianFontOption(
    val id: String,
    val titleFa: String,
    val subtitleFa: String,
    val fontResId: Int,
    val lineHeightMultiplier: Float = 1.0f,
    val isVariableFont: Boolean = false
) {
    VAZIRMATN(
        id = "vazirmatn",
        titleFa = "وزیرمتن",
        subtitleFa = "مدرن، خوانا و استاندارد (پیش‌فرض)",
        fontResId = R.font.vazirmatn,
        lineHeightMultiplier = 1.0f
    ),
    ESTEDAD(
        id = "estedad",
        titleFa = "استعداد",
        subtitleFa = "هندسی، امروزی و بسیار تمیز",
        fontResId = R.font.estedad,
        lineHeightMultiplier = 1.04f
    ),
    SHABNAM(
        id = "shabnam",
        titleFa = "شبنم",
        subtitleFa = "ظریف، مدرن و محبوب در طراحی رابط کاربری",
        fontResId = R.font.shabnam,
        lineHeightMultiplier = 1.04f
    ),
    SAHEL(
        id = "sahel",
        titleFa = "ساحل",
        subtitleFa = "نرم، صمیمی و چشم‌نواز",
        fontResId = R.font.sahel,
        lineHeightMultiplier = 1.04f
    ),
    PARASTOO(
        id = "parastoo",
        titleFa = "پرستو",
        subtitleFa = "ادبی و سنتی، ویژهٔ متون شعر و داستان",
        fontResId = R.font.parastoo,
        lineHeightMultiplier = 1.06f
    ),
    TANHA(
        id = "tanha",
        titleFa = "تنها",
        subtitleFa = "قلم خوش‌تراش و شاعرانه با منحنی‌های سنتی",
        fontResId = R.font.tanha,
        lineHeightMultiplier = 1.06f
    ),
    SAMIM(
        id = "samim",
        titleFa = "صمیم",
        subtitleFa = "خوانا، متوازن و مناسب مطالعهٔ طولانی",
        fontResId = R.font.samim,
        lineHeightMultiplier = 1.04f
    ),
    NASTALIQ(
        id = "nastaliq",
        titleFa = "نستعلیق",
        subtitleFa = "خوشنویسی اصیل ایرانی برای ابیات و غزلیات",
        fontResId = R.font.noto_nastaliq_urdu,
        lineHeightMultiplier = 1.42f,
        isVariableFont = true
    ),
    AMIRI(
        id = "amiri",
        titleFa = "امیری",
        subtitleFa = "تایپوگرافی نسخ کلاسیک دیوان‌های کهن",
        fontResId = R.font.amiri,
        lineHeightMultiplier = 1.12f
    ),
    NOTO_NASKH(
        id = "noto_naskh",
        titleFa = "نسخ ایرانی",
        subtitleFa = "رسمی و بسیار خوانا برای تفاسیر",
        fontResId = R.font.noto_naskh_arabic,
        lineHeightMultiplier = 1.06f,
        isVariableFont = true
    ),
    LALEZAR(
        id = "lalezar",
        titleFa = "لاله‌زار",
        subtitleFa = "الهام‌گرفته از سرلوحه‌ها و چاپ سنگی",
        fontResId = R.font.lalezar,
        lineHeightMultiplier = 1.06f
    );

    companion object {
        fun fromId(id: String): PersianFontOption {
            return entries.find { it.id == id } ?: VAZIRMATN
        }
    }
}

private fun createStaticFontFamily(resId: Int): FontFamily = FontFamily(
    Font(resId = resId, weight = FontWeight.Normal)
)

@OptIn(ExperimentalTextApi::class)
private fun createVariableWeightFontFamily(resId: Int): FontFamily = FontFamily(
    Font(
        resId = resId,
        weight = FontWeight.Normal,
        style = FontStyle.Normal,
        loadingStrategy = FontLoadingStrategy.Blocking,
        variationSettings = FontVariation.Settings(
            FontWeight.Normal,
            FontStyle.Normal,
            FontVariation.weight(400)
        )
    ),
    Font(
        resId = resId,
        weight = FontWeight.Medium,
        style = FontStyle.Normal,
        loadingStrategy = FontLoadingStrategy.Blocking,
        variationSettings = FontVariation.Settings(
            FontWeight.Medium,
            FontStyle.Normal,
            FontVariation.weight(500)
        )
    ),
    Font(
        resId = resId,
        weight = FontWeight.SemiBold,
        style = FontStyle.Normal,
        loadingStrategy = FontLoadingStrategy.Blocking,
        variationSettings = FontVariation.Settings(
            FontWeight.SemiBold,
            FontStyle.Normal,
            FontVariation.weight(600)
        )
    ),
    Font(
        resId = resId,
        weight = FontWeight.Bold,
        style = FontStyle.Normal,
        loadingStrategy = FontLoadingStrategy.Blocking,
        variationSettings = FontVariation.Settings(
            FontWeight.Bold,
            FontStyle.Normal,
            FontVariation.weight(700)
        )
    )
)

// Lazy per-font FontFamily creation so unused TTF descriptors are not allocated at cold startup
val VazirmatnFontFamily: FontFamily by lazy(LazyThreadSafetyMode.PUBLICATION) {
    createStaticFontFamily(R.font.vazirmatn)
}
val EstedadFontFamily: FontFamily by lazy(LazyThreadSafetyMode.PUBLICATION) {
    createStaticFontFamily(R.font.estedad)
}
val ShabnamFontFamily: FontFamily by lazy(LazyThreadSafetyMode.PUBLICATION) {
    createStaticFontFamily(R.font.shabnam)
}
val SahelFontFamily: FontFamily by lazy(LazyThreadSafetyMode.PUBLICATION) {
    createStaticFontFamily(R.font.sahel)
}
val ParastooFontFamily: FontFamily by lazy(LazyThreadSafetyMode.PUBLICATION) {
    createStaticFontFamily(R.font.parastoo)
}
val TanhaFontFamily: FontFamily by lazy(LazyThreadSafetyMode.PUBLICATION) {
    createStaticFontFamily(R.font.tanha)
}
val SamimFontFamily: FontFamily by lazy(LazyThreadSafetyMode.PUBLICATION) {
    createStaticFontFamily(R.font.samim)
}
val NastaliqFontFamily: FontFamily by lazy(LazyThreadSafetyMode.PUBLICATION) {
    createVariableWeightFontFamily(R.font.noto_nastaliq_urdu)
}
val AmiriFontFamily: FontFamily by lazy(LazyThreadSafetyMode.PUBLICATION) {
    createStaticFontFamily(R.font.amiri)
}
val NotoNaskhFontFamily: FontFamily by lazy(LazyThreadSafetyMode.PUBLICATION) {
    createVariableWeightFontFamily(R.font.noto_naskh_arabic)
}
val LalezarFontFamily: FontFamily by lazy(LazyThreadSafetyMode.PUBLICATION) {
    createStaticFontFamily(R.font.lalezar)
}

fun PersianFontOption.toFontFamily(): FontFamily = when (this) {
    PersianFontOption.VAZIRMATN -> VazirmatnFontFamily
    PersianFontOption.ESTEDAD -> EstedadFontFamily
    PersianFontOption.SHABNAM -> ShabnamFontFamily
    PersianFontOption.SAHEL -> SahelFontFamily
    PersianFontOption.PARASTOO -> ParastooFontFamily
    PersianFontOption.TANHA -> TanhaFontFamily
    PersianFontOption.SAMIM -> SamimFontFamily
    PersianFontOption.NASTALIQ -> NastaliqFontFamily
    PersianFontOption.AMIRI -> AmiriFontFamily
    PersianFontOption.NOTO_NASKH -> NotoNaskhFontFamily
    PersianFontOption.LALEZAR -> LalezarFontFamily
}

fun buildEditorialTypography(
    selectedFont: PersianFontOption,
    fontScale: Float = 1.0f
): Typography {
    val activeFamily = selectedFont.toFontFamily()
    val lhMult = selectedFont.lineHeightMultiplier

    return Typography(
        displayLarge = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (32 * fontScale).sp,
            lineHeight = (48 * fontScale * lhMult).sp
        ),
        displayMedium = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (26 * fontScale).sp,
            lineHeight = (40 * fontScale * lhMult).sp
        ),
        headlineLarge = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (22 * fontScale).sp,
            lineHeight = (36 * fontScale * lhMult).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (19 * fontScale).sp,
            lineHeight = (32 * fontScale * lhMult).sp
        ),
        titleLarge = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (18 * fontScale).sp,
            lineHeight = (30 * fontScale * lhMult).sp
        ),
        titleMedium = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (15 * fontScale).sp,
            lineHeight = (25 * fontScale * lhMult).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (17 * fontScale).sp,
            lineHeight = (32 * fontScale * lhMult).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (15 * fontScale).sp,
            lineHeight = (27 * fontScale * lhMult).sp
        ),
        labelLarge = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (14 * fontScale).sp,
            lineHeight = (22 * fontScale * lhMult).sp
        ),
        labelMedium = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (12 * fontScale).sp,
            lineHeight = (19 * fontScale * lhMult).sp
        )
    )
}
