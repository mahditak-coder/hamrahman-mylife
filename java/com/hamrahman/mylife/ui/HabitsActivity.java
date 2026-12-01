package com.hamrahman.mylife.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.hamrahman.mylife.core.Db;
import com.hamrahman.mylife.core.Models;
import com.hamrahman.mylife.core.PersianDate;
import com.hamrahman.mylife.core.ReminderScheduler;

import java.util.Calendar;
import java.util.List;

/** مدیریت عادت ها: تعریف، ثبت روزانه، زنجیره استمرار و تاریخچه. */
public class HabitsActivity extends BaseActivity {
    private Db db;
    private LinearLayout list;
    private boolean showArchived = false;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!ready()) return;
        Ui.init(this); setTitle("عادت ها");
        db = Db.get(this);
        ScrollView scroll = Ui.scroll(this);
        LinearLayout outer = Ui.column(this);
        outer.setPadding(Ui.dp(this, 16), Ui.dp(this, 12), Ui.dp(this, 16), Ui.dp(this, 24));
        outer.addView(new VisualView(this, "habits", 110));
        Button add = Ui.btn(this, "＋ عادت جدید", Ui.ACCENT);
        add.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { form(null); } });
        outer.addView(add);
        Button arch = Ui.ghostBtn(this, showArchived ? "نمایش عادت های فعال" : "نمایش آرشیو");
        arch.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { showArchived = !showArchived; render(); }
        });
        outer.addView(arch);
        list = Ui.column(this);
        outer.addView(list);
        scroll.addView(outer);
        setThemedPage("عادت‌ها", "استمرار و تاریخچه عادت‌ها", scroll, null);
        render();
    }

    @Override protected void onResume() { super.onResume(); if (list != null) render(); }

    private void render() {
        list.removeAllViews();
        List<Models.Habit> habits = db.habits(!showArchived);
        if (habits.isEmpty()) {
            list.addView(Ui.emptyState(this, com.hamrahman.mylife.R.drawable.ic_habits,
                    showArchived ? "آرشیو خالی است" : "هنوز عادتی تعریف نکردهاید",
                    "یک عادت ساده با روز‌های مشخص بسازید"));
            return;
        }
        String key = PersianDate.dateKey(System.currentTimeMillis());
        for (final Models.Habit h : habits) list.addView(card(h, key));
    }

    private View card(final Models.Habit h, String key) {
        LinearLayout c = Ui.card(this);
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL); head.setGravity(Gravity.CENTER_VERTICAL);
        final CheckBox cb = new CheckBox(this);
        cb.setChecked(db.habitStatus(h.id, key) == 1);
        cb.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(android.widget.CompoundButton v, boolean checked) {
                db.logHabit(h.id, PersianDate.dateKey(System.currentTimeMillis()), checked ? 1 : 0);
                ReminderScheduler.reschedule(HabitsActivity.this);
                render();
            }
        });
        head.addView(cb);
        TextView t = Ui.tv(this, h.name, 16, h.active ? Ui.TEXT : Ui.MUTED, true);
        t.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        head.addView(t);
        c.addView(head);
        c.addView(Ui.tv(this, (h.daily ? "روزانه" : "هفتگی") + "  ·  استمرار: "
                + Ui.PersianDateDigits(String.valueOf(db.streak(h.id))) + " روز", 12, Ui.MUTED, false));
        if (h.description.length() > 0) c.addView(Ui.tv(this, h.description, 13, Ui.MUTED, false));
        c.addView(history(h.id));
        LinearLayout acts = new LinearLayout(this); acts.setOrientation(LinearLayout.HORIZONTAL);
        Button edit = Ui.ghostBtn(this, "ویرایش");
        edit.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { form(h); } });
        Button toggle = Ui.ghostBtn(this, h.active ? "توقف" : "بازگشت");
        toggle.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { h.active = !h.active; h.archived = !h.active; db.updateHabit(h); render(); }
        });
        Button del = Ui.btn(this, "حذف", Ui.DANGER);
        del.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                new AlertDialog.Builder(HabitsActivity.this).setTitle("حذف عادت").setMessage("همهٔ تاریخچهٔ این عادت حذف شود؟")
                        .setPositiveButton("حذف", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface d, int i) { db.deleteHabit(h.id); ReminderScheduler.reschedule(HabitsActivity.this); render(); }
                        }).setNegativeButton("لغو", null).show();
            }
        });
        Button pause = Ui.ghostBtn(this, "توقف موقت ۷ روز");
        pause.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                db.setHabitPause(h.id, System.currentTimeMillis() + 7L * 86400000L);
                Ui.toast(HabitsActivity.this, "عادت به آرامی متوقف شد؛ هیچ تاریخچ‌های حذف نشد");
            }
        });
        Button ease = Ui.ghostBtn(this, "کاهش سختی");
        ease.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                db.setHabitEase(h.id, 1);
                Ui.toast(HabitsActivity.this, "نسخهٔ سبکتر عادت انتخاب شد");
            }
        });
        int gap = db.habitGapDays(h.id);
        if (gap >= 2) c.addView(Ui.caption(this, "وقفهٔ " + Ui.PersianDateDigits(String.valueOf(gap))
                + " روزه — میتوانید با یک قدم کوچک برگردید؛ هیچ تنبیهی وجود ندارد."));
        LinearLayout extra = Ui.row(this);
        extra.addView(pause); extra.addView(ease);
        c.addView(extra);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, Ui.dp(this, 40), 1);
        p.setMargins(2, 6, 2, 0);
        edit.setLayoutParams(p); toggle.setLayoutParams(p); del.setLayoutParams(p);
        acts.addView(edit); acts.addView(toggle); acts.addView(del);
        c.addView(acts);
        return c;
    }

    private View history(long habitId) {
        LinearLayout wrap = new LinearLayout(this); wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.addView(Ui.tv(this, "تاریخچهٔ ۳۰ روز گذشته", 12, Ui.MUTED, true));
        LinearLayout row = new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
        Calendar cal = Calendar.getInstance(); cal.add(Calendar.DAY_OF_MONTH, -29);
        for (int i = 0; i < 30; i++) {
            String k = PersianDate.dateKey(cal.getTimeInMillis());
            int st = db.habitStatus(habitId, k);
            View sq = new View(this);
            int size = Ui.dp(this, 9);
            sq.setLayoutParams(new LinearLayout.LayoutParams(size, size));
            sq.setBackgroundColor(st == 1 ? Ui.OK : st == 0 ? Ui.DANGER : Ui.LINE);
            row.addView(sq);
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }
        wrap.addView(row);
        return wrap;
    }

    private void form(final Models.Habit existing) {
        LinearLayout box = Ui.column(this);
        box.setPadding(Ui.dp(this, 20), Ui.dp(this, 12), Ui.dp(this, 20), Ui.dp(this, 12));
        final EditText name = Ui.edit(this, "نام عادت *", false);
        final EditText desc = Ui.edit(this, "توضیح", true);
        if (existing != null) { name.setText(existing.name); desc.setText(existing.description); }
        box.addView(name); box.addView(desc);
        final CheckBox daily = new CheckBox(this); daily.setText("عادت روزانه (در غیر این صورت هفتگی)");
        daily.setChecked(existing == null || existing.daily); daily.setTextColor(Ui.TEXT);
        box.addView(daily);
        box.addView(Ui.tv(this, "روز‌های هفته", 12, Ui.MUTED, true));
        final String[] dn = {"شنبه", "یکشنبه", "دوشنبه", "سهشنبه", "چهارشنبه", "پنجشنبه", "جمعه"};
        final CheckBox[] days = new CheckBox[7];
        LinearLayout drow = new LinearLayout(this); drow.setOrientation(LinearLayout.HORIZONTAL);
        int mask = existing == null ? 0x7F : existing.daysMask;
        for (int i = 0; i < 7; i++) {
            days[i] = new CheckBox(this); days[i].setText(dn[i].substring(0, 1)); days[i].setTextColor(Ui.TEXT);
            days[i].setChecked((mask & (1 << i)) != 0);
            drow.addView(days[i]);
        }
        box.addView(drow);
        final EditText time = Ui.edit(this, "زمان یادآوری (مثلاً ۷:۳۰)", false);
        time.setInputType(android.text.InputType.TYPE_CLASS_TEXT);
        if (existing != null && existing.timeMinutes >= 0)
            time.setText((existing.timeMinutes / 60) + ":" + String.format("%02d", existing.timeMinutes % 60));
        box.addView(time);
        AlertDialog d = new AlertDialog.Builder(this).setTitle(existing == null ? "عادت جدید" : "ویرایش عادت")
                .setView(box).setPositiveButton("ذخیره", null).setNegativeButton("لغو", null).create();
        d.setOnShowListener(new DialogInterface.OnShowListener() {
            public void onShow(DialogInterface dialog) {
                ((AlertDialog) dialog).getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        String n = name.getText().toString().trim();
                        if (n.length() == 0) { Ui.toast(HabitsActivity.this, "نام عادت لازم است"); return; }
                        Models.Habit h = existing == null ? new Models.Habit() : existing;
                        h.name = n; h.description = desc.getText().toString(); h.daily = daily.isChecked();
                        int m = 0; for (int i = 0; i < 7; i++) if (days[i].isChecked()) m |= (1 << i);
                        if (m == 0) { Ui.toast(HabitsActivity.this, "حداقل یک روز انتخاب کنید"); return; }
                        h.daysMask = m;
                        String ts = time.getText().toString().trim();
                        h.timeMinutes = -1;
                        if (ts.contains(":")) try {
                            String[] a = ts.split(":");
                            int hh = Integer.parseInt(a[0]), mm = Integer.parseInt(a[1]);
                            if (hh >= 0 && hh < 24 && mm >= 0 && mm < 60) h.timeMinutes = hh * 60 + mm;
                        } catch (Exception ignored) {}
                        if (existing == null) db.addHabit(h); else db.updateHabit(h);
                        ReminderScheduler.reschedule(HabitsActivity.this);
                        d.dismiss(); render();
                    }
                });
            }
        });
        d.show();
    }
}
