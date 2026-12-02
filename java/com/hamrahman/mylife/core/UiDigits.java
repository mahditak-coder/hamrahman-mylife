package com.hamrahman.mylife.core;

import java.util.HashMap;
import java.util.Map;

/** تبدیل ارقام فارسی/عربی و زمان —Without وابستگی به اندروید. */
public final class UiDigits {
    private UiDigits() {}
    private static final Map<String, Integer> WORDS = new HashMap<String, Integer>();
    static {
        String[] names = {"صفر", "یک", "دو", "سه", "چهار", "پنج", "شش", "هفت", "هشت", "نه", "ده", "یازده", "دوازده"};
        for (int i = 0; i < names.length; i++) WORDS.put(names[i], i);
    }

    public static String toLatin(String s) {
        if (s == null) return "";
        StringBuilder b = new StringBuilder();
        for (char c : s.toCharArray()) {
            if (c >= '\u06F0' && c <= '\u06F9') b.append((char) ('0' + c - '\u06F0'));
            else if (c >= '\u0660' && c <= '\u0669') b.append((char) ('0' + c - '\u0660'));
            else b.append(c);
        }
        String out = b.toString();
        for (Map.Entry<String, Integer> e : WORDS.entrySet())
            out = out.replaceAll("(?<![\\p{L}])" + e.getKey() + "(?![\\p{L}])", String.valueOf(e.getValue()));
        return out;
    }

    public static String time(int hour, int minute) {
        return PersianDate.digits(String.format("%02d:%02d", hour, minute));
    }
}
