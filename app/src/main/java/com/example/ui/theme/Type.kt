package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

// 100% Local Offline Persian Font System.
// Every TTF file in app/src/main/res/font/ is verified to contain complete Persian/Arabic glyphs.
enum class PersianFontOption(
    val id: String,
    val titleFa: String,
    val subtitleFa: String,
    val lineHeightMultiplier: Float = 1.0f
) {
    VAZIRMATN(
        id = "vazirmatn",
        titleFa = "وزیرمتن",
        subtitleFa = "مدرن، خوانا و استاندارد (پیش‌فرض)",
        lineHeightMultiplier = 1.0f
    ),
    ESTEDAD(
        id = "estedad",
        titleFa = "استعداد",
        subtitleFa = "هندسی، امروزی و بسیار تمیز",
        lineHeightMultiplier = 1.04f
    ),
    SHABNAM(
        id = "shabnam",
        titleFa = "شبنم",
        subtitleFa = "ظریف، مدرن و محبوب در طراحی رابط کاربری",
        lineHeightMultiplier = 1.04f
    ),
    SAHEL(
        id = "sahel",
        titleFa = "ساحل",
        subtitleFa = "نرم، صمیمی و چشم‌نواز",
        lineHeightMultiplier = 1.04f
    ),
    PARASTOO(
        id = "parastoo",
        titleFa = "پرستو",
        subtitleFa = "ادبی و سنتی، ویژهٔ متون شعر و داستان",
        lineHeightMultiplier = 1.06f
    ),
    TANHA(
        id = "tanha",
        titleFa = "تنها",
        subtitleFa = "قلم خوش‌تراش و شاعرانه با منحنی‌های سنتی",
        lineHeightMultiplier = 1.06f
    ),
    SAMIM(
        id = "samim",
        titleFa = "صمیم",
        subtitleFa = "خوانا، متوازن و مناسب مطالعهٔ طولانی",
        lineHeightMultiplier = 1.04f
    ),
    NASTALIQ(
        id = "nastaliq",
        titleFa = "نستعلیق",
        subtitleFa = "خوشنویسی اصیل ایرانی برای ابیات و غزلیات",
        lineHeightMultiplier = 1.42f
    ),
    AMIRI(
        id = "amiri",
        titleFa = "امیری",
        subtitleFa = "تایپوگرافی نسخ کلاسیک دیوان‌های کهن",
        lineHeightMultiplier = 1.12f
    ),
    NOTO_NASKH(
        id = "noto_naskh",
        titleFa = "نسخ ایرانی",
        subtitleFa = "رسمی و بسیار خوانا برای تفاسیر",
        lineHeightMultiplier = 1.06f
    ),
    LALEZAR(
        id = "lalezar",
        titleFa = "لاله‌زار",
        subtitleFa = "الهام‌گرفته از سرلوحه‌ها و چاپ سنگی",
        lineHeightMultiplier = 1.06f
    );

    companion object {
        fun fromId(id: String): PersianFontOption {
            return entries.find { it.id == id } ?: VAZIRMATN
        }
    }
}

private fun createAllWeightsFontFamily(resId: Int): FontFamily = FontFamily(
    Font(resId, FontWeight.Light),
    Font(resId, FontWeight.Normal),
    Font(resId, FontWeight.Medium),
    Font(resId, FontWeight.SemiBold),
    Font(resId, FontWeight.Bold),
    Font(resId, FontWeight.ExtraBold)
)

val VazirmatnFontFamily = createAllWeightsFontFamily(R.font.vazirmatn)
val EstedadFontFamily = createAllWeightsFontFamily(R.font.estedad)
val ShabnamFontFamily = createAllWeightsFontFamily(R.font.shabnam)
val SahelFontFamily = createAllWeightsFontFamily(R.font.sahel)
val ParastooFontFamily = createAllWeightsFontFamily(R.font.parastoo)
val TanhaFontFamily = createAllWeightsFontFamily(R.font.tanha)
val SamimFontFamily = createAllWeightsFontFamily(R.font.samim)
val NastaliqFontFamily = createAllWeightsFontFamily(R.font.noto_nastaliq_urdu)
val AmiriFontFamily = createAllWeightsFontFamily(R.font.amiri)
val NotoNaskhFontFamily = createAllWeightsFontFamily(R.font.noto_naskh_arabic)
val LalezarFontFamily = createAllWeightsFontFamily(R.font.lalezar)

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
