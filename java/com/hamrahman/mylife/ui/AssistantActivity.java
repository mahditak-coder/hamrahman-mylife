package com.hamrahman.mylife.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.hamrahman.mylife.R;
import com.hamrahman.mylife.core.AiClient;
import com.hamrahman.mylife.core.ActionParser;
import com.hamrahman.mylife.core.AiTools;
import com.hamrahman.mylife.core.Prefs;

import java.util.List;

/** دستیار هوشمند اختیاری — قبل از هر تغییر، پیشنهاد به مالک نمایش و تأیید میشود. */
public class AssistantActivity extends BaseActivity {
    private EditText input;
    private TextView status;
    private CheckBox consent;
    private CheckBox cbTasks, cbHabits, cbGoals, cbNotes;
    private String mode = "text";

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!ready()) return;
        Ui.init(this); setTitle("دستیار هوشمند");
        ScrollView s = Ui.scroll(this);
        LinearLayout outer = Ui.column(this);
        outer.setPadding(Ui.dp(this, 16), Ui.dp(this, 12), Ui.dp(this, 16), Ui.dp(this, 24));

        LinearLayout modes = new LinearLayout(this); modes.setOrientation(LinearLayout.HORIZONTAL);
        addMode(modes, R.drawable.ic_notes, "تبدیل متن", "text");
        addMode(modes, R.drawable.ic_calendar, "برنامهٔ روز", "plan");
        addMode(modes, R.drawable.ic_tasks, "تقسیم کار", "split");
        addMode(modes, R.drawable.ic_habits, "تحلیل عادت", "habits");
        addMode(modes, R.drawable.ic_reports, "توضیح گزارش", "report");
        outer.addView(modes);

        outer.addView(new VisualView(this, "assistant", 112));
        input = Ui.edit(this, "درخواست خود را بنویسید…", true);
        outer.addView(input);
        consent = new CheckBox(this);
        consent.setTextColor(Ui.TEXT);
        consent.setText("موافقم فقط عناوین کار‌ها/عادت‌ها/اهداف (بدون محتوای یادداشت‌های قفلشده) به API ارسال شود");
        consent.setChecked(false);
        outer.addView(consent);
        outer.addView(Ui.caption(this, "انتخاب اطلاعات مجاز برای ارسال:"));
        cbTasks = dataBox("عناوین کار‌ها", true);
        cbHabits = dataBox("عناوین عادت‌ها", true);
        cbGoals = dataBox("عناوین اهداف", true);
        cbNotes = dataBox("عناوین یادداشت‌های غیرقفلشده", false);
        Button send = Ui.btn(this, "دریافت پیشنهاد", Ui.ACCENT);
        send.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { run(); } });
        outer.addView(send);
        status = Ui.tv(this, "", 13, Ui.MUTED, false);
        outer.addView(status);
        Button settings = Ui.ghostBtn(this, "تنظیمات اتصال API");
        settings.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { startActivity(new Intent(AssistantActivity.this, SettingsActivity.class)); }
        });
        outer.addView(settings);
        TextView note = Ui.tv(this, "توجه: بدون اینترنت یا بدون تنظیم کلید، دستیار غیر‌فعال است و بقیهٔ برنامه عادی کار میکند.", 12, Ui.MUTED, false);
        outer.addView(note);
        s.addView(outer);
        setThemedPage("دستیار هوشمند", "کاملاً اختیاری و تحت کنترل شما", s, null);
        refreshStatus();
    }

    @Override protected void onResume() { super.onResume(); refreshStatus(); }

    private CheckBox dataBox(String label, boolean checked) {
        CheckBox c = new CheckBox(this);
        c.setText(label); c.setTextColor(Ui.TEXT); c.setChecked(checked);
        return c;
    }

    private void addMode(LinearLayout p, int icon, String label, final String m) {
        p.addView(Ui.iconButton(this, icon, label, "text".equals(m), new View.OnClickListener() {
            public void onClick(View v) { mode = m; }
        }));
    }

    private void refreshStatus() {
        String s;
        if (!Prefs.getBool(this, Prefs.KEY_AI_ENABLED, false)) s = "دستیار غیر‌فعال است.";
        else if (!AiClient.online(this)) s = "اینترنت در دسترس نیست — بقیهٔ قابلیت‌ها آفلاین کار میکنند.";
        else if (!AiClient.ready(this)) s = "تنظیمات API ناقص است (کلید / آدرس / مدل).";
        else s = "دستیار آماده است.";
        status.setText(s);
    }

    private void run() {
        final String text = input.getText().toString().trim();
        if (text.length() == 0) { Ui.toast(this, "متن خود را وارد کنید"); return; }
        if (!consent.isChecked()) { Ui.toast(this, "برای ارسال اطلاعات باید موافقت کنید"); return; }
        if (!Prefs.getBool(this, Prefs.KEY_AI_ENABLED, false)) { Ui.toast(this, "دستیار در تنظیمات غیر‌فعال است"); return; }
        if (!AiClient.online(this)) { Ui.toast(this, "دستگاه آفلاین است"); return; }
        if (!AiClient.ready(this)) { Ui.toast(this, "تنظیمات API ناقص است"); return; }
        status.setText("در حال دریافت پیشنهاد…");
        final String prompt = buildPrompt(text);
        new Thread(new Runnable() {
            public void run() {
                try {
                    final String reply = AiClient.chat(AssistantActivity.this, AiTools.SYSTEM, prompt);
                    final List<ActionParser.Action> actions = AiTools.parse(reply);
                    runOnUiThread(new Runnable() { public void run() { showPreview(actions); } });
                } catch (final Exception e) {
                    runOnUiThread(new Runnable() {
                        public void run() {
                            status.setText("خطا: " + (e.getMessage() == null ? "نامشخص" : e.getMessage()));
                            Ui.toast(AssistantActivity.this, "ارتباط با API ناموفق بود");
                        }
                    });
                }
            }
        }).start();
    }

    private String allowedContext() {
        return AiTools.context(this, cbTasks.isChecked(), cbHabits.isChecked(),
                cbGoals.isChecked(), cbNotes.isChecked());
    }

    private String buildPrompt(String text) {
        String ctx = allowedContext();
        if ("plan".equals(mode)) return "Using this context, propose a realistic daily plan:\n" + ctx + "\nUser: " + text;
        if ("split".equals(mode)) return "Break this into small steps as separate task actions:\n" + text;
        if ("habits".equals(mode)) return "Analyze these habits and propose at most 3 concrete improvements:\n"
                + allowedContext() + "\nUser: " + text;
        if ("report".equals(mode)) return "Explain this progress data briefly and propose next actions:\n" + ctx + "\nUser: " + text;
        return "Convert the user's text into actions. Only use the context when needed:\n" + ctx + "\nUser: " + text;
    }

    private void showPreview(final List<ActionParser.Action> actions) {
        status.setText("پیشنهاد آماده شد");
        if (actions.isEmpty()) { Ui.toast(this, "پیشنهادی برای اعمال وجود ندارد"); return; }
        StringBuilder b = new StringBuilder("پیشنهاد‌ها (هیچ تغییری تا تأیید شما اعمال نمیشود):\n\n");
        for (int i = 0; i < actions.size(); i++) b.append(i + 1).append(". ").append(actions.get(i).display()).append("\n");
        new AlertDialog.Builder(this).setTitle("تأیید پیشنهاد‌ها")
                .setMessage(b.toString())
                .setPositiveButton("اعمال همه", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int i) {
                        AiTools.apply(AssistantActivity.this, actions);
                        Ui.toast(AssistantActivity.this, "پیشنهاد‌ها اعمال شد");
                        status.setText("اعمال شد");
                    }
                })
                .setNegativeButton("لغو", null).show();
    }
}
