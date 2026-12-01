package com.hamrahman.mylife.ui;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;

import com.hamrahman.mylife.core.Db;
import com.hamrahman.mylife.core.Models;
import com.hamrahman.mylife.core.PersianDate;

import java.util.Calendar;
import java.util.List;

/** اهداف کوتاه و بلندمدت همراه با مراحل و میزان پیشرفت واقعی. */
public class GoalsActivity extends BaseActivity {
    private Db db;
    private LinearLayout list;
    private boolean activeOnly = true;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!ready()) return;
        Ui.init(this); setTitle("اهداف");
        db = Db.get(this);
        ScrollView s = Ui.scroll(this);
        LinearLayout outer = Ui.column(this);
        outer.setPadding(Ui.dp(this, 16), Ui.dp(this, 12), Ui.dp(this, 16), Ui.dp(this, 24));
        outer.addView(new VisualView(this, "goals", 110));
        Button add = Ui.btn(this, "＋ هدف جدید", Ui.ACCENT);
        add.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { form(null); } });
        outer.addView(add);
        Button toggle = Ui.ghostBtn(this, activeOnly ? "نمایش همهٔ اهداف" : "نمایش اهداف فعال");
        toggle.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { activeOnly = !activeOnly; render(); }
        });
        outer.addView(toggle);
        outer.addView(new VisualView(this, "goals", 112));
        list = Ui.column(this); outer.addView(list);
        s.addView(outer);
        setThemedPage("اهداف", "اهداف کوتاه و بلندمدت", s, null);
        render();
    }

    @Override protected void onResume() { super.onResume(); if (list != null) render(); }

    private void render() {
        list.removeAllViews();
        List<Models.Goal> goals = db.goals(activeOnly);
        if (goals.isEmpty()) {
            list.addView(Ui.emptyState(this, com.hamrahman.mylife.R.drawable.ic_goals,
                    "هدفی ثبت نشده است", "یک هدف کوچک و مشخص تعریف کنید"));
            return;
        }
        for (final Models.Goal g : goals) list.addView(card(g));
    }

    private View card(final Models.Goal g) {
        LinearLayout c = Ui.card(this);
        int p = g.target <= 0 ? 0 : (int) Math.round(100 * g.current / g.target);
        c.addView(Ui.tv(this, g.title + "  —  " + Ui.PersianDateDigits(p + "%"), 17,
                g.completed ? Ui.OK : Ui.TEXT, true));
        c.addView(Ui.tv(this, periodName(g.period) + (g.deadline > 0 ? "  ·  مهلت: " + PersianDate.formatShort(g.deadline) : ""),
                12, Ui.MUTED, false));
        if (g.description.length() > 0) c.addView(Ui.tv(this, g.description, 13, Ui.MUTED, false));
        LinearProgress bar = new LinearProgress(this, p, Ui.ACCENT, Ui.OK);
        bar.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 8)));
        c.addView(bar);
        List<Models.Step> steps = db.steps(g.id);
        for (final Models.Step st : steps) {
            CheckBox cb = new CheckBox(this);
            cb.setText(st.title); cb.setTextColor(Ui.TEXT); cb.setChecked(st.done);
            cb.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
                public void onCheckedChanged(android.widget.CompoundButton v, boolean checked) {
                    db.setStepDone(st.id, checked);
                    int done = 0; for (Models.Step x : db.steps(g.id)) if (x.done) done++;
                    g.current = done; g.target = Math.max(1, db.steps(g.id).size());
                    g.completed = done >= g.target && g.target > 0;
                    db.updateGoal(g); render();
                }
            });
            c.addView(cb);
        }
        LinearLayout acts = new LinearLayout(this); acts.setOrientation(LinearLayout.HORIZONTAL);
        Button inc = Ui.ghostBtn(this, "＋ پیشرفت");
        inc.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { g.current += 1; if (g.current >= g.target) g.completed = true; db.updateGoal(g); render(); }
        });
        Button step = Ui.ghostBtn(this, "＋ مرحله");
        step.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { addStep(g); }
        });
        Button edit = Ui.ghostBtn(this, "ویرایش");
        edit.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { form(g); } });
        Button del = Ui.btn(this, "حذف", Ui.DANGER);
        del.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                new AlertDialog.Builder(GoalsActivity.this).setTitle("حذف هدف").setMessage("این هدف و مراحلش حذف شوند؟")
                        .setPositiveButton("حذف", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface d, int i) { db.deleteGoal(g.id); render(); }
                        }).setNegativeButton("لغو", null).show();
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, Ui.dp(this, 40), 1);
        lp.setMargins(2, 6, 2, 0);
        inc.setLayoutParams(lp); step.setLayoutParams(lp); edit.setLayoutParams(lp); del.setLayoutParams(lp);
        acts.addView(inc); acts.addView(step); acts.addView(edit); acts.addView(del);
        c.addView(acts);
        return c;
    }

    private String periodName(String p) {
        return "daily".equals(p) ? "روزانه" : "weekly".equals(p) ? "هفتگی" :
                "monthly".equals(p) ? "ماهانه" : "yearly".equals(p) ? "سالانه" : "هدف";
    }

    private void addStep(final Models.Goal g) {
        final EditText e = Ui.edit(this, "عنوان مرحله", false);
        new AlertDialog.Builder(this).setTitle("مرحلهٔ جدید").setView(e)
                .setPositiveButton("افزودن", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int i) {
                        String s = e.getText().toString().trim();
                        if (s.length() > 0) { db.addStep(g.id, s, db.steps(g.id).size()); render(); }
                    }
                }).setNegativeButton("لغو", null).show();
    }

    private void form(final Models.Goal existing) {
        LinearLayout box = Ui.column(this);
        box.setPadding(Ui.dp(this, 20), Ui.dp(this, 12), Ui.dp(this, 20), Ui.dp(this, 12));
        final EditText title = Ui.edit(this, "عنوان هدف *", false);
        final EditText desc = Ui.edit(this, "توضیح", true);
        final EditText target = Ui.edit(this, "میزان هدف (عدد)", false);
        target.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        final EditText unit = Ui.edit(this, "واحد (مثلاً صفحه، کیلومتر)", false);
        if (existing != null) {
            title.setText(existing.title); desc.setText(existing.description);
            target.setText(String.valueOf(existing.target)); unit.setText(existing.unit);
        }
        box.addView(title); box.addView(desc); box.addView(target); box.addView(unit);
        final String[] periods = {"daily", "weekly", "monthly", "yearly"};
        final String[] plabels = {"روزانه", "هفتگی", "ماهانه", "سالانه"};
        int psi = existing == null ? 0 : java.util.Arrays.asList(periods).indexOf(existing.period);
        if (psi < 0) psi = 0;
        final Spinner sp = new Spinner(this);
        ArrayAdapter<String> ad = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, plabels);
        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sp.setAdapter(ad); sp.setSelection(psi);
        box.addView(Ui.tv(this, "دوره", 12, Ui.MUTED, true)); box.addView(sp);
        final Calendar cal = Calendar.getInstance();
        if (existing != null && existing.deadline > 0) cal.setTimeInMillis(existing.deadline);
        final Button due = Ui.ghostBtn(this, "مهلت: " + PersianDate.formatShort(cal.getTimeInMillis()));
        due.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                new DatePickerDialog(GoalsActivity.this, new DatePickerDialog.OnDateSetListener() {
                    public void onDateSet(android.widget.DatePicker p, int y, int m, int d) {
                        cal.set(y, m, d); due.setText("مهلت: " + PersianDate.formatShort(cal.getTimeInMillis()));
                    }
                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
            }
        });
        box.addView(due);
        AlertDialog d = new AlertDialog.Builder(this).setTitle(existing == null ? "هدف جدید" : "ویرایش هدف")
                .setView(box).setPositiveButton("ذخیره", null).setNegativeButton("لغو", null).create();
        d.setOnShowListener(new DialogInterface.OnShowListener() {
            public void onShow(DialogInterface dialog) {
                ((AlertDialog) dialog).getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        String t = title.getText().toString().trim();
                        if (t.length() == 0) { Ui.toast(GoalsActivity.this, "عنوان هدف لازم است"); return; }
                        Models.Goal g = existing == null ? new Models.Goal() : existing;
                        g.title = t; g.description = desc.getText().toString();
                        try { g.target = Double.parseDouble(target.getText().toString()); } catch (Exception e) { g.target = 1; }
                        g.unit = unit.getText().toString();
                        g.period = periods[sp.getSelectedItemPosition()]; g.deadline = cal.getTimeInMillis();
                        if (existing == null) db.addGoal(g); else db.updateGoal(g);
                        d.dismiss(); render();
                    }
                });
            }
        });
        d.show();
    }
}
