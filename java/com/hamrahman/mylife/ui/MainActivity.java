package com.hamrahman.mylife.ui;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.hamrahman.mylife.R;
import com.hamrahman.mylife.core.DailyAdvisor;
import com.hamrahman.mylife.core.Db;
import com.hamrahman.mylife.core.QuickCaptureParser;
import com.hamrahman.mylife.core.Models;
import com.hamrahman.mylife.core.Permissions;
import com.hamrahman.mylife.core.PersianDate;
import com.hamrahman.mylife.core.Prefs;
import com.hamrahman.mylife.core.Stats;
import com.hamrahman.mylife.core.UiDigits;
import com.hamrahman.mylife.data.repository.LifeRepository;
import com.hamrahman.mylife.domain.usecase.CaptureUseCase;
import com.hamrahman.mylife.domain.usecase.DailyAdviceUseCase;

import java.util.Calendar;
import java.util.List;

/** صفحهٔ خانه 2.3.0 — مطابق مرجع: منظرهٔ کوهستانی، سربرگ، کارت اولویت، سه کارت وضعیت،
 *  ثبت سریع و پنل چهارتایی امکانات. تمام اطلاعات از دیتابیس واقعی میآیند. */
public class MainActivity extends BaseActivity {
    private LinearLayout cards;
    private Db db;
    private VisualView visual;
    private boolean rendered = false;
    private LifeRepository repo;
    private CaptureUseCase captureUseCase;
    private DailyAdviceUseCase adviceUseCase;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!ready()) return;
        Ui.init(this);
        setTitle("همراه من");
        Permissions.requestNotifications(this);
        db = Db.get(this);
        repo = new LifeRepository(this);
        captureUseCase = new CaptureUseCase(repo);
        adviceUseCase = new DailyAdviceUseCase(repo);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Ui.BG);
        ImageView bg = new ImageView(this);
        bg.setImageResource(R.drawable.hero_mountain);
        bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        root.addView(bg, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        visual = new VisualView(this, "hero", 220);
        FrameLayout.LayoutParams vp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 220));
        vp.gravity = Gravity.TOP;
        root.addView(visual, vp);

        View scrim = new View(this);
        scrim.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.argb(40, 8, 20, 40),
                        Color.argb(90, 8, 20, 40),
                        Ui.isDark() ? Color.argb(210, 10, 20, 40) : Color.argb(150, 15, 30, 55)}));
        root.addView(scrim, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        ScrollView scroll = Ui.scroll(this);
        scroll.setBackgroundColor(Color.TRANSPARENT);
        cards = Ui.column(this);
        cards.setPadding(Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_M),
                Ui.dp(this, Ui.SPACE_L), Ui.dp(this, 100));
        scroll.addView(cards);
        root.addView(scroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.addView(bottomNav(), new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 68), Gravity.BOTTOM));
        setContentView(root);
        Ui.rtl(root);
        render();
    }

    @Override protected void onResume() {
        super.onResume();
        if (visual != null) visual.resume();
        if (visual != null) visual.refresh("hero");
        // بازگشت از صفحات دیگر نباید کل کارتها و انیمیشنها را دوباره بسازد.
        if (cards != null && !rendered) render();
    }

    @Override protected void onPause() {
        if (visual != null) visual.pause();
        super.onPause();
    }

    @Override protected void onDestroy() {
        if (visual != null) visual.release();
        super.onDestroy();
    }

    private View bottomNav() {
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setBackgroundColor(Ui.isDark() ? Color.argb(235, 20, 36, 64) : Color.argb(235, 255, 255, 255));
        nav.setPadding(Ui.dp(this, Ui.SPACE_S), Ui.dp(this, Ui.SPACE_S),
                Ui.dp(this, Ui.SPACE_S), Ui.dp(this, Ui.SPACE_S));
        nav.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 68)));
        addNav(nav, "امروز", R.drawable.ic_home, true, null);
        addNav(nav, "برنامه", R.drawable.ic_calendar, false, DailyPilotActivity.class);
        addQuickAdd(nav);
        addNav(nav, "پیشرفت", R.drawable.ic_reports, false, ReportsActivity.class);
        addNav(nav, "بیشتر", R.drawable.ic_forward, false, MoreActivity.class);
        return nav;
    }

    private void addQuickAdd(LinearLayout nav) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER);
        item.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.MATCH_PARENT, 1.25f));
        ImageView plus = Ui.iconView(this, R.drawable.ic_add, Color.WHITE, 26);
        plus.setBackground(Ui.shape(Ui.ACCENT, 20, this));
        plus.setPadding(Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10));
        plus.setContentDescription("ثبت سریع");
        plus.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                quickAddTask(new Runnable() { public void run() { rendered = false; render(); } });
            }
        });
        item.addView(plus);
        item.addView(Ui.text(this, "ثبت سریع", 10.5f, Color.WHITE, true, Gravity.CENTER));
        nav.addView(item);
    }

    private void addNav(LinearLayout nav, String label, int icon, boolean active, final Class<?> cls) {
        View v = Ui.iconButton(this, icon, label, active, cls == null ? null : new View.OnClickListener() {
            public void onClick(View view) { startActivity(new Intent(MainActivity.this, cls)); }
        });
        v.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.MATCH_PARENT, 1));
        nav.addView(v);
    }

    private void render() {
        cards.removeAllViews();
        final Runnable refresh = new Runnable() {
            public void run() { rendered = false; render(); }
        };
        long now = System.currentTimeMillis();

        // سربرگ: ساعت و وضعیت، جستوجو/تنظیمات در راست، نمایه در چپ
        LinearLayout bar = Ui.row(this);
        ImageView search = Ui.iconView(this, R.drawable.ic_search, Color.WHITE, 22);
        Ui.minTouch(search, this);
        search.setContentDescription("جستجوی سراسری");
        search.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { startActivity(new Intent(MainActivity.this, SearchActivity.class)); }
        });
        ImageView settings = Ui.iconView(this, R.drawable.ic_settings, Color.WHITE, 22);
        Ui.minTouch(settings, this);
        settings.setContentDescription("تنظیمات");
        settings.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { startActivity(new Intent(MainActivity.this, SettingsActivity.class)); }
        });
        bar.addView(search); bar.addView(Ui.spacer(this, Ui.SPACE_S)); bar.addView(settings);
        TextView clock = Ui.text(this, Ui.PersianDateDigits(String.format("%02d:%02d",
                Calendar.getInstance().get(Calendar.HOUR_OF_DAY),
                Calendar.getInstance().get(Calendar.MINUTE))), 13, Color.WHITE, true, Gravity.CENTER);
        clock.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        bar.addView(clock);
        ImageView profile = Ui.iconView(this, R.drawable.ic_user, Color.WHITE, 22);
        profile.setBackground(Ui.shape(Color.argb(70, 255, 255, 255), 18, this));
        Ui.minTouch(profile, this);
        profile.setContentDescription("نمایه و تنظیمات");
        profile.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, SettingsActivity.class));
            }
        });
        bar.addView(profile);
        cards.addView(bar);

        // خوشامدگویی و تاریخ شمسی
        cards.addView(Ui.spacer(this, Ui.SPACE_M));
        TextView hello = Ui.text(this, "سلام، " + PersianDate.weekday(now), 24, Color.WHITE, true, Gravity.RIGHT);
        cards.addView(hello);
        cards.addView(Ui.text(this, PersianDate.format(now), 14,
                Color.argb(220, 235, 243, 255), false, Gravity.RIGHT));
        cards.addView(Ui.text(this, "یک قدم کوچک، تغییری ماندگار", 12,
                Color.argb(200, 225, 238, 255), false, Gravity.RIGHT));
        cards.addView(Ui.spacer(this, Ui.SPACE_M));

        // کارت اولویت امروز
        Models.Task priority = priorityTask();
        LinearLayout priorityCard = Ui.glass(this);
        LinearLayout ph = Ui.row(this);
        ImageView star = Ui.iconView(this, R.drawable.ic_star, Color.parseColor("#FFD36E"), 20);
        TextView pt = Ui.text(this, priority == null ? "امروز مهم است" : priority.title,
                16, Color.WHITE, true, Gravity.RIGHT);
        pt.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        ph.addView(pt); ph.addView(star);
        priorityCard.addView(ph);
        priorityCard.addView(Ui.text(this, priority == null
                        ? "کاری ثبت نشده است — میتوانید یک کار جدید اضافه کنید"
                        : (priority.done ? "انجامشده" : "در انتظار انجام")
                        + (priority.dueAt > 0 ? "  ·  " + PersianDate.formatShort(priority.dueAt) : ""),
                12, Color.argb(225, 230, 240, 255), false, Gravity.RIGHT));
        ImageView art = new ImageView(this);
        art.setImageResource(R.drawable.priority_star);
        art.setScaleType(ImageView.ScaleType.CENTER_CROP);
        art.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, 48), Ui.dp(this, 48)));
        priorityCard.addView(art);
        priorityCard.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { startActivity(new Intent(MainActivity.this, TasksActivity.class)); }
        });
        cards.addView(priorityCard);

        // پیشنهاد آفلاین «الان چه کاری انجام بدهم؟»
        addAdviceCard(refresh);

        // سه کارت وضعیت روز
        LinearLayout stats = Ui.row(this);
        stats.addView(statusCard(R.drawable.ic_heart, Color.parseColor("#FF7A8A"), "حال من", moodPercent(), refresh));
        stats.addView(statusCard(R.drawable.ic_bolt, Color.parseColor("#FFD36E"), "انرژی من", energyPercent(), refresh));
        stats.addView(statusCard(R.drawable.ic_trophy, Color.parseColor("#6FE3B6"), "پیشرفت اهداف", goalPercent(), refresh));
        cards.addView(stats);

        // ثبت سریع
        LinearLayout quickWrap = new LinearLayout(this);
        quickWrap.setOrientation(LinearLayout.VERTICAL);
        quickWrap.setGravity(Gravity.CENTER);
        quickWrap.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        ImageView plus = Ui.iconView(this, R.drawable.ic_add, Color.WHITE, 30);
        plus.setBackground(Ui.shape(Color.argb(55, 90, 150, 255), 32, this));
        GradientDrawable ring = new GradientDrawable();
        ring.setShape(GradientDrawable.OVAL);
        ring.setColor(Color.argb(45, 90, 150, 255));
        ring.setStroke(Ui.dp(this, 2), Color.argb(180, 180, 215, 255));
        plus.setPadding(Ui.dp(this, 18), Ui.dp(this, 18), Ui.dp(this, 18), Ui.dp(this, 18));
        plus.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { quickAddTask(refresh); } });
        quickWrap.addView(plus);
        quickWrap.addView(Ui.text(this, "ثبت سریع", 13, Color.WHITE, true, Gravity.CENTER));
        cards.addView(quickWrap);

        // پنل امکانات اصلی
        LinearLayout panel = Ui.glass(this);
        panel.addView(Ui.text(this, "امکانات اصلی", 17, Color.WHITE, true, Gravity.RIGHT));
        LinearLayout row = Ui.row(this);
        row.addView(featureCard(R.drawable.feature_daily, "برنامهٔ روز", DailyPilotActivity.class));
        row.addView(featureCard(R.drawable.feature_habits, "عادت‌ها", HabitsActivity.class));
        row.addView(featureCard(R.drawable.feature_goals, "اهداف", GoalsActivity.class));
        row.addView(featureCard(R.drawable.feature_reports, "گزارش‌ها", ReportsActivity.class));
        panel.addView(row);
        panel.addView(Ui.caption(this, "سایر امکانات از جستوجو و صفحات داخلی دردسترساند"));
        cards.addView(panel);

        for (int i = 0; i < cards.getChildCount(); i++) Ui.animate(cards.getChildAt(i), i * 18);
        if (visual != null) visual.refresh("hero");
        rendered = true;
    }

    private Models.Task priorityTask() {
        List<Models.Task> overdue = db.overdueTasks();
        if (!overdue.isEmpty()) return overdue.get(0);
        List<Models.Task> today = db.todayTasks();
        for (Models.Task t : today) if (!t.done && t.priority >= 2) return t;
        return today.isEmpty() ? null : today.get(0);
    }

    private void addAdviceCard(final Runnable refresh) {
        Models.EnergyLog e = db.energy(PersianDate.dateKey(System.currentTimeMillis()));
        final DailyAdvisor.Suggestion s = adviceUseCase.get(e == null ? 3 : e.energy, 120);
        LinearLayout c = Ui.glass(this);
        c.addView(Ui.text(this, "پیشنهاد آفلاین", 15, Color.WHITE, true, Gravity.RIGHT));
        c.addView(Ui.text(this, s.title, 14, Color.WHITE, true, Gravity.RIGHT));
        c.addView(Ui.caption(this, s.reason + " · حدود " + Ui.PersianDateDigits(s.minutes + " دقیقه")));
        Button apply = Ui.ghostBtn(this, "انجام / شروع");
        apply.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if ("break".equals(s.kind)) startActivity(new Intent(MainActivity.this, FocusRoomActivity.class));
                else {
                    adviceUseCase.accept(s);
                    com.hamrahman.mylife.core.ReminderScheduler.reschedule(MainActivity.this);
                    Ui.toast(MainActivity.this, "ثبت شد");
                    refresh.run();
                }
            }
        });
        c.addView(apply);
        cards.addView(c);
    }

    private View statusCard(int icon, int color, String label, int value, final Runnable refresh) {
        LinearLayout c = Ui.glass(this);
        c.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        c.setPadding(Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12));
        c.addView(Ui.iconView(this, icon, color, 18));
        boolean unset = value < 0;
        c.addView(Ui.text(this, unset ? "—" : Ui.PersianDateDigits(value + "%"), 17,
                Color.WHITE, true, Gravity.CENTER));
        c.addView(Ui.text(this, unset ? label + " · ثبت نشده" : label, 11.5f,
                Color.argb(210, 230, 240, 255), false, Gravity.CENTER));
        LinearProgress p = new LinearProgress(this, unset ? 0 : value, color, color);
        p.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 5)));
        c.addView(p);
        if (label.equals("حال من") || label.equals("انرژی من")) {
            c.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { startActivity(new Intent(MainActivity.this, EnergyActivity.class)); }
            });
        }
        return c;
    }

    private View featureCard(int image, String label, final Class<?> cls) {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER);
        l.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        l.setPadding(Ui.dp(this, 4), Ui.dp(this, 4), Ui.dp(this, 4), Ui.dp(this, 4));
        ImageView iv = new ImageView(this);
        iv.setImageResource(image);
        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        GradientDrawable gd = new GradientDrawable();
        gd.setCornerRadius(Ui.dp(this, 16));
        gd.setStroke(1, Ui.GLASS_STROKE);
        iv.setBackground(gd);
        iv.setClipToOutline(true);
        iv.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 84)));
        l.addView(iv);
        l.addView(Ui.text(this, label, 11.5f, Color.WHITE, true, Gravity.CENTER));
        l.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { startActivity(new Intent(MainActivity.this, cls)); }
        });
        return l;
    }

    private int moodPercent() {
        Models.EnergyLog e = db.energy(PersianDate.dateKey(System.currentTimeMillis()));
        return e == null ? -1 : e.mood * 20;
    }

    private int energyPercent() {
        Models.EnergyLog e = db.energy(PersianDate.dateKey(System.currentTimeMillis()));
        return e == null ? -1 : e.energy * 20;
    }

    private int goalPercent() {
        List<Models.Goal> gs = db.goals(true);
        if (gs.isEmpty()) return 0;
        int sum = 0;
        for (Models.Goal g : gs) sum += g.target <= 0 ? 0 : Math.min(100, (int) (100 * g.current / g.target));
        return sum / gs.size();
    }

    private void quickAddTask(final Runnable refresh) {
        LinearLayout box = Ui.column(this);
        box.setPadding(Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_M),
                Ui.dp(this, Ui.SPACE_L), Ui.dp(this, Ui.SPACE_L));
        final EditText phrase = Ui.edit(this, "مثلاً: فردا ساعت ۵ به علی زنگ بزنم", false);
        final TextView preview = Ui.caption(this, "پیشنهاد پس از نوشتن نمایش داده میشود");
        final EditText title = Ui.edit(this, "عنوان قابل ویرایش", false);
        final CheckBox remind = new CheckBox(this);
        remind.setText("یادآوری ۱۵ دقیقه قبل"); remind.setTextColor(Ui.TEXT);
        final QuickCaptureParser.Result[] parsed = {new QuickCaptureParser.Result()};
        final Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(System.currentTimeMillis() + 3600000L);
        final Button[] date = new Button[1];

        phrase.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {
                parsed[0] = captureUseCase.preview(s.toString());
                preview.setText(parsed[0].display()
                        + (parsed[0].notes.length() > 0 ? "\n" + parsed[0].notes : ""));
                if (parsed[0].title.length() > 0) title.setText(parsed[0].title);
                remind.setChecked(parsed[0].reminderMinutes > 0);
                if (parsed[0].hasDate || parsed[0].hasTime) cal.setTimeInMillis(parsed[0].dueAt);
                date[0].setText("تاریخ و ساعت: " + PersianDate.formatShort(cal.getTimeInMillis())
                        + " " + UiDigits.time(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE)));
            }
            public void afterTextChanged(android.text.Editable s) {}
        });
        box.addView(phrase); box.addView(preview); box.addView(title);
        date[0] = Ui.ghostBtn(this, "تاریخ و ساعت: " + PersianDate.formatShort(cal.getTimeInMillis()));
        date[0].setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                new DatePickerDialog(MainActivity.this, new DatePickerDialog.OnDateSetListener() {
                    public void onDateSet(android.widget.DatePicker p, int y, int m, int d) {
                        cal.set(y, m, d);
                        new TimePickerDialog(MainActivity.this,
                                new TimePickerDialog.OnTimeSetListener() {
                                    public void onTimeSet(android.widget.TimePicker p, int h, int mi) {
                                        cal.set(Calendar.HOUR_OF_DAY, h); cal.set(Calendar.MINUTE, mi);
                                        date[0].setText("تاریخ و ساعت: " + PersianDate.formatShort(cal.getTimeInMillis())
                                                + " " + UiDigits.time(h, mi));
                                    }
                                }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show();
                    }
                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
            }
        });
        box.addView(date[0]); box.addView(remind);
        AlertDialog d = new AlertDialog.Builder(this).setTitle("ثبت سریع").setView(box)
                .setPositiveButton("ذخیره", null).setNegativeButton("لغو", null).create();
        d.setOnShowListener(new android.content.DialogInterface.OnShowListener() {
            public void onShow(android.content.DialogInterface dialog) {
                ((AlertDialog) dialog).getButton(AlertDialog.BUTTON_POSITIVE)
                        .setOnClickListener(new View.OnClickListener() {
                            public void onClick(View v) {
                                String s = title.getText().toString().trim();
                                if (s.length() == 0) { Ui.toast(MainActivity.this, "عنوان لازم است"); return; }
                                if (cal.getTimeInMillis() <= System.currentTimeMillis())
                                    cal.setTimeInMillis(System.currentTimeMillis() + 3600000L);
                                captureUseCase.save(parsed[0], s, cal.getTimeInMillis(),
                                        remind.isChecked() ? 15 : 0);
                                com.hamrahman.mylife.core.ReminderScheduler.reschedule(MainActivity.this);
                                Ui.toast(MainActivity.this, "ذخیره شد");
                                d.dismiss(); refresh.run();
                            }
                        });
            }
        });
        d.show();
    }
}
