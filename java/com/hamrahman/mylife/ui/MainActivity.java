package com.hamrahman.mylife.ui;

import android.Manifest;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.hamrahman.mylife.R;
import com.hamrahman.mylife.core.Db;
import com.hamrahman.mylife.core.Models;
import com.hamrahman.mylife.core.PersianDate;
import com.hamrahman.mylife.core.Stats;

import java.util.Calendar;
import java.util.List;

/** داشبورد — نمای کلی واقعی از اطلاعات ذخیرهشده. */
public class MainActivity extends BaseActivity {
    private LinearLayout root;
    private Db db;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!ready()) return;
        Ui.init(this);
        setTitle("همراه من");
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 71);
        }
        db = Db.get(this);
        root = Ui.column(this);
        root.setPadding(Ui.dp(this, 18), Ui.dp(this, 18), Ui.dp(this, 18), Ui.dp(this, 90));
        ScrollView scroll = Ui.scroll(this);
        scroll.addView(root);
        LinearLayout outer = new LinearLayout(this);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setBackgroundColor(Ui.BG);
        outer.addView(scroll, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
        outer.addView(bottomNav());
        setContentView(outer);
        Ui.rtl(outer);
        render();
    }

    @Override protected void onResume() {
        super.onResume();
        if (root != null) render();
    }

    private View bottomNav() {
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setBackgroundColor(Ui.CARD);
        nav.setPadding(Ui.dp(this, 4), Ui.dp(this, 8), Ui.dp(this, 4), Ui.dp(this, 8));
        nav.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 64)));
        addNav(nav, "خانه", android.R.drawable.ic_dialog_email, MainActivity.class);
        addNav(nav, "کارها", android.R.drawable.checkbox_on_background, TasksActivity.class);
        addNav(nav, "عادتها", android.R.drawable.ic_menu_agenda, HabitsActivity.class);
        addNav(nav, " یادداشت", android.R.drawable.ic_menu_edit, NotesActivity.class);
        addNav(nav, "تنظیمات", android.R.drawable.ic_menu_manage, SettingsActivity.class);
        return nav;
    }

    private void addNav(LinearLayout nav, String label, int icon, final Class<?> cls) {
        LinearLayout b = new LinearLayout(this);
        b.setOrientation(LinearLayout.VERTICAL);
        b.setGravity(Gravity.CENTER);
        b.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1));
        TextView iv = new TextView(this);
        iv.setText(label);
        iv.setTextSize(11);
        iv.setTextColor(cls == MainActivity.class ? Ui.ACCENT : Ui.MUTED);
        iv.setGravity(Gravity.CENTER);
        b.addView(iv);
        b.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (cls != MainActivity.class) { startActivity(new Intent(MainActivity.this, cls)); }
            }
        });
        nav.addView(b);
    }

    private void render() {
        root.removeAllViews();
        String date = PersianDate.format(System.currentTimeMillis());
        String day = PersianDate.weekday(System.currentTimeMillis());
        LinearLayout head = Ui.card(this);
        head.addView(Ui.tv(this, "سلام، " + day + " " + date, 20, Ui.TEXT, true));
        head.addView(Ui.tv(this, "امروز چه چیزی را پیش میبریم؟", 14, Ui.MUTED, false));
        Button quick = Ui.btn(this, "＋ کار سریع", Ui.ACCENT);
        final Runnable refresh = new Runnable() { public void run() { render(); } };
        quick.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { quickAddTask(refresh); } });
        head.addView(quick);
        root.addView(head);

        int progress = Stats.dailyProgress(this);
        LinearLayout pc = Ui.card(this);
        pc.addView(Ui.tv(this, "پیشرفت امروز", 17, Ui.TEXT, true));
        ProgressRing ring = new ProgressRing(this);
        ring.setProgress(progress);
        ring.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, 110), Ui.dp(this, 110)));
        ((LinearLayout.LayoutParams) ring.getLayoutParams()).gravity = Gravity.CENTER_HORIZONTAL;
        pc.addView(ring);
        pc.addView(Ui.tv(this, "کارها و عادتهای انجامشده امروز", 13, Ui.MUTED, false));
        root.addView(pc);

        List<Models.Task> overdue = db.overdueTasks();
        if (!overdue.isEmpty()) {
            LinearLayout oc = Ui.card(this);
            oc.addView(Ui.tv(this, "عقبافتاده (" + Ui.PersianDateDigits(String.valueOf(overdue.size())) + ")", 16, Ui.DANGER, true));
            for (Models.Task t : overdue.subList(0, Math.min(3, overdue.size()))) oc.addView(taskRow(t, refresh));
            root.addView(oc);
        }

        List<Models.Task> today = db.todayTasks();
        LinearLayout tc = Ui.card(this);
        tc.addView(Ui.tv(this, "کارهای امروز", 17, Ui.TEXT, true));
        if (today.isEmpty()) tc.addView(empty("کاری برای امروز ثبت نشده است"));
        for (Models.Task t : today.subList(0, Math.min(6, today.size()))) tc.addView(taskRow(t, refresh));
        Button allTasks = Ui.ghostBtn(this, "همهٔ کارها");
        allTasks.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { startActivity(new Intent(MainActivity.this, TasksActivity.class)); }
        });
        tc.addView(allTasks);
        root.addView(tc);

        String key = PersianDate.dateKey(System.currentTimeMillis());
        List<Models.Habit> habits = db.habits(true);
        LinearLayout hc = Ui.card(this);
        hc.addView(Ui.tv(this, "عادتهای امروز", 17, Ui.TEXT, true));
        if (habits.isEmpty()) hc.addView(empty("هنوز عادتی تعریف نکردهاید"));
        for (final Models.Habit h : habits) {
            CheckBox cb = new CheckBox(this);
            cb.setText(h.name + "  ·  استمرار " + Ui.PersianDateDigits(String.valueOf(db.streak(h.id))));
            cb.setTextColor(Ui.TEXT);
            cb.setChecked(db.habitStatus(h.id, key) == 1);
            cb.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
                public void onCheckedChanged(android.widget.CompoundButton v, boolean checked) {
                    db.logHabit(h.id, key, checked ? 1 : 0);
                    com.hamrahman.mylife.core.ReminderScheduler.reschedule(MainActivity.this);
                }
            });
            hc.addView(cb);
        }
        root.addView(hc);

        List<Models.Goal> goals = db.goals(true);
        LinearLayout gc = Ui.card(this);
        gc.addView(Ui.tv(this, "اهداف فعال", 17, Ui.TEXT, true));
        if (goals.isEmpty()) gc.addView(empty("هدف فعالی وجود ندارد"));
        for (Models.Goal g : goals.subList(0, Math.min(4, goals.size()))) {
            int p = g.target <= 0 ? 0 : (int) Math.round(100 * g.current / g.target);
            gc.addView(Ui.tv(this, g.title + "  —  " + Ui.PersianDateDigits(p + "%"), 14,
                    p >= 100 ? Ui.OK : Ui.TEXT, false));
        }
        root.addView(gc);

        LinearLayout tools = Ui.card(this);
        tools.addView(Ui.tv(this, "دسترسی سریع", 17, Ui.TEXT, true));
        LinearLayout grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.HORIZONTAL);
        grid.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        addTool(grid, "اهداف", GoalsActivity.class);
        addTool(grid, "تقویم", CalendarActivity.class);
        addTool(grid, "گزارش", ReportsActivity.class);
        addTool(grid, "دستیار", AssistantActivity.class);
        tools.addView(grid);
        root.addView(tools);
    }

    private void addTool(LinearLayout parent, String label, final Class<?> cls) {
        Button b = Ui.ghostBtn(this, label);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, Ui.dp(this, 44), 1);
        lp.setMargins(Ui.dp(this, 2), Ui.dp(this, 4), Ui.dp(this, 2), Ui.dp(this, 4));
        b.setLayoutParams(lp);
        b.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { startActivity(new Intent(MainActivity.this, cls)); } });
        parent.addView(b);
    }

    private TextView empty(String text) {
        TextView t = Ui.tv(this, text, 13, Ui.MUTED, false);
        t.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 12));
        return t;
    }

    private View taskRow(final Models.Task t, final Runnable refresh) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        final CheckBox cb = new CheckBox(this);
        cb.setChecked(t.done);
        cb.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(android.widget.CompoundButton v, boolean checked) {
                db.setTaskDone(t.id, checked);
                if (checked && !"none".equals(t.repeatRule)) com.hamrahman.mylife.core.RepeatEngine.next(db, t);
                refresh.run();
            }
        });
        row.addView(cb);
        TextView tv = Ui.tv(this, t.title + (t.dueAt > 0 ? "\n" + PersianDate.formatShort(t.dueAt) : ""), 14,
                t.done ? Ui.MUTED : Ui.TEXT, false);
        tv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        row.addView(tv);
        return row;
    }

    private void quickAddTask(final Runnable refresh) {
        LinearLayout box = Ui.column(this);
        box.setPadding(Ui.dp(this, 20), Ui.dp(this, 16), Ui.dp(this, 20), Ui.dp(this, 20));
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
                ((android.app.AlertDialog) dialog).getButton(android.app.AlertDialog.BUTTON_POSITIVE)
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
