package com.hamrahman.mylife.core;

import android.content.Context;

import java.util.Calendar;
import java.util.List;

/** تبدیل پیشنهاد هوش مصنوعی به «عمل قابل بررسی» — هیچ تغییری بدون تأیید مالک اعمال نمیشود. */
public final class AiTools {
    private AiTools() {}


    public static final String SYSTEM =
            "You are a personal planning assistant. The user speaks Persian. "
            + "Reply ONLY with a JSON array of proposed actions, no markdown, no explanation. "
            + "Each item: {\"type\":\"task|habit|goal|note\",\"title\":string,\"detail\":string,"
            + "\"priority\":0..3,\"due_offset_days\":integer,\"reminder_minutes\":integer,\"target\":number}. "
            + "Also add \"basis\": a short Persian sentence explaining why you proposed it. "
            + "If nothing is needed reply []. Keep titles short and in Persian.";

    /** حداقل اطلاعات — بدون محتوای یادداشت‌های خصوصی مگر اینکه صریحاً انتخاب شده باشند. */
    public static String context(Context c, boolean includeNoteTitles) {
        return context(c, true, true, true, includeNoteTitles);
    }

    /** کاربر صریحاً انتخاب میکند کدامsectionها اجازهٔ ارسال دارند. */
    public static String context(Context c, boolean tasks, boolean habits,
                                 boolean goals, boolean includeNoteTitles) {
        Db db = Db.get(c);
        StringBuilder b = new StringBuilder();
        b.append("Today: ").append(PersianDate.format(System.currentTimeMillis())).append("\n");
        if (tasks) {
            List<Models.Task> ts = db.tasks("archived=0 AND done=0", null, "priority DESC");
            b.append("Open tasks (").append(ts.size()).append("):\n");
            for (int i = 0; i < Math.min(ts.size(), 15); i++)
                b.append("- ").append(ts.get(i).title).append("\n");
        }
        if (habits) {
            List<Models.Habit> hs = db.habits(true);
            b.append("Habits:\n");
            for (Models.Habit h : hs) b.append("- ").append(h.name)
                    .append(" (streak ").append(db.streak(h.id)).append(")\n");
        }
        if (goals) {
            List<Models.Goal> gs = db.goals(true);
            b.append("Goals:\n");
            for (Models.Goal g : gs) b.append("- ").append(g.title).append("\n");
        }
        if (includeNoteTitles) {
            b.append("Note titles:\n");
            for (Models.Note n : db.notes(false, null)) if (!n.locked) b.append("- ").append(n.title).append("\n");
        }
        return b.toString();
    }

    public static List<ActionParser.Action> parse(String response) throws Exception {
        return ActionParser.parse(response);
    }

    public static void apply(Context c, List<ActionParser.Action> actions) {
        Db db = Db.get(c);
        for (ActionParser.Action a : actions) {
            if ("task".equals(a.type)) {
                Models.Task t = new Models.Task();
                t.title = a.title; t.notes = a.detail; t.priority = a.priority;
                t.reminderMinutes = a.reminderMinutes;
                Calendar cal = Calendar.getInstance();
                cal.add(Calendar.DAY_OF_MONTH, a.dueOffsetDays);
                cal.set(Calendar.HOUR_OF_DAY, 9); cal.set(Calendar.MINUTE, 0);
                t.dueAt = cal.getTimeInMillis();
                db.addTask(t);
            } else if ("habit".equals(a.type)) {
                Models.Habit h = new Models.Habit();
                h.name = a.title; h.description = a.detail; h.daily = true; h.daysMask = 0x7F;
                db.addHabit(h);
            } else if ("goal".equals(a.type)) {
                Models.Goal g = new Models.Goal();
                g.title = a.title; g.description = a.detail; g.period = "weekly";
                g.target = a.target > 0 ? a.target : 1;
                Calendar cal = Calendar.getInstance(); cal.add(Calendar.DAY_OF_MONTH, 30);
                g.deadline = cal.getTimeInMillis();
                db.addGoal(g);
            } else {
                Models.Note n = new Models.Note();
                n.title = a.title; n.body = a.detail;
                db.addNote(n);
            }
        }
        ReminderScheduler.reschedule(c);
    }
}
