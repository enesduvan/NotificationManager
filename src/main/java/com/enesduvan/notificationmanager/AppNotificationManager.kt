package com.enesduvan.notificationmanager

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import androidx.annotation.DrawableRes
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import java.util.Locale

/**
 * Android uygulamaları için merkezi, izin-farkında bildirim yöneticisi.
 * Genel bildirimler, ekran görüntüsü analiz bildirimleri, galeri senkronizasyonu,
 * ön plan servis bildirimi ve hatırlatıcı bildirimlerini tek noktadan yönetir.
 */
object AppNotificationManager {

    /**
     * Kütüphanenin tüm standart bildirim kanallarını idempotent olarak oluşturur.
     */
    fun ensureChannels(
        context: Context,
        languageTag: String = Locale.getDefault().language
    ) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        val isEnglish = languageTag.lowercase().startsWith("en")

        val channels = listOf(
            NotificationChannel(
                NotificationChannels.CHANNEL_GENERAL,
                if (isEnglish) "General Notifications" else "Genel Bildirimler",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = if (isEnglish) {
                    "Standard application notifications"
                } else {
                    "Standart uygulama bildirimleri"
                }
            },
            NotificationChannel(
                NotificationChannels.CHANNEL_SCREENSHOT_ANALYSIS,
                if (isEnglish) "Screenshot Analysis" else "Ekran Görüntüsü Analizi",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = if (isEnglish) {
                    "Instant category and text alerts when a screenshot is captured"
                } else {
                    "Ekran görüntüsü alındığında kategori ve metin bildirimleri"
                }
                lockscreenVisibility = Notification.VISIBILITY_PRIVATE
            },
            NotificationChannel(
                NotificationChannels.CHANNEL_GALLERY_SYNC,
                if (isEnglish) "Gallery Sync" else "Galeri Senkronizasyonu",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = if (isEnglish) {
                    "Progress and summary for scanning screenshots from gallery"
                } else {
                    "Galerideki ekran görüntülerini tarama durumu ve özeti"
                }
                setShowBadge(false)
            },
            NotificationChannel(
                NotificationChannels.CHANNEL_MONITORING_SERVICE,
                if (isEnglish) "Auto-Detection Service" else "Otomatik Algılama Servisi",
                NotificationManager.IMPORTANCE_MIN
            ).apply {
                description = if (isEnglish) {
                    "Keeps background monitoring active for newly captured items"
                } else {
                    "Yeni ekran görüntülerini anlık algılamak için arka plan dinleyicisi"
                }
                setShowBadge(false)
            },
            NotificationChannel(
                NotificationChannels.CHANNEL_SMART_REMINDERS,
                if (isEnglish) "Reminders" else "Hatırlatıcılar",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = if (isEnglish) {
                    "Scheduled reminder notifications"
                } else {
                    "Planlanmış hatırlatıcı bildirimleri"
                }
                lockscreenVisibility = Notification.VISIBILITY_PRIVATE
            }
        )

        manager.createNotificationChannels(channels)
    }

    /**
     * Genel amaçlı basit veya genişletilebilir bildirim gösterir.
     */
    fun showSimpleNotification(
        context: Context,
        payload: SimpleNotificationPayload
    ): Boolean {
        if (!NotificationPermissionHelper.hasNotificationPermission(context)) return false
        ensureChannels(context, payload.languageTag)

        val builder = NotificationCompat.Builder(context, payload.channelId)
            .setSmallIcon(payload.smallIconRes)
            .setContentTitle(payload.title)
            .setContentText(payload.body)
            .setAutoCancel(payload.autoCancel)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)

        payload.expandedBody?.takeIf { it.isNotBlank() }?.let { bigText ->
            builder.setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
        }
        payload.contentIntent?.let { builder.setContentIntent(it) }

        return notifySafely(context, payload.notificationId, builder.build())
    }

    /**
     * Yeni ekran görüntüsü alındığında kategori ve tanınan metni içeren etkileşimli bildirim gönderir.
     */
    fun showScreenshotAnalyzedNotification(
        context: Context,
        payload: ScreenshotNotificationPayload
    ): Boolean {
        if (!NotificationPermissionHelper.hasNotificationPermission(context)) return false
        ensureChannels(context, payload.languageTag)

        val isEnglish = payload.languageTag.lowercase().startsWith("en")
        val formatted = ScreenshotNotificationFormatter.format(
            categoryLabel = payload.categoryLabel,
            extractedText = payload.extractedText,
            highlightSummary = payload.highlightSummary,
            topSuggestionTitle = payload.topSuggestionTitle,
            languageTag = payload.languageTag
        )

        val builder = NotificationCompat.Builder(context, NotificationChannels.CHANNEL_SCREENSHOT_ANALYSIS)
            .setSmallIcon(payload.smallIconRes)
            .setContentTitle(formatted.title)
            .setContentText(formatted.compactBody)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .setBigContentTitle(formatted.title)
                    .bigText(formatted.expandedBody)
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setAutoCancel(true)

        payload.contentIntent?.let { builder.setContentIntent(it) }

        if (payload.copyTextIntent != null && payload.extractedText.isNotBlank()) {
            builder.addAction(
                0,
                if (isEnglish) "Copy Text" else "Metni Kopyala",
                payload.copyTextIntent
            )
        }

        if (payload.contentIntent != null) {
            builder.addAction(
                0,
                if (isEnglish) "Inspect" else "İncele",
                payload.contentIntent
            )
        }

        return notifySafely(context, payload.notificationId, builder.build())
    }

    /**
     * Galeri senkronizasyonu devam ederken ilerleme bildirimi gösterir.
     */
    fun showGallerySyncProgress(
        context: Context,
        payload: GallerySyncProgressPayload
    ): Boolean {
        if (!NotificationPermissionHelper.hasNotificationPermission(context)) return false
        ensureChannels(context, payload.languageTag)

        val isEnglish = payload.languageTag.lowercase().startsWith("en")
        val title = if (isEnglish) "Scanning gallery screenshots…" else "Galeri ekran görüntüleri taranıyor…"
        val body = if (isEnglish) {
            "${payload.scannedCount}/${payload.totalCount} checked • ${payload.newlyAddedCount} new"
        } else {
            "${payload.scannedCount}/${payload.totalCount} kontrol edildi • ${payload.newlyAddedCount} yeni"
        }

        val builder = NotificationCompat.Builder(context, NotificationChannels.CHANNEL_GALLERY_SYNC)
            .setSmallIcon(payload.smallIconRes)
            .setContentTitle(title)
            .setContentText(body)
            .setOnlyAlertOnce(true)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setProgress(payload.totalCount.coerceAtLeast(1), payload.scannedCount.coerceAtLeast(0), payload.totalCount <= 0)

        payload.contentIntent?.let { builder.setContentIntent(it) }

        return notifySafely(context, NotificationChannels.NOTIFICATION_ID_GALLERY_SYNC, builder.build())
    }

    /**
     * Galeri senkronizasyonu tamamlandığında özet bildirim gösterir.
     */
    fun showGallerySyncComplete(
        context: Context,
        payload: GallerySyncCompletePayload
    ): Boolean {
        if (!NotificationPermissionHelper.hasNotificationPermission(context)) return false
        ensureChannels(context, payload.languageTag)

        val isEnglish = payload.languageTag.lowercase().startsWith("en")
        val title = if (isEnglish) "Gallery Sync Complete" else "Galeri Senkronizasyonu Tamamlandı"
        val body = when {
            payload.totalFound == 0 && isEnglish -> "No screenshots were found in your gallery."
            payload.totalFound == 0 -> "Galeride ekran görüntüsü bulunamadı."
            payload.newlyAddedCount == 0 && isEnglish ->
                "All ${payload.totalFound} screenshots are already up to date."
            payload.newlyAddedCount == 0 ->
                "Tüm ${payload.totalFound} ekran görüntüsü zaten güncel."
            isEnglish ->
                "${payload.newlyAddedCount} new screenshots analyzed (${payload.skippedExistingCount} already indexed)."
            else ->
                "${payload.newlyAddedCount} yeni ekran görüntüsü analiz edildi (${payload.skippedExistingCount} mevcut atlandı)."
        }

        val builder = NotificationCompat.Builder(context, NotificationChannels.CHANNEL_GALLERY_SYNC)
            .setSmallIcon(payload.smallIconRes)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setOngoing(false)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)

        payload.contentIntent?.let { builder.setContentIntent(it) }

        return notifySafely(context, NotificationChannels.NOTIFICATION_ID_GALLERY_SYNC, builder.build())
    }

    fun cancelGallerySyncNotification(context: Context) {
        cancelNotification(context, NotificationChannels.NOTIFICATION_ID_GALLERY_SYNC)
    }

    fun cancelNotification(context: Context, notificationId: Int) {
        try {
            NotificationManagerCompat.from(context).cancel(notificationId)
        } catch (_: Exception) {
            // Bildirim iptal edilemezse sessizce çık
        }
    }

    /**
     * Arka planda ekran görüntüsü dinleyen ön plan servisi için sessiz durum bildirimi oluşturur.
     */
    fun buildMonitoringForegroundNotification(
        context: Context,
        @DrawableRes smallIconRes: Int,
        contentIntent: PendingIntent? = null,
        title: String? = null,
        body: String? = null,
        languageTag: String = Locale.getDefault().language
    ): Notification {
        ensureChannels(context, languageTag)
        val isEnglish = languageTag.lowercase().startsWith("en")

        val resolvedTitle = title?.takeIf { it.isNotBlank() }
            ?: if (isEnglish) "Auto-Detect Active" else "Otomatik Algılama Aktif"
        val resolvedBody = body?.takeIf { it.isNotBlank() }
            ?: if (isEnglish) {
                "New screenshots are analyzed automatically on-device"
            } else {
                "Yeni ekran görüntüleri cihazınızda otomatik analiz edilir"
            }

        val builder = NotificationCompat.Builder(context, NotificationChannels.CHANNEL_MONITORING_SERVICE)
            .setSmallIcon(smallIconRes)
            .setContentTitle(resolvedTitle)
            .setContentText(resolvedBody)
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_DEFERRED)

        contentIntent?.let { builder.setContentIntent(it) }
        return builder.build()
    }

    /**
     * Planlanmış hatırlatıcı bildirimi gösterir.
     */
    fun showReminderNotification(
        context: Context,
        reminderId: Long,
        title: String,
        body: String,
        @DrawableRes smallIconRes: Int,
        contentIntent: PendingIntent? = null,
        languageTag: String = Locale.getDefault().language
    ): Boolean {
        if (!NotificationPermissionHelper.hasNotificationPermission(context)) return false
        ensureChannels(context, languageTag)

        val builder = NotificationCompat.Builder(context, NotificationChannels.CHANNEL_SMART_REMINDERS)
            .setSmallIcon(smallIconRes)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setAutoCancel(true)

        contentIntent?.let { builder.setContentIntent(it) }

        val notificationId = (reminderId and 0x7FFFFFFF).toInt().coerceAtLeast(1)
        return notifySafely(context, notificationId, builder.build())
    }

    private fun notifySafely(context: Context, id: Int, notification: Notification): Boolean {
        return try {
            NotificationManagerCompat.from(context).notify(id, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }
}
