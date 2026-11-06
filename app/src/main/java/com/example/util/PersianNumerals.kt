package com.example.util

object PersianNumerals {
    fun toPersian(input: Int): String = toPersian(input.toString())

    fun toPersian(input: String): String {
        if (input.isEmpty()) return input
        val sb = StringBuilder(input.length)
        for (i in 0 until input.length) {
            val ch = input[i]
            when (ch) {
                in '0'..'9' -> sb.append(('۰'.code + (ch.code - '0'.code)).toChar())
                in '٠'..'٩' -> sb.append(('۰'.code + (ch.code - '٠'.code)).toChar())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toEnglishDigits(input: String): String {
        if (input.isEmpty()) return input
        val sb = StringBuilder(input.length)
        for (i in 0 until input.length) {
            val ch = input[i]
            when (ch) {
                in '۰'..'۹' -> sb.append(('0'.code + (ch.code - '۰'.code)).toChar())
                in '٠'..'٩' -> sb.append(('0'.code + (ch.code - '٠'.code)).toChar())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun normalizeForSearch(text: String): String {
        if (text.isEmpty()) return ""
        val sb = StringBuilder(text.length)
        for (i in 0 until text.length) {
            when (val ch = text[i]) {
                in '۰'..'۹' -> sb.append(('0'.code + (ch.code - '۰'.code)).toChar())
                in '٠'..'٩' -> sb.append(('0'.code + (ch.code - '٠'.code)).toChar())
                'ي' -> sb.append('ی')
                'ك' -> sb.append('ک')
                '\u200C' -> sb.append(' ')
                'ٔ' -> { /* skip hamza above */ }
                else -> sb.append(ch)
            }
        }
        return sb.toString().trim()
    }
}
