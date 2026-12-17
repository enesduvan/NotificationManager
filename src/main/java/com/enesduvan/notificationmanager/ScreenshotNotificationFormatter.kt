package com.enesduvan.notificationmanager

/**
 * Ekran görüntüsü analiz sonuçlarını bildirimlerde okunabilir ve güvenli biçimde
 * ("Kategori: ... / Metin: ...") düzenler.
 */
object ScreenshotNotificationFormatter {

    private const val COMPACT_TEXT_LIMIT = 90
    private const val EXPANDED_TEXT_LIMIT = 280

    private val RAW_CARD_NUMBER_REGEX = Regex("""(?<!\d)(?:\d{4}[\s\-]?){3}\d{4}(?!\d)""")
    private val CVV_REGEX = Regex("""\b(?:cvv|cvc|cvv2)[\s:]*\d{3,4}\b""", RegexOption.IGNORE_CASE)
    private val LABELED_TCKN_REGEX = Regex(
        """\b(?:t\.?c\.?\s*(?:kimlik)?\s*(?:no|numarası|numarasi)?|tckn)[\s:]*([1-9]\d{10})\b""",
        RegexOption.IGNORE_CASE
    )
    private val MULTISPACE_REGEX = Regex("""\s+""")

    fun format(
        categoryLabel: String,
        extractedText: String,
        highlightSummary: String? = null,
        topSuggestionTitle: String? = null,
        languageTag: String = "tr"
    ): FormattedScreenshotNotification {
        val isEnglish = languageTag.lowercase().startsWith("en")
        val safeCategory = categoryLabel.trim().ifEmpty {
            if (isEnglish) "Other" else "Diğer"
        }

        val cleanedText = sanitizeAndNormalize(extractedText, isEnglish)
        val hasText = cleanedText.isNotEmpty()

        val title = if (isEnglish) {
            "Category: $safeCategory"
        } else {
            "Kategori: $safeCategory"
        }

        val compactBody = when {
            hasText && isEnglish -> "Text: ${truncate(cleanedText, COMPACT_TEXT_LIMIT)}"
            hasText -> "Metin: ${truncate(cleanedText, COMPACT_TEXT_LIMIT)}"
            isEnglish -> "Text: No readable text detected"
            else -> "Metin: Okunabilir metin tespit edilmedi"
        }

        val expandedLines = buildList {
            add(title)
            if (hasText) {
                val textPrefix = if (isEnglish) "Text" else "Metin"
                add("$textPrefix: ${truncate(cleanedText, EXPANDED_TEXT_LIMIT)}")
            } else {
                add(if (isEnglish) "Text: No readable text detected" else "Metin: Okunabilir metin tespit edilmedi")
            }

            val cleanHighlight = highlightSummary?.let { sanitizeAndNormalize(it, isEnglish) }.orEmpty()
            if (cleanHighlight.isNotEmpty() && !cleanedText.equals(cleanHighlight, ignoreCase = true)) {
                val summaryPrefix = if (isEnglish) "Details" else "Özet"
                add("$summaryPrefix: ${truncate(cleanHighlight, 100)}")
            }

            val cleanSuggestion = topSuggestionTitle?.let { sanitizeAndNormalize(it, isEnglish) }.orEmpty()
            if (cleanSuggestion.isNotEmpty()) {
                val suggestionPrefix = if (isEnglish) "Suggestion" else "Öneri"
                add("$suggestionPrefix: ${truncate(cleanSuggestion, 110)}")
            }
        }

        return FormattedScreenshotNotification(
            title = title,
            compactBody = compactBody,
            expandedBody = expandedLines.joinToString("\n")
        )
    }

    internal fun sanitizeAndNormalize(raw: String, isEnglish: Boolean): String {
        if (raw.isBlank()) return ""
        var text = raw
        text = RAW_CARD_NUMBER_REGEX.replace(text, if (isEnglish) "[card]" else "[kart bilgisi]")
        text = CVV_REGEX.replace(text, "")
        text = LABELED_TCKN_REGEX.replace(text, if (isEnglish) "[ID]" else "[kimlik bilgisi]")
        return MULTISPACE_REGEX.replace(text, " ").trim()
    }

    private fun truncate(text: String, maxLength: Int): String {
        if (text.length <= maxLength) return text
        val sliced = text.substring(0, maxLength - 1).trimEnd()
        return "$sliced…"
    }
}
