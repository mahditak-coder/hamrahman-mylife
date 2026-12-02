# همراه من 2.5.0

نسخهٔ 2.5.0 (`versionCode=9`)همان گواهی امضای 2.4.0 — ارتقابدون حذف اطلاعات.

## تغییرات واقعی

- استخراج 863 رشتهٔ فارسی و اعمال 15 اصلاح نگارشی و نیمفاصلهٔ مستند در `docs/EDITORIAL_CHANGES.md`.
- واژهنامهٔ مرکزی `docs/EDITORIAL_GLOSSARY.md`.
- Design Token مرکزی `core/DesignTokens.java` و سینک خودکار به `assets/visual/tokens.css`; Native و WebView همان رنگها را استفاده میکنند.
- فونت UI مجاز `Noto Naskh Arabic UI` (SIL OFL 1.1) در Native، WebView و Canvas. Vazirmatn در محیط موجود نبود: **BLOCKED**.
- مقیاس تایپوگرافی استاندارد: Display/Title/Card/Body/Caption/Label؛ متنهای کوچکتر از 12sp حذف شدند.
- محاسبهٔ واقعی WCAG: **18 PASS / 0 FAIL** در `docs/CONTRAST.md`.
- ممیزی تمام 20 Activity در `docs/PAGE_AUDIT.md` و یکدستسازی صفحات.
- Glassmorphism اصلاح،touch targets 48dp، Reduce Motion و Power Save حفظ شدند.
- امضا، DB v2، `.hmb`، مجوزها و تمام قابلیتها حفظ شدند.

## تستها

JVM 72/72 · Migration 11/11 · JS 32/32 · Chromium PASS · Static 106/106 · Contrast 18/18.
نصب/اجرا روی گوشی: **NOT TESTED**.

## فایل

`hamrahman-mylife-2.5.0.apk`
SHA-256: `2e25eeb2e9293b3fe9fff847fdb492195b0d1a38b4bf5ef645bc082d61c2dbfe`
