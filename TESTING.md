# وضعیت تستها — سورس فعلی (پایه 2.2.0 + تغییرات آزمایشی)

تاریخ: ۱۴۰۵/۹/۱۱

## PASS (با مدرک)

| حوزه | نتیجه | مدرک |
|---|---|---|
| تولید واقعی تصویر Cloudflare Workers AI | **PASS** | `assets/generated/MANIFEST.json` + `.json` مربوطه |
| JVM منطق خالص | **55 PASS / 0 FAIL** | خروجی `TestRunner` |
| مهاجرت دیتابیس ۱→۲ | **11 PASS / 0 FAIL** | `test_migration.py` |
| اجرای JavaScript موتور بصری | **30 PASS / 0 FAIL** | `tests/visual_engine.test.js` |
| تست مرورگر واقعی Chromium | **PASS** | `tests/browser/browser_report.json` |
| اسکرینشات قبل/بعد ۱۰ صحنه | **PASS** | `tests/browser/screenshots/` |
| سه چرخه مقایسهٔ طراحی | **PASS** | `tests/browser/design_cycles/` + `REFERENCE_COMPARISON.md` |
| اندازههای ۳۶۰، ۳۹۳، ۵۰۰ | **PASS** | اسکرینشات مربوطه |
| تم روشن/تاریک، کاهش حرکت، کممصرف | **PASS** | اسکرینشات مربوطه |
| تست استاتیک / امنیت / APK | **80 PASS / 0 FAIL** | `test_static.py` |
| ساخت APK آزمایشی 2.3.0-test (vc7) | **PASS** | `apksigner verify`، گواهی `ef4f7b81…` |
| کپی APK در Shared Storage گوشی | **PASS** | `/storage/emulated/0/Download/hamrahman-mylife-2.3.0-test.apk`، SHA برابر |

## NOT TESTED / BLOCKED

- اجرای APK روی گوشی/Emulator و Logcat: **NOT TESTED** (`adb devices` خالی).
- UI Automator / Maestro / Accessibility Scanner: **BLOCKED**.
- تحویل اعلان، بیومتریک، ضبط صوت و Backup/Restore از SAF: **NOT TESTED**.
- اتصال واقعی API: **NOT TESTED**.
- Blur کامل Glassmorphism در Native: محدودیت framework (در پیشنمایش وب وجود دارد).

**تذکر:** اسکرینشاتها از مرورگر واقعی Chromium و HTML/CSS/JS واقعی داخل APK گرفته شدهاند، نه از گوشی Android؛ بنابراین «نمایش روی دستگاه» PASS اعلام نمیشود.

## تأیید APK آزمایشی

- فایل: `artifacts/hamrahman-mylife-2.3.0-test.apk`
- حجم: ۱۱٬۴۰۶٬۰۲۶ بایت
- SHA-256: `c2e1d29618971fc730eddabc192c29034f9ebeb72d12273c8d021d523823e2ed`
- کپی در `/storage/emulated/0/Download/hamrahman-mylife-2.3.0-test.apk` با مقایسه بایت به بایت PASS.
