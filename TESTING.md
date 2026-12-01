# وضعیت تستها — نسخه 2.2.0

تاریخ: ۱۴۰۵/۹/۱۱

## PASS (با مدرک)

| حوزه | نتیجه | مدرک |
|---|---|---|
| JVM منطق خالص | **55 PASS / 0 FAIL** | خروجی `TestRunner` |
| مهاجرت دیتابیس ۱→۲ | **11 PASS / 0 FAIL** | `test_migration.py` |
| اجرای JavaScript موتور بصری | **29 PASS / 0 FAIL** | `tests/visual_engine.test.js` |
| تست مرورگر واقعی Chromium | **PASS** | `tests/browser/browser_report.json` |
| اسکرینشات قبل/بعد ۱۰ صفحه | **PASS** | `tests/browser/screenshots/before_*.png` / `after_*.png` |
| اندازههای ۳۶۰، ۳۹۳، ۵۰۰ | **PASS** | `after_dashboard_*.png` |
| تم روشن/تاریک، کاهش حرکت، کممصرف | **PASS** | اسکرینشات مربوطه |
| خطای JavaScript در مرورگر | **هیچ** | `js_errors: []` |
| تست استاتیک / امنیت / APK | **80 PASS / 0 FAIL** | `test_static.py` |
| ساخت APK 2.2.0 (vc6)، امضای همان گواهی 2.1.0 | **PASS** | `apksigner verify` |

## NOT TESTED / BLOCKED

- اجرای APK روی گوشی یا Emulator و Logcat: **NOT TESTED** (`adb devices` خالی).
- Angular/UIAutomator/Maestro داخل دستگاه: **BLOCKED** (دستگاه متصل نیست).
- تحویل اعلان، بیومتریک، ضبط صوت و Backup/Restore از SAF: **NOT TESTED**.
- اتصال واقعی API: **NOT TESTED**.

APK: `/sdcard/Download/HamrahMan-2.2.0.apk` — SHA-256:
`ba47ec9e376460df99ee9b5732ccb84ac6acf7abe67b5f36a10bd873c09b085d` (برابر فایل اصلی، مقایسه بایت به بایت PASS).

**تذکر:** اسکرینشاتها از مرورگر واقعی Chromium و HTML/CSS/JS واقعی داخل APK گرفته شدهاند، نه از گوشی Android؛ بنابراین «نمایش روی دستگاه» PASS اعلام نمیشود.
