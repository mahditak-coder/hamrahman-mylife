# وضعیت تستها — نسخه 2.3.0

تاریخ: ۱۴۰۵/۹/۱۲

## PASS (با مدرک)

| حوزه | نتیجه | مدرک |
|---|---|---|
| JVM منطق خالص | **55 PASS / 0 FAIL** | `TestRunner` |
| مهاجرت دیتابیس ۱→۲ | **11 PASS / 0 FAIL** | `test_migration.py` |
| JavaScript موتور بصری | **32 PASS / 0 FAIL** | `visual_engine.test.js` |
| مرورگر واقعی Chromium | **PASS** | `browser_report.json` |
| سه چرخه مقایسه طراحی | **PASS** | `design_cycles/` + `REFERENCE_COMPARISON.md` |
| اندازههای ۳۶۰، ۳۹۳، ۵۰۰ | **PASS** | اسکرینشاتها |
| تم روشن/تاریک، Reduce Motion، Power Save | **PASS** | JS + مرورگر |
| استاتیک / امنیت / ساختار | **90 PASS / 0 FAIL** | `test_static.py` |
| ساخت APK 2.3.0 (vc7) و امضا | **PASS** | `apksigner verify`، گواهی `ef4f7b81…` |
| تطبیق محتویات APK و نبود Secret | **PASS** | `test_static.py` |

## NOT TESTED / BLOCKED

- نصب و اجرا روی گوشی/Emulator و Logcat: **NOT TESTED**
- UI Automator / Maestro / Accessibility Scanner: **BLOCKED**
- تحویل اعلان، بیومتریک، ضبط صوت، Backup/Restore از SAF و اتصال API: **NOT TESTED**

اسکرینشاتها از مرورگر واقعی Chromium و HTML/CSS/JS واقعی داخل APK گرفته شدهاند، نه از گوشی Android؛ بنابراین نمایش روی دستگاه PASS اعلام نمیشود.

## APK نهایی

- فایل: `artifacts/hamrahman-mylife-2.3.0.apk`
- حجم: ۱۱٬۴۰۶٬۰۹۸ بایت
- SHA-256: `02431d79ffd3fa4ec28c56562260b7f1eb1c294f370f10d4e556cc29caf4124b`
