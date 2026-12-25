package com.example.model

import androidx.compose.runtime.Immutable
import com.example.util.PersianNumerals

@Immutable
data class Couplet(
    val m1: String,
    val m2: String
)

@Immutable
data class GhazalSummary(
    val id: Int,
    val numberFa: String,
    val title: String,
    val coupletsCountFa: String,
    val previewVerse: String
)

@Immutable
data class Ghazal(
    val id: Int,
    val numberFa: String,
    val title: String,
    val firstLine: String,
    val couplets: List<Couplet>,
    val tafsir: String,
    val searchIndexText: String = ""
) {
    val coupletsCountFa: String = PersianNumerals.toPersian(couplets.size)
    val previewVerse: String = couplets.firstOrNull()?.let { "${it.m1} • ${it.m2}" }.orEmpty()

    fun toSummary(): GhazalSummary = GhazalSummary(
        id = id,
        numberFa = numberFa,
        title = title,
        coupletsCountFa = coupletsCountFa,
        previewVerse = previewVerse
    )

    fun formatPoemOnly(): String {
        val sb = StringBuilder(couplets.size * 96 + title.length + 64)
        sb.append(title).append('\n')
        sb.append("────────────────────\n")
        for (i in couplets.indices) {
            val couplet = couplets[i]
            sb.append(couplet.m1).append('\n')
            if (couplet.m2.isNotBlank()) {
                sb.append(couplet.m2).append('\n')
            }
            sb.append('\n')
        }
        sb.append("— دیوان خواجه شمس‌الدین محمد حافظ شیرازی")
        return sb.toString().trim()
    }

    fun formatTafsirOnly(): String {
        val trimmedTafsir = tafsir.trim()
        val sb = StringBuilder(trimmedTafsir.length + title.length * 2 + 80)
        sb.append("تفسیر ").append(title).append('\n')
        sb.append("────────────────────\n")
        sb.append(trimmedTafsir).append("\n\n")
        sb.append("— فال حافظ شیرازی (").append(title).append(')')
        return sb.toString().trim()
    }

    fun formatFullFal(): String {
        val trimmedTafsir = tafsir.trim()
        val sb = StringBuilder(couplets.size * 96 + trimmedTafsir.length + title.length + 128)
        sb.append("✦ فال حافظ شیرازی — ").append(title).append(" ✦\n")
        sb.append("════════════════════\n\n")
        for (i in couplets.indices) {
            val couplet = couplets[i]
            sb.append(couplet.m1).append('\n')
            if (couplet.m2.isNotBlank()) {
                sb.append(couplet.m2).append('\n')
            }
            sb.append('\n')
        }
        sb.append("─── تفسیر و تأویل فال ───\n")
        sb.append(trimmedTafsir).append("\n\n")
        sb.append("— دیوان کامل حافظ شیرازی")
        return sb.toString().trim()
    }
}
