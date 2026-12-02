# وضعیت تستها — نسخه 2.4.0

تاریخ: ۱۴۰۵/۹/۱۲

## PASS

| حوزه | نتیجه | مدرک |
|---|---|---|
| JVM (تقویم، رمزنگاری، Planner، HardDay، ثبت سریع، advisor) | **72 PASS / 0 FAIL** | `tools/verify.sh` |
| مهاجرت دیتابیس ۱→۲ | **11 PASS / 0 FAIL** | `test_migration.py` |
| JavaScript موتور بصری | **33 PASS / 0 FAIL** | `visual_engine.test.js` |
| مرورگر Chromium | **PASS** | `browser_report.json` |
| استاتیک / امنیت / ساختار / نسخه | **102 PASS / 0 FAIL** | `test_static.py` |
| ساخت APK 2.4.0 (vc8) و امضا | **PASS** | `apksigner verify`، گواهی `ef4f7b81…` |
| مهاجرت بدون DROP و حفظ `.hmb` | **PASS** | تست مهاجرت + استاتیک |
| CI قابل تکرار | **PASS** | `.github/workflows/verify.yml`, `tools/verify.sh` |

## NOT TESTED / BLOCKED

- نصب و اجرا روی گوشی/Emulator و Logcat: **NOT TESTED**
- Maestro / UI Automator / TalkBack / فونت بزرگ: **BLOCKED**
- تحویل اعلان، بیومتریک، ضبط صوت، Restore از SAF و اتصال API: **NOT TESTED**
- Vazirmatn و Gradle/Kotlin/Compose/Room: **BLOCKED** در محیط فعلی (نبود فونت، AGP و kotlinc).

اسکرینشاتها از مرورگر Chromium واقعیاند، نه از گوشی Android.

## APK

`artifacts/hamrahman-mylife-2.4.0.apk` — ۱۱٬۴۱۴٬۲۹۰ بایت
SHA-256: `78b7facbe861953ffa1c2a85583dfed4c5269c83c1617bbce8b348dab4246084`
