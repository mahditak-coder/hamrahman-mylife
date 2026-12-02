package com.hamrahman.mylife.data.repository;

import android.content.Context;

import com.hamrahman.mylife.core.Db;
import com.hamrahman.mylife.core.DailyAdvisor;
import com.hamrahman.mylife.core.Models;
import com.hamrahman.mylife.core.QuickCaptureParser;

import java.util.ArrayList;
import java.util.List;

/** منبع واحد دسترسی به دادههای محلی — لایهٔ Data. */
public class LifeRepository {
    private final Db db;

    public LifeRepository(Context c) { this.db = Db.get(c); }

    public long saveCapture(QuickCaptureParser.Result r, String titleOverride,
                            long dueOverride, int reminderOverride) {
        Models.Task t = new Models.Task();
        t.title = titleOverride != null && titleOverride.trim().length() > 0
                ? titleOverride.trim() : r.title;
        t.notes = r.notes;
        t.priority = r.repeatRule.equals("none") ? 1 : 1;
        t.dueAt = r.hasDate || r.hasTime ? dueOverride : 0;
        t.reminderMinutes = reminderOverride >= 0 ? reminderOverride : r.reminderMinutes;
        t.repeatRule = r.repeatRule;
        return db.addTask(t);
    }

    public DailyAdvisor.Suggestion advice(int energy, int availableMinutes) {
        List<Models.Task> tasks = db.activeTasks();
        List<DailyAdvisor.HabitState> habits = new ArrayList<DailyAdvisor.HabitState>();
        String key = com.hamrahman.mylife.core.PersianDate.dateKey(System.currentTimeMillis());
        for (Models.Habit h : db.habits(true)) {
            habits.add(new DailyAdvisor.HabitState(h.id, h.name,
                    db.habitStatus(h.id, key) == 1, db.streak(h.id)));
        }
        return DailyAdvisor.suggest(energy, availableMinutes, tasks, habits);
    }

    public void completeTask(long id) { db.setTaskDone(id, true); }

    public void completeHabit(long id) {
        db.logHabit(id, com.hamrahman.mylife.core.PersianDate.dateKey(System.currentTimeMillis()), 1);
    }

    public Db raw() { return db; }
}
