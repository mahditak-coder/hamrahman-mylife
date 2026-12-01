package com.hamrahman.mylife.core;

import android.content.Context;

import java.util.Calendar;

/** ساخت دورهٔ بعدی کار‌های تکرارشونده پس از تکمیل — بدون از دست رفتن سابقه. */
public final class RepeatEngine {
    private RepeatEngine() {}

    public static void next(Db db, Models.Task t) {
        if (t == null || "none".equals(t.repeatRule)) return;
        long base = t.dueAt > 0 ? t.dueAt : System.currentTimeMillis();
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(base);
        if ("daily".equals(t.repeatRule)) c.add(Calendar.DAY_OF_MONTH, 1);
        else if ("weekly".equals(t.repeatRule)) c.add(Calendar.WEEK_OF_YEAR, 1);
        else if ("monthly".equals(t.repeatRule)) c.add(Calendar.MONTH, 1);
        Models.Task n = new Models.Task();
        n.title = t.title; n.notes = t.notes; n.projectId = t.projectId; n.priority = t.priority;
        n.dueAt = c.getTimeInMillis(); n.repeatRule = t.repeatRule;
        n.reminderMinutes = t.reminderMinutes; n.goalId = t.goalId; n.tags = t.tags;
        db.addTask(n);
    }
}
