package com.hamrahman.mylife.core;

import java.util.ArrayList;
import java.util.List;

/** موتور محلی دستیار —Without اینترنت،Without ارسال داده، قابل تست JVM.
 *  پیشنهادها فقط پیشنهاداند و تا تأیید کاربر اعمال نمیشوند. */
public final class AssistantEngine {
    private AssistantEngine() {}

    public static class Context {
        public int openTasks;
        public int doneTasksToday;
        public int habitsDone;
        public int habitsTotal;
        public int goals;
        public int notes;
        public int inbox;
        public String focusSuggestion = "";
        public String topTitles = "";
    }

    public static class Proposal {
        public String type = "note";       // task|note|idea|habit
        public String title = "";
        public String detail = "";
        public long dueAt;
        public int reminderMinutes;
        public String repeatRule = "none";
        public String display() {
            return type + ": " + title + (dueAt > 0 ? " — " + PersianDate.formatShort(dueAt) : "");
        }
    }

    public static boolean isAllowedType(String type) {
        return "task".equals(type) || "note".equals(type) || "idea".equals(type) || "habit".equals(type);
    }

    public static class Reply {
        public String text = "";
        public final List<Proposal> proposals = new ArrayList<Proposal>();
        public boolean needsConfirmation() { return !proposals.isEmpty(); }
    }

    public static Reply respond(String input, long now, Context ctx) {
        Reply r = new Reply();
        String s = UiDigits.toLatin(input == null ? "" : input.trim());
        if (s.length() == 0) { r.text = "پیامی دریافت نشد. میتوانید بپرسید «امروز چه کاری انجام بدهم؟»"; return r; }

        if (asksSummary(s)) {
            r.text = "خلاصهٔ وضعیت شما: " + ctx.openTasks + " کار باز، "
                    + ctx.habitsDone + " از " + ctx.habitsTotal + " عادت انجامشده، "
                    + ctx.goals + " هدف فعال، " + ctx.notes + " یادداشت و "
                    + ctx.inbox + " ورودی در صندوق ذهن.";
            return r;
        }
        if (asksPlan(s)) {
            r.text = ctx.focusSuggestion.length() > 0
                    ? "پیشنهاد آفلاین: " + ctx.focusSuggestion + "\nاین پیشنهاد بر اساس کارها و عادتهای ثبتشدهٔ شماست."
                    : "برنامهٔ آمادهای وجود ندارد؛ ابتدا یک کار یا عادت ثبت کنید.";
            return r;
        }
        if (asksSearch(s)) {
            r.text = ctx.topTitles.length() > 0
                    ? "موارد مرتبط:\n" + ctx.topTitles : "موردی برای نمایش وجود ندارد.";
            return r;
        }
        if (asksHabit(s)) {
            Proposal p = new Proposal();
            p.type = "habit"; p.title = "ثبت انجام عادت امروز";
            p.detail = "عادت مشخصشده در پیام";
            r.proposals.add(p);
            r.text = "پیشنهاد: انجام عادت امروز ثبت شود. تأیید کنید.";
            return r;
        }
        if (asksReminder(s) || asksTask(s)) {
            QuickCaptureParser.Result parsed = QuickCaptureParser.parse(stripCommand(s), now);
            if (parsed.title.length() == 0) {
                r.text = "عنوانی برای ذخیره پیدا نکردم. لطفاً آن را مشخص کنید.";
                return r;
            }
            Proposal p = new Proposal();
            p.type = "task"; p.title = parsed.title; p.detail = parsed.notes;
            p.dueAt = parsed.hasDate || parsed.hasTime ? parsed.dueAt : 0;
            p.reminderMinutes = parsed.reminderMinutes; p.repeatRule = parsed.repeatRule;
            r.proposals.add(p);
            r.text = "پیشنهاد:\n" + p.display()
                    + (parsed.notes.length() > 0 ? "\n" + parsed.notes : "")
                    + "\nپس از تأیید ذخیره میشود.";
            return r;
        }
        if (asksNote(s)) {
            Proposal p = new Proposal();
            p.type = "note"; p.title = stripCommand(s);
            p.detail = "ذخیرهشده توسط دستیار";
            r.proposals.add(p);
            r.text = "پیشنهاد: «" + p.title + "» بهعنوان یادداشت ذخیره شود. تأیید کنید.";
            return r;
        }
        r.text = "من دستیار همراه منم. میتوانم کمک کنم: کار یادآوری کنم، یادداشت ذخیره کنم، "
                + "عادت ثبت کنم، خلاصهٔ وضعیت بدهم و برنامهٔ امروز را پیشنهاد کنم. "
                + "برای ذخیره اطلاعات، پیشنهاد را پیش از اعمال به شما نشان میدهم.";
        return r;
    }

    private static boolean asksSummary(String s) {
        return s.contains("خلاصه") || s.contains("وضعیت") || s.contains("گزارش") || s.contains("پیشرفت من");
    }
    private static boolean asksPlan(String s) {
        return s.contains("چه کاری") || s.contains("برنامه") || s.contains("پیشنهاد") || s.contains("الان");
    }
    private static boolean asksSearch(String s) {
        return s.contains("پیدا کن") || s.contains("جستجو") || s.contains("کجاست");
    }
    private static boolean asksHabit(String s) {
        return s.contains("عادت") && (s.contains("ثبت") || s.contains("انجام"));
    }
    private static boolean asksReminder(String s) {
        return s.contains("یادآور") || s.contains("زنگ") || s.contains("ساعت");
    }
    private static boolean asksTask(String s) {
        return s.contains("کار") || s.contains("برای فردا") || s.contains("انجام");
    }
    private static boolean asksNote(String s) {
        return s.contains("یادداشت") || s.contains("ایده") || s.contains("نگه دار") || s.contains("ذخیره");
    }
    private static String stripCommand(String s) {
        return s.replaceAll("^(لطفاً|برای من|یک)\\s+", "")
                .replaceAll("(را\\s+)?(برام|برایم|ذخیره کن|ثبت کن|یادآوری کن|به من بده)\\s*$", "")
                .replaceAll("^(یادداشت|ایده|کار\\s+ new)\\s*:?\\s*", "")
                .trim();
    }
}
