package com.example.util

object PersianNumerals {
    private val englishDigits = charArrayOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9')
    private val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    fun toPersian(input: Int): String = toPersian(input.toString())

    fun toPersian(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            val enIdx = englishDigits.indexOf(ch)
            val arIdx = arabicDigits.indexOf(ch)
            when {
                enIdx >= 0 -> sb.append(persianDigits[enIdx])
                arIdx >= 0 -> sb.append(persianDigits[arIdx])
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toEnglishDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            val faIdx = persianDigits.indexOf(ch)
            val arIdx = arabicDigits.indexOf(ch)
            when {
                faIdx >= 0 -> sb.append(englishDigits[faIdx])
                arIdx >= 0 -> sb.append(englishDigits[arIdx])
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun normalizeForSearch(text: String): String {
        return toEnglishDigits(text)
            .replace('ي', 'ی')
            .replace('ك', 'ک')
            .replace("\u200C", " ")
            .replace("ٔ", "")
            .trim()
    }
}
