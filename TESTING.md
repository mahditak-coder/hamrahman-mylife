# وضعیت تستها — نسخه 2.1.0

تاریخ: ۱۴۰۵/۹/۱۱

## PASS

| حوزه | نتیجه |
|---|---|
| تست JVM منطق خالص | **55 PASS / 0 FAIL** |
| تست مهاجرت دیتابیس ۱→۲ | **11 PASS / 0 FAIL** |
| تست اجرای JavaScript موتور بصری (`tests/visual_engine.test.js`, Node) | **16 PASS / 0 FAIL** |
| تست استاتیک ساختار، نگارش فارسی، فونت، امنیت، طراحی و APK | **74 PASS / 0 FAIL** |
| ساخت APK 2.1.0 / versionCode 5 / امضای همان گواهی 2.0.0 (`ef4f7b81…`) | PASS |
| فونت فارسی محلی + ۴ تصویر WebP اختصاصی داخل APK | PASS |
| تمام Sceneها رندر میشوند؛ کاهش حرکت/کممصرف و Fallback کار میکنند | PASS (تست JS) |
| جلوگیری از بارگذاری منبع غیرمحلی در WebView | PASS (استاتیک) |

## NOT TESTED

- نمایش واقعی WebView/Canvas روی گوشی و اسکرینشات در عرضهای ۳۶۰/۳۹۳/۵۰۰: **NOT TESTED** (دستگاه متصل نیست).
- Accessibility Scanner، Maestro و UI Automator در محیط موجود وجود ندارند: **BLOCKED**.
- تحویل اعلان، بیومتریک، ضبط صوت واقعی و Backup/Restore از SAF: **NOT TESTED**.
- اتصال واقعی API: **NOT TESTED** (منتظر کلید مالک).

APK: `/sdcard/Download/HamrahMan-2.1.0.apk` — SHA-256:
`09b293c727dbc9418f8afddb699adbda886de270cfdce50a42ce92877c59338c` (برابر فایل اصلی، مقایسه بایت به بایت PASS).

هیچ موردی صرفاً بر اساس وجود کد PASS اعلام نشده است.
