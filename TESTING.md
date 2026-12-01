# وضعیت تستها — نسخه 2.0.0

تاریخ: ۱۴۰۵/۹/۱۱

## PASS

| حوزه | نتیجه |
|---|---|
| تست JVM منطق خالص (`PersianDate`، `Crypto`، `ActionParser`، `SettingsGuard`، `Planner`، `HardDay`) | **55 PASS / 0 FAIL** |
| تست مهاجرت دیتابیس ۱→۲ (`test_migration.py`) — حفظ دادههای قبلی، جداول و ستونهای جدید | **11 PASS / 0 FAIL** |
| تست استاتیک ساختار، امنیت، طراحی، Visual Engine و APK | **68 PASS / 0 FAIL** |
| ساخت APK 2.0.0 / versionCode 4 / امضای همان گواهی 1.0.2 (`ef4f7b81…`) | PASS |
| داراییهای بصری داخل APK (`index.html`, `style.css`, `app.js`, `texture.webp`) | PASS |
| جلوگیری از بارگذاری هرگونه منبع غیر `file:///android_asset/` | PASS (استاتیک) |
| پشتیبان انتخابی و پاک کردن فقط جدولهای موجود در فایل | PASS (استاتیک) |

## NOT TESTED

- اجرای واقعی رابط، Visual Engine، انیمیشنها و تعاملات روی گوشی (دستگاه متصل نیست).
- کیفیت صدای ضبطشده، تحویل اعلان یا یادآورها، بیومتریک و Backup/Restore از SAF.
- اتصال واقعی API (منتظر کلید مالک).
- ویجتهای Android (در محیط ساخت حداقلی پیادهسازی نشدند — NOT APPLICABLE).

APK: `/sdcard/Download/HamrahMan-2.0.0.apk` — SHA-256:
`34fda1143c496e52348bf79ab352e5341b80dfc569b3df317e14a29ae5f7cbd8` (برابر فایل اصلی، `cmp` بایت به بایت).

هیچ موردی صرفاً بر اساس وجود کد PASS اعلام نشده است.
