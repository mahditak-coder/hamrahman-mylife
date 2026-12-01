# مشارکت

1. مخزن را fork کنید و شاخهٔ کاری بسازید.
2. از `bash scripts/build-apk.sh` برای ساخت APK استفاده کنید.
3. قبل از ارسال Pull Request، تستها را اجرا کنید:

```bash
java -cp tests/jvm/out tests.TestRunner
python3 tests/test_migration.py
node tests/visual_engine.test.js
python3 tests/browser/run_browser_tests.py
python3 tests/test_static.py
```

4. تغییرات را کوچک، قابل بررسی و همراه با توضیح فارسی نگه دارید.
5. هیچ Secret، API Token، کلید امضا، دیتابیس شخصی یا اطلاعات خصوصی وارد مخزن نکنید.
6. قابلیت جدید فقط در صورتی پذیرفته میشود که آفلاین کار کند، داده واقعی ذخیره کند و تست قابل تکرار داشته باشد.

برای گزارش مشکل از بخش Issues مخزن GitHub استفاده کنید.
