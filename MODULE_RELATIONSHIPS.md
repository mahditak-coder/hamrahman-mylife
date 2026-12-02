# روابط ماژولها

- **Db (SQLite v2)** منبع دادهٔ واحد: کارها، عادت‌ها، اهداف، یادداشت، صندوق ورودی، برنامه، رویداد، تمرکز، انرژی، تصمیم، مالی و تنظیمات.
- **LifeRepository** لایهٔ دسترسی به Db؛ **CaptureUseCase** و **DailyAdviceUseCase** منطقDomainاند.
- **ReminderScheduler** از Db تغذیه و AlarmManager را مدیریت میکند.
- **VisualBridge** فقط اطلاعات نمایشی به JavaScript میدهد؛ SQLite/PIN/Keystore در JavaScript وجود ندارد.
- **AssistantActivity** از AiClient (اختیاری) و بهزودی AssistantEngine (محلی) استفاده میکند.
- **BackupManager** جدولها را از Db جمع و `.hmb`/JSONتولید میکند؛ cryptographic توسط Crypto.
- **SettingsActivity** Prefs و Keystore را تنظیم میکند؛ **SpaceActivity** نمای و شخصیسازی داشبورد.
- **FeatureHub (MoreActivity)** فقط ناوبری است؛دادهها را مستقیم تغییر نمیدهد.
