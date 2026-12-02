package com.hamrahman.mylife.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.hamrahman.mylife.R;

import java.util.ArrayList;
import java.util.List;

/** مرکز جامع امکانات — نقشهٔ بصری، دستهبندی و جستجوی واقعی. */
public class MoreActivity extends BaseActivity {
    private static final Object[][] FEATURES = {
            {"زمان و برنامه", "کارها", R.drawable.ic_tasks, TasksActivity.class},
            {"زمان و برنامه", "برنامهٔ امروز", R.drawable.ic_calendar, DailyPilotActivity.class},
            {"زمان و برنامه", "تقویم و رویدادها", R.drawable.ic_calendar, CalendarActivity.class},
            {"ذهن و اطلاعات", "صندوق ورودی ذهن", R.drawable.ic_notes, InboxActivity.class},
            {"ذهن و اطلاعات", "یادداشت‌ها", R.drawable.ic_notes, NotesActivity.class},
            {"ذهن و اطلاعات", "دفتر تصمیم", R.drawable.ic_notes, DecisionsActivity.class},
            {"رشد و پیشرفت", "عادت‌ها", R.drawable.ic_habits, HabitsActivity.class},
            {"رشد و پیشرفت", "اهداف", R.drawable.ic_goals, GoalsActivity.class},
            {"رشد و پیشرفت", "نقشهٔ زندگی", R.drawable.ic_goals, LifeMapActivity.class},
            {"سلامت و تمرکز", "حال و انرژی", R.drawable.ic_habits, EnergyActivity.class},
            {"سلامت و تمرکز", "اتاق تمرکز", R.drawable.ic_assistant, FocusRoomActivity.class},
            {"ابزارهای کاربردی", "جستجوی سراسری", R.drawable.ic_assistant, SearchActivity.class},
            {"ابزارهای کاربردی", "امور مالی", R.drawable.ic_reports, FinanceActivity.class},
            {"مدیریت برنامه", "گزارش‌ها", R.drawable.ic_reports, ReportsActivity.class},
            {"مدیریت برنامه", "تنظیمات و امنیت", R.drawable.ic_settings, SettingsActivity.class}
    };
    private LinearLayout list;
    private EditText search;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!ready()) return;
        Ui.init(this); setTitle("امکانات");
        ScrollView s = Ui.scroll(this);
        LinearLayout outer = Ui.column(this);
        outer.setPadding(Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_M),
                Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_XL));
        search = Ui.edit(this, "جستجو در امکانات…", false);
        search.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence x, int a, int b, int c) {}
            public void onTextChanged(CharSequence x, int a, int b, int c) { render(); }
            public void afterTextChanged(android.text.Editable x) {}
        });
        outer.addView(search);
        list = Ui.column(this);
        outer.addView(list);
        s.addView(outer);
        setThemedPage("امکانات", "همهٔ قابلیت‌ها در یک نقشهٔ روشن", s, null);
        render();
    }

    private void render() {
        list.removeAllViews();
        String q = search.getText().toString().trim();
        String lastCategory = "";
        int shown = 0;
        for (Object[] f : FEATURES) {
            String category = (String) f[0], label = (String) f[1];
            if (q.length() > 0 && !contains(label, q) && !contains(category, q)) continue;
            if (!category.equals(lastCategory)) {
                list.addView(Ui.section(this, category));
                lastCategory = category;
            }
            final Class<?> cls = (Class<?>) f[3];
            list.addView(Ui.actionButton(this, (Integer) f[2], label, Ui.CHIP, Ui.ACCENT,
                    new View.OnClickListener() {
                        public void onClick(View v) { startActivity(new Intent(MoreActivity.this, cls)); }
                    }));
            shown++;
        }
        if (shown == 0) list.addView(Ui.emptyState(this, R.drawable.ic_search,
                "امکاناتی یافت نشد", "عبارت دیگری امتحان کنید"));
    }

    private boolean contains(String text, String query) {
        return text != null && query != null && text.contains(query);
    }
}
