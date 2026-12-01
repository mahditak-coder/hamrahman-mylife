package com.hamrahman.mylife.ui;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.hamrahman.mylife.R;
import com.hamrahman.mylife.core.Db;
import com.hamrahman.mylife.core.Models;
import com.hamrahman.mylife.core.PersianDate;
import com.hamrahman.mylife.core.ReminderScheduler;

import java.util.Calendar;
import java.util.List;

/** مدیریت مالی ساده و آفلاین — بدون اتصال بانکی و بدون خودکارسازی پرداخت. */
public class FinanceActivity extends BaseActivity {
    private Db db;
    private LinearLayout list;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!ready()) return;
        Ui.init(this); setTitle("امور مالی");
        db = Db.get(this);
        ScrollView s = Ui.scroll(this);
        LinearLayout outer = Ui.column(this);
        outer.setPadding(Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_M),
                Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_XL));
        Button add = Ui.btn(this, "ثبت تراکنش جدید", Ui.ACCENT);
        add.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { form(null); } });
        outer.addView(add);
        outer.addView(new VisualView(this, "finance", 112));
        list = Ui.column(this);
        outer.addView(list);
        s.addView(outer);
        setThemedPage("امور مالی", "داده‌های واردشده توسط کاربر", s, null);
        render();
    }

    @Override protected void onResume() { super.onResume(); if (list != null) render(); }

    private void render() {
        list.removeAllViews();
        long from = PersianDate.startOfToday() - 30L * 86400000L, to = System.currentTimeMillis() + 86400000L;
        long income = db.financeTotal("income", from, to), expense = db.financeTotal("expense", from, to);
        LinearLayout sum = Ui.card(this);
        sum.addView(Ui.section(this, "خلاصهٔ ۳۰ روز گذشته"));
        LinearLayout m = Ui.row(this);
        m.addView(Ui.metric(this, "درآمد", Ui.PersianDateDigits((income / 100) + " ت"), Ui.OK));
        m.addView(Ui.metric(this, "هزینه", Ui.PersianDateDigits((expense / 100) + " ت"), Ui.DANGER));
        m.addView(Ui.metric(this, "مانده", Ui.PersianDateDigits(((income - expense) / 100) + " ت"), Ui.ACCENT));
        sum.addView(m);
        list.addView(sum);

        List<Models.FinanceTx> items = db.transactions(null, 0, 0);
        if (items.isEmpty()) {
            list.addView(Ui.emptyState(this, R.drawable.ic_reports, "تراکنشی ثبت نشده",
                    "یک درآمد یا هزینهٔ ساده وارد کنید"));
            return;
        }
        for (final Models.FinanceTx t : items.subList(0, Math.min(30, items.size()))) {
            LinearLayout c = Ui.card(this);
            LinearLayout h = Ui.row(this);
            TextView title = Ui.tv(this, t.category.length() > 0 ? t.category
                    : (t.note.length() > 0 ? t.note : "تراکنش"), 15, Ui.TEXT, true);
            title.setLayoutParams(new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            h.addView(title);
            h.addView(Ui.pill(this, (t.type.equals("income") ? "+" : "−")
                            + Ui.PersianDateDigits(String.valueOf(t.amountCents / 100)) + " ت",
                    t.type.equals("income") ? Ui.ACCENT_SOFT : Ui.CHIP,
                    t.type.equals("income") ? Ui.OK : Ui.DANGER));
            c.addView(h);
            c.addView(Ui.caption(this, (t.dueAt > 0 ? PersianDate.formatShort(t.dueAt) : "بدون تاریخ")
                    + (t.paid ? "  ·  پرداختشده" : "  ·  پرداخت نشده")
                    + (!"none".equals(t.repeatRule) ? "  ·  تکرارشونده" : "")));
            LinearLayout acts = Ui.row(this);
            acts.addView(Ui.iconButton(this, R.drawable.ic_notes, "ویرایش", false,
                    new View.OnClickListener() { public void onClick(View v) { form(t); } }));
            acts.addView(Ui.iconButton(this, R.drawable.ic_back, "حذف", false,
                    new View.OnClickListener() { public void onClick(View v) { db.deleteTx(t.id); render(); } }));
            c.addView(acts);
            list.addView(c);
        }
    }

    private void form(final Models.FinanceTx existing) {
        ScrollView sv = Ui.scroll(this);
        LinearLayout box = Ui.column(this);
        box.setPadding(Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_M),
                Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_M));
        final Spinner type = new Spinner(this);
        String[] types = {"هزینه", "درآمد"};
        ArrayAdapter<String> ta = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, types);
        ta.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        type.setAdapter(ta);
        type.setSelection(existing != null && existing.type.equals("income") ? 1 : 0);
        final EditText amount = Ui.edit(this, "مبلغ به تومان", false);
        amount.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        final EditText category = Ui.edit(this, "دسته (مثلاً غذا، حملونقل)", false);
        final EditText note = Ui.edit(this, "توضیح", true);
        final Spinner repeat = new Spinner(this);
        String[] reps = {"یکبار", "ماهانه", "سالانه"};
        ArrayAdapter<String> ra = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, reps);
        ra.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        repeat.setAdapter(ra);
        final Calendar cal = Calendar.getInstance();
        if (existing != null && existing.dueAt > 0) cal.setTimeInMillis(existing.dueAt);
        final Button due = Ui.ghostBtn(this, "تاریخ: " + PersianDate.formatShort(cal.getTimeInMillis()));
        due.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                new DatePickerDialog(FinanceActivity.this, new DatePickerDialog.OnDateSetListener() {
                    public void onDateSet(android.widget.DatePicker p, int y, int m, int d) {
                        cal.set(y, m, d); due.setText("تاریخ: " + PersianDate.formatShort(cal.getTimeInMillis()));
                    }
                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
            }
        });
        if (existing != null) {
            amount.setText(String.valueOf(existing.amountCents / 100));
            category.setText(existing.category); note.setText(existing.note);
        }
        box.addView(type); box.addView(amount); box.addView(category); box.addView(note);
        box.addView(repeat); box.addView(due);
        sv.addView(box);
        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(existing == null ? "تراکنش جدید" : "ویرایش تراکنش")
                .setView(sv).setPositiveButton("ذخیره", null).setNegativeButton("لغو", null).create();
        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            public void onShow(DialogInterface di) {
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        long cents;
                        try { cents = Math.round(Double.parseDouble(amount.getText().toString()) * 100); }
                        catch (Exception e) { Ui.toast(FinanceActivity.this, "مبلغ نامعتبر است"); return; }
                        if (cents <= 0) { Ui.toast(FinanceActivity.this, "مبلغ باید مثبت باشد"); return; }
                        Models.FinanceTx t = existing == null ? new Models.FinanceTx() : existing;
                        t.type = type.getSelectedItemPosition() == 1 ? "income" : "expense";
                        t.amountCents = cents; t.category = category.getText().toString();
                        t.note = note.getText().toString(); t.dueAt = cal.getTimeInMillis();
                        String[] keys = {"none", "monthly", "yearly"};
                        t.repeatRule = keys[repeat.getSelectedItemPosition()];
                        if (existing == null) db.addTx(t); else db.updateTx(t);
                        ReminderScheduler.reschedule(FinanceActivity.this);
                        dialog.dismiss(); render();
                    }
                });
            }
        });
        dialog.show();
    }
}
