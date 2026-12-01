package com.hamrahman.mylife.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.hamrahman.mylife.R;
import com.hamrahman.mylife.core.Db;
import com.hamrahman.mylife.core.Models;
import com.hamrahman.mylife.core.PersianDate;
import com.hamrahman.mylife.core.Planner;

import java.util.List;

/** برنامهٔروز — پیشنهاد میدهد، اما بدون تأیید کاربر هیچ تغییری اعمال نمیکند. */
public class DailyPilotActivity extends BaseActivity {
    private Db db;
    private LinearLayout list;
    private String dateKey;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!ready()) return;
        Ui.init(this); setTitle("برنامهٔ امروز");
        db = Db.get(this);
        dateKey = PersianDate.dateKey(System.currentTimeMillis());
        ScrollView s = Ui.scroll(this);
        LinearLayout outer = Ui.column(this);
        outer.setPadding(Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_M),
                Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_XL));

        LinearLayout head = Ui.hero(this, PersianDate.weekday(System.currentTimeMillis())
                + " " + PersianDate.format(System.currentTimeMillis()), "برنامهٔ واقعی بر اساس کار‌های ثبت‌شده");
        Button suggest = Ui.btn(this, "دریافت پیشنهاد برنامه", Ui.ACCENT);
        suggest.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { previewPlan(); } });
        head.addView(suggest);
        outer.addView(head);
        outer.addView(new VisualView(this, "daily", 112));
        list = Ui.column(this);
        outer.addView(list);
        s.addView(outer);
        setThemedPage("برنامهٔ امروز", "زمان خود را آگاهانه تقسیم کنید", s, null);
        render();
    }

    @Override protected void onResume() { super.onResume(); if (list != null) render(); }

    private void render() {
        list.removeAllViews();
        List<Models.PlanBlock> blocks = db.plan(dateKey);
        int total = 0;
        for (Models.PlanBlock p : blocks) total += p.durationMin;
        LinearLayout summary = Ui.card(this);
        summary.addView(Ui.section(this, "وضعیت زمان"));
        LinearLayout m = Ui.row(this);
        m.addView(Ui.metric(this, "برنامه‌ریزیشده", Ui.PersianDateDigits(total + " دق"), Ui.ACCENT));
        m.addView(Ui.metric(this, "زمان آزاد", Ui.PersianDateDigits(Math.max(0, 480 - total) + " دق"), Ui.OK));
        m.addView(Ui.metric(this, "تعداد کار‌ها", Ui.PersianDateDigits(String.valueOf(blocks.size())), Ui.WARN));
        summary.addView(m);
        if (total > 480) summary.addView(Ui.caption(this, "برنامه بیش از حد شلوغ است — پیشنهاد کوچککردن دریافت کنید"));
        list.addView(summary);

        if (blocks.isEmpty()) {
            list.addView(Ui.emptyState(this, R.drawable.ic_calendar, "برنام‌های برای امروز ندارید",
                    "یک پیشنهاد بگیرید یا کار‌ها را دستی زمان بندی کنید"));
            return;
        }
        for (final Models.PlanBlock p : blocks) {
            Models.Task t = db.getTask(p.taskId);
            LinearLayout c = Ui.card(this);
            LinearLayout h = Ui.row(this);
            TextView title = Ui.tv(this, t == null ? "کار حذفشده" : t.title, 15, Ui.TEXT, true);
            title.setLayoutParams(new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            h.addView(title);
            h.addView(Ui.pill(this, Ui.PersianDateDigits(Planner.clock(p.startMin)), Ui.ACCENT_SOFT, Ui.ACCENT));
            c.addView(h);
            c.addView(Ui.caption(this, Ui.PersianDateDigits(p.durationMin + " دقیقه")
                    + (p.done ? "  ·  انجام‌شده" : "")));
            LinearLayout acts = Ui.row(this);
            acts.addView(Ui.iconButton(this, R.drawable.ic_check, "تکمیل", p.done, new View.OnClickListener() {
                public void onClick(View v) { db.setPlanDone(p.id, !p.done); render(); }
            }));
            acts.addView(Ui.iconButton(this, R.drawable.ic_add, "زمان", false, new View.OnClickListener() {
                public void onClick(View v) { editBlock(p); }
            }));
            acts.addView(Ui.iconButton(this, R.drawable.ic_back, "حذف", false, new View.OnClickListener() {
                public void onClick(View v) { db.deletePlan(p.id); render(); }
            }));
            c.addView(acts);
            list.addView(c);
        }
    }

    private void editBlock(final Models.PlanBlock p) {
        final EditText time = Ui.edit(this, "ساعت شروع (مثلاً ۹:۳۰)", false);
        time.setText(Planner.clock(p.startMin));
        final EditText dur = Ui.edit(this, "مدت به دقیقه", false);
        dur.setText(String.valueOf(p.durationMin));
        dur.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        LinearLayout box = Ui.column(this); box.addView(time); box.addView(dur);
        new AlertDialog.Builder(this).setTitle("تنظیم زمان").setView(box)
                .setPositiveButton("ذخیره", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int i) {
                        try {
                            String[] a = time.getText().toString().split(":");
                            if (a.length == 2) p.startMin = Integer.parseInt(a[0]) * 60 + Integer.parseInt(a[1]);
                            p.durationMin = Math.max(10, Integer.parseInt(dur.getText().toString()));
                            saveBlock(p);
                            render();
                        } catch (Exception e) { Ui.toast(DailyPilotActivity.this, "ورودی نامعتبر است"); }
                    }
                }).setNegativeButton("لغو", null).show();
    }

    private void saveBlock(Models.PlanBlock p) {
        android.content.ContentValues cv = new android.content.ContentValues();
        cv.put("start_min", p.startMin); cv.put("duration_min", p.durationMin);
        db.w().update("daily_plan", cv, "id=?", new String[]{String.valueOf(p.id)});
    }

    private void previewPlan() {
        Planner.Result r = Planner.build(db.activeTasks(), 480, System.currentTimeMillis());
        if (r.slots.isEmpty()) { Ui.toast(this, "کاری برای برنامه‌ریزی وجود ندارد"); return; }
        StringBuilder b = new StringBuilder();
        for (Planner.Slot s : r.slots)
            b.append(Planner.clock(s.startMin)).append(" — ").append(s.title)
                    .append(" (").append(s.durationMin).append(" دق)").append(s.overdue ? " · عقب افتاده" : "").append("\n");
        b.append("\nپیشنهاد است؛ تا تأیید شما هیچ تغییری اعمال نمیشود.");
        final Planner.Result finalResult = r;
        new AlertDialog.Builder(this).setTitle("پیشنهاد برنامهٔ امروز").setMessage(b.toString())
                .setNeutralButton("کوچکتر کردن", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int i) {
                        Planner.Result small = Planner.build(db.activeTasks(), 300, System.currentTimeMillis());
                        db.clearPlan(dateKey);
                        for (Planner.Slot s : small.slots) db.addPlan(dateKey, s.taskId, s.startMin, s.durationMin);
                        Ui.toast(DailyPilotActivity.this, "برنامهٔ کوچکتر اعمال شد"); render();
                    }
                })
                .setPositiveButton("اعمال پیشنهاد", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int i) {
                        db.clearPlan(dateKey);
                        for (Planner.Slot s : finalResult.slots) db.addPlan(dateKey, s.taskId, s.startMin, s.durationMin);
                        Ui.toast(DailyPilotActivity.this, "برنامه اعمال شد"); render();
                    }
                })
                .setNegativeButton("لغو", null).show();
    }
}
