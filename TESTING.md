# وضعیت تستها — گزارش صادقانه

تاریخ: ۱۴۰۵/۹/۱۰ (2026-11-30)

## اجراشده و PASS

| حوزه | تست | نتیجه |
|---|---|---|
| تقویم فارسی | ۱۴ نقطهٔ مرجعی (نوروز ۱۳۹۹–۱۴۰۵) + سال کبیسه + ۲۰۰۰ تبدیل تصادفی رفتوبرگشتی مقابل `jdatetime` | **PASS 20/20** |
| رمزنگاری پشتیبان | رفتوبرگشت encrypt/decrypt، رمز اشتباه، دستکاری بایت، قالب نامعتبر، فایل ناقص، عدم ذخیرهٔ رمز در سرصفحه | **PASS 7/7** |
| تجزیهٔ AI | JSON ساده و fenced، نوع نامشخص، محدودسازی first، یادآوری، متن نامعتبر | **PASS 9/9** |
| دیتابیس | ۱۳ CREATE TABLE استخراجشده از `Db.java` اجرا شد؛ درج/ویرایش/حذف و ماندگاری پس از بستن و باز کردن مجدد فایل SQLite | **PASS 4/4** |
| مانیفست/امنیت | RTL، Activity، مجوزها، جداسازی تنها شبکه در `AiClient`، نبود Log متنی، Keystore، PBKDF2، عدم افشا در اعلان، عدم حضور کلید API در پشتیبان | **PASS 13/13** |
| APK | ساخت واقعی، امضای v1/v2/v3، DN امضاکنندهٔ اختصاصی، تراز `resources.arsc`، نبود الگوی کلید API در dex | **PASS 8/8** |
| **جمع** | `tests/jvm/TestRunner` + `tests/test_static.py` | **PASS 36 + 31 = 67 / 0 FAIL** |

دستور تکرار:

```bash
# تست JVM (کد واقعی PersianDate / Crypto / ActionParser)
rm -rf tests/jvm/out && mkdir -p tests/jvm/out
find tests/jvm/stubs \
  java/com/hamrahman/mylife/core/PersianDate.java \
  java/com/hamrahman/mylife/core/Crypto.java \
  java/com/hamrahman/mylife/core/ActionParser.java \
  tests/jvm/TestRunner.java -name '*.java' > tests/jvm/sources.txt
javac -encoding UTF-8 -d tests/jvm/out @tests/jvm/sources.txt
java -cp tests/jvm/out tests.TestRunner

python3 tests/test_static.py
bash scripts/build-apk.sh
```

## پیادهسازی شده ولی نیازمند تست روی دستگاه واقعی (NOT PASS)

در این محیط `adb devices` خالی است و هیچ emulator یا گوشی متصل وجود ندارد؛ بنابراین موارد زیر **PASS اعلام نمیشوند**:

1. اجرای رابط کاربری و کلیکها روی گوشی (ایجاد/ویرایش/حذف واقعی از طریق UI).
2. ماندگاری اطلاعات پس از بستن و باز کردن خود اپلیکیشن (تنها شِما و پایداری فایل SQLite تست شد).
3. حالت Airplane Mode (جداسازی کد شبکه بهصورت استاتیک تأیید شد، ولی اجرای آفلاین روی گوشی تست نشد).
4. تحویل واقعی اعلانهای AlarmManager و رفتار پس از ریبوت.
5. محاسبهٔ نمودارها با دادههای واردشده توسط کاربر (منطق محاسبه پیادهسازی شد؛ خروجی بصری تست نشد).
6. قفل PIN/بیومتریک و قفل خودکار در اجرای واقعی.
7. اتصال واقعی API — **منتظر ارائهٔ Base URL، مدل و کلید آزمایشی متعلق به مالک**. بدون کلید، تست اتصال انجام نشده و ادعا نمیشود.
8. Backup/Restart روی نصب تازه و انتخاب فایل از طریق SAF روی گوشی (رمزنگاری و اعتبارسنجی و شِما تست شدند).
9. نمایش RTL و سازگاری اندازههای مختلف گوشی (پرچم مانیفست و چیدمان RTL تأیید شدند؛ بازدید بصری نشد).

## نکتهٔ امنیتی

کلید امضای محصول در `~/.af-keys/products/hamrahman.mylife.jks` و رمز آن در فایل 0600 مجزا قرار دارد. هیچکدام وارد مخزن Git، لاگ، Backup یا APK (بهصورت متن آشکار) نشدهاند.
