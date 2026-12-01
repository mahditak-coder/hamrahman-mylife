package com.hamrahman.mylife.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import com.hamrahman.mylife.R;
import com.hamrahman.mylife.core.Db;
import com.hamrahman.mylife.core.Models;

import java.util.List;

/** جستجوی سراسری واقعی در کار‌ها، یادداشت‌ها، صندوق ورودی، اهداف، تصمیم‌ها و رویداد‌ها. */
public class SearchActivity extends BaseActivity {
    private static final Object[][] DESTINATIONS = {
            {"خانه", MainActivity.class}, {"وظایف و کارها", TasksActivity.class},
            {"برنامه روز", DailyPilotActivity.class}, {"صندوق ورودی ذهن", InboxActivity.class},
            {"تقویم و رویدادها", CalendarActivity.class}, {"عادت‌ها", HabitsActivity.class},
            {"اهداف", GoalsActivity.class}, {"نقشه زندگی", LifeMapActivity.class},
            {"اتاق تمرکز", FocusRoomActivity.class}, {"حال و انرژی", EnergyActivity.class},
            {"دفتر تصمیم", DecisionsActivity.class}, {"گزارش‌ها", ReportsActivity.class},
            {"امور مالی", FinanceActivity.class}, {"یادداشت‌ها", NotesActivity.class},
            {"جستجو", SearchActivity.class}, {"دستیار هوشمند", AssistantActivity.class},
            {"همه بخشها", MoreActivity.class}, {"تنظیمات و امنیت", SettingsActivity.class}
    };
    private Db db;
    private LinearLayout results;
    private EditText query;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!ready()) return;
        Ui.init(this); setTitle("جستجو");
        db = Db.get(this);
        ScrollView s = Ui.scroll(this);
        LinearLayout outer = Ui.column(this);
        outer.setPadding(Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_M),
                Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_XL));
        query = Ui.edit(this, "جستجو در همهٔ اطلاعات…", false);
        query.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence x, int a, int b, int c) {}
            public void onTextChanged(CharSequence x, int a, int b, int c) { search(); }
            public void afterTextChanged(android.text.Editable x) {}
        });
        outer.addView(query);
        outer.addView(new VisualView(this, "search", 112));
        results = Ui.column(this);
        outer.addView(results);
        s.addView(outer);
        setThemedPage("جستجوی سراسری", "همهٔ اطلاعات محلی در یک جستجو", s, null);
        search();
    }

    private void search() {
        results.removeAllViews();
        String q = query.getText().toString().trim();
        if (q.length() == 0) {
            results.addView(Ui.emptyState(this, R.drawable.ic_assistant, "چه چیزی را جستجو میکنید؟",
                    "جستجو فقط روی اطلاعات خودتان و آفلاین انجام میشود"));
            return;
        }
        int count = 0;
        for (Models.Task t : db.tasks(null, null, "id")) if (hit(t.title, t.notes, q)) {
            results.addView(result("کار", t.title, TasksActivity.class)); count++;
        }
        for (Models.Note n : db.notes(true, q)) {
            results.addView(result("یادداشت", n.title.length() > 0 ? n.title : n.body, NotesActivity.class)); count++;
        }
        for (Models.InboxItem i : db.inbox(true, q)) {
            results.addView(result("صندوق ورودی", i.title, InboxActivity.class)); count++;
        }
        for (Models.Goal g : db.goals(false)) if (hit(g.title, g.description, q)) {
            results.addView(result("هدف", g.title, GoalsActivity.class)); count++;
        }
        for (Models.Decision d : db.decisions(q)) {
            results.addView(result("تصمیم", d.title, DecisionsActivity.class)); count++;
        }
        for (Models.Event e : db.events(0, Long.MAX_VALUE)) if (hit(e.title, e.body, q)) {
            results.addView(result("رویداد", e.title, CalendarActivity.class)); count++;
        }
        for (Object[] d : DESTINATIONS) {
            String label = (String) d[0];
            if (label.contains(q) || q.contains(label)) {
                results.addView(result("بخش اپ", label, (Class<?>) d[1]));
                count++;
            }
        }
        if (count == 0) results.addView(Ui.emptyState(this, R.drawable.ic_notes,
                "نتیجهای یافت نشد", "عبارت دیگری امتحان کنید"));
    }

    private boolean hit(String a, String b, String q) {
        return (a != null && a.contains(q)) || (b != null && b.contains(q));
    }

    private View result(String kind, String title, final Class<?> cls) {
        LinearLayout c = Ui.card(this);
        LinearLayout h = Ui.row(this);
        android.widget.TextView t = Ui.tv(this, title, 14, Ui.TEXT, true);
        t.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        h.addView(t);
        h.addView(Ui.pill(this, kind, Ui.ACCENT_SOFT, Ui.ACCENT));
        c.addView(h);
        c.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { startActivity(new Intent(SearchActivity.this, cls)); }
        });
        return c;
    }
}
