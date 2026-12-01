package com.hamrahman.mylife.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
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

/** دفتر تصمیم و تجربه — دلیل، گزینه‌ها، نتیجه و درس آموختهٔ خود کاربر. */
public class DecisionsActivity extends BaseActivity {
    private Db db;
    private LinearLayout list;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!ready()) return;
        Ui.init(this); setTitle("دفتر تصمیم");
        db = Db.get(this);
        ScrollView s = Ui.scroll(this);
        LinearLayout outer = Ui.column(this);
        outer.setPadding(Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_M),
                Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_XL));
        Button add = Ui.btn(this, "ثبت تصمیم جدید", Ui.ACCENT);
        add.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { form(null); } });
        outer.addView(add);
        outer.addView(new VisualView(this, "decisions", 112));
        list = Ui.column(this);
        outer.addView(list);
        s.addView(outer);
        setThemedPage("دفتر تصمیم", "تصمیم‌های مهم و تجربهٔ شما", s, null);
        render();
    }

    @Override protected void onResume() { super.onResume(); if (list != null) render(); }

    private void render() {
        list.removeAllViews();
        List<Models.Decision> items = db.decisions(null);
        if (items.isEmpty()) {
            list.addView(Ui.emptyState(this, R.drawable.ic_notes, "تصمیمی ثبت نشده",
                    "یک تصمیم مهم را همراه با دلیل آن بنویسید"));
            return;
        }
        for (final Models.Decision d : items) {
            LinearLayout c = Ui.card(this);
            c.addView(Ui.tv(this, d.title, 16, Ui.TEXT, true));
            c.addView(Ui.caption(this, PersianDate.formatShort(d.createdAt)));
            if (d.reason.length() > 0) c.addView(Ui.caption(this, "دلیل: " + d.reason));
            if (d.lesson.length() > 0) c.addView(Ui.caption(this, "درس: " + d.lesson));
            LinearLayout acts = Ui.row(this);
            acts.addView(Ui.iconButton(this, R.drawable.ic_notes, "ویرایش", false,
                    new View.OnClickListener() { public void onClick(View v) { form(d); } }));
            acts.addView(Ui.iconButton(this, R.drawable.ic_back, "حذف", false,
                    new View.OnClickListener() { public void onClick(View v) { db.deleteDecision(d.id); render(); } }));
            c.addView(acts);
            list.addView(c);
        }
    }

    private void form(final Models.Decision existing) {
        ScrollView sv = Ui.scroll(this);
        LinearLayout box = Ui.column(this);
        box.setPadding(Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_M),
                Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_M));
        final EditText title = Ui.edit(this, "عنوان تصمیم *", false);
        final EditText reason = Ui.edit(this, "چرا این تصمیم؟", true);
        final EditText options = Ui.edit(this, "گزینه‌های بررسیشده", true);
        final EditText outcome = Ui.edit(this, "نتیجه (بعداً میتوانید پر کنید)", true);
        final EditText lesson = Ui.edit(this, "درسی که گرفتید", true);
        if (existing != null) {
            title.setText(existing.title); reason.setText(existing.reason); options.setText(existing.options);
            outcome.setText(existing.outcome); lesson.setText(existing.lesson);
        }
        box.addView(title); box.addView(reason); box.addView(options); box.addView(outcome); box.addView(lesson);
        sv.addView(box);
        AlertDialog d = new AlertDialog.Builder(this)
                .setTitle(existing == null ? "تصمیم جدید" : "ویرایش تصمیم")
                .setView(sv).setPositiveButton("ذخیره", null).setNegativeButton("لغو", null).create();
        d.setOnShowListener(new DialogInterface.OnShowListener() {
            public void onShow(DialogInterface dialog) {
                ((AlertDialog) dialog).getButton(AlertDialog.BUTTON_POSITIVE)
                        .setOnClickListener(new View.OnClickListener() {
                            public void onClick(View v) {
                                String t = title.getText().toString().trim();
                                if (t.length() == 0) { Ui.toast(DecisionsActivity.this, "عنوان لازم است"); return; }
                                Models.Decision x = existing == null ? new Models.Decision() : existing;
                                x.title = t; x.reason = reason.getText().toString();
                                x.options = options.getText().toString(); x.outcome = outcome.getText().toString();
                                x.lesson = lesson.getText().toString();
                                if (existing == null) db.addDecision(x); else db.updateDecision(x);
                                d.dismiss(); render();
                            }
                        });
            }
        });
        d.show();
    }
}
