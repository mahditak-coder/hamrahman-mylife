package com.hamrahman.mylife.ui;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.hamrahman.mylife.R;
import com.hamrahman.mylife.core.Db;
import com.hamrahman.mylife.core.Models;
import com.hamrahman.mylife.core.Permissions;
import com.hamrahman.mylife.core.PersianDate;
import com.hamrahman.mylife.core.Prefs;
import com.hamrahman.mylife.core.Stats;

import java.util.Calendar;
import java.util.List;

/** داشبورد ۱.۰.۲ — مرکز کنترل روز: اطلاعات مفید، قابل اقدام و بدون فضای خالی. */
public class MainActivity extends BaseActivity {
    private LinearLayout root;
    private LinearLayout cards;
    private Db db;
    private VisualView visual;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!ready()) return;
        Ui.init(this);
        setTitle("همراه من");
        Permissions.requestNotifications(this);
        db = Db.get(this);
        root = Ui.column(this);
        root.setPadding(0, 0, 0, Ui.dp(this, Ui.SPACE_XL));
        visual = new VisualView(this, "dashboard", 240);
        root.addView(visual);
        cards = Ui.column(this);
        cards.setPadding(Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_M),
                Ui.dp(this, Ui.SPACE_L), 0);
        root.addView(cards);
        ScrollView scroll = Ui.scroll(this);
        scroll.addView(root);
        setThemedPage("همراه من", "دستیار شخصی همراه من", scroll, bottomNav());
        render();
    }

    @Override protected void onResume() {
        super.onResume();
        if (visual != null) visual.resume();
        if (root != null) render();
    }

    @Override protected void onPause() {
        if (visual != null) visual.pause();
        super.onPause();
    }

    @Override protected void onDestroy() {
        if (visual != null) visual.release();
        super.onDestroy();
    }

    private View bottomNav() {
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setBackgroundColor(Ui.CARD);
        nav.setPadding(Ui.dp(this, Ui.SPACE_S), Ui.dp(this, Ui.SPACE_S),
                Ui.dp(this, Ui.SPACE_S), Ui.dp(this, Ui.SPACE_S));
        nav.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 68)));
        addNav(nav, "خانه", R.drawable.ic_home, true, null);
        addNav(nav, "کار‌ها", R.drawable.ic_tasks, false, TasksActivity.class);
        addNav(nav, "عادت‌ها", R.drawable.ic_habits, false, HabitsActivity.class);
        addNav(nav, "دستیار", R.drawable.ic_assistant, false, AssistantActivity.class);
        addNav(nav, "بیشتر", R.drawable.ic_forward, false, MoreActivity.class);
        addNav(nav, "تنظیمات", R.drawable.ic_settings, false, SettingsActivity.class);
        return nav;
    }

    private void addNav(LinearLayout nav, String label, int icon, boolean active, final Class<?> cls) {
        View v = Ui.iconButton(this, icon, label, active, cls == null ? null : new View.OnClickListener() {
            public void onClick(View view) { startActivity(new Intent(MainActivity.this, cls)); }
        });
        v.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.MATCH_PARENT, 1));
        nav.addView(v);
    }

    private void render() {
        cards.removeAllViews();
        final Runnable refresh = new Runnable() { public void run() { render(); } };
        long now = System.currentTimeMillis();
        String day = PersianDate.weekday(now), date = PersianDate.format(now);

        // ۱) خوشامدگویی + اقدام سریع
        LinearLayout head = Ui.hero(this, "سلام، " + day + " " + date,
                "امروز چه چیزی را پیش‌میبریم؟");
        LinearLayout quickRow = Ui.row(this);
        quickRow.setPadding(0, Ui.dp(this, Ui.SPACE_M), 0, 0);
        LinearLayout add = Ui.iconButton(this, R.drawable.ic_add, "کار سریع", false,
                new View.OnClickListener() { public void onClick(View v) { quickAddTask(refresh); } });
        add.setBackground(Ui.shape(Ui.ACCENT, 14, this));
        add.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, 110),
                Ui.dp(this, 64)));
        quickRow.addView(add);
        TextView hint = Ui.text(this, "یک کار را در کمتر از ۱۰ ثانیه ثبت کنید", 12,
                Ui.isDark() ? Color.parseColor("#BFD0EA") : Color.parseColor("#D3E0F7"),
                false, Gravity.RIGHT);
        hint.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        hint.setPadding(Ui.dp(this, Ui.SPACE_M), 0, 0, 0);
        quickRow.addView(hint);
        head.addView(quickRow);
        cards.addView(head);

        // ۲) خلاصهٔ روز — حلقه + شاخص‌ها + نوار پیشرفت
        int progress = Stats.dailyProgress(this);
        LinearLayout focus = Ui.card(this);
        focus.addView(sectionTitle("تمرکز امروز", "پیشرفت واقعی بر اساس کار‌ها و عادت‌های ثبت‌شده"));
        LinearLayout mid = Ui.row(this);
        ProgressRing ring = new ProgressRing(this);
        ring.setProgress(progress);
        ring.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, 108), Ui.dp(this, 108)));
        mid.addView(ring);

        List<Models.Task> today = db.todayTasks();
        int doneT = 0; for (Models.Task t : today) if (t.done) doneT++;
        List<Models.Habit> habits = db.habits(true);
        String key = PersianDate.dateKey(now);
        int doneH = 0; for (Models.Habit h : habits) if (db.habitStatus(h.id, key) == 1) doneH++;
        int maxStreak = 0; for (Models.Habit h : habits) maxStreak = Math.max(maxStreak, db.streak(h.id));

        LinearLayout metrics = new LinearLayout(this);
        metrics.setOrientation(LinearLayout.VERTICAL);
        metrics.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        LinearLayout mrow = Ui.row(this);
        mrow.addView(Ui.metric(this, "کار‌ها", Ui.PersianDateDigits(doneT + "/" + today.size()), Ui.ACCENT));
        mrow.addView(Ui.metric(this, "عادت‌ها", Ui.PersianDateDigits(doneH + "/" + habits.size()), Ui.OK));
        mrow.addView(Ui.metric(this, "استمرار", Ui.PersianDateDigits(String.valueOf(maxStreak)), Ui.WARN));
        metrics.addView(mrow);
        mid.addView(metrics);
        focus.addView(mid);
        LinearProgress bar = new LinearProgress(this, progress, Ui.ACCENT, Ui.OK);
        bar.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Ui.dp(this, 8)));
        bar.setPadding(0, Ui.dp(this, Ui.SPACE_S), 0, 0);
        focus.addView(bar);
        cards.addView(focus);

        // ۳) کار‌های پیشرو و عقب افتاده
        List<Models.Task> important = db.overdueTasks();
        for (Models.Task t : today) if (!t.done && t.priority >= 2 && !important.contains(t)) important.add(t);
        LinearLayout upcoming = Ui.card(this);
        upcoming.addView(sectionTitle("کار‌های پیشرو", "مهم‌ترین کارهایی که منتظر شماست"));
        if (important.isEmpty()) {
            upcoming.addView(Ui.emptyState(this, R.drawable.ic_check,
                    "همهٔ کار‌ها تحت کنترل", "کاری فوری یا عقب افتاده وجود ندارد"));
        } else {
            List<Models.Task> shown = Prefs.getBool(this, Prefs.KEY_HARD_DAY, false)
                ? com.hamrahman.mylife.core.HardDay.reduce(important, 2)
                : important.subList(0, Math.min(3, important.size()));
        for (Models.Task t : shown) upcoming.addView(taskRow(t, refresh));
        }
        cards.addView(upcoming);

        // ۴) عادت‌ها — نوار افقی قابل لمس
        LinearLayout habitCard = Ui.card(this);
        habitCard.addView(sectionTitle("عادت‌های امروز", "برای ثبت انجام، روی آیکون بزنید"));
        if (habits.isEmpty()) {
            habitCard.addView(Ui.emptyState(this, R.drawable.ic_habits,
                    "هنوز عادتی ثبت نشده", "از صفحهٔ عادت‌ها اولین عادت خود را بسازید"));
        } else {
            LinearLayout strip = Ui.row(this);
            for (int i = 0; i < Math.min(5, habits.size()); i++)
                strip.addView(habitChip(habits.get(i), key, refresh));
            habitCard.addView(strip);
        }
        cards.addView(habitCard);

        // ۵) اهداف فعال — پیشرفت خطی
        List<Models.Goal> goals = db.goals(true);
        LinearLayout goalCard = Ui.card(this);
        goalCard.addView(sectionTitle("اهداف فعال", "مسیر پیشرفت شما"));
        if (goals.isEmpty()) {
            goalCard.addView(Ui.emptyState(this, R.drawable.ic_goals,
                    "هدف فعالی وجود ندارد", "یک هدف کوچک انتخاب کنید تا مسیر روشن‌تر شود"));
        } else {
            for (Models.Goal g : goals.subList(0, Math.min(2, goals.size()))) {
                int p = g.target <= 0 ? 0 : (int) Math.round(100 * g.current / g.target);
                goalCard.addView(goalRow(g.title, p));
            }
        }
        cards.addView(goalCard);

        // ۶) دسترسی سریع بدون کارت اضافی
        LinearLayout tools = Ui.card(this);
        tools.addView(sectionTitle("دسترسی سریع", "رفتن به مهم‌ترین بخش‌ها"));
        LinearLayout grid = Ui.row(this);
        grid.addView(Ui.iconButton(this, R.drawable.ic_goals, "اهداف", false, open(GoalsActivity.class)));
        grid.addView(Ui.iconButton(this, R.drawable.ic_calendar, "تقویم", false, open(CalendarActivity.class)));
        grid.addView(Ui.iconButton(this, R.drawable.ic_notes, "یادداشت", false, open(NotesActivity.class)));
        grid.addView(Ui.iconButton(this, R.drawable.ic_reports, "گزارش", false, open(ReportsActivity.class)));
        final boolean hard = Prefs.getBool(this, Prefs.KEY_HARD_DAY, false);
        grid.addView(Ui.iconButton(this, R.drawable.ic_lock, hard ? "روز عادی" : "روز سخت", hard,
                new View.OnClickListener() {
                    public void onClick(View v) {
                        Prefs.putBool(MainActivity.this, Prefs.KEY_HARD_DAY, !hard);
                        Ui.toast(MainActivity.this, !hard ? com.hamrahman.mylife.core.HardDay.message()
                                : "برنامهٔ عادی بازگشت");
                        render();
                    }
                }));
        tools.addView(grid);
        cards.addView(tools);
        for (int i = 0; i < cards.getChildCount(); i++) Ui.animate(cards.getChildAt(i), i * 24);
        if (visual != null) visual.refresh("dashboard");
    }

    private View.OnClickListener open(final Class<?> cls) {
        return new View.OnClickListener() {
            public void onClick(View v) { startActivity(new Intent(MainActivity.this, cls)); }
        };
    }

    private View sectionTitle(String title, String sub) {
        LinearLayout h = Ui.column(this);
        h.addView(Ui.title(this, title));
        h.addView(Ui.caption(this, sub));
        return h;
    }

    private View goalRow(String title, int progress) {
        LinearLayout g = Ui.column(this);
        g.setPadding(0, Ui.dp(this, Ui.SPACE_S), 0, Ui.dp(this, Ui.SPACE_S));
        LinearLayout r = Ui.row(this);
        TextView t = Ui.tv(this, title, 14, Ui.TEXT, true);
        t.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        r.addView(t);
        r.addView(Ui.pill(this, Ui.percent(progress), Ui.ACCENT_SOFT, Ui.ACCENT));
        g.addView(r);
        LinearProgress p = new LinearProgress(this, progress, Ui.ACCENT, Ui.OK);
        p.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Ui.dp(this, 7)));
        g.addView(p);
        return g;
    }

    private View habitChip(final Models.Habit h, final String key, final Runnable refresh) {
        final boolean done = db.habitStatus(h.id, key) == 1;
        LinearLayout chip = new LinearLayout(this);
        chip.setOrientation(LinearLayout.VERTICAL);
        chip.setGravity(Gravity.CENTER);
        chip.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        ImageView circle = Ui.iconView(this, R.drawable.ic_check,
                done ? Color.WHITE : Ui.ICON, 20);
        circle.setBackground(Ui.shape(done ? Ui.OK : Ui.CHIP, 22, this));
        circle.setPadding(Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10));
        chip.addView(circle);
        TextView name = Ui.text(this, h.name, 11, Ui.TEXT, false, Gravity.CENTER);
        name.setPadding(0, Ui.dp(this, 6), 0, 0);
        chip.addView(name);
        chip.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                db.logHabit(h.id, key, done ? 0 : 1);
                com.hamrahman.mylife.core.ReminderScheduler.reschedule(MainActivity.this);
                refresh.run();
            }
        });
        return chip;
    }

    private View taskRow(final Models.Task t, final Runnable refresh) {
        LinearLayout row = Ui.row(this);
        row.setPadding(0, Ui.dp(this, Ui.SPACE_S), 0, Ui.dp(this, Ui.SPACE_S));
        final ImageView check = Ui.iconView(this, R.drawable.ic_check,
                t.done ? Color.WHITE : Color.TRANSPARENT, 16);
        check.setBackground(Ui.shape(t.done ? Ui.OK : Ui.LINE, 10, this));
        check.setPadding(Ui.dp(this, 6), Ui.dp(this, 6), Ui.dp(this, 6), Ui.dp(this, 6));
        check.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                boolean next = !t.done;
                db.setTaskDone(t.id, next);
                com.hamrahman.mylife.core.ReminderScheduler.cancelTask(MainActivity.this, t.id);
                if (next && !"none".equals(t.repeatRule))
                    com.hamrahman.mylife.core.RepeatEngine.next(db, t);
                com.hamrahman.mylife.core.ReminderScheduler.reschedule(MainActivity.this);
                refresh.run();
            }
        });
        row.addView(check);
        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        info.setPadding(Ui.dp(this, Ui.SPACE_S), 0, Ui.dp(this, Ui.SPACE_S), 0);
        TextView title = Ui.tv(this, t.title, 14, t.done ? Ui.MUTED : Ui.TEXT, true);
        info.addView(title);
        String when = t.dueAt > 0 ? PersianDate.formatShort(t.dueAt) : "بدون تاریخ";
        info.addView(Ui.caption(this, when + (t.projectName.length() > 0 ? "  ·  " + t.projectName : "")));
        row.addView(info);
        int pc = t.priority == 3 ? Ui.DANGER : t.priority == 2 ? Ui.WARN : Ui.CHIP;
        String pl = t.priority == 3 ? "فوری" : t.priority == 2 ? "مهم" : "عادی";
        row.addView(Ui.pill(this, pl, pc, t.priority >= 2 ? Color.WHITE : Ui.TEXT));
        return row;
    }

    private void quickAddTask(final Runnable refresh) {
        LinearLayout box = Ui.column(this);
        box.setPadding(Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_M),
                Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_L));
        final EditText title = Ui.edit(this, "عنوان کار", false);
        final EditText notes = Ui.edit(this, "توضیح (اختیاری)", true);
        box.addView(title); box.addView(notes);
        final Calendar cal = Calendar.getInstance();
        Button date = Ui.ghostBtn(this, "تاریخ: " + PersianDate.formatShort(cal.getTimeInMillis()));
        date.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                new DatePickerDialog(MainActivity.this, new DatePickerDialog.OnDateSetListener() {
                    public void onDateSet(android.widget.DatePicker p, int y, int m, int d) {
                        cal.set(y, m, d);
                        date.setText("تاریخ: " + PersianDate.formatShort(cal.getTimeInMillis()));
                    }
                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
            }
        });
        box.addView(date);
        AlertDialog d = new AlertDialog.Builder(this).setTitle("کار سریع").setView(box)
                .setPositiveButton("ذخیره", null).setNegativeButton("لغو", null).create();
        d.setOnShowListener(new android.content.DialogInterface.OnShowListener() {
            public void onShow(android.content.DialogInterface dialog) {
                ((AlertDialog) dialog).getButton(AlertDialog.BUTTON_POSITIVE)
                        .setOnClickListener(new View.OnClickListener() {
                            public void onClick(View v) {
                                String s = title.getText().toString().trim();
                                if (s.length() == 0) { Ui.toast(MainActivity.this, "عنوان لازم است"); return; }
                                Models.Task t = new Models.Task();
                                t.title = s; t.notes = notes.getText().toString();
                                cal.set(Calendar.HOUR_OF_DAY, 9); cal.set(Calendar.MINUTE, 0);
                                t.dueAt = cal.getTimeInMillis(); t.priority = 1;
                                db.addTask(t);
                                com.hamrahman.mylife.core.ReminderScheduler.reschedule(MainActivity.this);
                                d.dismiss(); refresh.run();
                            }
                        });
            }
        });
        d.show();
    }
}
