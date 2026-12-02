package com.hamrahman.mylife.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.hamrahman.mylife.R;
import com.hamrahman.mylife.core.AssistantActionRegistry;
import com.hamrahman.mylife.core.AssistantEngine;
import com.hamrahman.mylife.core.Db;
import com.hamrahman.mylife.core.DailyAdvisor;
import com.hamrahman.mylife.core.Models;
import com.hamrahman.mylife.core.PersianDate;
import com.hamrahman.mylife.core.Prefs;
import com.hamrahman.mylife.domain.usecase.DailyAdviceUseCase;

import java.util.List;
import java.util.UUID;

/** دستیار واقعی همراه من — گفتگوی فارسی + Tool Registry امن،Without نیاز به اینترنت. */
public class AssistantActivity extends BaseActivity {
    private Db db;
    private String session;
    private LinearLayout chat;
    private ScrollView scroller;
    private EditText input;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!ready()) return;
        Ui.init(this); setTitle("دستیار هوشمند");
        db = Db.get(this);
        session = Prefs.get(this, "assistant_session", "");
        if (session.length() == 0) {
            session = UUID.randomUUID().toString();
            Prefs.put(this, "assistant_session", session);
        }

        ScrollView s = Ui.scroll(this);
        LinearLayout outer = Ui.column(this);
        outer.setPadding(Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_M),
                Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_XL));

        LinearLayout intro = Ui.glass(this);
        intro.addView(Ui.title(this, "دستیار همراه من"));
        intro.addView(Ui.caption(this, "برای ذخیره یا تغییر اطلاعات، پیشنهاد پیش از اعمال به شما نشان داده میشود"));
        outer.addView(intro);

        chat = Ui.column(this);
        outer.addView(chat);

        input = Ui.edit(this, "پیام خود را به فارسی بنویسید…", true);
        Button send = Ui.btn(this, "ارسال", Ui.ACCENT);
        send.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { send(); } });
        Button reset = Ui.ghostBtn(this, "گفتگویجدید");
        reset.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                db.clearAssistantSession(session);
                chat.removeAllViews();
                Ui.toast(AssistantActivity.this, "گفتگو پاک شد");
            }
        });
        outer.addView(input); outer.addView(send); outer.addView(reset);
        s.addView(outer);
        scroller = s;
        setThemedPage("دستیار هوشمند", "متصل به قابلیت های واقعی برنامه", s, null);
        loadHistory();
    }

    private void loadHistory() {
        chat.removeAllViews();
        List<String[]> msgs = db.assistantMessages(session, 60);
        if (msgs.isEmpty()) {
            bubble("assistant", "سلام! میتوانم کار ثبت کنم، یادداشت ذخیره کنم، عادت ثبت کنم و خلاصهٔ وضعیت بدهم.");
            return;
        }
        for (String[] m : msgs) bubble(m[0], m[1]);
        scrollBottom();
    }

    private void send() {
        String text = input.getText().toString().trim();
        if (text.length() == 0) { Ui.toast(this, "پیامی وارد نشد"); return; }
        input.setText("");
        bubble("user", text);
        db.addAssistantMessage(session, "user", text);

        AssistantEngine.Reply reply = AssistantEngine.respond(text, System.currentTimeMillis(), buildContext());
        bubble("assistant", reply.text);
        db.addAssistantMessage(session, "assistant", reply.text);
        scrollBottom();

        if (reply.needsConfirmation()) showProposals(reply);
    }

    private void showProposals(final AssistantEngine.Reply reply) {
        StringBuilder b = new StringBuilder("پیشنهادها (تا تأیید شما اعمال نمیشوند):\n\n");
        for (AssistantEngine.Proposal p : reply.proposals) b.append("• ").append(p.display()).append("\n");
        new AlertDialog.Builder(this).setTitle("تأیید عملیات")
                .setMessage(b.toString())
                .setPositiveButton("اعمال", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int i) {
                        StringBuilder result = new StringBuilder();
                        for (AssistantEngine.Proposal p : reply.proposals)
                            result.append(AssistantActionRegistry.apply(AssistantActivity.this, p)).append("\n");
                        String msg = result.toString().trim();
                        bubble("assistant", msg);
                        db.addAssistantMessage(session, "assistant", msg);
                        scrollBottom();
                    }
                })
                .setNegativeButton("لغو", null).show();
    }

    private AssistantEngine.Context buildContext() {
        AssistantEngine.Context ctx = new AssistantEngine.Context();
        ctx.openTasks = db.tasks("archived=0 AND done=0", null, "id").size();
        ctx.doneTasksToday = db.countCompletedBetween(PersianDate.startOfToday(), System.currentTimeMillis());
        String key = PersianDate.dateKey(System.currentTimeMillis());
        List<Models.Habit> habits = db.habits(true);
        ctx.habitsTotal = habits.size();
        for (Models.Habit h : habits) if (db.habitStatus(h.id, key) == 1) ctx.habitsDone++;
        ctx.goals = db.goals(true).size();
        ctx.notes = db.notes(false, null).size();
        ctx.inbox = db.inboxNewCount();
        DailyAdvisor.Suggestion s = new DailyAdviceUseCase(new com.hamrahman.mylife.data.repository.LifeRepository(this))
                .get(3, 120);
        ctx.focusSuggestion = s.title + " — " + s.reason;
        StringBuilder t = new StringBuilder();
        for (Models.Task task : db.tasks("archived=0 AND done=0", null, "priority DESC").subList(0,
                Math.min(5, db.tasks("archived=0 AND done=0", null, "priority DESC").size())))
            t.append("• ").append(task.title).append("\n");
        ctx.topTitles = t.toString();
        return ctx;
    }

    private void bubble(String role, String text) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = Ui.dp(this, Ui.SPACE_S);
        row.setLayoutParams(lp);
        boolean user = "user".equals(role);
        LinearLayout card = user ? Ui.card(this) : Ui.glass(this);
        if (user) card.setBackgroundColor(Ui.ACCENT_SOFT);
        TextView label = Ui.caption(this, user ? "شما" : "دستیار");
        TextView body = Ui.text(this, text, 14, Ui.TEXT, false, Gravity.RIGHT);
        card.addView(label); card.addView(body);
        row.addView(card);
        chat.addView(row);
    }

    private void scrollBottom() {
        scroller.post(new Runnable() {
            public void run() { scroller.fullScroll(View.FOCUS_DOWN); }
        });
    }
}
