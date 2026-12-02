# معماری دستیار هوشمند

## لایهها

- `AssistantEngine` — پردازش محلی زبان فارسی، تشخیص قصد، ساخت پیشنهاد.بدون اینترنت وبدون ارسال داده.
- `AssistantActionRegistry` — لیست سفید عملیات مجاز: task، note، idea، habit. SQL دلخواه و دسترسی فایل ممنوع.
- `Db.assistant_messages` — جدول v3new برای تاریخچه گفتگو، جدولهای قبلیبدون تغییر.
- `AssistantActivity` — رابط گفتگو، پیشنهاد و تأیید کاربر.
- `AiClient` — اتصال اختیاری OpenAI-compatible در تنظیمات؛ پیشفرض غیرفعال.

## جریان

پیام → AssistantEngine → پیشنهاد → تأیید کاربر → Action Registry → Db → نتیجهٔ واقعی → ذخیره درhistory.

## امنیت

- API Key در Keystore،not در Git وnot در لاگ.
- مدل فقط از طریق رابط محدود اجازهٔ اجرای عملیات دارد.
- بدترین حالت: دستیار محلیstill کار میکند.
