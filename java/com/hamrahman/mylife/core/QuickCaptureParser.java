package com.hamrahman.mylife.core;

import java.util.Calendar;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** تجزیهگر محلی متن فارسی «ثبت سریع» —Without اینترنت وWithout AI. */
public final class QuickCaptureParser {
    private QuickCaptureParser() {}

    public static class Result {
        public String title = "";
        public long dueAt;
        public boolean hasDate;
        public boolean hasTime;
        public int reminderMinutes;
        public String repeatRule = "none";
        public String notes = "";
        public int confidence;
        public String display() {
            StringBuilder b = new StringBuilder(title);
            if (hasDate || hasTime) b.append(" — ").append(PersianDate.formatShort(dueAt));
            if (hasTime) {
                Calendar c = Calendar.getInstance(); c.setTimeInMillis(dueAt);
                b.append(" ").append(UiDigits.time(c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE)));
            }
            return b.toString();
        }
    }

    private static final Pattern TIME = Pattern.compile(
            "ساعت\\s+(\\d{1,2}|[\\u06F0-\\u06F9]{1,2})(?::(\\d{1,2}))?");
    private static final Pattern REPEAT = Pattern.compile("هر\\s*(روز|هفته)");

    public static Result parse(String input, long now) {
        Result r = new Result();
        String text = UiDigits.toLatin(input == null ? "" : input.trim());
        if (text.length() == 0) { r.notes = "متن خالی است"; return r; }

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(now);
        cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0);

        String clean = text;
        Matcher tm = TIME.matcher(clean);
        if (tm.find()) {
            int hour = parseInt(tm.group(1));
            int minute = tm.group(2) == null ? 0 : parseInt(tm.group(2));
            boolean morning = clean.contains("صبح") || clean.contains("قبل از ظهر");
            boolean evening = clean.contains("عصر") || clean.contains("بعد از ظهر") || clean.contains("شب");
            if (hour >= 1 && hour <= 6 && !morning) hour += 12;
            else if (hour >= 7 && hour < 12 && evening) hour += 12;
            if (hour == 12 && morning) hour = 0;
            if (hour >= 0 && hour < 24 && minute >= 0 && minute < 60) {
                cal.set(Calendar.HOUR_OF_DAY, hour); cal.set(Calendar.MINUTE, minute);
                r.hasTime = true; r.reminderMinutes = 15;
                if (cal.getTimeInMillis() <= now)
                    r.notes = "ساعت واردشده گذشته است؛ پیش از ذخیره اصلاح کنید";
            } else r.notes = "زمان نامعتبر است";
            clean = clean.replace(tm.group(), " ");
        }

        if (clean.contains("پس فردا") || clean.contains("پسفردا")) {
            cal.add(Calendar.DAY_OF_MONTH, 2); r.hasDate = true;
            clean = clean.replace("پس فردا", " ").replace("پسفردا", " ");
        } else if (clean.contains("فردا")) {
            cal.add(Calendar.DAY_OF_MONTH, 1); r.hasDate = true;
            clean = clean.replace("فردا", " ");
        } else if (clean.contains("امروز")) {
            r.hasDate = true; clean = clean.replace("امروز", " ");
        } else {
            String[] days = {"شنبه", "یکشنبه", "دوشنبه", "سه شنبه", "چهارشنبه", "پنجشنبه", "جمعه"};
            for (String d : days) {
                if (clean.contains(d)) {
                    int target = java.util.Arrays.asList(days).indexOf(d);
                    int current = cal.get(Calendar.DAY_OF_WEEK) - Calendar.SATURDAY;
                    if (current < 0) current += 7;
                    int add = (target - current + 7) % 7;
                    if (add == 0) add = 7;
                    cal.add(Calendar.DAY_OF_MONTH, add);
                    r.hasDate = true; clean = clean.replace(d, " "); break;
                }
            }
        }

        Matcher rm = REPEAT.matcher(clean);
        if (rm.find()) {
            r.repeatRule = "weekly".equals(rm.group(1)) ? "weekly" : "daily";
            clean = clean.replace(rm.group(), " ");
        }

        if (r.hasTime && !r.hasDate) r.notes = append(r.notes, "تاریخ مشخص نشد");
        if (r.hasDate && !r.hasTime) r.notes = append(r.notes, "ساعت مشخص نشد");

        r.title = normalize(clean);
        r.dueAt = cal.getTimeInMillis();
        r.confidence = r.title.length() > 0 ? (r.hasDate ? 40 : 20) + (r.hasTime ? 30 : 0) + 30 : 0;
        if (r.title.length() == 0) r.notes = append(r.notes, "عنوانی یافت نشد");
        return r;
    }

    private static String append(String a, String b) {
        if (a == null || a.length() == 0) return b;
        return a + "؛ " + b;
    }

    private static int parseInt(String s) {
        try { return Integer.parseInt(s); } catch (Exception e) { return -1; }
    }

    private static String normalize(String raw) {
        String s = raw.replaceAll("[،,؛;:]+$", "").replaceAll("\\s+", " ").trim();
        s = s.replaceAll("^(من\\s+)?", "");
        Matcher call = Pattern.compile("(?:به\\s+(.+?)\\s+)?زنگ\\s*بزنم").matcher(s);
        if (call.find()) {
            String who = call.group(1);
            return "زنگ زدن به " + (who == null ? "" : who.trim());
        }
        if (s.matches(".*خرید\\s+کنم.*")) return "خرید";
        Matcher finish = Pattern.compile("(.+?)\\s+را\\s+تمام\\s+کنم").matcher(s);
        if (finish.find()) return "تمام کردن " + finish.group(1).trim();
        s = s.replaceAll("کنم$", "کردن")
             .replaceAll("بزنم$", "زدن")
             .replaceAll("برم$", "رفتن")
             .replaceAll("بگیرم$", "گرفتن")
             .replaceAll("بنویسم$", "نوشتن")
             .replaceAll("انجام\\s+بدهم$", "انجام دادن")
             .replaceAll("^به\\s+", "");
        return s.trim();
    }
}
