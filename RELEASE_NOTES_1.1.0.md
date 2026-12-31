# MindNote 1.1.0

## Release / الإصدار

- Version: `1.1.0`
- versionCode: `2`
- Package: `com.mindnote.app`
- Minimum Android: 8.0 / API 26
- Target Android: 36
- SHA-256: `0e71cb5b2a71709dfd8c88b1143b1e2e2cbe75f7cc9a7cec9d8ee5b9dce0a80a`

## العربية

### الجديد

- استعادة الملاحظات والإعدادات عبر Android Backup ونقل الجهاز.
- تذكيرات دقيقة أكثر موثوقية مع التحكم في الصلاحيات.
- إعادة جدولة التذكيرات بعد إعادة التشغيل وتغيير الساعة أو المنطقة الزمنية.
- إعدادات بطارية آمنة من دون طلب صلاحية إعفاء واسعة.
- بحث وتثبيت الملاحظات.
- تحسينات TalkBack واسعة وإجراءات خاصة لكل ملاحظة.
- معاينة آمنة وعدد الملاحظات قبل الاستيراد.
- استيراد ذري داخل transaction واحدة لمنع الاستيراد الجزئي.
- صيغة تصدير schema 2 مع قبول ملفات 1.0.0 القديمة.

### التحقق المنجز

- 17 اختبار وحدة ناجح.
- اختبار Room migration فعلي من schema 1 إلى 3 ناجح.
- Android Lint نجح.
- Release APK وقع بـ APK Signature Scheme v2.
- تم التأكد من عدم وجود صلاحية الإنترنت.
- تم اختبار استعادة 5 ملاحظات بعد حذف بيانات التطبيق.
- تم فحص شجرة الوصول في الشاشات الرئيسية والمحرر بلا عناصر بلا اسم أو NAF.
- تم اختبار التنبيه مع التطبيق في الخلفية ووضع الطيران.

### فحوصات يدوية لازمة قبل Production

- TalkBack على هاتف حقيقي.
- Reminder قبل/بعد إعادة تشغيل هاتف حقيقي.
- هواتف Xiaomi/Oppo أو الأجهزة التي تفرض إدارة بطارية خاصة.
- اختبار Closed Testing في Google Play لمدة 14 يومًا مع 12 مختبرًا على الأقل.
- تفعيل Play App Signing داخل Play Console قبل أول إصدار إنتاجي.

## English

### Highlights

- Restore notes and preferences with Android Backup and device transfer.
- More reliable exact reminders with visible permission controls.
- Reschedule reminders after reboot, clock changes, and time-zone changes.
- Policy-safe battery guidance without a broad exemption request.
- Search and pin notes.
- Broad TalkBack improvements and custom note actions.
- Validated import preview with the exact note count.
- Atomic one-transaction import that prevents partial writes.
- Export schema 2 with legacy 1.0.0 compatibility.

### Completed verification

- 17 unit tests passed.
- Instrumented Room migration from schema 1 to 3 passed.
- Android Lint passed.
- Release APK is signed with APK Signature Scheme v2.
- Confirmed no internet permission.
- Restored all 5 test notes after clearing app data.
- Main screens and editor passed the accessibility-tree audit with no unnamed or NAF controls.
- Reminder delivery passed with the app in the background and airplane mode enabled.

### Manual Production gates

- TalkBack on a physical phone.
- Reminder delivery before and after a physical-device reboot.
- Xiaomi/Oppo or equivalent aggressive battery-management hardware.
- Google Play Closed Testing for 14 days with at least 12 testers.
- Enable Play App Signing in Play Console before the first Production upload.
