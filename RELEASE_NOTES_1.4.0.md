# MindNote 1.4.0

## Release / الإصدار

- Version: `1.4.0`
- versionCode: `5`
- Room schema: `5`
- Package: `com.mindnote.app`
- SHA-256: `aa57823999b687f996b40d05a3b5e4ec33593d158eb9b805c4c7ec0c9cd6c281`

## العربية

### حماية وتنظيم

- ZIP `.mindnote` يحتوي `manifest.json` والصور، مع تحقق كامل قبل الكتابة.
- نسخ أسبوعية تلقائية، آخر 3 نسخ، ومجلد SAF اختياري.
- تكرار يومي وأسبوعي وشهري يدعم التوقيت الصيفي.
- استيراد TXT، مع قرار واضح للملفات الأطول من 1000 سطر.
- مجلد واحد لكل ملاحظة؛ حذف المجلد لا يحذف الملاحظات.
- بحث شامل مع اسم المجلد وفلتر للمجلد الحالي.
- قفل بالبصمة القوية أو قفل الجهاز، بلا كلمة سر تطبيق منفصلة.
- الملاحظات المقفولة لا تظهر في بحث السطور ولا في التصدير/النسخ التلقائي.
- تنبيه صريح عند تضمين المقفول في التصدير: القفل ليس تشفيرًا.
- وسائل تواصل Fady Shehata: Facebook وTelegram والبريد.

### التحقق

- 37 اختبار وحدة ناجح.
- 6 اختبارات Android ناجحة.
- Migration schema 4 إلى 5 يحافظ على الملاحظات.
- حزم الصور وتجاهل الملفات الناقصة/غير الآمنة مُختبران.
- Android Lint نجح.
- APK موقّع، بلا صلاحية الإنترنت.
- حجم Release أقل من 10% زيادة عن 1.2.0: أجهزة ARM/ARM64.

## English

### Protection and organization

- ZIP `.mindnote` packages with manifest and images, fully validated before writes.
- Weekly backups, latest three retained, optional SAF destination.
- Daily, weekly, and monthly recurrence with DST handling.
- TXT import with explicit long-file handling above 1000 lines.
- One folder per note; deleting a folder preserves all notes.
- Global search with folder context and current-folder filtering.
- Biometric strong or device-credential lock, no app-specific password.
- Locked notes excluded from line search, normal export, and automatic backups.
- Warning-gated explicit export of locked notes; lock is not encryption.

### Verification

- 37 unit tests passed.
- 6 Android tests passed.
- Schema 4→5 migration preserves existing notes.
- Complete/missing/unsafe archive cases tested.
- Android Lint passed.
- Signed APK, no internet permission.
- ARM/ARM64 release remains below 10% size growth from 1.2.0.

Developer: **Fady Shehata**  
Facebook: https://www.facebook.com/fady.shehata.eg  
Telegram: https://t.me/fady_shehata  
Email: fady.shehata.eg@gmail.com
