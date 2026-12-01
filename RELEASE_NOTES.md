# همراه من 2.3.0

نسخهٔ نهایی ۲.۳.۰ (`versionCode=7`) با همان گواهی امضای نسخهٔ 2.2.0 — ارتقا بدون حذف اطلاعات.

## چه چیزی تازه است

- داشبورد «امروز من» با منظرهٔ کوهستانی سینمایی، کارت شیشهای اولویت، سه کارت وضعیت، ثبت سریع و چهار کارت امکانات اصلی.
- تصاویر اختصاصی Cloudflare Workers AI (`@cf/black-forest-labs/flux-1-schnell`) همراه با `MANIFEST.json` و SHA-256.
- سه چرخهٔ مقایسه و اصلاح بصری در `tests/browser/design_cycles/`.
- اصلاح Motion: صحنههای ثابت RAF نمیزنند، حرکت زمانمحور است، Reduce Motion و Power Save در Native و WebView رعایت میشود.
- جلوگیری از بارگذاری مجدد تصاویر و آزادسازی ایمن WebView.
- رفع مشکلات Quick Add، نمایش حال/انرژی ثبتنشده، عملکرد آیکون نمایه، دستهبندی More و جستجوی قابلیتها.
- بهبود اندازه هدف لمس، contentDescription، فونت و RTL.

## حفظ محصول

دیتابیس نسخهٔ ۲ و تمام migrationها دستنخوردهاند؛ PIN، Keystore، بیومتریک، اعلانها، پشتیبان و دستیار AI اختیاری حفظ شدند.

## تستها

| تست | نتیجه |
|---|---|
| JVM | PASS 55/55 |
| Migration | PASS 11/11 |
| JavaScript | PASS 32/32 |
| Chromium | PASS — 10 صحنه، ۳ عرض |
| Static | PASS 90/90 |
| امضای APK | PASS |

اجرای APK روی گوشی واقعی: **NOT TESTED** (دستگاه متصل نبود).

## فایل

`hamrahman-mylife-2.3.0.apk`
SHA-256: `02431d79ffd3fa4ec28c56562260b7f1eb1c294f370f10d4e556cc29caf4124b`
