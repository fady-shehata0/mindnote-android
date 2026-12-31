# Changelog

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
