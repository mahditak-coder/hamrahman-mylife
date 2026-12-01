package com.hamrahman.mylife.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.hamrahman.mylife.core.Crypto;
import com.hamrahman.mylife.core.Db;
import com.hamrahman.mylife.core.Models;
import com.hamrahman.mylife.core.PersianDate;

import java.util.List;

/** دفترچه یادداشت شخصی: سریع، دستهبندی، جستجو، سنجاق، قفل و آرشیو. */
public class NotesActivity extends BaseActivity {
    private Db db;
    private LinearLayout list;
    private String query = "";
    private boolean archived = false;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!ready()) return;
        Ui.init(this); setTitle("یادداشت ها");
        db = Db.get(this);
        ScrollView s = Ui.scroll(this);
        LinearLayout outer = Ui.column(this);
        outer.setPadding(Ui.dp(this, 16), Ui.dp(this, 12), Ui.dp(this, 16), Ui.dp(this, 24));
        EditText search = Ui.edit(this, "جستجو در یادداشت ها…", false);
        search.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b2, int c) {}
            public void onTextChanged(CharSequence s, int a, int b2, int c) { query = s.toString(); render(); }
            public void afterTextChanged(android.text.Editable s) {}
        });
        outer.addView(search);
        Button add = Ui.btn(this, "＋ یادداشت جدید", Ui.ACCENT);
        add.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { form(null); } });
        outer.addView(add);
        Button arc = Ui.ghostBtn(this, archived ? "نمایش یادداشت های فعال" : "نمایش آرشیو");
        arc.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { archived = !archived; render(); } });
        outer.addView(arc);
        outer.addView(new VisualView(this, "notes", 112));
        list = Ui.column(this); outer.addView(list);
        s.addView(outer);
        setThemedPage("یادداشت ها", "دفترچه شخصی و ایمن", s, null);
        render();
    }

    @Override protected void onResume() { super.onResume(); if (list != null) render(); }

    private void render() {
        list.removeAllViews();
        List<Models.Note> notes = db.notes(archived, query);
        if (notes.isEmpty()) {
            list.addView(Ui.emptyState(this, com.hamrahman.mylife.R.drawable.ic_notes,
                    "یادداشتی یافت نشد", "یک یادداشت جدید بنویسید یا جستجو را تغییر دهید"));
            return;
        }
        for (final Models.Note n : notes) list.addView(card(n));
    }

    private View card(final Models.Note n) {
        LinearLayout c = Ui.card(this);
        LinearLayout head = Ui.row(this);
        TextView name = Ui.tv(this, n.title.length() > 0 ? n.title : "یادداشت بدون عنوان",
                16, Ui.TEXT, true);
        name.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        head.addView(name);
        if (n.locked) head.addView(Ui.pill(this, "قفل", Ui.ACCENT_SOFT, Ui.ACCENT));
        if (n.pinned) head.addView(Ui.pill(this, "سنجاق", Ui.CHIP, Ui.MUTED));
        c.addView(head);
        String preview = n.body.replace("\n", " ");
        if (preview.length() > 110) preview = preview.substring(0, 110) + "…";
        c.addView(Ui.tv(this, n.locked ? "این یادداشت قفل است" : preview, 13, Ui.MUTED, false));
        if (n.category.length() > 0) c.addView(Ui.tv(this, "دسته: " + n.category, 12, Ui.MUTED, false));
        c.addView(Ui.tv(this, PersianDate.formatShort(n.updatedAt), 11, Ui.MUTED, false));
        LinearLayout acts = new LinearLayout(this); acts.setOrientation(LinearLayout.HORIZONTAL);
        Button open = Ui.ghostBtn(this, "باز کردن");
        open.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { if (n.locked) askPin(new Runnable() { public void run() { form(n); } }); else form(n); }
        });
        Button pin = Ui.ghostBtn(this, n.pinned ? "برداشتن سنجاق" : "سنجاق");
        pin.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { n.pinned = !n.pinned; db.updateNote(n); render(); } });
        Button arc = Ui.ghostBtn(this, archived ? "بازگشت" : "آرشیو");
        arc.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { n.archived = !n.archived; db.updateNote(n); render(); }
        });
        Button del = Ui.btn(this, "حذف", Ui.DANGER);
        del.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                new AlertDialog.Builder(NotesActivity.this).setTitle("حذف یادداشت").setMessage("حذف شود؟")
                        .setPositiveButton("حذف", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface d, int i) { db.deleteNote(n.id); render(); }
                        }).setNegativeButton("لغو", null).show();
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, Ui.dp(this, 40), 1);
        lp.setMargins(2, 6, 2, 0);
        for (Button b : new Button[]{open, pin, arc, del}) b.setLayoutParams(lp);
        acts.addView(open); acts.addView(pin); acts.addView(arc); acts.addView(del);
        c.addView(acts);
        return c;
    }

    private void askPin(final Runnable ok) {
        final EditText e = Ui.edit(this, "PIN", false);
        e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        new AlertDialog.Builder(this).setTitle("یادداشت قفلشده").setMessage("PIN را وارد کنید")
                .setView(e).setPositiveButton("باز کردن", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int i) {
                        if (Crypto.checkPin(NotesActivity.this, e.getText().toString())) ok.run();
                        else Ui.toast(NotesActivity.this, "PIN نادرست");
                    }
                }).setNegativeButton("لغو", null).show();
    }

    private void form(final Models.Note existing) {
        LinearLayout box = Ui.column(this);
        box.setPadding(Ui.dp(this, 20), Ui.dp(this, 12), Ui.dp(this, 20), Ui.dp(this, 12));
        final EditText title = Ui.edit(this, "عنوان", false);
        final EditText body = Ui.edit(this, "متن یادداشت", true);
        final EditText cat = Ui.edit(this, "دستهبندی", false);
        if (existing != null) { title.setText(existing.title); body.setText(existing.body); cat.setText(existing.category); }
        final CheckBox lock = new CheckBox(this); lock.setText("قفل کردن این یادداشت با PIN");
        lock.setTextColor(Ui.TEXT); if (existing != null) lock.setChecked(existing.locked);
        box.addView(title); box.addView(body); box.addView(cat); box.addView(lock);
        AlertDialog d = new AlertDialog.Builder(this).setTitle(existing == null ? "یادداشت جدید" : "ویرایش یادداشت")
                .setView(box).setPositiveButton("ذخیره", null).setNegativeButton("لغو", null).create();
        d.setOnShowListener(new DialogInterface.OnShowListener() {
            public void onShow(DialogInterface dialog) {
                ((AlertDialog) dialog).getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        Models.Note n = existing == null ? new Models.Note() : existing;
                        n.title = title.getText().toString(); n.body = body.getText().toString();
                        n.category = cat.getText().toString(); n.locked = lock.isChecked();
                        if (existing == null) db.addNote(n); else db.updateNote(n);
                        d.dismiss(); render();
                    }
                });
            }
        });
        d.show();
    }
}
