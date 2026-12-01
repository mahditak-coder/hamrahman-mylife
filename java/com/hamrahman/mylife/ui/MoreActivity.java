package com.hamrahman.mylife.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import com.hamrahman.mylife.R;

/** دستهبندی شفاف تمام قابلیتها — بدون فهرست طولانی و نامنظم. */
public class MoreActivity extends BaseActivity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!ready()) return;
        Ui.init(this); setTitle("همهٔ بخشها");
        ScrollView s = Ui.scroll(this);
        LinearLayout outer = Ui.column(this);
        outer.setPadding(Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_M),
                Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_XL));
        outer.addView(new VisualView(this, "settings", 100));

        group(outer, "زندگی روزمره");
        rowHolder(outer, "وظایف و کارها", R.drawable.ic_tasks, TasksActivity.class);
        rowHolder(outer, "برنامهٔ امروز", R.drawable.ic_calendar, DailyPilotActivity.class);
        rowHolder(outer, "تقویم و رویدادها", R.drawable.ic_calendar, CalendarActivity.class);
        rowHolder(outer, "عادت‌ها", R.drawable.ic_habits, HabitsActivity.class);

        group(outer, "رشد و اهداف");
        rowHolder(outer, "اهداف", R.drawable.ic_goals, GoalsActivity.class);
        rowHolder(outer, "نقشهٔ زندگی", R.drawable.ic_goals, LifeMapActivity.class);
        rowHolder(outer, "دفتر تصمیم", R.drawable.ic_notes, DecisionsActivity.class);

        group(outer, "سلامت و تمرکز");
        rowHolder(outer, "اتاق تمرکز", R.drawable.ic_assistant, FocusRoomActivity.class);
        rowHolder(outer, "حال و انرژی", R.drawable.ic_habits, EnergyActivity.class);

        group(outer, "یادداشت و ایدهها");
        rowHolder(outer, "صندوق ورودی ذهن", R.drawable.ic_notes, InboxActivity.class);
        rowHolder(outer, "یادداشت‌ها", R.drawable.ic_notes, NotesActivity.class);
        rowHolder(outer, "جستجوی سراسری", R.drawable.ic_assistant, SearchActivity.class);

        group(outer, "مدیریت و ابزارها");
        rowHolder(outer, "امور مالی", R.drawable.ic_reports, FinanceActivity.class);
        rowHolder(outer, "گزارشها", R.drawable.ic_reports, ReportsActivity.class);
        rowHolder(outer, "دستیار هوشمند", R.drawable.ic_assistant, AssistantActivity.class);
        rowHolder(outer, "تنظیمات و امنیت", R.drawable.ic_settings, SettingsActivity.class);

        s.addView(outer);
        setThemedPage("همهٔ بخشها", "همیشه میدانید کجا بروید", s, null);
    }

    private void group(LinearLayout host, String title) {
        host.addView(Ui.section(this, title));
    }

    private void rowHolder(LinearLayout host, String label, int icon, final Class<?> cls) {
        host.addView(Ui.actionButton(this, icon, label, Ui.CHIP, Ui.ACCENT,
                new View.OnClickListener() {
                    public void onClick(View v) { startActivity(new Intent(MoreActivity.this, cls)); }
                }));
    }
}
