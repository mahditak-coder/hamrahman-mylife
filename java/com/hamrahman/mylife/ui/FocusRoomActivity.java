package com.hamrahman.mylife.ui;

import android.media.ToneGenerator;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.hamrahman.mylife.R;
import com.hamrahman.mylife.core.Db;
import com.hamrahman.mylife.core.Models;
import com.hamrahman.mylife.core.PersianDate;
import com.hamrahman.mylife.core.Prefs;
import com.hamrahman.mylife.core.ReminderScheduler;

import java.util.Calendar;
import java.util.List;

/** اتاق تمرکز — تایمر واقعی با ذخیرهٔ دقیق زمانی و بازیابی پس از بستهشدن برنامه. */
public class FocusRoomActivity extends BaseActivity {
    private Db db;
    private TextView clock;
    private Button startBtn;
    private final Handler handler = new Handler();
    private int focusMin = 25;
    private long endAt;
    private long startAt;
    private boolean running;
    private CheckBox sound;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!ready()) return;
        Ui.init(this); setTitle("اتاق تمرکز");
        db = Db.get(this);
        focusMin = Prefs.getInt(this, "focus_minutes", 25);
        restoreState();
        ScrollView s = Ui.scroll(this);
        LinearLayout outer = Ui.column(this);
        outer.setPadding(Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_M),
                Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_XL));
        outer.addView(new VisualView(this, "focus", 120));
        LinearLayout room = Ui.card(this);
        room.addView(Ui.section(this, "جلسهٔ تمرکز"));
        clock = Ui.text(this, "", 42, Ui.TEXT, true, android.view.Gravity.CENTER);
        clock.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        room.addView(clock);
        LinearLayout modes = Ui.row(this);
        addMode(modes, "۲۵ دقیقه", 25); addMode(modes, "۵۰ دقیقه", 50); addMode(modes, "استراحت", 5);
        room.addView(modes);
        final Spinner goals = goalSpinner();
        room.addView(Ui.caption(this, "اتصال اختیاری به هدف"));
        room.addView(goals);
        startBtn = Ui.btn(this, "", Ui.ACCENT);
        startBtn.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { toggle(); } });
        room.addView(startBtn);
        sound = new CheckBox(this);
        sound.setText("اعلان صوتی پایان جلسه"); sound.setTextColor(Ui.TEXT);
        sound.setChecked(Prefs.getBool(this, "focus_sound", true));
        room.addView(sound);
        room.addView(Ui.caption(this, "در حالت کمحرکت، جلوه‌های اضافی متوقف میشوند."));
        outer.addView(room);
        LinearLayout history = Ui.column(this);
        outer.addView(history);
        s.addView(outer);
        setThemedPage("اتاق تمرکز", "زمان واقعی تمرکز شما ثبت میشود", s, null);
        updateClock();
        renderHistory(history);
    }

    @Override protected void onPause() {
        handler.removeCallbacks(tick);
        super.onPause();
    }

    @Override protected void onResume() {
        super.onResume();
        restoreState();
        checkFinished();
        updateClock();
        handler.post(tick);
    }

    private final Runnable tick = new Runnable() {
        public void run() {
            updateClock();
            if (running && System.currentTimeMillis() >= endAt) { checkFinished(); updateClock(); }
            if (running) handler.postDelayed(this, 1000);
        }
    };

    private void addMode(LinearLayout p, String label, final int minutes) {
        Button b = Ui.ghostBtn(this, label);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, Ui.dp(this, 44), 1);
        lp.setMargins(2, 4, 2, 4); b.setLayoutParams(lp);
        b.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (running) { Ui.toast(FocusRoomActivity.this, "ابتدا جلسهٔ فعلی را متوقف کنید"); return; }
                focusMin = minutes; Prefs.putInt(FocusRoomActivity.this, "focus_minutes", minutes); updateClock();
            }
        });
        p.addView(b);
    }

    private Spinner goalSpinner() {
        Spinner sp = new Spinner(this);
        List<Models.Goal> gs = db.goals(true);
        String[] items = new String[gs.size() + 1]; items[0] = "بدون هدف";
        for (int i = 0; i < gs.size(); i++) items[i + 1] = gs.get(i).title;
        ArrayAdapter<String> a = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, items);
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sp.setAdapter(a); return sp;
    }

    private void restoreState() {
        running = Prefs.getBool(this, "focus_running", false);
        endAt = Prefs.get(this, "focus_end", "0").length() > 0
                ? Long.parseLong(Prefs.get(this, "focus_end", "0")) : 0;
        startAt = Long.parseLong(Prefs.get(this, "focus_start", "0"));
    }

    private void checkFinished() {
        if (running && endAt > 0 && System.currentTimeMillis() >= endAt) {
            finishSession(endAt - startAt);
            running = false; endAt = 0; startAt = 0;
            saveState();
            if (sound.isChecked()) beep();
            Ui.toast(this, "جلسهٔ تمرکز ثبت شد");
        }
    }

    private void finishSession(long durationMs) {
        Models.FocusSession s = new Models.FocusSession();
        s.startAt = startAt > 0 ? startAt : System.currentTimeMillis() - durationMs;
        s.endAt = System.currentTimeMillis();
        s.durationSec = (int) (durationMs / 1000);
        db.addFocusSession(s);
    }

    private void toggle() {
        if (running) {
            finishSession(Math.min(focusMin * 60000L, System.currentTimeMillis() - startAt));
            running = false; startAt = 0; endAt = 0;
            ReminderScheduler.cancelFocus(this);
        } else {
            startAt = System.currentTimeMillis();
            endAt = startAt + focusMin * 60000L;
            running = true;
            ReminderScheduler.scheduleFocus(this, endAt);
        }
        Prefs.putBool(this, "focus_sound", sound.isChecked());
        saveState(); updateClock();
        if (running) handler.post(tick);
    }

    private void saveState() {
        Prefs.putBool(this, "focus_running", running);
        Prefs.put(this, "focus_end", String.valueOf(endAt));
        Prefs.put(this, "focus_start", String.valueOf(startAt));
    }

    private void updateClock() {
        long remainMs = running ? Math.max(0, endAt - System.currentTimeMillis()) : focusMin * 60000L;
        long sec = remainMs / 1000;
        clock.setText(Ui.PersianDateDigits(String.format("%02d:%02d", sec / 60, sec % 60)));
        startBtn.setText(running ? "توقف و ثبت جلسه" : "آغاز تمرکز");
    }

    private void beep() {
        try {
            ToneGenerator tg = new ToneGenerator(AudioManager.STREAM_NOTIFICATION, 60);
            tg.startTone(ToneGenerator.TONE_PROP_BEEP, 300);
        } catch (Exception ignored) {}
    }

    private void renderHistory(LinearLayout host) {
        host.removeAllViews();
        host.addView(Ui.section(this, "تاریخچهٔ جلسات"));
        List<Models.FocusSession> sessions = db.focusSessions(
                PersianDate.startOfToday() - 7L * 86400000L, System.currentTimeMillis() + 86400000L);
        if (sessions.isEmpty()) {
            host.addView(Ui.emptyState(this, R.drawable.ic_habits, "جلس‌های ثبت نشده",
                    "یک جلسهٔ کوتاه آغاز کنید"));
            return;
        }
        for (Models.FocusSession s : sessions.subList(0, Math.min(6, sessions.size())))
            host.addView(Ui.caption(this, PersianDate.formatShort(s.startAt) + "  ·  "
                    + Ui.PersianDateDigits((s.durationSec / 60) + " دقیقه")));
    }
}
