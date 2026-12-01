package com.hamrahman.mylife.ui;

import android.media.MediaRecorder;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.hamrahman.mylife.R;
import com.hamrahman.mylife.core.Db;
import com.hamrahman.mylife.core.Models;
import com.hamrahman.mylife.core.Models.InboxItem;
import com.hamrahman.mylife.core.Permissions;
import com.hamrahman.mylife.core.PersianDate;

import java.io.File;
import java.util.List;

/** صندوق ورودی ذهن — ثبت سریع ایده، کار، نگرانی، قرار و یادداشت صوتی. */
public class InboxActivity extends BaseActivity {
    private Db db;
    private LinearLayout list;
    private String kind = "idea";
    private EditText input;
    private MediaRecorder recorder;
    private String audioPath;
    private boolean recording;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!ready()) return;
        Ui.init(this); setTitle("صندوق ورودی ذهن");
        db = Db.get(this);
        ScrollView s = Ui.scroll(this);
        LinearLayout outer = Ui.column(this);
        outer.setPadding(Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_M),
                Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_XL));

        LinearLayout capture = Ui.card(this);
        capture.addView(Ui.section(this, "چیزی در ذنتان است؟"));
        input = Ui.edit(this, "بنویسید… نیازی به فرم پرکردن نیست", true);
        capture.addView(input);
        LinearLayout kinds = Ui.row(this);
        addKind(kinds, "ایده", "idea"); addKind(kinds, "کار", "task");
        addKind(kinds, "قرار", "appointment"); addKind(kinds, "نگرانی", "worry");
        addKind(kinds, "هدف", "goal");
        capture.addView(kinds);
        Button save = Ui.btn(this, "ذخیرهٔ سریع", Ui.ACCENT);
        save.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { saveText(); } });
        capture.addView(save);
        final Button rec = Ui.ghostBtn(this, "ضبط یادداشت صوتی");
        rec.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { toggleRecording(rec); }
        });
        capture.addView(rec);
        outer.addView(capture);

        outer.addView(new VisualView(this, "inbox", 112));
        list = Ui.column(this);
        outer.addView(list);
        s.addView(outer);
        setThemedPage("صندوق ورودی ذهن", "همهٔ افکار در یک جای امن", s, null);
        render();
    }

    @Override protected void onResume() { super.onResume(); if (list != null) render(); }
    @Override protected void onPause() { stopRecording(); super.onPause(); }

    private void addKind(LinearLayout p, String label, final String value) {
        Button b = Ui.ghostBtn(this, label);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, Ui.dp(this, 40), 1);
        lp.setMargins(2, 4, 2, 4); b.setLayoutParams(lp);
        b.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { kind = value; render(); }
        });
        p.addView(b);
    }

    private void saveText() {
        String text = input.getText().toString().trim();
        if (text.length() == 0) { Ui.toast(this, "چیزی برای ذخیره ننوشتید"); return; }
        InboxItem i = new InboxItem();
        i.kind = kind; i.title = text.length() > 60 ? text.substring(0, 60) : text; i.body = text;
        db.addInbox(i);
        input.setText("");
        Ui.toast(this, "ذخیره شد — همیشه میتوانید آن را تبدیل کنید");
        render();
    }

    private void toggleRecording(Button button) {
        if (recording) { stopRecording(); button.setText("ضبط یادداشت صوتی"); render(); return; }
        if (!Permissions.audio(this)) { Permissions.requestAudio(this); return; }
        try {
            File f = new File(getFilesDir(), "voice_" + System.currentTimeMillis() + ".m4a");
            recorder = new MediaRecorder();
            recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            recorder.setOutputFile(f.getAbsolutePath());
            recorder.prepare(); recorder.start();
            audioPath = f.getAbsolutePath(); recording = true;
            button.setText("پایان ضبط و ذخیره");
        } catch (Exception e) {
            Ui.toast(this, "ضبط صوت در این دستگاه در دسترس نیست");
            recording = false;
        }
    }

    private void stopRecording() {
        if (!recording || recorder == null) return;
        try { recorder.stop(); } catch (Exception ignored) {}
        try { recorder.release(); } catch (Exception ignored) {}
        recorder = null; recording = false;
        if (audioPath != null) {
            InboxItem i = new InboxItem();
            i.kind = "audio"; i.title = "یادداشت صوتی"; i.audioPath = audioPath;
            db.addInbox(i); audioPath = null;
        }
    }

    @Override public void onRequestPermissionsResult(int req, String[] perms, int[] results) {
        super.onRequestPermissionsResult(req, perms, results);
        if (req == Permissions.REQ_AUDIO) Ui.toast(this, Permissions.audio(this)
                ? "مجوز ضبط صوت اعطا شد" : "بدون مجوز صوت، متن همچنان کار میکند");
    }

    private void render() {
        list.removeAllViews();
        List<InboxItem> items = db.inbox(false, null);
        list.addView(Ui.section(this, "ورودی‌ها (" + Ui.PersianDateDigits(String.valueOf(items.size())) + ")"));
        if (items.isEmpty()) {
            list.addView(Ui.emptyState(this, R.drawable.ic_notes, "صندوق خالی است",
                    "هر فکری را سریع بنویسید، بعداً آن را مرتب میکنید"));
            return;
        }
        for (final InboxItem i : items) list.addView(row(i));
    }

    private View row(final InboxItem i) {
        LinearLayout c = Ui.card(this);
        LinearLayout h = Ui.row(this);
        TextView t = Ui.tv(this, i.title, 15, i.status == 1 ? Ui.MUTED : Ui.TEXT, true);
        t.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        h.addView(t);
        h.addView(Ui.pill(this, kindName(i.kind), Ui.ACCENT_SOFT, Ui.ACCENT));
        c.addView(h);
        if (i.body.length() > 0 && !i.body.equals(i.title))
            c.addView(Ui.caption(this, i.body.length() > 140 ? i.body.substring(0, 140) + "…" : i.body));
        c.addView(Ui.caption(this, PersianDate.formatShort(i.createdAt)
                + (i.status == 1 ? "  ·  تبدیل‌شده" : "")));
        LinearLayout acts = Ui.row(this);
        acts.addView(Ui.iconButton(this, R.drawable.ic_tasks, "کار", false, new View.OnClickListener() {
            public void onClick(View v) { convert(i, "task"); }
        }));
        acts.addView(Ui.iconButton(this, R.drawable.ic_notes, "یادداشت", false, new View.OnClickListener() {
            public void onClick(View v) { convert(i, "note"); }
        }));
        acts.addView(Ui.iconButton(this, R.drawable.ic_goals, "هدف", false, new View.OnClickListener() {
            public void onClick(View v) { convert(i, "goal"); }
        }));
        acts.addView(Ui.iconButton(this, R.drawable.ic_calendar, "رویداد", false, new View.OnClickListener() {
            public void onClick(View v) { convert(i, "event"); }
        }));
        acts.addView(Ui.iconButton(this, R.drawable.ic_back, "بایگانی", false, new View.OnClickListener() {
            public void onClick(View v) { db.archiveInbox(i.id, true); render(); }
        }));
        acts.addView(Ui.iconButton(this, R.drawable.ic_add, "حذف", false, new View.OnClickListener() {
            public void onClick(View v) { db.deleteInbox(i.id); render(); }
        }));
        c.addView(acts);
        return c;
    }

    private String kindName(String k) {
        return "task".equals(k) ? "کار" : "appointment".equals(k) ? "قرار" : "worry".equals(k) ? "نگرانی"
                : "goal".equals(k) ? "هدف" : "audio".equals(k) ? "صوت" : "ایده";
    }

    private void convert(InboxItem i, String target) {
        if ("task".equals(target)) {
            Models.Task t = new Models.Task();
            t.title = i.title; t.notes = i.body; t.priority = i.priority; t.dueAt = i.dueAt;
            t.projectId = i.projectId; t.goalId = i.goalId; db.addTask(t);
        } else if ("note".equals(target)) {
            Models.Note n = new Models.Note();
            n.title = i.title; n.body = i.body; db.addNote(n);
        } else if ("goal".equals(target)) {
            Models.Goal g = new Models.Goal();
            g.title = i.title; g.description = i.body; g.target = 1; db.addGoal(g);
        } else {
            Models.Event e = new Models.Event();
            e.title = i.title; e.body = i.body;
            e.startAt = i.dueAt > 0 ? i.dueAt : System.currentTimeMillis() + 86400000L;
            e.reminderMinutes = 60; db.addEvent(e);
        }
        db.setInboxStatus(i.id, 1);
        Ui.toast(this, "تبدیل شد و در بخش مربوطه ذخیره گردید");
        render();
    }
}
