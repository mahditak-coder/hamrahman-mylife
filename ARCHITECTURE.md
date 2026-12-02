# معماری و Baseline — همراه من 2.3.0

تاریخ بررسی: ۱۴۰۵/۹/۱۲

## وضعیت واقعی مخزن

- مخزن: `https://github.com/mahditak-coder/hamrahman-mylife` (PUBLIC)
- شاخه: `main`، Commit مبنا: `0a1eefb9649c2c2ed181d62e6332e710d6f0357d`
- نقطهٔ بازگشت: شاخهٔ `backup/pre-modernization-v2.3.0` و Tag `v2.3.0`
- نسخه: 2.3.0 / versionCode 7 / applicationId `com.hamrahman.mylife`
- گواهی امضا: `CN=Hamrah Man`، SHA-256 `ef4f7b81…` (همان نسخهٔ 2.2.0)
- APK مبنا: ۱۱٬۴۰۶٬۰۹۸ بایت، SHA-256 `02431d79…`

## ابزارهای واقعی محیط

| ابزار | وضعیت |
|---|---|
| Java/Javac 21 | موجود |
| Gradle 9.9.1 | موجود، اما SDK کامل Android و AGP موجود نیست |
| Kotlinc | موجود نیست |
| AndroidX / Jetpack Compose / Room | موجود نیست |
| aapt2 / d8 / apksigner / keytool | موجود |
| android.jar (API 35) | موجود در `~/android-sdk-termux/platforms/android-35` |

**تصمیم:** بازنویسی Gradle/Kotlin/Compose در این محیط امن نیست؛ معماری Java framework-only حفظ میشود. بهجای آن، لایههای Domain/Data/Presentation بهصورت تدریجی و بدون تغییر رفتار فعلی اضافه میشوند.

## ساختار فعلی

- `java/com/hamrahman/mylife/App.java` — چرخهٔ حیات، اعلان، قفل خودکار
- `core/` — Db (SQLite v2، ۱۶ جدول)، Crypto، BackupManager، PersianDate، Planner، HardDay، Stats، Planner، VisualBridge، AiClient، AiTools و ...
- `ui/` — ۲۰ Activity، Ui، VisualView، LinearProgress، ProgressRing، ChartView
- `res/` — تمها، آیکونها و تصاویر محلی
- `assets/visual/` — موتور بصری HTML/CSS/JS/Canvas
- `assets/generated/` — تصاویر Cloudflare Workers AI همراه MANIFEST
- `tests/` — JVM، migration، visual engine، Chromium و استاتیک

## Baseline تستها

| تست | نتیجه |
|---|---|
| JVM | PASS 55/55 |
| Migration | PASS 11/11 |
| Visual JS | PASS 32/32 |
| Chromium | PASS (10 صحنه، 360/393/500) |
| Static | PASS 90/90 |
| نصب روی گوشی | NOT TESTED (adb devices خالی) |
| Maestro / UI Automator / TalkBack | BLOCKED |

## لایههای جدید (فاز سوم)

- `data/repository/LifeRepository.java` — منبع واحد دسترسی به Db.
- `domain/usecase/CaptureUseCase.java` و `DailyAdviceUseCase.java` — منطق کسبوکار مستقل از Activity.
- `core/QuickCaptureParser.java`، `core/UiDigits.java`، `core/DailyAdvisor.java` — قاعدههای خالص و قابل تست JVM.
- `.github/workflows/verify.yml` و `tools/verify.sh` — CI بدون نیاز به SDK کامل.

### بررسی فناوری

- Gradle 9.9.1 موجود است، ولی AGP و SDK کامل/AndroidX در محیط مقدور نیستند.
- `kotlinc` موجود نیست؛ مهاجرت Kotlin/Compose فعلاً BLOCKED است (نبود kotlinc و AGP).
- Room ریسک بالایی برای migration دیتای کاربر دارد؛ SQLite v2 فعلی حفظ شد.
- R8/Paging/Baseline Profile بدون زنجیره Gradle قابل اجرا نیستند، از اینرو اضافه نشدند.

## مسائل شناختهشده

- Navigation فعلی پنج گزینهٔ قدیمی دارد و «ثبت سریع» یک دکمهٔ داخل داشبورد است.
- منطق تجزیهٔ متن فارسی «ثبت سریع» وجود ندارد.
- پیشنهاد «الان چه کاری انجام بدهم» بهصورت قاعده محلی وجود ندارد.
- لایهٔ Repository/UseCase متمرکز وجود ندارد و برخی Activityها مستقیم از Db استفاده میکنند.
- CI در GitHub Actions وجود ندارد.

## اصول تغییر

1. حفظ کامل User Data و DB v2، بدون DROP و destructive migration.
2. حفظ امضا و applicationId.
3. قابلیت AI اختیاری و آفلاین برای coreها.
4.لایهٔ جدید باید تست قابل تکرار داشته باشد.
5. هیچ تستی فقط بهدلیل وجود کد PASS اعلام نشود.
