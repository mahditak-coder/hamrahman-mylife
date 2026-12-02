# وضعیت تستها — نسخه 2.5.0

## PASS

| حوزه | نتیجه | مدرک |
|---|---|---|
| JVM | **72 PASS / 0 FAIL** | `tools/verify.sh` |
| Migration دیتابیس | **11 PASS / 0 FAIL** | `test_migration.py` |
| JavaScript | **32 PASS / 0 FAIL** | `visual_engine.test.js` |
| Chromium | **PASS** | `browser_report.json` — 10 صحنه، 360/393/500 |
| Static/Security | **106 PASS / 0 FAIL** | `test_static.py` |
| کنتراست WCAG | **18 PASS / 0 FAIL** | `docs/CONTRAST.md` |
| ویراستاری فارسی | **863 رشته استخراج، 15 اصلاح** | `docs/PERSIAN_STRINGS.md`, `docs/EDITORIAL_CHANGES.md` |
| ممیزی صفحات | **20 Activity** | `docs/PAGE_AUDIT.md` |
| ساخت و امضای APK 2.5.0 (vc9) | **PASS** | `apksigner verify`، گواهی `ef4f7b81…` برابر 2.4.0 |
| حفظ DB v2 و `.hmb` | **PASS** | تست مهاجرت + استاتیک |

## NOT TESTED / BLOCKED

- نصب و اجرا روی گوشی/Emulator، Logcat: **NOT TESTED**
- Maestro / UI Automator / TalkBack / فونت بزرگ: **BLOCKED**
- Vazirmatn: **BLOCKED** — فونت در محیط موجود نبود؛ Noto Naskh UI معتبر جایگزین شد.
- اعلان/بیومتریک/ضبط صوت/RestoreSAF و API واقعی: **NOT TESTED**

اسکرینشاتها از Chromium واقعیاند، نه از گوشی Android.

## APK

`artifacts/hamrahman-mylife-2.5.0.apk`
SHA-256: `2e25eeb2e9293b3fe9fff847fdb492195b0d1a38b4bf5ef645bc082d61c2dbfe`
