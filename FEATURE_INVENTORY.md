# Feature Inventory — همراه من 2.5.0

منبع: سورس واقعی مخزن (`java/`, `AndroidManifest.xml`) —not report قبلی.

## جدولfeatureها

| Feature | Activity/Module | مسیر فعلی | وابستگی | وضعیت | جایگاهnew |
|---|---|---|---|---|---|
| خانه/داشبورد | MainActivity | تب امروز | Db, Stats, VisualBridge | PASS | خانه |
| کارها | TasksActivity | تب امروز → کارها | Db, ReminderScheduler | PASS | امکادات ← زمان |
| برنامه روز | DailyPilotActivity | تب امروز → برنامه | Planner, Db | PASS | امکانات ← zaman |
| تقویم/رویداد | CalendarActivity | More | Db.events | PASS | امکانات ← زمان |
| یادآور | ReminderScheduler/Receiver | عمومی | AlarmManager | PASS | امکانات ← زمان |
| صندوق ورودی | InboxActivity | More | Db.inbox, MediaRecorder | PASS | امکانات ← ذهن |
| یادداشت | NotesActivity | More | Db.notes, PIN | PASS | امکانات ← ذهن |
| تصمیم | DecisionsActivity | More | Db.decisions | PASS | امکانات ← رشد |
| عادت | HabitsActivity | More | Db.habits, habit_logs | PASS | امکانات ← رشد |
| هدف | GoalsActivity | More | Db.goals | PASS | امکانات ← رشد |
| نقشه زندگی | LifeMapActivity | More | Db.domains, domainCount | PASS | امکانات ← رشد |
| حال/انرژی | EnergyActivity | More | Db.energy_logs | PASS | امکانات ← سلامت |
| تمرکز | FocusRoomActivity | More | Db.focus_sessions, Prefs | PASS | امکانات ← سلامت |
| حالت روز سخت | HardDay + MainActivity | خانه | Db | PASS | خانه + امکانات |
| مالی | FinanceActivity | More | Db.finance_tx | PASS | امکانات ← ابزار |
| گزارش | ReportsActivity | More | Stats, Db | PASS | امکانات ← مدیریت |
| جستجو | SearchActivity | More | Db + DESTINATIONS | PASS | امکانات ← ابزار |
| پیشنهاد آفلاین | DailyAdvisor | خانه | LifeRepository | PASS | خانه |
| ثبت سریع فارسی | QuickCaptureParser | خانه + تب مرکزی | CaptureUseCase | PASS | خانه |
| دستیار AI | AssistantActivity | More | AiClient, AiTools | PARTIAL | تب دستیار |
| امنیت/PIN/Keystore | Crypto, LockActivity | Setup/Lock | Android Keystore | PASS | فضای من |
| بیومتریک | LockActivity | Lock | BiometricPrompt | PASS | فضای من |
| پشتیبان hmb/json | BackupManager, Settings | تنظیمات | Crypto | PASS | فضای من |
| تنظیمات/تم | SettingsActivity | More | Prefs | PASS | فضای من |
| Visual Engine | assets/visual, VisualView | 6 صفحات | VisualBridge | PASS | حفظشده |

## همپوشانیها

- «ثبت سریع» و «صندوق ورودی» هر دو ورودی میگیرند: ثبت سریع → تبدیل به کار؛ Inbox → ذخیره خامthen تبدیل. حفظ میشوند.
- «کارها»، «برنامه روز» و «تقویم» مکملاند: اولویت، زمانبندی، موعد. حفظ میشوند.
- «گزارش» و «نقشه زندگی» هر دو از Db تغذیه میشوند؛ جداگانه باقی میمانند.

## تصمیم ناوبری

چهار مقصد اصلی: **خانه، امکانات، دستیار، فضای من**. تمامfeatureها در «امکادات»with دستهبندی بصری و جستجو قابل دسترساند.
