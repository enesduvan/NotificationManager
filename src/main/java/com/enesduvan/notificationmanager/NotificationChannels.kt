package com.enesduvan.notificationmanager

/**
 * Standart bildirim kanalları, sabit ID'ler ve bildirim etkileşim anahtarları.
 */
object NotificationChannels {
    const val CHANNEL_GENERAL = "app_general_notifications"
    const val CHANNEL_SCREENSHOT_ANALYSIS = "app_screenshot_analysis"
    const val CHANNEL_GALLERY_SYNC = "app_gallery_sync"
    const val CHANNEL_MONITORING_SERVICE = "app_monitoring_service"
    const val CHANNEL_SMART_REMINDERS = "app_smart_reminders"

    const val NOTIFICATION_ID_MONITORING = 1001
    const val NOTIFICATION_ID_GALLERY_SYNC = 1002
    const val NOTIFICATION_ID_SCREENSHOT_BASE = 2000

    const val EXTRA_OPEN_SCREENSHOT_ID = "extra_open_screenshot_id"
    const val EXTRA_ACTION_COPY_SCREENSHOT_ID = "extra_action_copy_screenshot_id"
    const val EXTRA_ACTION_COPY_PREVIEW_TEXT = "extra_action_copy_preview_text"
    const val ACTION_COPY_SCREENSHOT_TEXT = "com.enesduvan.notificationmanager.ACTION_COPY_SCREENSHOT_TEXT"
}
