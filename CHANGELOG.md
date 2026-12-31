# Changelog

## 1.4.0 — 2026-12-31

- Single-folder ownership with safe move-to-no-folder deletion.
- Global search with folder context and optional current-folder filtering.
- Note locking with strong biometric/device credential fallback.
- Locked lines excluded from search, normal export, and automatic backups.
- Explicit warning-gated export inclusion for locked notes.

## 1.3.0 — 2026-12-31

- Removed duplicate TalkBack line announcements.
- Preferences for line positions and image-inclusive sharing.
- ZIP `.mindnote` packages with image files.
- Weekly backups retaining the latest three with optional SAF destination.
- Daily, weekly, and monthly reminders.
- TXT import with large-file split strategy.

## 1.2.0 — 2026-12-31

### العربية

- تحويل محتوى الملاحظة إلى سطور مستقلة مع Room schema 4.
- شاشة سطر ثابتة للمطالعة والتعديل والمشاركة والصورة.
- إضافة وترتيب وحذف وتحديد عدة سطور بإجراءات TalkBack واضحة.
- إرفاق الصور داخل التطبيق مع وصف وصول واضح وخيار صريح بلا وصف.
- عرض الصور في شاشة السطر ومشاركتها أو حذفها أو تعديل وصفها.
- تنظيف الصور اليتيمة تلقائيًا بعد الحذف أو بدء التطبيق.
- بحث مباشر في نص السطور مع اسم الملاحظة.
- تصدير schema 3 مع قبول schema 1 و2 و3.
- 30 اختبار وحدة و4 اختبارات Android.
- نافذة تواصل مع فادي شحاته تتضمن Facebook وTelegram والبريد.

### English

- Convert note content into independent Room schema 4 lines.
- Add consistent line details, editing, sharing, and image handling.
- Add, reorder, delete, and multi-select lines with TalkBack actions.
- Attach local images with an accessible-description choice.
- Display, share, remove, and re-describe line images.
- Remove orphan images after deletion and on startup.
- Search line text and return the parent note title.
- Export schema 3 while importing schemas 1, 2, and 3.
- 30 unit tests and 4 Android tests.
- Contact Fady Shehata through Facebook, Telegram, or email.

## 1.1.0 — 2026-12-31

### العربية

- تفعيل النسخ الاحتياطي والنقل بين الأجهزة للملاحظات والإعدادات.
- إضافة ترحيلات Room من schema 1 إلى 3 بدون حذف بيانات المستخدم.
- حفظ معرّف المنطقة الزمنية مع الوقت المطلق لكل تذكير.
- دعم المنبهات الدقيقة مع شاشة توضح حالة صلاحيات الإشعارات والتذكيرات.
- إعادة جدولة التذكيرات بعد إعادة التشغيل وتغيير الساعة والمنطقة الزمنية وتحديث التطبيق.
- رابط إرشادي لإعدادات البطارية بدون طلب إعفاء متعارض مع سياسات Google Play.
- تحسينات TalkBack: دلالات موحدة، عناوين، رسائل حالة مباشرة، تركيز صحيح، وإجراءات مخصصة للملاحظات.
- تثبيت الملاحظات.
- بحث محلي في العنوان والمحتوى.
- صيغة تصدير schema 2 مع إصدار التطبيق ووقت التصدير، مع قبول ملفات 1.0.0 القديمة.
- معاينة عدد الملاحظات قبل الاستيراد واستيراد ذري داخل transaction واحدة.
- رفع عدد الاختبارات من 3 إلى 17، مع اختبار migration فعلي على المحاكي.

### English

- Enabled backup and device transfer for notes and settings.
- Added Room migrations from schema 1 to 3 without deleting user data.
- Store the time-zone identifier alongside each absolute reminder timestamp.
- Added exact alarms and a settings screen showing reminder permission states.
- Reschedule reminders after reboot, package replacement, clock changes, and time-zone changes.
- Added a policy-safe battery settings link without requesting an optimization exemption.
- Improved TalkBack semantics, headings, live messages, focus restoration, and custom note actions.
- Added pinned notes.
- Added local title and content search.
- Added export schema 2 with app version and export timestamp while accepting legacy 1.0.0 files.
- Added validated import preview and one-transaction atomic import.
- Increased the test suite from 3 to 17 tests plus an instrumented migration test.

## 1.0.0

- Initial public release.
