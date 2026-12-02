# معماری محصول — همراه من 2.6.0

- Native Java framework-only، SQLite v3، WebView محلی، VisualBridge محدود.
- لایهها: `ui/` (Presentation)، `domain/usecase`، `data/repository`، `core/` (منطق خالص و امنیت).
- ناوبری چهارگانه: خانه، امکانات، دستیار، فضای من.
- دستیار: AssistantEngine + AssistantActionRegistry + جدول history.
- OFFLINE Core:تمام featureها بدون سرور کار میکنند؛ AI خارجی اختیاری.
- امنیت: Keystore، PIN/بیومتریک، `.hmb` رمزگذاریشده،هیچ Secret در Git.
