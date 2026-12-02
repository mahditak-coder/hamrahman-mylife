# همراه من (MyLife) 2.6.0

دستیار شخصی فارسی، RTL، آفلاینمحور و امن برای مدیریت زندگی روزمره — اپلیکیشن بومی Android مبتنی بر Java framework.

![داشبورد همراه من](tests/browser/screenshots/after_dashboard_393.png)

نسخهٔ 2.6.0 (`versionCode=10`) با همان گواهی امضای نسخههای قبل ساخته شد تا ارتقا بدون حذف اطلاعات ممکن باشد. تمام قابلیتها و مهاجرتهای قبلی حفظ شدند.

## هدف و قابلیت‌ها

مدیریت کارها و برنامهٔ روز، صندوق ورودی ذهن، عادت‌ها و استمرار، اهداف و پروژهها، تقویم شمسی و یادآور محلی، یادداشت و دفتر تصمیم، نقشهٔ زندگی، حالت روز سخت، اتاق تمرکز، حال و انرژی، امور مالی، گزارشها، جستجوی سراسری، پشتیبان رمزگذاریشده و دستیار AI کاملاً اختیاری. تمام قابلیت‌های اصلی آفلایناند؛ هیچ حساب کاربری یا سرور اجباری وجود ندارد.

## معماری واقعی

محیط Termux فاقد Flutter/Dart و SDK کامل Gradle/AGP است؛ خط ساخت آزمونشدهٔ AI Factory استفاده میشود:

```
aapt2 compile --dir res -A assets → javac (android.jar API 35) → d8 (minSdk 24)
→ zipalign-mini → apksigner (v1+v2+v3)
```

- **زبان:** Java خالص، تنها framework اندروید (بدون AndroidX / Room / وابستگی خارجی).
- **داده:** `android.database.sqlite`، نسخهٔ دیتابیس ۲ با ۱۶ جدول؛ مهاجرت ۱→۲ فقط `CREATE`/`ADD COLUMN` و بدون حذف رکورد.
- **امنیت:** PIN با PBKDF2،Android Keystore، قفل بیومتریک واقعی، مجوزهای زمان اجرا، عدم ذخیرهٔ رمز یا کلید در Git/لاگ/پشتیبان.
- **پشتیبان:** فایل `.hmb` رمزگذاریشده با AES-256-GCM، نسخهبندی، checksum، انتخابsection و بازیابی تراکنشی.
- **هوش مصنوعی:** کلاینت OpenAI-compatible با تنظیمات مالک، رضایت صریح، انتخاب منابع ارسال، پیشنهاد قبل از اعمال، محدودیت درخواست و غیرفعال در حالت آفلاین.
- **موتور بصری:** `assets/visual/` شامل HTML/CSS/JavaScript + Canvas 2D؛ رابط محدود `VisualBridge` فقط اطلاعات نمایشی منتقل میکند و WebView تنها محتوای محلی `file:///android_asset/` بارگذاری مینماید.
- **تایپوگرافی:** فونت محلی `Noto Naskh Arabic` با مجوز SIL OFL 1.1 (`assets/fonts/NOTICE.md`) در Native و WebView.
- **دارایی هنری:** تصاویر واقعی Cloudflare Workers AI (`@cf/black-forest-labs/flux-1-schnell`) در `assets/generated/`؛ سرویس مرکزی `AI-Factory/core/cloudflare_assets.py` است، نه اتصال دوم یا کپی Token.

## ساخت و تست

```bash
bash scripts/build-apk.sh          # artifacts/hamrahman-mylife-2.6.0.apk
bash tools/verify.sh               # JVM + migration + JS + static

> GitHub Actions بهصورت `ci/verify.yml.example` ذخیره شده است؛ PAT فعلی مجوز `workflow` ندارد، بنابراین فعالسازی آن نیازمند اعطای scope مربوطه است.
java -cp tests/jvm/out tests.TestRunner
python3 tests/test_migration.py
node tests/visual_engine.test.js
python3 tests/browser/run_browser_tests.py
python3 tests/test_static.py
```

## ساختار MAIN

```
AndroidManifest.xml                 Activityها، مجوزها و Receiverها
java/com/hamrahman/mylife/
  App.java                         چرخهٔ حیات، کانال اعلان، قفل خودکار
  core/                            Db, Crypto, BackupManager, Planner, Stats, VisualBridge,...
  ui/                              MainActivity و تمام صفحات + Ui, LinearProgress, VisualView
res/                               آیکونها، تمها، تصاویر هنری محلی
assets/visual/                     موتور بصری محلی
assets/generated/                  تصاویر Cloudflare + MANIFEST.json
tests/                             تست JVM، migration، JS، مرورگر و استاتیک
scripts/                           ساخت APK و ابزارهای کمکی
```

## محدودیت‌های شناختهشده

- تست روی گوشی/Emulator و Logcat: **NOT TESTED** (دستگاه متصل نیست).
- Blur کامل Glassmorphism در Native Framework محدود است؛ نسخهٔ وب Blur واقعی دارد.
- تصویر مرجع پیوستشده در محیط توسعه قابلخواندن نبود؛ مقایسه بر اساس توصیف ساختاری آن در `tests/browser/REFERENCE_COMPARISON.md` انجام شد.
- قابلیتهای آزمایشنشده در `TESTING.md` PASS اعلام نشدهاند.

## مجوز و داراییها

- کد منبع تحت مجوز MIT (`LICENSE`).
- فونت `Noto Naskh Arabic` تحت SIL Open Font License 1.1 (`assets/fonts/NOTICE.md`).
- تصاویر اختصاصی توسط Cloudflare Workers AI (`@cf/black-forest-labs/flux-1-schnell`) تولید و در `assets/generated/` همراه با `MANIFEST.json` ثبت شدند (`ASSET_LICENSES.md`).
- هیچ Secret، API Token یا کلید امضایی در مخزن وجود ندارد.

## مشارکت و گزارش مشکل

راهنمای مشارکت: `CONTRIBUTING.md` — خط مشی امنیتی: `SECURITY.md` —و تاریخچهٔ تغییرات: `CHANGELOG.md`.
برای گزارش مشکل ازبخش Issues مخزن GitHub استفاده کنید؛ هرگز Token یا اطلاعات خصوصی را در Issue قرار ندهید.
