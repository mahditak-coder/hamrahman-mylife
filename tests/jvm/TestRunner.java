package tests;

import com.hamrahman.mylife.core.ActionParser;
import com.hamrahman.mylife.core.Crypto;
import com.hamrahman.mylife.core.HardDay;
import com.hamrahman.mylife.core.Models;
import com.hamrahman.mylife.core.AssistantEngine;
import com.hamrahman.mylife.core.DailyAdvisor;
import com.hamrahman.mylife.core.PersianDate;
import com.hamrahman.mylife.core.QuickCaptureParser;
import com.hamrahman.mylife.core.Planner;
import com.hamrahman.mylife.core.SettingsGuard;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Random;

/** تست واقعی منطق خالص پروژه روی JVM (بدون emulator): تقویم، رمزنگاری پشتیبان، تجزیهٔ AI. */
public final class TestRunner {
    private static int pass = 0, fail = 0;

    private static void ok(String name, boolean cond) {
        if (cond) { pass++; System.out.println("PASS  " + name); }
        else { fail++; System.out.println("FAIL  " + name); }
    }

    private static void eq(String name, Object a, Object b) {
        ok(name + " (expected=" + b + ", got=" + a + ")", String.valueOf(a).equals(String.valueOf(b)));
    }

    public static void main(String[] args) throws Exception {
        persianDates();
        backupCrypto();
        aiActions();
        settingsGuards();
        planner();
        hardDay();
        quickCapture();
        advisor();
        assistantEngine();
        System.out.println("\nJVM TESTS: PASS=" + pass + " FAIL=" + fail);
        if (fail > 0) System.exit(1);
    }

    private static void persianDates() {
        int[][] known = {
                {1399, 1, 1, 2020, 3, 20}, {1400, 1, 1, 2021, 3, 21},
                {1401, 1, 1, 2022, 3, 21}, {1402, 1, 1, 2023, 3, 21},
                {1403, 1, 1, 2024, 3, 20}, {1404, 1, 1, 2025, 3, 21},
                {1405, 1, 1, 2026, 3, 21}
        };
        for (int[] k : known) {
            int[] g = PersianDate.toGregorian(k[0], k[1], k[2]);
            eq("Persian->Gregorian " + k[0], g[0] + "-" + g[1] + "-" + g[2], k[3] + "-" + k[4] + "-" + k[5]);
            int[] p = PersianDate.fromGregorian(k[3], k[4], k[5]);
            eq("Gregorian->Persian " + k[3], p[0] + "-" + p[1] + "-" + p[2], k[0] + "-1-1");
        }
        eq("Leap 1399", PersianDate.isLeap(1399), true);
        eq("Leap 1400", PersianDate.isLeap(1400), false);
        eq("Leap 1403", PersianDate.isLeap(1403), true);
        eq("Days in Esfand 1399", PersianDate.daysInMonth(1399, 12), 30);
        eq("Days in Esfand 1400", PersianDate.daysInMonth(1400, 12), 29);

        Random r = new Random(42);
        int mismatches = 0;
        for (int i = 0; i < 2000; i++) {
            int year = 1950 + r.nextInt(120), month = 1 + r.nextInt(12);
            int day = 1 + r.nextInt(28);
            int[] p = PersianDate.fromGregorian(year, month, day);
            int[] back = PersianDate.toGregorian(p[0], p[1], p[2]);
            if (back[0] != year || back[1] != month || back[2] != day) mismatches++;
        }
        eq("2000 random Gregorian<->Persian roundtrips", mismatches, 0);
    }

    private static void backupCrypto() throws Exception {
        String plaintext = "{\"app\":\"hamrahman\",\"tables\":{\"tasks\":[{\"title\":\" test \"}]},\"records\":1}";
        char[] correct = "TestPass123".toCharArray();
        byte[] blob = Crypto.encryptBackup(plaintext.getBytes(StandardCharsets.UTF_8), correct);
        String recovered = new String(Crypto.decryptBackup(blob, correct), StandardCharsets.UTF_8);
        eq("Backup encrypt/decrypt roundtrip", recovered, plaintext);
        ok("Backup magic header present", new String(blob, 0, 10, StandardCharsets.US_ASCII).equals("HAMRAHMAN1"));
        String header = new String(Crypto.unb64(Crypto.b64(blob)), StandardCharsets.US_ASCII);
        ok("Password not stored in header", !header.contains("TestPass123"));

        boolean wrongRejected = false;
        try { Crypto.decryptBackup(blob, "WrongPass".toCharArray()); }
        catch (GeneralSecurityException e) { wrongRejected = true; }
        ok("Wrong password rejected", wrongRejected);

        boolean tamperRejected = false;
        byte[] bad = blob.clone();
        bad[bad.length - 1] ^= 0x01;
        try { Crypto.decryptBackup(bad, correct); }
        catch (GeneralSecurityException e) { tamperRejected = true; }
        ok("Tampered backup rejected", tamperRejected);

        boolean magicRejected = false;
        byte[] wrongMagic = blob.clone();
        wrongMagic[0] = 'X';
        try { Crypto.decryptBackup(wrongMagic, correct); }
        catch (GeneralSecurityException e) { magicRejected = true; }
        ok("Invalid magic rejected", magicRejected);

        boolean truncatedRejected = false;
        try { Crypto.decryptBackup(java.util.Arrays.copyOf(blob, 30), correct); }
        catch (Exception e) { truncatedRejected = true; }
        ok("Truncated backup rejected", truncatedRejected);
    }

    private static void quickCapture() {
        long now = System.currentTimeMillis();
        QuickCaptureParser.Result call = QuickCaptureParser.parse("فردا ساعت ۵ به علی زنگ بزنم", now);
        ok("quick capture title (" + call.title + ")", call.title.contains("زنگ زدن به علی"));
        ok("quick capture date", call.hasDate && call.hasTime);
        Calendar c = Calendar.getInstance(); c.setTimeInMillis(call.dueAt);
        eq("quick capture hour", c.get(Calendar.HOUR_OF_DAY), 17);
        eq("quick capture reminder", call.reminderMinutes, 15);
        eq("quick capture confidence", call.confidence >= 80, true);

        QuickCaptureParser.Result shop = QuickCaptureParser.parse("امروز ساعت ۸ خرید کنم", now);
        eq("quick capture shop title", shop.title, "خرید");
        c.setTimeInMillis(shop.dueAt);
        eq("quick capture shop hour", c.get(Calendar.HOUR_OF_DAY), 8);

        QuickCaptureParser.Result doctor = QuickCaptureParser.parse("شنبه به دکتر زنگ بزنم", now);
        ok("quick capture weekday", doctor.hasDate && !doctor.hasTime);
        c.setTimeInMillis(doctor.dueAt);
        eq("quick capture saturday", c.get(Calendar.DAY_OF_WEEK), Calendar.SATURDAY);

        QuickCaptureParser.Result daily = QuickCaptureParser.parse("هر روز ساعت ۷ ورزش کنم", now);
        eq("quick capture repeat", daily.repeatRule, "daily");
        c.setTimeInMillis(daily.dueAt);
        eq("quick capture daily hour", c.get(Calendar.HOUR_OF_DAY), 7);

        QuickCaptureParser.Result report = QuickCaptureParser.parse("فردا گزارش کار را تمام کنم", now);
        eq("quick capture report title", report.title, "تمام کردن گزارش کار");
        ok("quick capture ambiguity noted", report.notes.contains("ساعت مشخص"));
    }

    private static AssistantEngine.Context assistantCtx() {
        AssistantEngine.Context c = new AssistantEngine.Context();
        c.openTasks = 4; c.habitsDone = 2; c.habitsTotal = 3;
        c.goals = 1; c.notes = 7; c.inbox = 2;
        c.focusSuggestion = "گزارش فوری — کار فوری";
        c.topTitles = "• خرید نان\n";
        return c;
    }

    private static void assistantEngine() {
        long now = System.currentTimeMillis();
        AssistantEngine.Reply summary = AssistantEngine.respond("خلاصه وضعیت من", now, assistantCtx());
        ok("assistant summary real counts", summary.text.contains("4 کار باز")
           && summary.text.contains("2 از 3 عادت"));
        ok("assistant summary no proposal", !summary.needsConfirmation());

        AssistantEngine.Reply plan = AssistantEngine.respond("الان چه کاری انجام بدهم؟", now, assistantCtx());
        ok("assistant plan offline", plan.text.contains("پیشنهاد آفلاین"));

        AssistantEngine.Reply task = AssistantEngine.respond(
                "فردا ساعت ۵ به علی زنگ بزنم", now, assistantCtx());
        ok("assistant task proposal", task.needsConfirmation()
           && task.proposals.get(0).type.equals("task")
           && task.proposals.get(0).title.contains("زنگ زدن به علی"));

        AssistantEngine.Reply note = AssistantEngine.respond(
                "این ایده را برای بعداً نگه دار", now, assistantCtx());
        ok("assistant note proposal", note.needsConfirmation()
           && note.proposals.get(0).type.equals("note"));

        AssistantEngine.Reply generic = AssistantEngine.respond("سلام", now, assistantCtx());
        ok("assistant generic no write", !generic.needsConfirmation() && generic.text.length() > 20);

        ok("action registry whitelist task", AssistantEngine.isAllowedType("task"));
        ok("action registry rejects sql", !AssistantEngine.isAllowedType("sql"));
    }

    private static void advisor() {
        List<Models.Task> tasks = new ArrayList<Models.Task>();
        Models.Task urgent = new Models.Task(); urgent.id = 1; urgent.title = "گزارش فوری";
        urgent.priority = 3; urgent.estimatedMin = 40; tasks.add(urgent);
        List<DailyAdvisor.HabitState> habits = new ArrayList<DailyAdvisor.HabitState>();
        habits.add(new DailyAdvisor.HabitState(2, "خواندن", false, 6));
        DailyAdvisor.Suggestion s = DailyAdvisor.suggest(4, 120, tasks, habits);
        eq("advisor picks urgent", s.kind, "task");
        eq("advisor reason", s.reason.contains("فوری"), true);
        DailyAdvisor.Suggestion low = DailyAdvisor.suggest(1, 60, tasks, habits);
        eq("advisor low energy picks habit", low.kind, "habit");
        DailyAdvisor.Suggestion none = DailyAdvisor.suggest(4, 60,
                new ArrayList<Models.Task>(), new ArrayList<DailyAdvisor.HabitState>());
        eq("advisor empty state", none.kind, "break");
    }

    private static void hardDay() {
        List<Models.Task> tasks = new ArrayList<Models.Task>();
        for (int i = 0; i < 5; i++) {
            Models.Task t = new Models.Task();
            t.title = "کار " + i; t.priority = i == 4 ? 3 : 1; t.dueAt = 1000L * i;
            tasks.add(t);
        }
        ok("hard day reduces to two", HardDay.reduce(tasks, 2).size() == 2);
        eq("hard day keeps urgent task", HardDay.reduce(tasks, 2).get(0).title, "کار 4");
        ok("hard day message is gentle", HardDay.message().contains("قدم کوچک"));
    }

    private static void planner() {
        List<Models.Task> tasks = new ArrayList<Models.Task>();
        Models.Task urgent = new Models.Task();
        urgent.id = 1; urgent.title = "فوری"; urgent.priority = 3; urgent.dueAt = 1000; urgent.estimatedMin = 45;
        Models.Task normal = new Models.Task();
        normal.id = 2; normal.title = "عادی"; normal.priority = 1; normal.dueAt = 9000;
        Models.Task done = new Models.Task();
        done.id = 3; done.title = "انجام‌شده"; done.done = true; done.priority = 3;
        tasks.add(normal); tasks.add(done); tasks.add(urgent);
        Planner.Result r = Planner.build(tasks, 480, 5000);
        ok("planner skips completed task", r.slots.size() == 2);
        eq("planner sorts by priority", r.slots.get(0).title, "فوری");
        eq("planner keeps estimated duration", r.slots.get(0).durationMin, 45);
        eq("planner marks overdue", r.slots.get(0).overdue, true);
        eq("planner free time", r.freeMinutes, 480 - 75);
        ok("planner not overloaded", !r.overloaded);
        Planner.Result small = Planner.build(tasks, 60, 5000);
        ok("planner detects overload", small.overloaded);
        eq("planner clock format", Planner.clock(555), "09:15");
    }

    private static void settingsGuards() {
        ok("same theme selection does not recreate", !SettingsGuard.shouldApplyTheme("dark", "dark"));
        ok("changed theme applies once", SettingsGuard.shouldApplyTheme("dark", "light"));
        ok("null theme does not recreate", !SettingsGuard.shouldApplyTheme(null, "dark"));
        ok("permission requested once", !SettingsGuard.shouldRequestPermission(true, false));
        ok("permission requested when missing", SettingsGuard.shouldRequestPermission(false, false));
        ok("granted permission not requested again", !SettingsGuard.shouldRequestPermission(false, true));
        ok("past alarm not scheduled", !SettingsGuard.isFutureAlarm(1000L, 2000L));
        ok("future alarm scheduled", SettingsGuard.isFutureAlarm(3000L, 2000L));
    }

    private static void aiActions() throws Exception {
        String json = "[{\"type\":\"task\",\"title\":\"خرید نان\",\"detail\":\"از نانوایی\",\"priority\":3,"
                + "\"due_offset_days\":1,\"reminder_minutes\":15,\"target\":1},"
                + "{\"type\":\"unknown\",\"title\":\"عادت صبحگاهی\"},"
                + "{\"type\":\"habit\",\"title\":\"\"}]";
        List<ActionParser.Action> a = ActionParser.parse(json);
        eq("Parsed action count", a.size(), 2);
        eq("First action type", a.get(0).type, "task");
        eq("First action priority", a.get(0).priority, 3);
        eq("First action due", a.get(0).dueOffsetDays, 1);
        eq("First action reminder", a.get(0).reminderMinutes, 15);
        eq("Unknown type coerced to task", a.get(1).type, "task");
        ok("Display text in Persian", a.get(0).display().startsWith("کار: خرید نان"));

        List<ActionParser.Action> fenced = ActionParser.parse("```json\n" + json + "\n```");
        eq("Fenced JSON parsed", fenced.size(), 2);

        boolean invalidRejected = false;
        try { ActionParser.parse("not a json array"); }
        catch (Exception e) { invalidRejected = true; }
        ok("Invalid model output rejected", invalidRejected);
    }
}
