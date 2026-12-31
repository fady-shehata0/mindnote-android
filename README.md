# MindNote

<div align="center">

**Private, accessible notes and reminders for Android**

[العربية](#العربية) · [English](#english)

[![Android CI](https://github.com/fady-shehata0/mindnote-android/actions/workflows/android.yml/badge.svg)](https://github.com/fady-shehata0/mindnote-android/actions/workflows/android.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Latest release](https://img.shields.io/github/v/release/fady-shehata0/mindnote-android)](https://github.com/fady-shehata0/mindnote-android/releases/latest)

</div>

## العربية

MindNote تطبيق ملاحظات وتنبيهات أصيل لنظام Android، مبني باستخدام Kotlin وJetpack Compose. البيانات تبقى محليا على الجهاز، ولا توجد حسابات أو تحليلات أو تتبع.

### المزايا

- واجهة كاملة بالعربية والإنجليزية مع دعم RTL/LTR.
- مظهر فاتح وداكن وتابع للنظام.
- إضافة الملاحظات وتعديلها وحذفها ومشاركتها كسطور مستقلة.
- إضافة الصور إلى السطور مع وصف متوافق مع قارئات الشاشة.
- ملاحظات عامة وملاحظات مجدولة وتنبيهات محلية.
- استيراد وتصدير الملفات بصيغة MindNote.
- بحث وتثبيت الملاحظات.
- تخزين محلي باستخدام Room.
- دعم لقارئات الشاشة وتسميات وصول واضحة وأهداف لمس مناسبة.
- لا تتطلب صلاحية الإنترنت أو التخزين واسع النطاق.

### المتطلبات

- Android 8.0 (API 26) أو أحدث.
- JDK 21 للتطوير.
- Android SDK Platform 36.
- Android SDK Platform Tools.

### البناء

```powershell
$env:JAVA_HOME="C:\Program Files\Microsoft\jdk-21.0.13.103-hotspot"
.\gradlew.bat testDebugUnitTest
.\gradlew.bat lintDebug
.\gradlew.bat assembleDebug
```

ملف Debug الناتج:

```text
app\build\outputs\apk\debug\app-debug.apk
```

لبناء Release، أنشئ الملف المحلي غير المرفوع:

```text
.signing\release.properties
```

ويجب أن يحتوي على `storeFile` و`storePassword` و`keyAlias` و`keyPassword`. ثم نفّذ:

```powershell
$env:JAVA_HOME="C:\Program Files\Microsoft\jdk-21.0.13.103-hotspot"
.\gradlew.bat assembleRelease
```

### التنزيل

[أحدث إصدار](https://github.com/fady-shehata0/mindnote-android/releases/latest)

### الخصوصية

- لا حسابات ولا إعلانات ولا تحليلات ولا SDK تتبع.
- لا توجد صلاحية إنترنت.
- لا صلاحيات تخزين واسعة.
- الملاحظات محفوظة محليا، ويصدرها المستخدم أو يشاركها فقط عند اختياره.
- النسخ الاحتياطي السحابي ونقل الجهاز يشملان قاعدة الملاحظات والإعدادات فقط.

### التواصل

- المطور: فادي شحاته — Fady Shehata
- GitHub: <https://github.com/fady-shehata0>
- Facebook: <https://www.facebook.com/fady.shehata.eg>
- Telegram: <https://t.me/fady_shehata>
- البريد: <fady.shehata.eg@gmail.com>

## English

MindNote is a native Android notes and reminders app built with Kotlin and Jetpack Compose. Notes stay on the device, with no accounts, analytics, or tracking.

### Features

- Full Arabic and English UI with RTL/LTR support.
- Light, dark, and system themes.
- Create, edit, delete, and share notes as independent lines.
- Attach line images with screen-reader descriptions.
- General and scheduled notes with local reminders.
- Import and export using the MindNote file format.
- Search and pin notes.
- Local Room database.
- Screen-reader labels and accessible touch targets.
- No internet or broad storage permission required.

### Requirements

- Android 8.0 (API 26) or later.
- JDK 21 for development.
- Android SDK Platform 36.
- Android SDK Platform Tools.

### Build

```powershell
$env:JAVA_HOME="C:\Program Files\Microsoft\jdk-21.0.13.103-hotspot"
.\gradlew.bat testDebugUnitTest
.\gradlew.bat lintDebug
.\gradlew.bat assembleDebug
```

Debug APK:

```text
app\build\outputs\apk\debug\app-debug.apk
```

To build a signed Release, create the untracked local file:

```text
.signing\release.properties
```

It must contain `storeFile`, `storePassword`, `keyAlias`, and `keyPassword`. Then run:

```powershell
.\gradlew.bat assembleRelease
```

### Download

[Latest release](https://github.com/fady-shehata0/mindnote-android/releases/latest)

### Privacy

- No accounts, ads, analytics, or tracking SDKs.
- No internet permission.
- No broad storage permissions.
- Notes are stored locally and are exported or shared only by user action.
- Android cloud backup and device transfer include the notes database and settings only.

### Contact

- Developer: Fady Shehata — فادي شحاته
- GitHub: <https://github.com/fady-shehata0>
- Facebook: <https://www.facebook.com/fady.shehata.eg>
- Telegram: <https://t.me/fady_shehata>
- Email: <fady.shehata.eg@gmail.com>

## License

MIT — see [LICENSE](LICENSE).
