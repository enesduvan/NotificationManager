package com.enesduvan.notificationmanager

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScreenshotNotificationFormatterTest {

    @Test
    fun formatsTurkishCategoryAndTextCleanly() {
        val formatted = ScreenshotNotificationFormatter.format(
            categoryLabel = "Faturalar ve Ödemeler",
            extractedText = "E-ARŞİV FATURA\nSon ödeme tarihi: 15.12.2026\nTutar: 2.400,00 TL",
            highlightSummary = "2.400,00 TL • 15.12.2026",
            topSuggestionTitle = "Fatura ödemesini hatırlat",
            languageTag = "tr"
        )

        assertEquals("Kategori: Faturalar ve Ödemeler", formatted.title)
        assertTrue(formatted.compactBody.startsWith("Metin: E-ARŞİV FATURA"))
        assertTrue(formatted.expandedBody.contains("Kategori: Faturalar ve Ödemeler"))
        assertTrue(formatted.expandedBody.contains("Metin: E-ARŞİV FATURA"))
        assertTrue(formatted.expandedBody.contains("Özet: 2.400,00 TL • 15.12.2026"))
        assertTrue(formatted.expandedBody.contains("Öneri: Fatura ödemesini hatırlat"))
    }

    @Test
    fun formatsEnglishCategoryAndTextCleanly() {
        val formatted = ScreenshotNotificationFormatter.format(
            categoryLabel = "Travel & Transport",
            extractedText = "Boarding Pass IST -> AYT Gate 214",
            languageTag = "en"
        )

        assertEquals("Category: Travel & Transport", formatted.title)
        assertEquals("Text: Boarding Pass IST -> AYT Gate 214", formatted.compactBody)
        assertTrue(formatted.expandedBody.contains("Category: Travel & Transport"))
        assertTrue(formatted.expandedBody.contains("Text: Boarding Pass IST -> AYT Gate 214"))
    }

    @Test
    fun handlesEmptyOcrTextGracefully() {
        val trFormatted = ScreenshotNotificationFormatter.format(
            categoryLabel = "Diğer",
            extractedText = "   \n  ",
            languageTag = "tr"
        )
        assertEquals("Kategori: Diğer", trFormatted.title)
        assertEquals("Metin: Okunabilir metin tespit edilmedi", trFormatted.compactBody)

        val enFormatted = ScreenshotNotificationFormatter.format(
            categoryLabel = "Other",
            extractedText = "",
            languageTag = "en"
        )
        assertEquals("Category: Other", enFormatted.title)
        assertEquals("Text: No readable text detected", enFormatted.compactBody)
    }

    @Test
    fun masksCardNumberAndCvvWhilePreservingNormalAmounts() {
        val formatted = ScreenshotNotificationFormatter.format(
            categoryLabel = "Faturalar ve Ödemeler",
            extractedText = "Kart: 4543 6000 1234 5678 CVV: 987 Tutar: 1.250 TL",
            languageTag = "tr"
        )

        assertFalse(formatted.compactBody.contains("4543 6000 1234 5678"))
        assertFalse(formatted.compactBody.contains("987"))
        assertTrue(formatted.compactBody.contains("[kart bilgisi]"))
        assertTrue(formatted.compactBody.contains("1.250 TL"))
    }

    @Test
    fun truncatesLongOcrTextWithEllipsis() {
        val longText = "A".repeat(400)
        val formatted = ScreenshotNotificationFormatter.format(
            categoryLabel = "Notlar",
            extractedText = longText,
            languageTag = "tr"
        )

        assertTrue(formatted.compactBody.endsWith("…"))
        assertTrue(formatted.compactBody.length <= 100)
        assertTrue(formatted.expandedBody.contains("…"))
    }
}
