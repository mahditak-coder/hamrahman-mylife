package com.hamrahman.mylife.core;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.hamrahman.mylife.core.Models.*;

import java.util.ArrayList;
import java.util.List;

/** پایگاه داده محلی پایدار — تمام اطلاعات روی گوشی، بدون هرگونه سرور. */
public class Db extends SQLiteOpenHelper {
    public static final String DB_NAME = "hamrahman.db";
    public static final int DB_VERSION = 3;
    private static Db instance;

    public static synchronized Db get(Context c) {
        if (instance == null) instance = new Db(c.getApplicationContext());
        return instance;
    }

    private Db(Context c) { super(c, DB_NAME, null, DB_VERSION); }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE projects (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, color INTEGER DEFAULT 0, created_at INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE tasks (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, notes TEXT, project_id INTEGER DEFAULT 0, priority INTEGER DEFAULT 1, due_at INTEGER DEFAULT 0, done INTEGER DEFAULT 0, created_at INTEGER NOT NULL, completed_at INTEGER DEFAULT 0, repeat_rule TEXT DEFAULT 'none', reminder_minutes INTEGER DEFAULT 0, goal_id INTEGER DEFAULT 0, tags TEXT, archived INTEGER DEFAULT 0)");
        db.execSQL("CREATE INDEX idx_tasks_due ON tasks(due_at)");
        db.execSQL("CREATE INDEX idx_tasks_done ON tasks(done)");
        db.execSQL("CREATE TABLE habits (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, description TEXT, daily INTEGER DEFAULT 1, days_mask INTEGER DEFAULT 127, time_minutes INTEGER DEFAULT -1, active INTEGER DEFAULT 1, archived INTEGER DEFAULT 0, color INTEGER DEFAULT 0, created_at INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE habit_logs (id INTEGER PRIMARY KEY AUTOINCREMENT, habit_id INTEGER NOT NULL, date TEXT NOT NULL, status INTEGER DEFAULT 1, created_at INTEGER NOT NULL, UNIQUE(habit_id,date))");
        db.execSQL("CREATE INDEX idx_logs_date ON habit_logs(date)");
        db.execSQL("CREATE TABLE goals (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, description TEXT, period TEXT DEFAULT 'daily', target REAL DEFAULT 1, current REAL DEFAULT 0, unit TEXT, deadline INTEGER DEFAULT 0, completed INTEGER DEFAULT 0, created_at INTEGER NOT NULL, archived INTEGER DEFAULT 0)");
        db.execSQL("CREATE TABLE goal_steps (id INTEGER PRIMARY KEY AUTOINCREMENT, goal_id INTEGER NOT NULL, title TEXT NOT NULL, done INTEGER DEFAULT 0, position INTEGER DEFAULT 0)");
        db.execSQL("CREATE TABLE notes (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, body TEXT, category TEXT, pinned INTEGER DEFAULT 0, locked INTEGER DEFAULT 0, archived INTEGER DEFAULT 0, created_at INTEGER NOT NULL, updated_at INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX idx_notes_search ON notes(title)");
        db.execSQL("CREATE TABLE settings (key TEXT PRIMARY KEY, value TEXT)");
        db.execSQL("CREATE TABLE backups (id INTEGER PRIMARY KEY AUTOINCREMENT, created_at INTEGER NOT NULL, display_name TEXT, records INTEGER DEFAULT 0, version TEXT, uri TEXT)");
        createV2Tables(db);
        addV2Columns(db);
    }

    private static void addV2Columns(SQLiteDatabase db) {
        addColumn(db, "habits", "paused_until INTEGER DEFAULT 0");
        addColumn(db, "habits", "ease INTEGER DEFAULT 0");
        addColumn(db, "goals", "paused INTEGER DEFAULT 0");
        addColumn(db, "projects", "description TEXT");
        addColumn(db, "tasks", "estimated_min INTEGER DEFAULT 0");
    }

    /** جداول نسخهٔ ۲ — بدون حذف یا باز‌نویسی هیچ رکورد قبلی. */
    private static void createV2Tables(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS inbox_items (id INTEGER PRIMARY KEY AUTOINCREMENT, kind TEXT NOT NULL DEFAULT 'idea', title TEXT NOT NULL, body TEXT, priority INTEGER DEFAULT 1, due_at INTEGER DEFAULT 0, status INTEGER DEFAULT 0, project_id INTEGER DEFAULT 0, goal_id INTEGER DEFAULT 0, audio_path TEXT, created_at INTEGER NOT NULL, updated_at INTEGER NOT NULL, archived INTEGER DEFAULT 0)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_inbox_status ON inbox_items(status)");
        db.execSQL("CREATE TABLE IF NOT EXISTS daily_plan (id INTEGER PRIMARY KEY AUTOINCREMENT, date_key TEXT NOT NULL, task_id INTEGER NOT NULL, start_min INTEGER DEFAULT 480, duration_min INTEGER DEFAULT 30, done INTEGER DEFAULT 0, created_at INTEGER NOT NULL, UNIQUE(date_key,task_id))");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_plan_date ON daily_plan(date_key)");
        db.execSQL("CREATE TABLE IF NOT EXISTS events (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, body TEXT, start_at INTEGER NOT NULL, end_at INTEGER DEFAULT 0, repeat_rule TEXT DEFAULT 'none', reminder_minutes INTEGER DEFAULT 0, task_id INTEGER DEFAULT 0, project_id INTEGER DEFAULT 0, goal_id INTEGER DEFAULT 0, created_at INTEGER NOT NULL, archived INTEGER DEFAULT 0)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_events_start ON events(start_at)");
        db.execSQL("CREATE TABLE IF NOT EXISTS focus_sessions (id INTEGER PRIMARY KEY AUTOINCREMENT, start_at INTEGER NOT NULL, end_at INTEGER DEFAULT 0, duration_sec INTEGER DEFAULT 0, goal_id INTEGER DEFAULT 0, project_id INTEGER DEFAULT 0, note TEXT, created_at INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS energy_logs (id INTEGER PRIMARY KEY AUTOINCREMENT, date_key TEXT NOT NULL, mood INTEGER DEFAULT 3, energy INTEGER DEFAULT 3, note TEXT, created_at INTEGER NOT NULL, UNIQUE(date_key))");
        db.execSQL("CREATE TABLE IF NOT EXISTS decisions (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, reason TEXT, options TEXT, outcome TEXT, lesson TEXT, goal_id INTEGER DEFAULT 0, project_id INTEGER DEFAULT 0, created_at INTEGER NOT NULL, updated_at INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS finance_tx (id INTEGER PRIMARY KEY AUTOINCREMENT, type TEXT NOT NULL, amount_cents INTEGER NOT NULL, category TEXT, note TEXT, due_at INTEGER DEFAULT 0, repeat_rule TEXT DEFAULT 'none', paid INTEGER DEFAULT 1, created_at INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_finance_date ON finance_tx(due_at)");
        db.execSQL("CREATE TABLE IF NOT EXISTS life_domains (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, active INTEGER DEFAULT 1, color INTEGER DEFAULT 0, created_at INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS assistant_messages (id INTEGER PRIMARY KEY AUTOINCREMENT, session_id TEXT NOT NULL, role TEXT NOT NULL, content TEXT NOT NULL, created_at INTEGER NOT NULL)");
    }

    /** مهاجرت ایمن ۱→۲: فقط CREATE و ADD COLUMN؛ هیچ DELETE و هیچ DROP. */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        if (oldV < 2) {
            createV2Tables(db);
            addV2Columns(db);
        }
        if (oldV < 3) {
            // جدولnew —Without حذف یا تغییر جدولهای قبلی
            db.execSQL("CREATE TABLE IF NOT EXISTS assistant_messages (id INTEGER PRIMARY KEY AUTOINCREMENT, session_id TEXT NOT NULL, role TEXT NOT NULL, content TEXT NOT NULL, created_at INTEGER NOT NULL)");
        }
    }

    private static void addColumn(SQLiteDatabase db, String table, String definition) {
        try { db.execSQL("ALTER TABLE " + table + " ADD COLUMN " + definition); }
        catch (Exception ignored) { }
    }

    public SQLiteDatabase w() { return getWritableDatabase(); }
    public SQLiteDatabase r() { return getReadableDatabase(); }

    // ---------------- settings ----------------
    public String setting(String key, String def) {
        Cursor c = r().query("settings", new String[]{"value"}, "key=?", new String[]{key}, null, null, null);
        try { return c.moveToFirst() ? c.getString(0) : def; } finally { c.close(); }
    }
    public void setSetting(String key, String value) {
        ContentValues cv = new ContentValues();
        cv.put("key", key); cv.put("value", value == null ? "" : value);
        w().insertWithOnConflict("settings", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
    }

    // ---------------- projects ----------------
    public long addProject(String name, int color) {
        ContentValues cv = new ContentValues();
        cv.put("name", name); cv.put("color", color); cv.put("created_at", System.currentTimeMillis());
        return w().insert("projects", null, cv);
    }
    public List<Project> projects() {
        List<Project> out = new ArrayList<Project>();
        Cursor c = r().rawQuery("SELECT * FROM projects ORDER BY name", null);
        try {
            while (c.moveToNext()) {
                Project p = new Project();
                p.id = c.getLong(c.getColumnIndex("id")); p.name = c.getString(c.getColumnIndex("name"));
                p.color = c.getInt(c.getColumnIndex("color")); p.createdAt = c.getLong(c.getColumnIndex("created_at"));
                out.add(p);
            }
        } finally { c.close(); }
        return out;
    }
    public void deleteProject(long id) {
        w().delete("projects", "id=?", new String[]{String.valueOf(id)});
        ContentValues cv = new ContentValues(); cv.put("project_id", 0);
        w().update("tasks", cv, "project_id=?", new String[]{String.valueOf(id)});
    }

    // ---------------- tasks ----------------
    private ContentValues taskCv(Task t) {
        ContentValues cv = new ContentValues();
        cv.put("title", t.title); cv.put("notes", t.notes); cv.put("project_id", t.projectId);
        cv.put("priority", t.priority); cv.put("due_at", t.dueAt); cv.put("done", t.done ? 1 : 0);
        cv.put("repeat_rule", t.repeatRule); cv.put("reminder_minutes", t.reminderMinutes);
        cv.put("goal_id", t.goalId); cv.put("tags", t.tags); cv.put("archived", t.archived ? 1 : 0);
        cv.put("estimated_min", t.estimatedMin);
        return cv;
    }
    public long addTask(Task t) {
        t.createdAt = System.currentTimeMillis();
        ContentValues cv = taskCv(t); cv.put("created_at", t.createdAt);
        t.id = w().insert("tasks", null, cv);
        return t.id;
    }
    public void updateTask(Task t) {
        w().update("tasks", taskCv(t), "id=?", new String[]{String.valueOf(t.id)});
    }
    public void deleteTask(long id) { w().delete("tasks", "id=?", new String[]{String.valueOf(id)}); }
    public void setTaskDone(long id, boolean done) {
        ContentValues cv = new ContentValues();
        cv.put("done", done ? 1 : 0);
        cv.put("completed_at", done ? System.currentTimeMillis() : 0);
        w().update("tasks", cv, "id=?", new String[]{String.valueOf(id)});
    }
    public Task getTask(long id) {
        Cursor c = r().rawQuery("SELECT t.*, p.name AS pname FROM tasks t LEFT JOIN projects p ON p.id=t.project_id WHERE t.id=?", new String[]{String.valueOf(id)});
        try { return c.moveToFirst() ? taskFrom(c) : null; } finally { c.close(); }
    }
    private Task taskFrom(Cursor c) {
        Task t = new Task();
        t.id = c.getLong(c.getColumnIndex("id")); t.title = c.getString(c.getColumnIndex("title"));
        int i = c.getColumnIndex("notes"); t.notes = i < 0 ? "" : nvl(c.getString(i));
        t.projectId = c.getLong(c.getColumnIndex("project_id")); t.priority = c.getInt(c.getColumnIndex("priority"));
        t.dueAt = c.getLong(c.getColumnIndex("due_at")); t.done = c.getInt(c.getColumnIndex("done")) == 1;
        t.createdAt = c.getLong(c.getColumnIndex("created_at")); t.completedAt = c.getLong(c.getColumnIndex("completed_at"));
        i = c.getColumnIndex("repeat_rule"); t.repeatRule = i < 0 ? "none" : nvl(c.getString(i));
        i = c.getColumnIndex("reminder_minutes"); t.reminderMinutes = i < 0 ? 0 : c.getInt(i);
        i = c.getColumnIndex("goal_id"); t.goalId = i < 0 ? 0 : c.getLong(i);
        i = c.getColumnIndex("tags"); t.tags = i < 0 ? "" : nvl(c.getString(i));
        i = c.getColumnIndex("archived"); t.archived = i >= 0 && c.getInt(i) == 1;
        i = c.getColumnIndex("pname"); t.projectName = i < 0 ? "" : nvl(c.getString(i));
        i = c.getColumnIndex("estimated_min"); t.estimatedMin = i < 0 ? 0 : c.getInt(i);
        return t;
    }
    private static String nvl(String s) { return s == null ? "" : s; }

    public List<Task> tasks(String where, String[] args, String order) {
        List<Task> out = new ArrayList<Task>();
        String q = "SELECT t.*, p.name AS pname FROM tasks t LEFT JOIN projects p ON p.id=t.project_id"
                + (where == null ? "" : " WHERE " + where) + " ORDER BY " + order;
        Cursor c = r().rawQuery(q, args);
        try { while (c.moveToNext()) out.add(taskFrom(c)); } finally { c.close(); }
        return out;
    }
    public List<Task> activeTasks() { return tasks("archived=0", null, "done ASC, CASE WHEN due_at=0 THEN 1 ELSE 0 END, due_at ASC, priority DESC"); }
    public List<Task> todayTasks() {
        long s = PersianDate.startOfToday(), e = s + 86400000L;
        return tasks("archived=0 AND due_at>=? AND due_at<?", new String[]{String.valueOf(s), String.valueOf(e)}, "done ASC, priority DESC, due_at ASC");
    }
    public List<Task> overdueTasks() {
        return tasks("archived=0 AND done=0 AND due_at>0 AND due_at<?", new String[]{String.valueOf(System.currentTimeMillis())}, "due_at ASC");
    }
    public int countTasks(boolean done) {
        Cursor c = r().rawQuery("SELECT COUNT(*) FROM tasks WHERE archived=0 AND done=?", new String[]{done ? "1" : "0"});
        try { return c.moveToFirst() ? c.getInt(0) : 0; } finally { c.close(); }
    }
    public int countCompletedBetween(long from, long to) {
        Cursor c = r().rawQuery("SELECT COUNT(*) FROM tasks WHERE done=1 AND completed_at>=? AND completed_at<?", new String[]{String.valueOf(from), String.valueOf(to)});
        try { return c.moveToFirst() ? c.getInt(0) : 0; } finally { c.close(); }
    }
    public int countCreatedBetween(long from, long to) {
        Cursor c = r().rawQuery("SELECT COUNT(*) FROM tasks WHERE created_at>=? AND created_at<?", new String[]{String.valueOf(from), String.valueOf(to)});
        try { return c.moveToFirst() ? c.getInt(0) : 0; } finally { c.close(); }
    }

    // ---------------- habits ----------------
    private ContentValues habitCv(Habit h) {
        ContentValues cv = new ContentValues();
        cv.put("name", h.name); cv.put("description", h.description); cv.put("daily", h.daily ? 1 : 0);
        cv.put("days_mask", h.daysMask); cv.put("time_minutes", h.timeMinutes);
        cv.put("active", h.active ? 1 : 0); cv.put("archived", h.archived ? 1 : 0); cv.put("color", h.color);
        return cv;
    }
    public long addHabit(Habit h) {
        h.createdAt = System.currentTimeMillis();
        ContentValues cv = habitCv(h); cv.put("created_at", h.createdAt);
        h.id = w().insert("habits", null, cv); return h.id;
    }
    public void updateHabit(Habit h) { w().update("habits", habitCv(h), "id=?", new String[]{String.valueOf(h.id)}); }
    public void deleteHabit(long id) {
        w().delete("habits", "id=?", new String[]{String.valueOf(id)});
        w().delete("habit_logs", "habit_id=?", new String[]{String.valueOf(id)});
    }
    private Habit habitFrom(Cursor c) {
        Habit h = new Habit();
        h.id = c.getLong(c.getColumnIndex("id")); h.name = c.getString(c.getColumnIndex("name"));
        h.description = nvl(c.getString(c.getColumnIndex("description")));
        h.daily = c.getInt(c.getColumnIndex("daily")) == 1;
        h.daysMask = c.getInt(c.getColumnIndex("days_mask")); h.timeMinutes = c.getInt(c.getColumnIndex("time_minutes"));
        h.active = c.getInt(c.getColumnIndex("active")) == 1; h.archived = c.getInt(c.getColumnIndex("archived")) == 1;
        h.color = c.getInt(c.getColumnIndex("color")); h.createdAt = c.getLong(c.getColumnIndex("created_at"));
        return h;
    }
    public List<Habit> habits(boolean activeOnly) {
        String w = activeOnly ? "archived=0 AND active=1" : "archived=0";
        Cursor c = r().rawQuery("SELECT * FROM habits WHERE " + w + " ORDER BY id DESC", null);
        List<Habit> out = new ArrayList<Habit>();
        try { while (c.moveToNext()) out.add(habitFrom(c)); } finally { c.close(); }
        return out;
    }
    public Habit getHabit(long id) {
        Cursor c = r().rawQuery("SELECT * FROM habits WHERE id=?", new String[]{String.valueOf(id)});
        try { return c.moveToFirst() ? habitFrom(c) : null; } finally { c.close(); }
    }
    public void logHabit(long habitId, String date, int status) {
        ContentValues cv = new ContentValues();
        cv.put("habit_id", habitId); cv.put("date", date); cv.put("status", status); cv.put("created_at", System.currentTimeMillis());
        w().insertWithOnConflict("habit_logs", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
    }
    public void setHabitPause(long id, long untilMillis) {
        ContentValues cv = new ContentValues(); cv.put("paused_until", untilMillis);
        w().update("habits", cv, "id=?", new String[]{String.valueOf(id)});
    }
    public void setHabitEase(long id, int ease) {
        ContentValues cv = new ContentValues(); cv.put("ease", Math.max(0, Math.min(2, ease)));
        w().update("habits", cv, "id=?", new String[]{String.valueOf(id)});
    }
    public int habitGapDays(long habitId) {
        int gap = 0;
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.add(java.util.Calendar.DAY_OF_MONTH, -1);
        for (int i = 0; i < 60; i++) {
            if (habitStatus(habitId, PersianDate.dateKey(cal.getTimeInMillis())) == -1) gap++;
            else break;
            cal.add(java.util.Calendar.DAY_OF_MONTH, -1);
        }
        return gap;
    }
    public void removeHabitLog(long habitId, String date) {
        w().delete("habit_logs", "habit_id=? AND date=?", new String[]{String.valueOf(habitId), date});
    }
    public int habitStatus(long habitId, String date) {
        Cursor c = r().rawQuery("SELECT status FROM habit_logs WHERE habit_id=? AND date=?", new String[]{String.valueOf(habitId), date});
        try { return c.moveToFirst() ? c.getInt(0) : -1; } finally { c.close(); }
    }
    public List<HabitLog> logsBetween(String from, String to) {
        List<HabitLog> out = new ArrayList<HabitLog>();
        Cursor c = r().rawQuery("SELECT * FROM habit_logs WHERE date>=? AND date<=? ORDER BY date", new String[]{from, to});
        try {
            while (c.moveToNext()) {
                HabitLog l = new HabitLog();
                l.id = c.getLong(c.getColumnIndex("id")); l.habitId = c.getLong(c.getColumnIndex("habit_id"));
                l.date = c.getString(c.getColumnIndex("date")); l.status = c.getInt(c.getColumnIndex("status"));
                l.createdAt = c.getLong(c.getColumnIndex("created_at")); out.add(l);
            }
        } finally { c.close(); }
        return out;
    }
    public int countDoneLogsBetween(String from, String to) {
        Cursor c = r().rawQuery("SELECT COUNT(*) FROM habit_logs WHERE status=1 AND date>=? AND date<=?", new String[]{from, to});
        try { return c.moveToFirst() ? c.getInt(0) : 0; } finally { c.close(); }
    }
    public int streak(long habitId) {
        int streak = 0;
        java.util.Calendar cal = java.util.Calendar.getInstance();
        for (int i = 0; i < 400; i++) {
            String key = PersianDate.dateKey(cal.getTimeInMillis());
            int st = habitStatus(habitId, key);
            if (st == 1) streak++;
            else if (st == 0) break;
            else if (i == 0) { /* امروز هنوز ثبت نشده — دیروز را بررسی میکنیم */ }
            else break;
            cal.add(java.util.Calendar.DAY_OF_MONTH, -1);
        }
        return streak;
    }

    // ---------------- goals ----------------
    private ContentValues goalCv(Goal g) {
        ContentValues cv = new ContentValues();
        cv.put("title", g.title); cv.put("description", g.description); cv.put("period", g.period);
        cv.put("target", g.target); cv.put("current", g.current); cv.put("unit", g.unit);
        cv.put("deadline", g.deadline); cv.put("completed", g.completed ? 1 : 0); cv.put("archived", g.archived ? 1 : 0);
        return cv;
    }
    public long addGoal(Goal g) {
        g.createdAt = System.currentTimeMillis();
        ContentValues cv = goalCv(g); cv.put("created_at", g.createdAt);
        g.id = w().insert("goals", null, cv); return g.id;
    }
    public void updateGoal(Goal g) { w().update("goals", goalCv(g), "id=?", new String[]{String.valueOf(g.id)}); }
    public void deleteGoal(long id) {
        w().delete("goals", "id=?", new String[]{String.valueOf(id)});
        w().delete("goal_steps", "goal_id=?", new String[]{String.valueOf(id)});
    }
    public List<Goal> goals(boolean activeOnly) {
        Cursor c = r().rawQuery("SELECT * FROM goals WHERE " + (activeOnly ? "archived=0 AND completed=0" : "archived=0") + " ORDER BY deadline ASC, id DESC", null);
        List<Goal> out = new ArrayList<Goal>();
        try { while (c.moveToNext()) {
            Goal g = new Goal();
            g.id = c.getLong(c.getColumnIndex("id")); g.title = c.getString(c.getColumnIndex("title"));
            g.description = nvl(c.getString(c.getColumnIndex("description"))); g.period = c.getString(c.getColumnIndex("period"));
            g.target = c.getDouble(c.getColumnIndex("target")); g.current = c.getDouble(c.getColumnIndex("current"));
            g.unit = nvl(c.getString(c.getColumnIndex("unit"))); g.deadline = c.getLong(c.getColumnIndex("deadline"));
            g.completed = c.getInt(c.getColumnIndex("completed")) == 1; g.archived = c.getInt(c.getColumnIndex("archived")) == 1;
            g.createdAt = c.getLong(c.getColumnIndex("created_at")); out.add(g);
        } } finally { c.close(); }
        return out;
    }
    public Goal getGoal(long id) {
        for (Goal g : goals(false)) if (g.id == id) return g;
        return null;
    }
    public void addStep(long goalId, String title, int position) {
        ContentValues cv = new ContentValues(); cv.put("goal_id", goalId); cv.put("title", title); cv.put("position", position);
        w().insert("goal_steps", null, cv);
    }
    public List<Step> steps(long goalId) {
        List<Step> out = new ArrayList<Step>();
        Cursor c = r().rawQuery("SELECT * FROM goal_steps WHERE goal_id=? ORDER BY position,id", new String[]{String.valueOf(goalId)});
        try { while (c.moveToNext()) {
            Step s = new Step();
            s.id = c.getLong(c.getColumnIndex("id")); s.goalId = c.getLong(c.getColumnIndex("goal_id"));
            s.title = c.getString(c.getColumnIndex("title")); s.done = c.getInt(c.getColumnIndex("done")) == 1;
            s.position = c.getInt(c.getColumnIndex("position")); out.add(s);
        } } finally { c.close(); }
        return out;
    }
    public void setStepDone(long id, boolean done) {
        ContentValues cv = new ContentValues(); cv.put("done", done ? 1 : 0);
        w().update("goal_steps", cv, "id=?", new String[]{String.valueOf(id)});
    }
    public void deleteStep(long id) { w().delete("goal_steps", "id=?", new String[]{String.valueOf(id)}); }

    // ---------------- notes ----------------
    private ContentValues noteCv(Note n) {
        ContentValues cv = new ContentValues();
        cv.put("title", n.title); cv.put("body", n.body); cv.put("category", n.category);
        cv.put("pinned", n.pinned ? 1 : 0); cv.put("locked", n.locked ? 1 : 0); cv.put("archived", n.archived ? 1 : 0);
        return cv;
    }
    public long addNote(Note n) {
        n.createdAt = n.updatedAt = System.currentTimeMillis();
        ContentValues cv = noteCv(n); cv.put("created_at", n.createdAt); cv.put("updated_at", n.updatedAt);
        n.id = w().insert("notes", null, cv); return n.id;
    }
    public void updateNote(Note n) {
        n.updatedAt = System.currentTimeMillis();
        ContentValues cv = noteCv(n); cv.put("updated_at", n.updatedAt);
        w().update("notes", cv, "id=?", new String[]{String.valueOf(n.id)});
    }
    public void deleteNote(long id) { w().delete("notes", "id=?", new String[]{String.valueOf(id)}); }
    public List<Note> notes(boolean includeArchived, String query) {
        StringBuilder q = new StringBuilder("SELECT * FROM notes WHERE 1=1");
        if (!includeArchived) q.append(" AND archived=0");
        if (query != null && query.trim().length() > 0) {
            q.append(" AND (title LIKE ? OR body LIKE ? OR category LIKE ?)");
        }
        q.append(" ORDER BY pinned DESC, updated_at DESC");
        String[] args = (query == null || query.trim().length() == 0) ? null :
                new String[]{"%" + query.trim() + "%", "%" + query.trim() + "%", "%" + query.trim() + "%"};
        List<Note> out = new ArrayList<Note>();
        Cursor c = r().rawQuery(q.toString(), args);
        try { while (c.moveToNext()) {
            Note n = new Note();
            n.id = c.getLong(c.getColumnIndex("id")); n.title = nvl(c.getString(c.getColumnIndex("title")));
            n.body = nvl(c.getString(c.getColumnIndex("body"))); n.category = nvl(c.getString(c.getColumnIndex("category")));
            n.pinned = c.getInt(c.getColumnIndex("pinned")) == 1; n.locked = c.getInt(c.getColumnIndex("locked")) == 1;
            n.archived = c.getInt(c.getColumnIndex("archived")) == 1;
            n.createdAt = c.getLong(c.getColumnIndex("created_at")); n.updatedAt = c.getLong(c.getColumnIndex("updated_at"));
            out.add(n);
        } } finally { c.close(); }
        return out;
    }

    // ---------------- backups metadata ----------------
    public void addBackupMeta(BackupInfo b) {
        ContentValues cv = new ContentValues();
        cv.put("created_at", b.createdAt); cv.put("display_name", b.displayName); cv.put("records", b.records);
        cv.put("version", b.version); cv.put("uri", b.uri);
        b.id = w().insert("backups", null, cv);
    }
    public List<BackupInfo> backups() {
        List<BackupInfo> out = new ArrayList<BackupInfo>();
        Cursor c = r().rawQuery("SELECT * FROM backups ORDER BY created_at DESC", null);
        try { while (c.moveToNext()) {
            BackupInfo b = new BackupInfo();
            b.id = c.getLong(c.getColumnIndex("id")); b.createdAt = c.getLong(c.getColumnIndex("created_at"));
            b.displayName = nvl(c.getString(c.getColumnIndex("display_name"))); b.records = c.getInt(c.getColumnIndex("records"));
            b.version = nvl(c.getString(c.getColumnIndex("version"))); b.uri = nvl(c.getString(c.getColumnIndex("uri")));
            out.add(b);
        } } finally { c.close(); }
        return out;
    }

    // ================= نسخهٔ ۲: صندوق ورودی ذهن =================
    private ContentValues inboxCv(InboxItem i) {
        ContentValues cv = new ContentValues();
        cv.put("kind", i.kind); cv.put("title", i.title); cv.put("body", i.body);
        cv.put("priority", i.priority); cv.put("due_at", i.dueAt); cv.put("status", i.status);
        cv.put("project_id", i.projectId); cv.put("goal_id", i.goalId);
        cv.put("audio_path", i.audioPath); cv.put("archived", 0);
        return cv;
    }
    public long addInbox(InboxItem i) {
        i.createdAt = i.updatedAt = System.currentTimeMillis();
        ContentValues cv = inboxCv(i); cv.put("created_at", i.createdAt); cv.put("updated_at", i.updatedAt);
        i.id = w().insert("inbox_items", null, cv); return i.id;
    }
    public void updateInbox(InboxItem i) {
        ContentValues cv = inboxCv(i); cv.put("updated_at", System.currentTimeMillis());
        w().update("inbox_items", cv, "id=?", new String[]{String.valueOf(i.id)});
    }
    public void setInboxStatus(long id, int status) {
        ContentValues cv = new ContentValues(); cv.put("status", status);
        cv.put("updated_at", System.currentTimeMillis());
        w().update("inbox_items", cv, "id=?", new String[]{String.valueOf(id)});
    }
    public void archiveInbox(long id, boolean archived) {
        ContentValues cv = new ContentValues(); cv.put("archived", archived ? 1 : 0);
        w().update("inbox_items", cv, "id=?", new String[]{String.valueOf(id)});
    }
    public void deleteInbox(long id) { w().delete("inbox_items", "id=?", new String[]{String.valueOf(id)}); }
    private InboxItem inboxFrom(Cursor c) {
        InboxItem i = new InboxItem();
        i.id = c.getLong(c.getColumnIndex("id")); i.kind = nvl(c.getString(c.getColumnIndex("kind")));
        i.title = nvl(c.getString(c.getColumnIndex("title"))); i.body = nvl(c.getString(c.getColumnIndex("body")));
        i.priority = c.getInt(c.getColumnIndex("priority")); i.dueAt = c.getLong(c.getColumnIndex("due_at"));
        i.status = c.getInt(c.getColumnIndex("status"));
        i.projectId = c.getLong(c.getColumnIndex("project_id")); i.goalId = c.getLong(c.getColumnIndex("goal_id"));
        i.audioPath = nvl(c.getString(c.getColumnIndex("audio_path")));
        i.createdAt = c.getLong(c.getColumnIndex("created_at")); i.updatedAt = c.getLong(c.getColumnIndex("updated_at"));
        return i;
    }
    public List<InboxItem> inbox(boolean includeArchived, String query) {
        StringBuilder q = new StringBuilder("SELECT * FROM inbox_items WHERE 1=1");
        if (!includeArchived) q.append(" AND archived=0");
        if (query != null && query.trim().length() > 0) q.append(" AND (title LIKE ? OR body LIKE ?)");
        q.append(" ORDER BY status ASC, updated_at DESC LIMIT 300");
        String[] args = (query == null || query.trim().length() == 0) ? null
                : new String[]{"%" + query.trim() + "%", "%" + query.trim() + "%"};
        List<InboxItem> out = new ArrayList<InboxItem>();
        Cursor c = r().rawQuery(q.toString(), args);
        try { while (c.moveToNext()) out.add(inboxFrom(c)); } finally { c.close(); }
        return out;
    }
    public int inboxNewCount() {
        Cursor c = r().rawQuery("SELECT COUNT(*) FROM inbox_items WHERE archived=0 AND status=0", null);
        try { return c.moveToFirst() ? c.getInt(0) : 0; } finally { c.close(); }
    }

    // ================= برنامهٔ روز =================
    public void addPlan(String dateKey, long taskId, int startMin, int durationMin) {
        ContentValues cv = new ContentValues();
        cv.put("date_key", dateKey); cv.put("task_id", taskId);
        cv.put("start_min", startMin); cv.put("duration_min", durationMin);
        cv.put("created_at", System.currentTimeMillis());
        w().insertWithOnConflict("daily_plan", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
    }
    public List<PlanBlock> plan(String dateKey) {
        List<PlanBlock> out = new ArrayList<PlanBlock>();
        Cursor c = r().rawQuery("SELECT * FROM daily_plan WHERE date_key=? ORDER BY start_min", new String[]{dateKey});
        try { while (c.moveToNext()) {
            PlanBlock p = new PlanBlock();
            p.id = c.getLong(c.getColumnIndex("id")); p.dateKey = c.getString(c.getColumnIndex("date_key"));
            p.taskId = c.getLong(c.getColumnIndex("task_id"));
            p.startMin = c.getInt(c.getColumnIndex("start_min"));
            p.durationMin = c.getInt(c.getColumnIndex("duration_min"));
            p.done = c.getInt(c.getColumnIndex("done")) == 1;
            out.add(p);
        } } finally { c.close(); }
        return out;
    }
    public void setPlanDone(long id, boolean done) {
        ContentValues cv = new ContentValues(); cv.put("done", done ? 1 : 0);
        w().update("daily_plan", cv, "id=?", new String[]{String.valueOf(id)});
    }
    public void deletePlan(long id) { w().delete("daily_plan", "id=?", new String[]{String.valueOf(id)}); }
    public void clearPlan(String dateKey) { w().delete("daily_plan", "date_key=?", new String[]{dateKey}); }

    // ================= رویداد‌ها =================
    private ContentValues eventCv(Event e) {
        ContentValues cv = new ContentValues();
        cv.put("title", e.title); cv.put("body", e.body); cv.put("start_at", e.startAt);
        cv.put("end_at", e.endAt); cv.put("repeat_rule", e.repeatRule);
        cv.put("reminder_minutes", e.reminderMinutes); cv.put("task_id", e.taskId);
        cv.put("project_id", e.projectId); cv.put("goal_id", e.goalId);
        cv.put("archived", e.archived ? 1 : 0);
        return cv;
    }
    public long addEvent(Event e) {
        e.createdAt = System.currentTimeMillis();
        ContentValues cv = eventCv(e); cv.put("created_at", e.createdAt);
        e.id = w().insert("events", null, cv); return e.id;
    }
    public void updateEvent(Event e) { w().update("events", eventCv(e), "id=?", new String[]{String.valueOf(e.id)}); }
    public void deleteEvent(long id) { w().delete("events", "id=?", new String[]{String.valueOf(id)}); }
    public List<Event> events(long from, long to) {
        List<Event> out = new ArrayList<Event>();
        Cursor c = r().rawQuery("SELECT * FROM events WHERE archived=0 AND start_at>=? AND start_at<? ORDER BY start_at",
                new String[]{String.valueOf(from), String.valueOf(to)});
        try { while (c.moveToNext()) {
            Event e = new Event();
            e.id = c.getLong(c.getColumnIndex("id")); e.title = c.getString(c.getColumnIndex("title"));
            e.body = nvl(c.getString(c.getColumnIndex("body"))); e.startAt = c.getLong(c.getColumnIndex("start_at"));
            e.endAt = c.getLong(c.getColumnIndex("end_at")); e.repeatRule = nvl(c.getString(c.getColumnIndex("repeat_rule")));
            e.reminderMinutes = c.getInt(c.getColumnIndex("reminder_minutes"));
            e.taskId = c.getLong(c.getColumnIndex("task_id")); e.projectId = c.getLong(c.getColumnIndex("project_id"));
            e.goalId = c.getLong(c.getColumnIndex("goal_id")); e.createdAt = c.getLong(c.getColumnIndex("created_at"));
            out.add(e);
        } } finally { c.close(); }
        return out;
    }

    // ================= تمرکز =================
    public long addFocusSession(FocusSession s) {
        ContentValues cv = new ContentValues();
        cv.put("start_at", s.startAt); cv.put("end_at", s.endAt); cv.put("duration_sec", s.durationSec);
        cv.put("goal_id", s.goalId); cv.put("project_id", s.projectId); cv.put("note", s.note);
        cv.put("created_at", System.currentTimeMillis());
        return w().insert("focus_sessions", null, cv);
    }
    public List<FocusSession> focusSessions(long from, long to) {
        List<FocusSession> out = new ArrayList<FocusSession>();
        Cursor c = r().rawQuery("SELECT * FROM focus_sessions WHERE start_at>=? AND start_at<? ORDER BY start_at DESC",
                new String[]{String.valueOf(from), String.valueOf(to)});
        try { while (c.moveToNext()) {
            FocusSession s = new FocusSession();
            s.id = c.getLong(c.getColumnIndex("id")); s.startAt = c.getLong(c.getColumnIndex("start_at"));
            s.endAt = c.getLong(c.getColumnIndex("end_at")); s.durationSec = c.getInt(c.getColumnIndex("duration_sec"));
            s.goalId = c.getLong(c.getColumnIndex("goal_id")); s.projectId = c.getLong(c.getColumnIndex("project_id"));
            s.note = nvl(c.getString(c.getColumnIndex("note"))); out.add(s);
        } } finally { c.close(); }
        return out;
    }
    public int focusSeconds(long from, long to) {
        Cursor c = r().rawQuery("SELECT COALESCE(SUM(duration_sec),0) FROM focus_sessions WHERE start_at>=? AND start_at<?",
                new String[]{String.valueOf(from), String.valueOf(to)});
        try { return c.moveToFirst() ? c.getInt(0) : 0; } finally { c.close(); }
    }

    // ================= حال و انرژی =================
    public void logEnergy(String dateKey, int mood, int energy, String note) {
        ContentValues cv = new ContentValues();
        cv.put("date_key", dateKey); cv.put("mood", mood); cv.put("energy", energy);
        cv.put("note", note); cv.put("created_at", System.currentTimeMillis());
        w().insertWithOnConflict("energy_logs", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
    }
    public EnergyLog energy(String dateKey) {
        Cursor c = r().rawQuery("SELECT * FROM energy_logs WHERE date_key=?", new String[]{dateKey});
        try {
            if (!c.moveToFirst()) return null;
            EnergyLog e = new EnergyLog();
            e.id = c.getLong(c.getColumnIndex("id")); e.dateKey = c.getString(c.getColumnIndex("date_key"));
            e.mood = c.getInt(c.getColumnIndex("mood")); e.energy = c.getInt(c.getColumnIndex("energy"));
            e.note = nvl(c.getString(c.getColumnIndex("note"))); return e;
        } finally { c.close(); }
    }
    public List<EnergyLog> energyBetween(String from, String to) {
        List<EnergyLog> out = new ArrayList<EnergyLog>();
        Cursor c = r().rawQuery("SELECT * FROM energy_logs WHERE date_key>=? AND date_key<=? ORDER BY date_key",
                new String[]{from, to});
        try { while (c.moveToNext()) {
            EnergyLog e = new EnergyLog();
            e.dateKey = c.getString(c.getColumnIndex("date_key")); e.mood = c.getInt(c.getColumnIndex("mood"));
            e.energy = c.getInt(c.getColumnIndex("energy")); e.note = nvl(c.getString(c.getColumnIndex("note")));
            out.add(e);
        } } finally { c.close(); }
        return out;
    }

    // ================= تصمیم‌ها =================
    private ContentValues decisionCv(Decision d) {
        ContentValues cv = new ContentValues();
        cv.put("title", d.title); cv.put("reason", d.reason); cv.put("options", d.options);
        cv.put("outcome", d.outcome); cv.put("lesson", d.lesson); cv.put("goal_id", d.goalId);
        cv.put("project_id", d.projectId);
        return cv;
    }
    public long addDecision(Decision d) {
        d.createdAt = d.updatedAt = System.currentTimeMillis();
        ContentValues cv = decisionCv(d); cv.put("created_at", d.createdAt); cv.put("updated_at", d.updatedAt);
        d.id = w().insert("decisions", null, cv); return d.id;
    }
    public void updateDecision(Decision d) {
        ContentValues cv = decisionCv(d); cv.put("updated_at", System.currentTimeMillis());
        w().update("decisions", cv, "id=?", new String[]{String.valueOf(d.id)});
    }
    public void deleteDecision(long id) { w().delete("decisions", "id=?", new String[]{String.valueOf(id)}); }
    public List<Decision> decisions(String query) {
        StringBuilder q = new StringBuilder("SELECT * FROM decisions WHERE 1=1");
        if (query != null && query.trim().length() > 0)
            q.append(" AND (title LIKE ? OR reason LIKE ? OR lesson LIKE ?)");
        q.append(" ORDER BY updated_at DESC");
        String[] args = (query == null || query.trim().length() == 0) ? null
                : new String[]{"%" + query.trim() + "%", "%" + query.trim() + "%", "%" + query.trim() + "%"};
        List<Decision> out = new ArrayList<Decision>();
        Cursor c = r().rawQuery(q.toString(), args);
        try { while (c.moveToNext()) {
            Decision d = new Decision();
            d.id = c.getLong(c.getColumnIndex("id")); d.title = nvl(c.getString(c.getColumnIndex("title")));
            d.reason = nvl(c.getString(c.getColumnIndex("reason"))); d.options = nvl(c.getString(c.getColumnIndex("options")));
            d.outcome = nvl(c.getString(c.getColumnIndex("outcome"))); d.lesson = nvl(c.getString(c.getColumnIndex("lesson")));
            d.goalId = c.getLong(c.getColumnIndex("goal_id")); d.projectId = c.getLong(c.getColumnIndex("project_id"));
            d.createdAt = c.getLong(c.getColumnIndex("created_at")); d.updatedAt = c.getLong(c.getColumnIndex("updated_at"));
            out.add(d);
        } } finally { c.close(); }
        return out;
    }

    // ================= مالی =================
    private ContentValues txCv(FinanceTx t) {
        ContentValues cv = new ContentValues();
        cv.put("type", t.type); cv.put("amount_cents", t.amountCents); cv.put("category", t.category);
        cv.put("note", t.note); cv.put("due_at", t.dueAt); cv.put("repeat_rule", t.repeatRule);
        cv.put("paid", t.paid ? 1 : 0);
        return cv;
    }
    public long addTx(FinanceTx t) {
        t.createdAt = System.currentTimeMillis();
        ContentValues cv = txCv(t); cv.put("created_at", t.createdAt);
        return w().insert("finance_tx", null, cv);
    }
    public void updateTx(FinanceTx t) { w().update("finance_tx", txCv(t), "id=?", new String[]{String.valueOf(t.id)}); }
    public void deleteTx(long id) { w().delete("finance_tx", "id=?", new String[]{String.valueOf(id)}); }
    public List<FinanceTx> transactions(String type, long from, long to) {
        StringBuilder q = new StringBuilder("SELECT * FROM finance_tx WHERE 1=1");
        if (type != null) q.append(" AND type=?");
        if (to > from) q.append(" AND due_at>=? AND due_at<?");
        q.append(" ORDER BY due_at DESC LIMIT 300");
        List<String> a = new ArrayList<String>();
        if (type != null) a.add(type);
        if (to > from) { a.add(String.valueOf(from)); a.add(String.valueOf(to)); }
        List<FinanceTx> out = new ArrayList<FinanceTx>();
        Cursor c = r().rawQuery(q.toString(), a.toArray(new String[0]));
        try { while (c.moveToNext()) {
            FinanceTx t = new FinanceTx();
            t.id = c.getLong(c.getColumnIndex("id")); t.type = c.getString(c.getColumnIndex("type"));
            t.amountCents = c.getLong(c.getColumnIndex("amount_cents"));
            t.category = nvl(c.getString(c.getColumnIndex("category"))); t.note = nvl(c.getString(c.getColumnIndex("note")));
            t.dueAt = c.getLong(c.getColumnIndex("due_at")); t.repeatRule = nvl(c.getString(c.getColumnIndex("repeat_rule")));
            t.paid = c.getInt(c.getColumnIndex("paid")) == 1; t.createdAt = c.getLong(c.getColumnIndex("created_at"));
            out.add(t);
        } } finally { c.close(); }
        return out;
    }
    public long financeTotal(String type, long from, long to) {
        Cursor c = r().rawQuery("SELECT COALESCE(SUM(amount_cents),0) FROM finance_tx WHERE type=? AND due_at>=? AND due_at<?",
                new String[]{type, String.valueOf(from), String.valueOf(to)});
        try { return c.moveToFirst() ? c.getLong(0) : 0; } finally { c.close(); }
    }

    // ================= نقشهٔ زندگی =================
    public long addDomain(String name, int color) {
        ContentValues cv = new ContentValues();
        cv.put("name", name); cv.put("color", color); cv.put("created_at", System.currentTimeMillis());
        return w().insert("life_domains", null, cv);
    }
    public List<LifeDomain> domains() {
        List<LifeDomain> out = new ArrayList<LifeDomain>();
        Cursor c = r().rawQuery("SELECT * FROM life_domains WHERE active=1 ORDER BY id", null);
        try { while (c.moveToNext()) {
            LifeDomain d = new LifeDomain();
            d.id = c.getLong(c.getColumnIndex("id")); d.name = c.getString(c.getColumnIndex("name"));
            d.active = true; d.color = c.getInt(c.getColumnIndex("color")); out.add(d);
        } } finally { c.close(); }
        return out;
    }
    public void deleteDomain(long id) { w().delete("life_domains", "id=?", new String[]{String.valueOf(id)}); }

    // ================= دستیار =================
    public void addAssistantMessage(String session, String role, String content) {
        ContentValues cv = new ContentValues();
        cv.put("session_id", session); cv.put("role", role); cv.put("content", content);
        cv.put("created_at", System.currentTimeMillis());
        w().insert("assistant_messages", null, cv);
    }
    public List<String[]> assistantMessages(String session, int limit) {
        List<String[]> out = new ArrayList<String[]>();
        Cursor c = r().rawQuery("SELECT role,content FROM assistant_messages WHERE session_id=? ORDER BY id DESC LIMIT ?",
                new String[]{session, String.valueOf(limit)});
        try { while (c.moveToNext()) out.add(new String[]{c.getString(0), c.getString(1)}); }
        finally { c.close(); }
        java.util.Collections.reverse(out);
        return out;
    }
    public void clearAssistantSession(String session) {
        w().delete("assistant_messages", "session_id=?", new String[]{session});
    }
}
