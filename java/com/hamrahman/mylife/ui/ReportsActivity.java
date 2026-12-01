package com.hamrahman.mylife.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.hamrahman.mylife.core.Db;
import com.hamrahman.mylife.core.Models;
import com.hamrahman.mylife.core.PersianDate;
import com.hamrahman.mylife.core.Stats;

import java.util.ArrayList;
import java.util.List;

/** گزارش‌های روزانه/هفتگی/ماهانه صرفاً بر اساس داده‌های ثبت‌شده محلی. */
public class ReportsActivity extends BaseActivity {
    private Db db;
    private LinearLayout box;
    private int days = 7;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!ready()) return;
        Ui.init(this); setTitle("تحلیل و گزارش");
        db = Db.get(this);
        ScrollView s = Ui.scroll(this);
        LinearLayout outer = Ui.column(this);
        outer.setPadding(Ui.dp(this, 16), Ui.dp(this, 12), Ui.dp(this, 16), Ui.dp(this, 24));
        outer.addView(new VisualView(this, "review", 120));
        LinearLayout tabs = new LinearLayout(this); tabs.setOrientation(LinearLayout.HORIZONTAL);
        addTab(tabs, "هفتگی", 7); addTab(tabs, "ماهانه", 30);
        outer.addView(tabs);
        box = Ui.column(this); outer.addView(box);
        s.addView(outer);
        setThemedPage("تحلیل و گزارش", "گزارش‌های واقعی از داده‌های ثبت‌شده", s, null);
        render();
    }

    private void addTab(LinearLayout parent, String label, final int d) {
        Button b = Ui.ghostBtn(this, label);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, Ui.dp(this, 44), 1);
        lp.setMargins(4, 6, 4, 6); b.setLayoutParams(lp);
        b.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { days = d; render(); } });
        parent.addView(b);
    }

    private void render() {
        box.removeAllViews();
        List<Stats.Bucket> tasks = Stats.tasksPerDay(this, days);
        List<Stats.Bucket> habits = Stats.habitsPerDay(this, days);
        int taskSum = 0, habitSum = 0;
        List<Integer> tv = new ArrayList<Integer>(), hv = new ArrayList<Integer>();
        List<String> labels = new ArrayList<String>();
        for (int i = 0; i < tasks.size(); i++) {
            taskSum += tasks.get(i).value; habitSum += habits.get(i).value;
            tv.add(tasks.get(i).value); hv.add(habits.get(i).value); labels.add(tasks.get(i).label);
        }
        LinearLayout summary = Ui.card(this);
        summary.addView(Ui.tv(this, "خلاصهٔ " + (days == 7 ? "هفتهٔ اخیر" : "ماهٔ اخیر"), 17, Ui.TEXT, true));
        summary.addView(Ui.tv(this, "کار‌های تکمیل‌شده: " + Ui.PersianDateDigits(String.valueOf(taskSum)), 14, Ui.TEXT, false));
        summary.addView(Ui.tv(this, "ثبت انجام عادت: " + Ui.PersianDateDigits(String.valueOf(habitSum)), 14, Ui.TEXT, false));
        summary.addView(Ui.tv(this, "کار‌های عقب افتاده: " + Ui.PersianDateDigits(String.valueOf(db.overdueTasks().size())), 14, Ui.DANGER, false));
        int goals = 0;
        for (Models.Goal g : db.goals(false)) if (g.completed) goals++;
        summary.addView(Ui.tv(this, "اهداف محققشده: " + Ui.PersianDateDigits(String.valueOf(goals)), 14, Ui.OK, false));
        box.addView(summary);

        LinearLayout c1 = Ui.card(this);
        c1.addView(Ui.tv(this, "تکمیل کار‌ها بر حسب روز", 16, Ui.TEXT, true));
        ChartView ch1 = new ChartView(this, tv, labels, Ui.ACCENT);
        ch1.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 180)));
        c1.addView(ch1); box.addView(c1);

        LinearLayout c2 = Ui.card(this);
        c2.addView(Ui.tv(this, "انجام عادت ها بر حسب روز", 16, Ui.TEXT, true));
        ChartView ch2 = new ChartView(this, hv, labels, Ui.OK);
        ch2.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 180)));
        c2.addView(ch2); box.addView(c2);

        LinearLayout c3 = Ui.card(this);
        c3.addView(Ui.tv(this, "زنجیرهٔ استمرار عادت ها", 16, Ui.TEXT, true));
        boolean any = false;
        for (Models.Habit h : db.habits(false)) {
            any = true;
            c3.addView(Ui.tv(this, h.name + ": " + Ui.PersianDateDigits(String.valueOf(db.streak(h.id))) + " روز",
                    13, Ui.TEXT, false));
        }
        if (!any) c3.addView(Ui.tv(this, "عادتی ثبت نشده است", 13, Ui.MUTED, false));
        box.addView(c3);

        LinearLayout c4 = Ui.card(this);
        c4.addView(Ui.tv(this, "تاریخ آخرین به‌روزرسانی", 12, Ui.MUTED, false));
        c4.addView(Ui.tv(this, PersianDate.format(System.currentTimeMillis()), 14, Ui.TEXT, false));
        box.addView(c4);

        LinearLayout c5 = Ui.card(this);
        c5.addView(Ui.section(this, "تمرکز، حال و تصمیم‌ها"));
        long from2 = System.currentTimeMillis() - days * 86400000L;
        c5.addView(Ui.caption(this, "زمان تمرکز: " + Ui.PersianDateDigits((db.focusSeconds(from2,
                System.currentTimeMillis()) / 60) + " دقیقه")));
        int energyCount = db.energyBetween(PersianDate.dateKey(from2),
                PersianDate.dateKey(System.currentTimeMillis())).size();
        c5.addView(Ui.caption(this, "ثبت حال و انرژی: " + Ui.PersianDateDigits(String.valueOf(energyCount))));
        c5.addView(Ui.caption(this, "تصمیم‌های ثبت‌شده: " + Ui.PersianDateDigits(String.valueOf(db.decisions(null).size()))));
        if (energyCount == 0) c5.addView(Ui.caption(this, "در صورت نبود داده، صریحاً نبود آن نشان داده میشود."));
        box.addView(c5);

        LinearLayout c6 = Ui.card(this);
        c6.addView(Ui.section(this, "خلاصهٔ مالی (دادهٔ ثبت‌شده)"));
        long inc = db.financeTotal("income", from2, System.currentTimeMillis());
        long exp = db.financeTotal("expense", from2, System.currentTimeMillis());
        c6.addView(Ui.caption(this, "درآمد: " + Ui.PersianDateDigits((inc / 100) + " تومان")));
        c6.addView(Ui.caption(this, "هزینه: " + Ui.PersianDateDigits((exp / 100) + " تومان")));
        box.addView(c6);
    }
}
