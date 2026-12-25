package com.example

import com.example.model.Couplet
import com.example.model.Ghazal
import com.example.util.PersianNumerals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun persianNumerals_cachesAndConvertsDigitsCorrectly() {
    assertEquals("۰", PersianNumerals.toPersian(0))
    assertEquals("۱", PersianNumerals.toPersian(1))
    assertEquals("۴۹۵", PersianNumerals.toPersian(495))
    assertEquals("۵۰۰", PersianNumerals.toPersian(500))
    assertEquals("۱۲۳۴", PersianNumerals.toPersian(1234))
    assertEquals("125", PersianNumerals.toEnglishDigits("۱۲۵"))
    assertEquals("495", PersianNumerals.toEnglishDigits("٤٩٥"))
  }

  @Test
  fun persianNumerals_normalizeForSearch_matchesAppendNormalized() {
    val sample = "  غزل\u200Cشمارهٔ ۱۲۵ ي ك  "
    val normalized = PersianNumerals.normalizeForSearch(sample)
    assertEquals("غزل شماره 125 ی ک", normalized)

    val sb = StringBuilder()
    PersianNumerals.appendNormalized(sb, sample)
    assertEquals(normalized, sb.toString().trim())
  }

  @Test
  fun ghazal_formattingMethods_preserveContentAndStructure() {
    val ghazal = Ghazal(
      id = 1,
      numberFa = "۱",
      title = "غزل شمارهٔ ۱",
      firstLine = "الا یا ایها الساقی",
      couplets = listOf(Couplet("مصراع اول", "مصراع دوم")),
      tafsir = "تفسیر نمونه"
    )
    val poem = ghazal.formatPoemOnly()
    val tafsir = ghazal.formatTafsirOnly()
    val full = ghazal.formatFullFal()

    assertTrue(poem.contains("مصراع اول"))
    assertTrue(poem.contains("مصراع دوم"))
    assertFalse(poem.contains("تفسیر نمونه"))
    assertTrue(tafsir.contains("تفسیر نمونه"))
    assertTrue(full.contains("مصراع اول"))
    assertTrue(full.contains("تفسیر نمونه"))
  }

  @Test
  fun persianNumerals_normalizesDiacriticsHamzaAndCompactCompounds() {
    assertEquals("فعلا", PersianNumerals.normalizeForSearch("فعلاً"))
    assertEquals("تاثیری", PersianNumerals.normalizeForSearch("تأثیری"))
    assertEquals("مومنی", PersianNumerals.normalizeForSearch("مؤمنی"))
    assertEquals("آیین", PersianNumerals.normalizeForSearch("آئین"))
    assertEquals("شاخه", PersianNumerals.normalizeForSearch("شاخۀ"))
    assertEquals("شاخه", PersianNumerals.normalizeForSearch("شاخهٔ"))

    assertEquals(
      PersianNumerals.normalizeCompact("می رود"),
      PersianNumerals.normalizeCompact("می‌رود")
    )
    assertEquals(
      PersianNumerals.normalizeCompact("می رود"),
      PersianNumerals.normalizeCompact("میرود")
    )
    assertEquals(
      PersianNumerals.normalizeCompact("آسمان"),
      PersianNumerals.normalizeCompact("اسمان")
    )
    assertEquals(
      PersianNumerals.normalizeCompact("صاحب دلان"),
      PersianNumerals.normalizeCompact("صاحبدلان")
    )
  }
}
