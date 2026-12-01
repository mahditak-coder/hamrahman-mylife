# همراه من (MyLife) — 2.2.0

سیستم شخصی مدیریت زندگی: صندوق ورودی ذهن، برنامهٔ روز، تقویم و یادآور‌ها، عادت‌ها و اهداف، نقشهٔ زندگی، حالت روز سخت، اتاق تمرکز واقعی، حال و انرژی، دفتر تصمیم، امور مالی، جستجوی سراسری، پشتیبان رمزگذاریشده و دستیار AI کاملاً اختیاری. تمام قابلیت‌های اصلی آفلایناند و هیچ حساب کاربری یا سرور اجباری وجود ندارد.

موتور بصری محلی (`assets/visual/`) از HTML/CSS/JavaScript و Canvas 2D با رابط محدود `VisualBridge` تغذیه میشود و فقط محتوای داخل APK را بارگذاری میکند.

## چشمانداز

مدیریت کار‌ها، عادت‌ها، اهداف، یادداشت‌های شخصی، تقویم فارسی، یادآوری‌های محلی، گزارش‌های بر اساس داده‌های ثبت‌شده، پشتیبان گیری رمزگذاریشده و دستیار هوش مصنوعی اختیاری متصل به API شخصی مالک.

## معماری واقعی

محیط Termux فاقد Flutter/Dart و SDK کامل Gradle/AGP است؛ بنابراین از خط ساخت آزمونشده AI Factory برای ساخت APK بومی بدون Gradle استفاده میشود:

```
aapt2 compile/link → javac (android.jar API 35) → d8 (minSdk 24)
→ zipalign-mini → apksigner (v1+v2+v3)
```

- **زبان:** Java خالص، تن‌ها از framework اندروید (بدون AndroidX / Room / کتابخانه خارجی).
- **پایگاه داده:** `android.database.sqlite` با هشت جدول: `projects, tasks, habits, habit_logs, goals, goal_steps, notes, settings`.
- **امنیت:** PIN با PBKDF2، قفل خودکار، بیومتریک در صفحه قفل، API Key در Android Keystore (AES-GCM)، عدم نگهداری رمز‌ها در Git/لاگ/پشتیبان.
- **پشتیبان:** فایل `.hmb` با AES-256-GCM و رمز مالک، نسخهبندی، checksum، شمارش رکورد‌ها و بازیابی تراکنشی.
- **هوش مصنوعی:** کلاینت OpenAI-compatible با Base URL و مدل قابلتنظیم، رضایت صریح قبل از ارسال، پیشنهاد قابلبررسی قبل از اعمال، محدودیت درخواست روزانه و غیر‌فعال بودن کامل در حالت آفلاین.
- **هویت بصری ۱.۰.۲:** Design System اختصاصی (`Ui`، `ProgressRing`، `LinearProgress`) با توکن‌های رنگ، فاصله و تایپوگرافی مشخص؛ ۱۷ آیکون برداری یکپارچه در `res/drawable-nodpi/` و تم‌های جداگانه در `res/values/styles.xml`.
- **RTL:** `android:supportsRtl="true"` و چیدمان کاملاً راستبهچپ با فونت پیش‌فرض فارسی اندروید و اعداد فارسی.
- **تم:** روشن و تاریک کاملاً مجزا (سیستمی هم پشتیبانی میشود)؛ نوار عنوان و ناوبری آیکوندار، حالت خالی طراحی شده و انیمیشن کوتاه.
- **تایمر تمرکز:** در نسخهٔ ۱.۰.۲ قابلیتی با این نام وجود نداشت؛ صفحهٔ نمایشی هم ساخته نشد (NOT APPLICABLE).

## ساخت APK

```bash
bash scripts/build-apk.sh
```

خروجی: `artifacts/hamrahman-mylife-1.0.0.apk` (امضاشده با کلید اختصاصی محصول در `~/.af-keys/products/`، خارج از مخزن).

## تست‌ها

```bash
java -cp tests/jvm/out tests.TestRunner   # post-compile: see TESTING.md
python3 tests/test_static.py
```

جزئیات و وضعیت صادقانه تست‌ها: [TESTING.md](TESTING.md).

## ساختار

```
AndroidManifest.xml          مانیفست بومی، مجوز‌ها، تمام Activity و Receiver
res/values/strings.xml       نام برنامه
res/mipmap-*/ic_launcher.png آیکن بومی
java/com/hamrahman/mylife/
  App.java                   چرخه حیات، کانال اعلان، قفل خودکار
  core/                      Db, Crypto, PersianDate, BackupManager, AiClient, AiTools,...
  ui/                        داشبورد و تمام صفحات + سیستم طراحی و نمودار‌ها
scripts/build-apk.sh         خط ساخت واقعی
tests/                       تست JVM و تست‌های ساختاری
```

## حریم خصوصی

هیچ حساب کاربری، سرور اجباری، تبلیغات یا ارسال خودکار داده وجود ندارد. تمام اطلاعات در فضای خصوصی برنامه روی گوشی میماند. کلید API فقط با رضایت و تن‌ها هنگام استفاده از دستیار ارسال میشود و پیش‌فرض در پشتیبان ذخیره نمیشود.
