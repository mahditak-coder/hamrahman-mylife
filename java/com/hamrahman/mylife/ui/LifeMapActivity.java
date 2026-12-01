package com.hamrahman.mylife.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import com.hamrahman.mylife.R;
import com.hamrahman.mylife.core.Db;
import com.hamrahman.mylife.core.Models;
import com.hamrahman.mylife.core.PersianDate;

import java.util.List;

/** نقشهٔ زندگی — وضعیت حوزه‌ها فقط از اطلاعات واقعی ثبت‌شده محاسبه میشود. */
public class LifeMapActivity extends BaseActivity {
    private Db db;
    private LinearLayout list;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!ready()) return;
        Ui.init(this); setTitle("نقشهٔ زندگی");
        db = Db.get(this);
        if (db.domains().isEmpty()) seedDomains();
        ScrollView s = Ui.scroll(this);
        LinearLayout outer = Ui.column(this);
        outer.setPadding(Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_M),
                Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_XL));
        outer.addView(new VisualView(this, "map", 130));
        outer.addView(Ui.hero(this, "نقشهٔ زندگی", "هیچ امتیاز ساختگی وجود ندارد — فقط داده‌های ثبت‌شده"));
        Button add = Ui.ghostBtn(this, "افزودن حوزهٔ شخصی");
        add.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { addDomain(); } });
        outer.addView(add);
        outer.addView(new VisualView(this, "map", 120));
        list = Ui.column(this);
        outer.addView(list);
        s.addView(outer);
        setThemedPage("نقشهٔ زندگی", "حوزه‌های زندگی شما", s, null);
        render();
    }

    @Override protected void onResume() { super.onResume(); if (list != null) render(); }

    private void seedDomains() {
        String[] names = {"کار و شغل", "یادگیری و رشد", "سلامت و انرژی", "روابط و خانواده",
                "امور مالی", "پروژه‌ها", "آرامش و تفریح"};
        for (String n : names) db.addDomain(n, 0);
    }

    private void addDomain() {
        final EditText e = Ui.edit(this, "نام حوزه", false);
        new android.app.AlertDialog.Builder(this).setTitle("حوزهٔ جدید").setView(e)
                .setPositiveButton("افزودن", new android.content.DialogInterface.OnClickListener() {
                    public void onClick(android.content.DialogInterface d, int i) {
                        String n = e.getText().toString().trim();
                        if (n.length() > 0) { db.addDomain(n, 0); render(); }
                    }
                }).setNegativeButton("لغو", null).show();
    }

    private void render() {
        list.removeAllViews();
        List<Models.LifeDomain> domains = db.domains();
        for (Models.LifeDomain d : domains) {
            LinearLayout c = Ui.card(this);
            c.addView(Ui.tv(this, d.name, 16, Ui.TEXT, true));
            c.addView(Ui.caption(this, countFor(d.name)));
            if (d.id > 7) {
                Button del = Ui.ghostBtn(this, "حذف حوزه");
                del.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) { db.deleteDomain(d.id); render(); }
                });
                c.addView(del);
            }
            list.addView(c);
        }
    }

    /** شمارش واقعی — نه امتیازدهی یا قضاوت. */
    private String countFor(String name) {
        long now = System.currentTimeMillis();
        if (name.contains("مالی")) {
            long t = 0; for (Models.FinanceTx x : db.transactions(null, 0, 0)) t += x.amountCents;
            return Ui.PersianDateDigits(String.valueOf(t / 100)) + " تومان ثبت‌شده";
        }
        if (name.contains("سلامت")) return db.habits(false).size() + " عادت ثبت‌شده";
        if (name.contains("یادگیری")) return db.goals(false).size() + " هدف ثبت‌شده";
        if (name.contains("پروژه")) return db.projects().size() + " پروژه ثبت‌شده";
        if (name.contains("آرامش")) return db.focusSessions(now - 30L * 86400000L, now).size() + " جلسهٔ تمرکز";
        if (name.contains("روابط")) return db.notes(false, null).size() + " یادداشت ثبت‌شده";
        return db.tasks(null, null, "id").size() + " کار ثبت‌شده";
    }
}
