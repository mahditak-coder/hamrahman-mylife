# Baseline بصری و ویراستاری — 2.4.0

تاریخ: ۱۴۰۵/۹/۱۲

## وضعیت واقعی

- مخزن `mahditak-coder/hamrahman-mylife`، شاخه `main`، Commit `f685cec`
- نسخه 2.4.0 / versionCode 8، امضای `ef4f7b81…`
- فایلها: ۴۶ JAVA، ۱۰۶ فایل تست، ۲۰ Activity
- تست Baseline: JVM 72/72، Migration 11/11، JS 33/33، Chromium PASS، Static 102/102

## فونت

- Vazirmatn در `/system/fonts` و مسیرهای Termux یافت نشد: **BLOCKED**
- فونت فعلی: `Noto Naskh Arabic` Regular/Bold، مجوز SIL OFL 1.1، فایل محلی در `assets/fonts/`
- وزن Medium/SemiBold برای Noto Naskh در محیط موجود نیست؛ از Regular/Bold با سلسلهمراتب اندازه و رنگ استفاده میشود: **PARTIAL**

## مسائل بصری/نگارشی شناختهشده

- پراکندگی رنگ و اندازه در برخی Activityها با وجود Ui مرکزی.
- برخی متنها دارای نیمفاصله نادرست یا کلمات چسبیدهاند.
- تم روشن/تاریک از نظر کنتراست بهصورت خودکار محاسبه نشده است.
- واژهنامهٔ مرکزی برای یکدستسازی اصطلاحات وجود ندارد.
- Design Token مشترکNative/WebView بهصورت خودکار سینک نمیشود.

## اصول اصلاح

1. حفظ دیتابیس v2، `.hmb`، مجوزها، امضا و applicationId.
2. تمرکز Design Token در `core/DesignTokens.java` وsync به CSS.
3. ویراستاری مبتنی بر فهرست واقعی متنها،همراه گزارش قبل/بعد.
4. محاسبهٔ واقعی کنتراست و ثبت نتایج PASS/FAIL.
5. بدون ادعای تست دستگاه.real.
