package com.hamrahman.mylife.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import com.hamrahman.mylife.R;
import com.hamrahman.mylife.core.Db;
import com.hamrahman.mylife.core.Prefs;

/** فضای من — نمایه، امنیت، پشتیبان و شخصیسازی محدود داشبورد. */
public class SpaceActivity extends BaseActivity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!ready()) return;
        Ui.init(this); setTitle("فضای من");
        Db db = Db.get(this);
        ScrollView s = Ui.scroll(this);
        LinearLayout outer = Ui.column(this);
        outer.setPadding(Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_M),
                Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_XL));

        LinearLayout profile = Ui.glass(this);
        profile.addView(Ui.iconView(this, R.drawable.ic_user, Ui.ACCENT, 34));
        profile.addView(Ui.display(this, "همراه من"));
        profile.addView(Ui.caption(this, Ui.PersianDateDigits(
                db.tasks(null, null, "id").size() + " کار  ·  "
                        + db.habits(false).size() + " عادت  ·  "
                        + db.goals(false).size() + " هدف  ·  "
                        + db.notes(false, null).size() + " یادداشت")));
        outer.addView(profile);

        LinearLayout security = Ui.card(this);
        security.addView(Ui.section(this, "امنیت و اطلاعات"));
        security.addView(Ui.actionButton(this, R.drawable.ic_lock, "قفل، PIN و بیومتریک",
                Ui.CHIP, Ui.ACCENT, open(SettingsActivity.class)));
        security.addView(Ui.actionButton(this, R.drawable.ic_calendar, "پشتیبان گیری و بازیابی",
                Ui.CHIP, Ui.ACCENT, open(SettingsActivity.class)));
        security.addView(Ui.actionButton(this, R.drawable.ic_settings, "همهٔ تنظیمات",
                Ui.CHIP, Ui.ACCENT, open(SettingsActivity.class)));
        outer.addView(security);

        LinearLayout custom = Ui.card(this);
        custom.addView(Ui.section(this, "شخصی سازی صفحهٔ خانه"));
        toggle(custom, "نمایش پیشنهاد آفلاین", "show_advice", true);
        toggle(custom, "نمایش عادت ها", "show_habits", true);
        toggle(custom, "نمایش اهداف", "show_goals", true);
        toggle(custom, "نمایش امکانات اصلی", "show_features", true);
        outer.addView(custom);
        s.addView(outer);
        setThemedPage("فضای من", "اطلاعات شما، امنیت و ترجیحاتتان", s, null);
    }

    private View.OnClickListener open(final Class<?> cls) {
        return new View.OnClickListener() {
            public void onClick(View v) { startActivity(new Intent(SpaceActivity.this, cls)); }
        };
    }

    private void toggle(LinearLayout host, String label, final String key, boolean def) {
        CheckBox cb = new CheckBox(this);
        cb.setText(label); cb.setTextColor(Ui.TEXT);
        cb.setChecked(Prefs.getBool(this, key, def));
        cb.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(android.widget.CompoundButton v, boolean on) {
                Prefs.putBool(SpaceActivity.this, key, on);
            }
        });
        host.addView(cb);
    }
}
