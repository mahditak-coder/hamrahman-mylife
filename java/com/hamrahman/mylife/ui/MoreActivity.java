package com.hamrahman.mylife.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import com.hamrahman.mylife.R;

/** درج‌های ساده برای دسترسی به تمام بخش‌ها بدون شلوغ کردن ناوبری اصلی. */
public class MoreActivity extends BaseActivity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!ready()) return;
        Ui.init(this); setTitle("همهٔ بخش‌ها");
        ScrollView s = Ui.scroll(this);
        LinearLayout outer = Ui.column(this);
        outer.setPadding(Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_M),
                Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_XL));
        outer.addView(new VisualView(this, "settings", 112));
        LinearLayout grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);
        row(grid, "صندوق ورودی ذهن", R.drawable.ic_notes, InboxActivity.class);
        row(grid, "برنامهٔ امروز", R.drawable.ic_calendar, DailyPilotActivity.class);
        row(grid, "اتاق تمرکز", R.drawable.ic_assistant, FocusRoomActivity.class);
        row(grid, "حال و انرژی", R.drawable.ic_habits, EnergyActivity.class);
        row(grid, "دفتر تصمیم", R.drawable.ic_notes, DecisionsActivity.class);
        row(grid, "نقشهٔ زندگی", R.drawable.ic_goals, LifeMapActivity.class);
        row(grid, "امور مالی", R.drawable.ic_reports, FinanceActivity.class);
        row(grid, "جستجوی سراسری", R.drawable.ic_assistant, SearchActivity.class);
        row(grid, "تقویم", R.drawable.ic_calendar, CalendarActivity.class);
        row(grid, "گزارش‌ها", R.drawable.ic_reports, ReportsActivity.class);
        row(grid, "اهداف", R.drawable.ic_goals, GoalsActivity.class);
        row(grid, "یادداشت ها", R.drawable.ic_notes, NotesActivity.class);
        outer.addView(grid);
        s.addView(outer);
        setThemedPage("همهٔ بخش‌ها", "همیشه میدانید کجا بروید", s, null);
    }

    private void row(LinearLayout host, String label, int icon, final Class<?> cls) {
        host.addView(Ui.actionButton(this, icon, label, Ui.CHIP, Ui.ACCENT,
                new View.OnClickListener() {
                    public void onClick(View v) { startActivity(new Intent(MoreActivity.this, cls)); }
                }));
    }
}
