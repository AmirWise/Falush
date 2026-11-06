package com.example.model

import androidx.compose.runtime.Immutable
import com.example.util.PersianNumerals

@Immutable
data class Couplet(
    val m1: String,
    val m2: String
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

    fun formatPoemOnly(): String {
        val sb = StringBuilder()
        sb.append(title).append("\n")
        sb.append("────────────────────\n")
        couplets.forEach { couplet ->
            sb.append(couplet.m1).append("\n")
            if (couplet.m2.isNotBlank()) {
                sb.append(couplet.m2).append("\n")
            }
            sb.append("\n")
        }
        sb.append("— دیوان خواجه شمس‌الدین محمد حافظ شیرازی")
        return sb.toString().trim()
    }

    fun formatTafsirOnly(): String {
        val sb = StringBuilder()
        sb.append("تفسیر ").append(title).append("\n")
        sb.append("────────────────────\n")
        sb.append(tafsir.trim()).append("\n\n")
        sb.append("— فال حافظ شیرازی (").append(title).append(")")
        return sb.toString().trim()
    }

    fun formatFullFal(): String {
        val sb = StringBuilder()
        sb.append("✦ فال حافظ شیرازی — ").append(title).append(" ✦\n")
        sb.append("════════════════════\n\n")
        couplets.forEach { couplet ->
            sb.append(couplet.m1).append("\n")
            if (couplet.m2.isNotBlank()) {
                sb.append(couplet.m2).append("\n")
            }
            sb.append("\n")
        }
        sb.append("─── تفسیر و تأویل فال ───\n")
        sb.append(tafsir.trim()).append("\n\n")
        sb.append("— دیوان کامل حافظ شیرازی")
        return sb.toString().trim()
    }
}
