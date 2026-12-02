package com.hamrahman.mylife.core;

import android.content.Context;

import java.util.List;

/** Tool Registry امن: فقط عملیات مجاز و ازپیشتعریفشده اجرا میشود.
 *  مدل نمیتواند arbitrary SQL or file access. */
public final class AssistantActionRegistry {
    private AssistantActionRegistry() {}

    public static boolean isAllowed(String type) { return AssistantEngine.isAllowedType(type); }

    /** @return پیام نتیجهٔ واقعی از منبع داده */
    public static String apply(Context c, AssistantEngine.Proposal p) {
        if (p == null || !isAllowed(p.type)) return "عملیات مجاز نیست";
        Db db = Db.get(c);
        try {
            if ("task".equals(p.type)) {
                if (p.title.trim().isEmpty()) return "عنوان کار خالی است";
                Models.Task t = new Models.Task();
                t.title = p.title; t.notes = p.detail;
                t.dueAt = p.dueAt; t.reminderMinutes = p.reminderMinutes;
                t.repeatRule = p.repeatRule == null ? "none" : p.repeatRule;
                db.addTask(t);
                ReminderScheduler.reschedule(c);
                return "کار ذخیره شد: " + t.title;
            }
            if ("note".equals(p.type)) {
                Models.Note n = new Models.Note();
                n.title = p.title; n.body = p.detail;
                db.addNote(n);
                return "یادداشت ذخیره شد";
            }
            if ("idea".equals(p.type)) {
                Models.InboxItem i = new Models.InboxItem();
                i.kind = "idea"; i.title = p.title; i.body = p.detail;
                db.addInbox(i);
                return "ایده در صندوق ورودی ذخیره شد";
            }
            List<Models.Habit> habits = db.habits(true);
            for (Models.Habit h : habits) {
                if (p.title.contains(h.name) || p.detail.contains(h.name)) {
                    db.logHabit(h.id, PersianDate.dateKey(System.currentTimeMillis()), 1);
                    return "عادت ثبت شد: " + h.name;
                }
            }
            return "عادت مشخصشده یافت نشد";
        } catch (Exception e) {
            return "عملیات ناموفق بود";
        }
    }
}
