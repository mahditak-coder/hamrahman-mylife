package com.hamrahman.mylife.ui;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import com.hamrahman.mylife.core.Db;
import com.hamrahman.mylife.core.Models;
import com.hamrahman.mylife.core.PersianDate;
import com.hamrahman.mylife.core.RepeatEngine;
import com.hamrahman.mylife.core.ReminderScheduler;

import java.util.Calendar;
import java.util.List;

/** مدیریت کامل کارها: ایجاد، ویرایش، حذف، تکمیل، فیلتر و جستوجو. */
public class TasksActivity extends BaseActivity {
    private Db db;
    private LinearLayout list;
    private String filter = "active";
    private String query = "";

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!ready()) return;
        Ui.init(this);
        setTitle("کارها");
        db = Db.get(this);
        ScrollView scroll = Ui.scroll(this);
        LinearLayout outer = Ui.column(this);
        outer.setPadding(Ui.dp(this, 16), Ui.dp(this, 12), Ui.dp(this, 16), Ui.dp(this, 24));

        EditText search = Ui.edit(this, "جستوجو در کارها…", false);
        search.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b2, int c) {}
            public void onTextChanged(CharSequence s, int a, int b2, int c) { query = s.toString(); render(); }
            public void afterTextChanged(android.text.Editable s) {}
        });
        outer.addView(search);

        LinearLayout filters = new LinearLayout(this);
        filters.setOrientation(LinearLayout.HORIZONTAL);
        addFilter(filters, "فعال", "active"); addFilter(filters, "امروز", "today");
        addFilter(filters, "عقبافتاده", "overdue"); addFilter(filters, "انجامشده", "done");
        outer.addView(filters);

        Button add = Ui.btn(this, "＋ کار جدید", Ui.ACCENT);
        add.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { form(null); } });
        outer.addView(add);
        list = Ui.column(this);
        outer.addView(list);
        scroll.addView(outer);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Ui.BG);
        root.addView(scroll);
        setContentView(root);
        Ui.rtl(root);
        render();
    }

    @Override protected void onResume() { super.onResume(); if (list != null) render(); }

    private void addFilter(LinearLayout parent, String label, final String key) {
        Button b = Ui.ghostBtn(this, label);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, Ui.dp(this, 42), 1);
        lp.setMargins(2, 6, 2, 6); b.setLayoutParams(lp);
        b.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { filter = key; render(); } });
        parent.addView(b);
    }

    private void render() {
        list.removeAllViews();
        List<Models.Task> tasks;
        if ("today".equals(filter)) tasks = db.todayTasks();
        else if ("overdue".equals(filter)) tasks = db.overdueTasks();
        else if ("done".equals(filter)) tasks = db.tasks("archived=0 AND done=1", null, "completed_at DESC");
        else tasks = db.activeTasks();
        if (query.trim().length() > 0) {
            List<Models.Task> f = new java.util.ArrayList<Models.Task>();
            for (Models.Task t : tasks) if ((t.title + " " + t.notes + " " + t.tags).contains(query.trim())) f.add(t);
            tasks = f;
        }
        if (tasks.isEmpty()) {
            list.addView(Ui.tv(this, "هیچ کاری در این فهرست وجود ندارد", 14, Ui.MUTED, false));
            return;
        }
        for (final Models.Task t : tasks) list.addView(row(t));
    }

    private View row(final Models.Task t) {
        LinearLayout card = Ui.card(this);
        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        final CheckBox cb = new CheckBox(this);
        cb.setChecked(t.done);
        cb.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(android.widget.CompoundButton v, boolean checked) {
                db.setTaskDone(t.id, checked);
                ReminderScheduler.cancelTask(TasksActivity.this, t.id);
                if (checked && !"none".equals(t.repeatRule)) RepeatEngine.next(db, t);
                ReminderScheduler.reschedule(TasksActivity.this);
                render();
            }
        });
        titleRow.addView(cb);
        TextView title = Ui.tv(this, t.title, 16, t.done ? Ui.MUTED : Ui.TEXT, true);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        titleRow.addView(title);
        card.addView(titleRow);

        String meta = priorityName(t.priority) + (t.dueAt > 0 ? "  ·  " + PersianDate.formatShort(t.dueAt) : "")
                + (t.projectName.length() > 0 ? "  ·  " + t.projectName : "")
                + (t.repeatRule.length() > 0 && !"none".equals(t.repeatRule) ? "  ·  تکرارشونده" : "");
        card.addView(Ui.tv(this, meta, 12, Ui.MUTED, false));
        if (t.notes.length() > 0) card.addView(Ui.tv(this, t.notes, 13, Ui.MUTED, false));
        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        Button edit = Ui.ghostBtn(this, "ویرایش");
        edit.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { form(t); } });
        Button del = Ui.btn(this, "حذف", Ui.DANGER);
        del.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                new AlertDialog.Builder(TasksActivity.this).setTitle("حذف کار")
                        .setMessage("این کار حذف شود؟")
                        .setPositiveButton("حذف", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface d, int i) {
                                db.deleteTask(t.id);
                                ReminderScheduler.cancelTask(TasksActivity.this, t.id);
                                ReminderScheduler.reschedule(TasksActivity.this);
                                render();
                            }
                        }).setNegativeButton("لغو", null).show();
            }
        });
        LinearLayout.LayoutParams e1 = new LinearLayout.LayoutParams(0, Ui.dp(this, 42), 1);
        LinearLayout.LayoutParams e2 = new LinearLayout.LayoutParams(0, Ui.dp(this, 42), 1);
        e1.setMargins(0, 6, 4, 0); e2.setMargins(4, 6, 0, 0);
        edit.setLayoutParams(e1); del.setLayoutParams(e2);
        actions.addView(edit); actions.addView(del);
        card.addView(actions);
        return card;
    }

    private String priorityName(int p) {
        return p == 3 ? "فوری" : p == 2 ? "مهم" : p == 1 ? "متوسط" : "کم";
    }

    private void form(final Models.Task existing) {
        ScrollView s = Ui.scroll(this);
        LinearLayout box = Ui.column(this);
        box.setPadding(Ui.dp(this, 20), Ui.dp(this, 12), Ui.dp(this, 20), Ui.dp(this, 12));
        final EditText title = Ui.edit(this, "عنوان کار *", false);
        final EditText notes = Ui.edit(this, "توضیحات", true);
        final EditText tags = Ui.edit(this, "برچسبها (با کاما جدا کنید)", false);
        if (existing != null) {
            title.setText(existing.title); notes.setText(existing.notes); tags.setText(existing.tags);
        }
        box.addView(title); box.addView(notes); box.addView(tags);

        final String[] prios = {"کم", "متوسط", "مهم", "فوری"};
        final Spinner pr = spinner(prios, existing == null ? 1 : existing.priority);
        box.addView(label("اولویت")); box.addView(pr);

        final List<Models.Project> projects = db.projects();
        String[] pnames = new String[projects.size() + 1];
        pnames[0] = "بدون پروژه";
        int psel = 0;
        for (int i = 0; i < projects.size(); i++) {
            pnames[i + 1] = projects.get(i).name;
            if (existing != null && existing.projectId == projects.get(i).id) psel = i + 1;
        }
        final Spinner proj = spinner(pnames, psel);
        box.addView(label("پروژه")); box.addView(proj);

        final String[] reps = {"یکبار", "روزانه", "هفتگی", "ماهانه"};
        int repIdx = existing == null ? 0 : java.util.Arrays.asList(new String[]{"none", "daily", "weekly", "monthly"}).indexOf(existing.repeatRule);
        if (repIdx < 0) repIdx = 0;
        final Spinner rep = spinner(reps, repIdx);
        box.addView(label("تکرار")); box.addView(rep);

        final List<Models.Goal> goals = db.goals(false);
        String[] gnames = new String[goals.size() + 1]; gnames[0] = "بدون هدف";
        int gsel = 0;
        for (int i = 0; i < goals.size(); i++) { gnames[i + 1] = goals.get(i).title;
            if (existing != null && existing.goalId == goals.get(i).id) gsel = i + 1; }
        final Spinner goal = spinner(gnames, gsel);
        box.addView(label("هدف مرتبط")); box.addView(goal);

        final Calendar cal = Calendar.getInstance();
        if (existing != null && existing.dueAt > 0) cal.setTimeInMillis(existing.dueAt);
        final Button due = Ui.ghostBtn(this, "تاریخ و ساعت: " + PersianDate.formatShort(cal.getTimeInMillis()));
        due.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                new DatePickerDialog(TasksActivity.this, new DatePickerDialog.OnDateSetListener() {
                    public void onDateSet(android.widget.DatePicker p, int y, int m, int d) {
                        cal.set(y, m, d);
                        new TimePickerDialog(TasksActivity.this, new TimePickerDialog.OnTimeSetListener() {
                            public void onTimeSet(android.widget.TimePicker p, int h, int mi) {
                                cal.set(Calendar.HOUR_OF_DAY, h); cal.set(Calendar.MINUTE, mi);
                                due.setText("تاریخ و ساعت: " + PersianDate.formatShort(cal.getTimeInMillis())
                                        + " " + Ui.PersianDateDigits(h + ":" + (mi < 10 ? "0" : "") + mi));
                            }
                        }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show();
                    }
                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
            }
        });
        box.addView(label("مهلت")); box.addView(due);

        final String[] rem = {"بدون یادآوری", "۵ دقیقه قبل", "۱۵ دقیقه قبل", "۱ ساعت قبل", "۱ روز قبل"};
        final int[] remVals = {0, 5, 15, 60, 1440};
        int rsel = 0;
        if (existing != null) for (int i = 0; i < remVals.length; i++) if (remVals[i] == existing.reminderMinutes) rsel = i;
        final Spinner reminder = spinner(rem, rsel);
        box.addView(label("یادآوری")); box.addView(reminder);
        s.addView(box);

        final Models.Task target = existing == null ? new Models.Task() : existing;
        AlertDialog d = new AlertDialog.Builder(this)
                .setTitle(existing == null ? "کار جدید" : "ویرایش کار")
                .setView(s).setPositiveButton("ذخیره", null).setNegativeButton("لغو", null).create();
        d.setOnShowListener(new DialogInterface.OnShowListener() {
            public void onShow(DialogInterface dialog) {
                ((AlertDialog) dialog).getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        String t = title.getText().toString().trim();
                        if (t.length() == 0) { Ui.toast(TasksActivity.this, "عنوان کار لازم است"); return; }
                        target.title = t; target.notes = notes.getText().toString(); target.tags = tags.getText().toString();
                        target.priority = pr.getSelectedItemPosition();
                        int pi = proj.getSelectedItemPosition();
                        target.projectId = pi > 0 ? projects.get(pi - 1).id : 0;
                        String[] rr = {"none", "daily", "weekly", "monthly"};
                        target.repeatRule = rr[rep.getSelectedItemPosition()];
                        int gi = goal.getSelectedItemPosition();
                        target.goalId = gi > 0 ? goals.get(gi - 1).id : 0;
                        target.dueAt = cal.getTimeInMillis();
                        target.reminderMinutes = remVals[reminder.getSelectedItemPosition()];
                        if (existing == null) db.addTask(target); else db.updateTask(target);
                        ReminderScheduler.reschedule(TasksActivity.this);
                        d.dismiss(); render();
                    }
                });
            }
        });
        d.show();
    }

    private TextView label(String s) { return Ui.tv(this, s, 12, Ui.MUTED, true); }
    private Spinner spinner(String[] items, int sel) {
        Spinner sp = new Spinner(this);
        ArrayAdapter<String> ad = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, items);
        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sp.setAdapter(ad); sp.setSelection(sel);
        return sp;
    }
}
