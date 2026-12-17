package com.enesduvan.notificationmanager

import android.app.PendingIntent
import androidx.annotation.DrawableRes

/**
 * Cihaz medya / galeri erişim düzeyi.
 */
enum class MediaAccessLevel {
    FULL,
    PARTIAL,
    DENIED
}

/**
 * Herhangi bir Android uygulamasında genel amaçlı bildirim göstermek için kullanılan veri modeli.
 */
data class SimpleNotificationPayload(
    val notificationId: Int,
    val title: String,
    val body: String,
    @param:DrawableRes val smallIconRes: Int,
    val channelId: String = NotificationChannels.CHANNEL_GENERAL,
    val expandedBody: String? = null,
    val contentIntent: PendingIntent? = null,
    val autoCancel: Boolean = true,
    val languageTag: String = "tr"
)

/**
 * Yeni tespit edilip analiz edilen ekran görüntüsü için bildirim verisi.
 */
data class ScreenshotNotificationPayload(
    val screenshotId: String,
    val categoryLabel: String,
    val extractedText: String,
    @param:DrawableRes val smallIconRes: Int,
    val highlightSummary: String? = null,
    val topSuggestionTitle: String? = null,
    val confidencePercent: Int? = null,
    val contentIntent: PendingIntent? = null,
    val copyTextIntent: PendingIntent? = null,
    val languageTag: String = "tr",
    val notificationId: Int = resolveNotificationId(screenshotId)
) {
    companion object {
        fun resolveNotificationId(screenshotId: String): Int {
            val numeric = screenshotId.toIntOrNull()
            return if (numeric != null && numeric > 0) {
                NotificationChannels.NOTIFICATION_ID_SCREENSHOT_BASE + (numeric % 50_000)
            } else {
                NotificationChannels.NOTIFICATION_ID_SCREENSHOT_BASE +
                    ((screenshotId.hashCode() and 0x7FFFFFFF) % 50_000)
            }
        }
    }
}

/**
 * Bildirimde gösterilmek üzere biçimlendirilmiş başlık, özet ve genişletilmiş metin.
 */
data class FormattedScreenshotNotification(
    val title: String,
    val compactBody: String,
    val expandedBody: String
)

/**
 * Galeri senkronizasyonu devam ederken gösterilen ilerleme bildirimi verisi.
 */
data class GallerySyncProgressPayload(
    val scannedCount: Int,
    val totalCount: Int,
    val newlyAddedCount: Int,
    @param:DrawableRes val smallIconRes: Int,
    val contentIntent: PendingIntent? = null,
    val languageTag: String = "tr"
)

/**
 * Galeri senkronizasyonu tamamlandığında gösterilen özet bildirimi verisi.
 */
data class GallerySyncCompletePayload(
    val totalFound: Int,
    val newlyAddedCount: Int,
    val skippedExistingCount: Int,
    val failedCount: Int = 0,
    @param:DrawableRes val smallIconRes: Int,
    val contentIntent: PendingIntent? = null,
    val languageTag: String = "tr"
)
