# NotificationManager

[![JitPack](https://jitpack.io/v/enesduvan/NotificationManager.svg)](https://jitpack.io/#enesduvan/NotificationManager)
![Min SDK](https://img.shields.io/badge/Min%20SDK-29-brightgreen)
![Kotlin](https://img.shields.io/badge/Kotlin-AndroidX-7F52FF)
![License](https://img.shields.io/badge/License-MIT-blue)

Android uygulamaları için **kanal yönetimi**, **bildirim ve medya/galeri izin yardımcıları**, **hassas veri maskelemeli akıllı metin biçimlendirme** ve **hazır bildirim şablonları** sunan hafif, modüler Kotlin kütüphanesi.

## Özellikler

- **Otomatik Kanal Kurulumu:** Genel bildirimler, ekran görüntüsü analizi, galeri senkronizasyonu, arka plan dinleyici servisi ve hatırlatıcı kanallarını tek çağrıyla oluşturur (`AppNotificationManager.ensureChannels()`).
- **İzin Yönetimi (`NotificationPermissionHelper`):**
  - Android 13+ (`POST_NOTIFICATIONS`) çalışma zamanı ve sistem kanal kontrolü
  - Android 10–15+ (`READ_EXTERNAL_STORAGE`, `READ_MEDIA_IMAGES`, `READ_MEDIA_VISUAL_USER_SELECTED`) tam / kısmi / reddedilmiş galeri erişim düzeyi tespiti (`MediaAccessLevel`)
  - Sistem bildirim ayarları ve uygulama detayları ekranına tek satırla yönlendirme
- **Güvenli Bildirim Biçimlendirici (`ScreenshotNotificationFormatter`):**
  - Türkçe (`Kategori: ...` / `Metin: ...`) ve İngilizce (`Category: ...` / `Text: ...`) desteği
  - Ham 16 haneli kart numarası, CVV ve T.C. kimlik numarası gibi hassas verileri bildirimde otomatik maskeler
- **Hazır Bildirim Akışları:**
  - Genel bildirim (`showSimpleNotification`)
  - Kategori + metin + hızlı kopyala/incele aksiyonlu bildirim (`showScreenshotAnalyzedNotification`)
  - İlerleme çubuklu galeri senkronizasyonu (`showGallerySyncProgress` / `showGallerySyncComplete`)
  - Sessiz ön plan servis bildirimi (`buildMonitoringForegroundNotification`)
  - Gizlilik korumalı hatırlatıcı bildirimi (`showReminderNotification`)

---

## Kurulum (JitPack)

### 1. `settings.gradle.kts` dosyasına JitPack deposunu ekleyin

```kotlin
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}
```

### 2. Modül düzeyindeki `build.gradle.kts` dosyasına bağımlılığı ekleyin

```kotlin
dependencies {
    implementation("com.github.enesduvan:NotificationManager:1.0.0")
}
```

> **Groovy (`build.gradle`) kullanıyorsanız:**
> ```groovy
> implementation 'com.github.enesduvan:NotificationManager:1.0.0'
> ```

---

## Hızlı Kullanım

### 1. Uygulama başlangıcında kanalları hazırlama

```kotlin
AppNotificationManager.ensureChannels(context)
```

### 2. Bildirim ve galeri izinlerini kontrol etme

```kotlin
val hasNotifPerm = NotificationPermissionHelper.hasNotificationPermission(context)
val mediaAccess: MediaAccessLevel = NotificationPermissionHelper.getMediaAccessLevel(context)

// İzin istemek için gerekli galeri izin dizisi (API seviyesine göre otomatik seçilir)
val galleryPerms: Array<String> = NotificationPermissionHelper.requiredGalleryPermissions()

// Sistem ayarlarına yönlendirme
NotificationPermissionHelper.openNotificationSettings(context)
NotificationPermissionHelper.openAppDetailsSettings(context)
```

### 3. Genel bildirim gönderme

```kotlin
AppNotificationManager.showSimpleNotification(
    context = context,
    payload = SimpleNotificationPayload(
        notificationId = 100,
        title = "İşlem Tamamlandı",
        body = "Verileriniz başarıyla senkronize edildi.",
        smallIconRes = R.drawable.ic_notification
    )
)
```

### 4. Kategori ve metin içeren ekran görüntüsü bildirimi

```kotlin
AppNotificationManager.showScreenshotAnalyzedNotification(
    context = context,
    payload = ScreenshotNotificationPayload(
        screenshotId = "42",
        categoryLabel = "Faturalar ve Ödemeler",
        extractedText = "Son ödeme tarihi: 15.12.2026 - Tutar: 2.400,00 TL",
        highlightSummary = "2.400,00 TL • 15.12.2026",
        smallIconRes = R.drawable.ic_scan_frame,
        contentIntent = openDetailPendingIntent,
        copyTextIntent = copyTextPendingIntent,
        languageTag = "tr"
    )
)
```

### 5. Galeri senkronizasyonu ilerleme ve özet bildirimi

```kotlin
AppNotificationManager.showGallerySyncProgress(
    context = context,
    payload = GallerySyncProgressPayload(
        scannedCount = 12,
        totalCount = 40,
        newlyAddedCount = 5,
        smallIconRes = R.drawable.ic_scan_frame,
        languageTag = "tr"
    )
)

AppNotificationManager.showGallerySyncComplete(
    context = context,
    payload = GallerySyncCompletePayload(
        totalFound = 40,
        newlyAddedCount = 8,
        skippedExistingCount = 32,
        smallIconRes = R.drawable.ic_scan_frame,
        languageTag = "tr"
    )
)
```

---

## Manifest İzinleri (Uygulamanızda)

Kullandığınız özelliklere göre uygulamanızın `AndroidManifest.xml` dosyasına ilgili izinleri ekleyin:

```xml
<!-- Bildirim göndermek için (Android 13+) -->
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />

<!-- Galeri / ekran görüntüsü taramak için -->
<uses-permission android:name="android.permission.READ_MEDIA_IMAGES" />
<uses-permission android:name="android.permission.READ_MEDIA_VISUAL_USER_SELECTED" />
<uses-permission
    android:name="android.permission.READ_EXTERNAL_STORAGE"
    android:maxSdkVersion="32" />
```

---

## Gereksinimler

- **Min SDK:** 29 (Android 10)
- **Java / Kotlin:** JDK 11+
- **Bağımlılık:** Yalnızca `androidx.core:core-ktx`

---

## Lisans

Bu proje [MIT Lisansı](LICENSE) ile lisanslanmıştır.
