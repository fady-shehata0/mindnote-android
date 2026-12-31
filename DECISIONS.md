# MindNote 1.1.0 Decisions

## 1.2.0 time-zone correction

Version 1.1.0 was already published, so `MIGRATION_1_2` remains unchanged to
preserve compatibility with that release. New `Note` values use the device time
zone, and the 3→4 migration corrects legacy scheduled rows marked `UTC` to the
device zone at migration time. This is recorded as an ambiguous legacy value
because 1.1.0 could not distinguish an explicitly chosen UTC zone from its
migration fallback; treating all scheduled legacy `UTC` rows as fallback protects
the common case for existing users.

## 1.2.0 line model

Content now has one owner: `note_lines.text`. Room schema 4 rebuilds `notes`
without the `content` column and splits legacy text in a single migration
transaction. Leading and trailing blank lines are removed, internal blank lines
remain, and an all-empty note receives one empty line.

Search uses `LIKE` over `note_lines.text` rather than FTS because the file and
product limits still keep the database small and each result can point directly
to the matched line without an FTS content-sync layer.

Image bytes remain in `filesDir/lines`; Room stores only the random filename.
Schema 3 exports descriptions and an `hadImage` flag, not image bytes. Imported
image metadata is preserved, but no image file is fabricated.

## 1.3–1.4 protection and organization

- WorkManager was added because reliable weekly work cannot be implemented
  safely with process-local scheduling.
- `androidx.biometric` provides the supported `BiometricPrompt` and the
  device-credential fallback. A custom biometric implementation would be
  unsafe and brittle.
- Android Lint 8.9's Compose `UnrememberedMutableState` detector is disabled
  because it crashes internally on `MainActivity.kt`; compilation and all tests
  remain enabled.
- A note belongs to at most one folder. Folder deletion is transactional and
  sets matching notes to `folderId = NULL`; it never deletes a note.
- Note locking is an access-control gate, not encryption. The database and
  backups can be inspected by someone with technical access to the device.
- Locked notes are excluded from line search, normal export, and automatic
  weekly backup. Explicit export inclusion shows a warning and uses the normal
  readable archive.

## Arabic / العربية

### البحث

استخدمنا Room `LIKE` بدل FTS4 لأن الحد الحالي للاستيراد 5,000 ملاحظة، والبحث في العنوان والمحتوى كافٍ لهذا الحجم دون زيادة schema أو حجم التطبيق. حُوّلت رموز `%` و`_` إلى بحث حرفي باستخدام backslash و`ESCAPE`.

### توقيت التذكيرات

يخزّن وقت التذكير كـ epoch millis مطلق، مع ZoneId منفصل لإعادة عرض وتحويل الوقت المحلي. ترحيل الملاحظات القديمة يضع `UTC` لأن epoch القديم صحيح بالفعل ولا يجب إعادة تفسيره.

### الإنذارات الدقيقة

عند منح `SCHEDULE_EXACT_ALARM` يستخدم التطبيق `setExactAndAllowWhileIdle`. عندما لا تُمنح الصلاحية على Android 12+ يستخدم بديلًا غير دقيق بدل انهيار التطبيق، مع عرض حالة الصلاحية في الإعدادات.

### النسخ الاحتياطي

فُعّل Android Auto Backup وdevice transfer لقاعدة Room وSharedPreferences فقط. بقي النسخ الاحتياطي مشفّرًا عندما يوفر Android ذلك؛ لا ينسخ التطبيق ملفات مشاركة cache أو فئات غير ضرورية.

### تثبيت الملاحظات

أضيفت خاصية `isPinned` في Room schema 3 مع migration صريحة، لأن TalkBack custom actions تطلبت إجراء تثبيت وظيفيًا لا مجرد تسمية وصول.

### الاستيراد

تُقرأ وتُتحقق كامل الملاحظات قبل العرض، ثم تُكتب في transaction واحدة. إذا فشل أي إدخال تُلغى العملية كلها بدل استيراد جزئي.

### تشفير التصدير

أُجّل تشفير ملفات `.mindnote` إلى 1.2.0 لتجنب إدخال إدارة مفاتيح وتعامل كلمات مرور في إصدار يركز على استعادة البيانات والموثوقية وإمكانية الوصول.

### اختبارات الأجهزة

النسخ الاحتياطي، الإنذار الدقيق، وضع الطيران، واجهة الوصول، وRoom migration اختُبرت على Android 15 Emulator. TalkBack الفعلي واختبارات أجهزة Xiaomi/Oppo وهاتف حقيقي تبقى شروطًا يدوية قبل Production.

## English

### Search

Room `LIKE` was selected over FTS4. The import limit is 5,000 notes, so title/content search is sufficient without a larger database schema or binary. `%` and `_` are escaped for literal matching.

### Reminder time

Reminder time remains an absolute epoch timestamp and stores a separate ZoneId for correct local display. Existing epoch values are migrated with `UTC` metadata because the instant itself must not be reinterpreted.

### Exact alarms

When `SCHEDULE_EXACT_ALARM` is available, MindNote uses `setExactAndAllowWhileIdle`. On Android 12+ without that grant, it falls back to an inexact alarm rather than crashing and reports the permission state in Settings.

### Backup

Android Auto Backup and device transfer include the Room database and SharedPreferences only. Backup uses Android's encrypted capabilities when available; temporary share files are not included.

### Pinned notes

`isPinned` was added in Room schema 3 with an explicit migration because the TalkBack custom pin action required functional behavior.

### Import

The complete file is decoded and validated before confirmation. All inserts execute in one transaction, preventing partial imports.

### Export encryption

Encrypted `.mindnote` exports are deferred to 1.2.0 to avoid introducing key and password management into this reliability/accessibility release.

### Device testing

Backup, exact alarms, airplane mode, accessibility-tree checks, and Room migration were verified on the Android 15 emulator. Real-device TalkBack and Xiaomi/Oppo background checks remain manual Production gates.
