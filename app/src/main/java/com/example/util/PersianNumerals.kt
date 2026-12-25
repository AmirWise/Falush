package com.example.util

object PersianNumerals {
    private const val CACHE_LIMIT = 500
    private val cachedPersianNumbers = Array(CACHE_LIMIT + 1) { index ->
        formatPersian(index.toString())
    }

    fun toPersian(input: Int): String {
        if (input in 0..CACHE_LIMIT) {
            return cachedPersianNumbers[input]
        }
        return formatPersian(input.toString())
    }

    fun toPersian(input: String): String = formatPersian(input)

    private fun formatPersian(input: String): String {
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

    fun appendNormalized(sb: StringBuilder, text: String) {
        var prevSpace = sb.isEmpty() || sb[sb.length - 1] == ' '
        for (i in 0 until text.length) {
            when (val ch = text[i]) {
                in '۰'..'۹' -> {
                    sb.append(('0'.code + (ch.code - '۰'.code)).toChar())
                    prevSpace = false
                }
                in '٠'..'٩' -> {
                    sb.append(('0'.code + (ch.code - '٠'.code)).toChar())
                    prevSpace = false
                }
                'ي', 'ى', 'ئ' -> {
                    sb.append('ی')
                    prevSpace = false
                }
                'ك' -> {
                    sb.append('ک')
                    prevSpace = false
                }
                'ۀ', 'ة' -> {
                    sb.append('ه')
                    prevSpace = false
                }
                'أ', 'إ', 'ٱ' -> {
                    sb.append('ا')
                    prevSpace = false
                }
                'ؤ' -> {
                    sb.append('و')
                    prevSpace = false
                }
                in '\u064B'..'\u065F', '\u0670', '\u0640', '\u200D', '\uFEFF' -> {
                    // Strip Arabic diacritics (including tanwin/fathatan & hamza above), tatweel, ZWJ, BOM
                }
                '\u200C', ' ', '\n', '\r', '\t', '،', '؛', '؟', '.', '!', ':', '(', ')', '«', '»' -> {
                    if (!prevSpace) {
                        sb.append(' ')
                        prevSpace = true
                    }
                }
                else -> {
                    sb.append(ch)
                    prevSpace = false
                }
            }
        }
        if (sb.isNotEmpty() && sb[sb.length - 1] == ' ') {
            sb.setLength(sb.length - 1)
        }
    }

    fun normalizeForSearch(text: String): String {
        if (text.isEmpty()) return ""
        val sb = StringBuilder(text.length)
        appendNormalized(sb, text)
        return sb.toString().trim()
    }

    /**
     * Produces a space-stripped, Alef-madda-folded string for matching Persian compounds
     * written without ZWNJ/space (e.g. "میرود" -> "می رود") and keyboard Alef variants ("اسمان" -> "آسمان").
     */
    fun normalizeCompact(text: String): String {
        if (text.isEmpty()) return ""
        val normalized = normalizeForSearch(text)
        if (normalized.isEmpty()) return ""
        val sb = StringBuilder(normalized.length)
        for (i in 0 until normalized.length) {
            when (val ch = normalized[i]) {
                'آ' -> sb.append('ا')
                'ء', ' ' -> { /* strip standalone hamza and spaces */ }
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }
}
