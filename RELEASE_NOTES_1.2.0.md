# MindNote 1.2.0

## Release / الإصدار

- Version: `1.2.0`
- versionCode: `3`
- Room schema: `4`
- Package: `com.mindnote.app`
- SHA-256: `ba4cb9fa6b4cdea3c87cf2839ad48dd785725d0731e0dc44214a23ca80fedd0c`

## العربية

أصبحت الملاحظة قائمة سطور مستقلة. كل سطر يظهر، يُفتح، يُعدّل، يُشارك،
ويُعاد ترتيبه منفردًا، ويمكن ربطه بصورة مع وصف وصول واضح.

### الجديد

- Room schema 4 وتحويل آمن للنصوص القديمة إلى سطور.
- إضافة/تعديل/حذف/ترتيب وتحديد عدة سطور.
- TalkBack: وصف كل سطر من موضعه ونصه وحالة صورته وتحديده.
- فتح السطر بالتخصيص نفسه سواء أكان يحتوي صورة أم لا.
- صور محلية في `filesDir/lines` وأسماء ملفات عشوائية في القاعدة.
- شاشة صورة كبيرة مع مشاركة/حذف/تعديل الوصف.
- تنظيف الصور اليتيمة عند الحذف وعند بدء التطبيق.
- بحث في نص السطر يعرض اسم الملاحظة ويفتح السطر مباشرة.
- export schema 3 يقبل ملفات 1.0/1.1 القديمة.
- صور الملفات نفسها لا تُصدّر في 1.2.0، لكن وصفها وعلامة وجودها محفوظان.
- أيقونة التواصل تضم فادي شحاته — Facebook وTelegram والبريد.

### التحقق

- 30 اختبار وحدة ناجح.
- 4 اختبارات Android ناجحة، تشمل migration وإعادة الترتيب وتنظيف الصور.
- ترقية APK موقّع فعلي من 1.1.0 إلى 1.2.0 مع بقاء 3 أسطر.
- backup/restore بعد الترقية أعاد الملاحظة والأسطر الثلاثة.
- blind test لإضافة سطر والبحث وفتح النتيجة ووسائل التواصل.
- Android Lint نجح.
- APK موقّع APK Signature Scheme v2.
- لا توجد صلاحية `INTERNET`.

### قبل Production

- TalkBack كامل على هاتف فعلي.
- اختبار أجهزة Xiaomi/Oppo والتنبيهات بعد reboot فعلي.
- بدء/إكمال Google Play Closed Testing المطلوب للحساب.

## English

Notes are now independent line lists. Every line can be opened, edited,
shared, reordered, selected, and associated with an accessible image.

### Highlights

- Room schema 4 and lossless legacy content conversion.
- Add/edit/delete/reorder/multi-select line workflows.
- TalkBack line descriptions include position, text, image state, and selection.
- A tap always opens the same line detail flow, with or without an image.
- Local images under `filesDir/lines`, with random filenames in the database.
- Large image view with share, delete, and description editing.
- Automatic orphan-image cleanup.
- Search line text and open the exact result line.
- Export schema 3 with schema 1/2/3 import compatibility.
- Image bytes are intentionally excluded from 1.2.0 exports.
- Developer contact includes Fady Shehata's Facebook, Telegram, and email.

### Verification

- 30 unit tests passed.
- 4 Android tests passed for migration, reorder, and orphan cleanup.
- Installed a signed 1.1.0 APK, created a real multiline note, upgraded to 1.2.0,
  and verified all 3 migrated lines.
- Backup/restore after upgrade preserved the note and all 3 lines.
- Blind tests passed for adding lines, searching, opening direct results,
  and the contact dialog.
- Android Lint passed.
- APK is signed with APK Signature Scheme v2.
- Confirmed no `INTERNET` permission.

### Production gates

- Complete TalkBack testing on a physical phone.
- Test Xiaomi/Oppo background behavior and physical reboot reminders.
- Complete the Google Play Closed Testing requirement.

Developer: **Fady Shehata**  
Facebook: https://www.facebook.com/fady.shehata.eg  
Telegram: https://t.me/fady_shehata  
Email: fady.shehata.eg@gmail.com
