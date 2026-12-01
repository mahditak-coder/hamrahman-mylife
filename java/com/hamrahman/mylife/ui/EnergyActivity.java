package com.hamrahman.mylife.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import com.hamrahman.mylife.R;
import com.hamrahman.mylife.core.Db;
import com.hamrahman.mylife.core.Models;
import com.hamrahman.mylife.core.PersianDate;
import com.hamrahman.mylife.core.Prefs;

import java.util.List;

/** حال و انرژی روزانه — توصیف ساده توسط خود کاربر، بدون تشخیص پزشکی. */
public class EnergyActivity extends BaseActivity {
    private Db db;
    private LinearLayout list;
    private int mood = 3, energy = 3;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!ready()) return;
        Ui.init(this); setTitle("حال و انرژی");
        db = Db.get(this);
        ScrollView s = Ui.scroll(this);
        LinearLayout outer = Ui.column(this);
        outer.setPadding(Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_M),
                Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_XL));
        LinearLayout c = Ui.card(this);
        final CheckBox enabled = new CheckBox(this);
        enabled.setText("فعالسازی ثبت حال و انرژی"); enabled.setTextColor(Ui.TEXT);
        enabled.setChecked(Prefs.getBool(this, "energy_enabled", true));
        enabled.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(android.widget.CompoundButton v, boolean on) {
                Prefs.putBool(EnergyActivity.this, "energy_enabled", on);
            }
        });
        c.addView(enabled);
        c.addView(Ui.section(this, "حال امروز"));
        LinearLayout moodRow = Ui.row(this);
        for (int i = 1; i <= 5; i++) moodRow.addView(scaleButton(i, true));
        c.addView(moodRow);
        c.addView(Ui.section(this, "سطح انرژی"));
        LinearLayout energyRow = Ui.row(this);
        for (int i = 1; i <= 5; i++) energyRow.addView(scaleButton(i, false));
        c.addView(energyRow);
        final EditText note = Ui.edit(this, "توضیح کوتاه (اختیاری)", true);
        c.addView(note);
        Button save = Ui.btn(this, "ثبت امروز", Ui.ACCENT);
        save.setOnClickListener(new View.OnClickListener() { public void onClick(View v) {
            db.logEnergy(PersianDate.dateKey(System.currentTimeMillis()), mood, energy, note.getText().toString());
            Ui.toast(EnergyActivity.this, "ثبت شد"); render();
        } });
        c.addView(save);
        c.addView(Ui.caption(this, "این اطلاعات فقط برای شماست و هیچ قضاوت یا تشخیصی ارائه نمیشود."));
        outer.addView(c);
        outer.addView(new VisualView(this, "energy", 112));
        list = Ui.column(this);
        outer.addView(list);
        s.addView(outer);
        setThemedPage("حال و انرژی", "ثبت سریع و تاریخچهٔ واقعی", s, null);
        render();
    }

    private View scaleButton(final int value, final boolean isMood) {
        Button b = Ui.ghostBtn(this, Ui.PersianDateDigits(String.valueOf(value)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, Ui.dp(this, 46), 1);
        lp.setMargins(2, 4, 2, 4); b.setLayoutParams(lp);
        b.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (isMood) mood = value; else energy = value;
                Ui.toast(EnergyActivity.this, "انتخاب شد: " + Ui.PersianDateDigits(String.valueOf(value)));
            }
        });
        return b;
    }

    private void render() {
        list.removeAllViews();
        list.addView(Ui.section(this, "تاریخچه"));
        List<Models.EnergyLog> logs = db.energyBetween(
                PersianDate.dateKey(System.currentTimeMillis() - 30L * 86400000L),
                PersianDate.dateKey(System.currentTimeMillis()));
        if (logs.isEmpty()) {
            list.addView(Ui.emptyState(this, R.drawable.ic_reports, "هنوز ثبتی وجود ندارد",
                    "یک بار وضعیت امروز را ثبت کنید"));
            return;
        }
        for (Models.EnergyLog e : logs)
            list.addView(Ui.caption(this, e.dateKey + "  ·  حال "
                    + Ui.PersianDateDigits(String.valueOf(e.mood)) + "  ·  انرژی "
                    + Ui.PersianDateDigits(String.valueOf(e.energy))
                    + (e.note.length() > 0 ? "\n" + e.note : "")));
    }
}
