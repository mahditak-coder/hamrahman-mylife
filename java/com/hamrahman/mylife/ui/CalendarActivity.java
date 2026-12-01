package com.hamrahman.mylife.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.hamrahman.mylife.core.Db;
import com.hamrahman.mylife.core.Models;
import com.hamrahman.mylife.core.PersianDate;

import java.util.Calendar;
import java.util.List;

/** تقویم فارسی واقعی: نمایش کار‌ها و عادت‌ها در هر روز. */
public class CalendarActivity extends BaseActivity {
    private Db db;
    private int py, pm;
    private LinearLayout grid;
    private TextView titleView;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!ready()) return;
        Ui.init(this); setTitle("تقویم");
        db = Db.get(this);
        int[] today = PersianDate.fromGregorian(Calendar.getInstance().get(Calendar.YEAR),
                Calendar.getInstance().get(Calendar.MONTH) + 1, Calendar.getInstance().get(Calendar.DAY_OF_MONTH));
        py = today[0]; pm = today[1];
        ScrollView s = Ui.scroll(this);
        LinearLayout outer = Ui.column(this);
        outer.setPadding(Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 24));
        LinearLayout nav = new LinearLayout(this); nav.setOrientation(LinearLayout.HORIZONTAL);
        Button prev = Ui.ghostBtn(this, "‹"); Button next = Ui.ghostBtn(this, "›");
        titleView = Ui.tv(this, "", 18, Ui.TEXT, true);
        titleView.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        titleView.setGravity(Gravity.CENTER);
        prev.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, 56), Ui.dp(this, 46)));
        next.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, 56), Ui.dp(this, 46)));
        prev.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { shift(-1); } });
        next.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { shift(1); } });
        nav.addView(next); nav.addView(titleView); nav.addView(prev);
        outer.addView(nav);
        LinearLayout days = new LinearLayout(this); days.setOrientation(LinearLayout.HORIZONTAL);
        String[] wd = {"ش", "ی", "د", "س", "چ", "پ", "ج"};
        for (String d : wd) {
            TextView t = Ui.tv(this, d, 12, Ui.MUTED, true);
            t.setLayoutParams(new LinearLayout.LayoutParams(0, Ui.dp(this, 28), 1));
            t.setGravity(Gravity.CENTER); days.addView(t);
        }
        outer.addView(days);
        outer.addView(new VisualView(this, "calendar", 112));
        grid = new LinearLayout(this); grid.setOrientation(LinearLayout.VERTICAL);
        outer.addView(grid);
        Button addEvent = Ui.btn(this, "افزودن رویداد یا قرار", Ui.ACCENT);
        addEvent.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { addEventDialog(); } });
        outer.addView(addEvent);
        s.addView(outer);
        setThemedPage("تقویم", "تقویم شمسی کار‌ها و عادت‌ها", s, null);
        render();
    }

    private void addEventDialog() {
        final android.widget.LinearLayout box = Ui.column(this);
        final android.widget.EditText title = Ui.edit(this, "عنوان رویداد *", false);
        final android.widget.EditText note = Ui.edit(this, "توضیح", true);
        final Calendar cal = Calendar.getInstance();
        final Button date = Ui.ghostBtn(this, "زمان: " + PersianDate.formatShort(cal.getTimeInMillis()));
        date.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                new android.app.DatePickerDialog(CalendarActivity.this,
                        new android.app.DatePickerDialog.OnDateSetListener() {
                            public void onDateSet(android.widget.DatePicker p, int y, int m, int d) {
                                cal.set(y, m, d);
                                new android.app.TimePickerDialog(CalendarActivity.this,
                                        new android.app.TimePickerDialog.OnTimeSetListener() {
                                            public void onTimeSet(android.widget.TimePicker p, int h, int mi) {
                                                cal.set(Calendar.HOUR_OF_DAY, h); cal.set(Calendar.MINUTE, mi);
                                                date.setText("زمان: " + PersianDate.formatShort(cal.getTimeInMillis()));
                                            }
                                        }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show();
                            }
                        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
            }
        });
        box.addView(title); box.addView(note); box.addView(date);
        final android.app.AlertDialog d = new android.app.AlertDialog.Builder(this)
                .setTitle("رویداد یا قرار").setView(box)
                .setPositiveButton("ذخیره", null).setNegativeButton("لغو", null).create();
        d.setOnShowListener(new android.content.DialogInterface.OnShowListener() {
            public void onShow(android.content.DialogInterface di) {
                d.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        String s = title.getText().toString().trim();
                        if (s.length() == 0) { Ui.toast(CalendarActivity.this, "عنوان لازم است"); return; }
                        Models.Event e = new Models.Event();
                        e.title = s; e.body = note.getText().toString(); e.startAt = cal.getTimeInMillis();
                        e.reminderMinutes = 60;
                        db.addEvent(e);
                        com.hamrahman.mylife.core.ReminderScheduler.reschedule(CalendarActivity.this);
                        d.dismiss(); render();
                    }
                });
            }
        });
        d.show();
    }

    private void shift(int n) {
        pm += n;
        if (pm < 1) { pm = 12; py--; }
        if (pm > 12) { pm = 1; py++; }
        render();
    }

    private void render() {
        grid.removeAllViews();
        titleView.setText(PersianDate.MONTHS[pm - 1] + " " + PersianDate.digits(String.valueOf(py)));
        int[] firstG = PersianDate.toGregorian(py, pm, 1);
        Calendar cal = Calendar.getInstance();
        cal.set(firstG[0], firstG[1] - 1, firstG[2]);
        int startOffset = (cal.get(Calendar.DAY_OF_WEEK) - Calendar.SATURDAY + 7) % 7;
        cal.add(Calendar.DAY_OF_MONTH, -startOffset);
        int dim = PersianDate.daysInMonth(py, pm);
        for (int week = 0; week < 6; week++) {
            LinearLayout row = new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
            for (int col = 0; col < 7; col++) {
                Calendar cell = (Calendar) cal.clone();
                int[] p = PersianDate.fromGregorian(cell.get(Calendar.YEAR), cell.get(Calendar.MONTH) + 1,
                        cell.get(Calendar.DAY_OF_MONTH));
                final String key = PersianDate.dateKey(cell.getTimeInMillis());
                final int day = p[2];
                LinearLayout box = new LinearLayout(this);
                box.setOrientation(LinearLayout.VERTICAL);
                box.setLayoutParams(new LinearLayout.LayoutParams(0, Ui.dp(this, 58), 1));
                box.setPadding(2, 4, 2, 4);
                Ui.round(box, p[0] == py && p[1] == pm ? Ui.CARD : Ui.BG, 8, this);
                TextView n = Ui.tv(this, PersianDate.digits(String.valueOf(day)), 13,
                        p[0] == py && p[1] == pm ? Ui.TEXT : Ui.MUTED, true);
                n.setGravity(Gravity.CENTER); box.addView(n);
                int tasks = 0, habits = 0;
                for (Models.Task t : db.tasks("archived=0 AND due_at>0", null, "due_at")) {
                    if (PersianDate.dateKey(t.dueAt).equals(key)) tasks++;
                }
                String todayKey = PersianDate.dateKey(System.currentTimeMillis());
                if (key.equals(todayKey)) {
                    for (Models.Habit h : db.habits(true)) if ((h.daysMask & (1 << cell.get(Calendar.DAY_OF_WEEK) % 7)) != 0) habits++;
                }
                TextView dot = Ui.tv(this, tasks > 0 ? Ui.PersianDateDigits(String.valueOf(tasks)) + " کار"
                        : habits > 0 ? "عادت" : "", 9, tasks > 0 ? Ui.ACCENT : Ui.OK, false);
                dot.setGravity(Gravity.CENTER); box.addView(dot);
                box.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { dayDetails(key); } });
                row.addView(box);
                cal.add(Calendar.DAY_OF_MONTH, 1);
            }
            grid.addView(row);
        }
    }

    private void dayDetails(String key) {
        StringBuilder sb = new StringBuilder();
        List<Models.Task> ts = db.tasks("archived=0 AND due_at>0", null, "due_at");
        for (Models.Task t : ts) if (PersianDate.dateKey(t.dueAt).equals(key))
            sb.append("• ").append(t.title).append(t.done ? " (انجام‌شده)" : "").append("\n");
        for (Models.Event e : db.events(0, Long.MAX_VALUE)) {
            if (PersianDate.dateKey(e.startAt).equals(key))
                sb.append("• ").append(e.title).append("\n");
        }
        String todayKey = PersianDate.dateKey(System.currentTimeMillis());
        if (key.equals(todayKey)) {
            for (Models.Habit h : db.habits(true)) {
                int st = db.habitStatus(h.id, key);
                sb.append("• ").append(h.name).append(st == 1 ? " — انجام‌شده" : st == 0 ? " — ردشده" : "").append("\n");
            }
        }
        if (sb.length() == 0) sb.append("هیچ موردی برای این تاریخ ثبت نشده است.");
        String[] p = key.split("-");
        Calendar c = Calendar.getInstance();
        c.set(Integer.parseInt(p[0]), Integer.parseInt(p[1]) - 1, Integer.parseInt(p[2]));
        new AlertDialog.Builder(this).setTitle(PersianDate.formatShort(c.getTimeInMillis()))
                .setMessage(sb.toString()).setPositiveButton("بستن", null).show();
    }
}
