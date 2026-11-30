package com.hamrahman.mylife.core;

import java.util.Calendar;

/** تقویم فارسی دقیق (Solar Hijri) بر اساس جدول نوروزYears ۱۳۰۰–۱۵۰۱.
 *  جدول از libro jdatetime producing Gregorian→JDN produced and embedded. */
public final class PersianDate {
    public static final String[] MONTHS = {"فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
            "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"};
    public static final String[] WEEKDAYS = {"شنبه", "یکشنبه", "دوشنبه", "سهشنبه", "چهارشنبه", "پنجشنبه", "جمعه"};
    private static final int BASE = 1300;
    private static final long[] NORUZ = {
        2422770, 2423136, 2423501, 2423866, 2424231, 2424597, 2424962, 2425327,
        2425692, 2426057, 2426423, 2426788, 2427153, 2427518, 2427884, 2428249,
        2428614, 2428979, 2429345, 2429710, 2430075, 2430440, 2430806, 2431171,
        2431536, 2431901, 2432267, 2432632, 2432997, 2433362, 2433728, 2434093,
        2434458, 2434823, 2435189, 2435554, 2435919, 2436284, 2436650, 2437015,
        2437380, 2437745, 2438110, 2438476, 2438841, 2439206, 2439571, 2439937,
        2440302, 2440667, 2441032, 2441398, 2441763, 2442128, 2442493, 2442859,
        2443224, 2443589, 2443954, 2444320, 2444685, 2445050, 2445415, 2445781,
        2446146, 2446511, 2446876, 2447242, 2447607, 2447972, 2448337, 2448703,
        2449068, 2449433, 2449798, 2450163, 2450529, 2450894, 2451259, 2451624,
        2451990, 2452355, 2452720, 2453085, 2453451, 2453816, 2454181, 2454546,
        2454912, 2455277, 2455642, 2456007, 2456373, 2456738, 2457103, 2457468,
        2457834, 2458199, 2458564, 2458929, 2459295, 2459660, 2460025, 2460390,
        2460756, 2461121, 2461486, 2461851, 2462216, 2462582, 2462947, 2463312,
        2463677, 2464043, 2464408, 2464773, 2465138, 2465504, 2465869, 2466234,
        2466599, 2466965, 2467330, 2467695, 2468060, 2468426, 2468791, 2469156,
        2469521, 2469887, 2470252, 2470617, 2470982, 2471348, 2471713, 2472078,
        2472443, 2472809, 2473174, 2473539, 2473904, 2474269, 2474635, 2475000,
        2475365, 2475730, 2476096, 2476461, 2476826, 2477191, 2477557, 2477922,
        2478287, 2478652, 2479018, 2479383, 2479748, 2480113, 2480479, 2480844,
        2481209, 2481574, 2481940, 2482305, 2482670, 2483035, 2483401, 2483766,
        2484131, 2484496, 2484862, 2485227, 2485592, 2485957, 2486322, 2486688,
        2487053, 2487418, 2487783, 2488149, 2488514, 2488879, 2489244, 2489610,
        2489975, 2490340, 2490705, 2491071, 2491436, 2491801, 2492166, 2492532,
        2492897, 2493262, 2493627, 2493993, 2494358, 2494723, 2495088, 2495454,
        2495819, 2496184
    };

    private PersianDate() {}

    public static long gregorianToJdn(int y, int m, int d) {
        int a = (14 - m) / 12;
        long yy = y + 4800L - a;
        long mm = m + 12L * a - 3;
        return d + (153 * mm + 2) / 5 + 365 * yy + yy / 4 - yy / 100 + yy / 400 - 32045;
    }

    public static int[] jdnToGregorian(long jdn) {
        long a = jdn + 32044;
        long b = (4 * a + 3) / 146097;
        long c = a - (146097 * b) / 4;
        long d = (4 * c + 3) / 1461;
        long e = c - (1461 * d) / 4;
        long m = (5 * e + 2) / 153;
        int day = (int) (e - (153 * m + 2) / 5 + 1);
        int month = (int) (m + 3 - 12 * (m / 10));
        int year = (int) (100 * b + d - 4800 + (m / 10));
        return new int[]{year, month, day};
    }

    private static int clampIndex(int year) {
        int idx = year - BASE;
        if (idx < 0) idx = 0;
        if (idx >= NORUZ.length - 1) idx = NORUZ.length - 2;
        return idx;
    }

    /** @return {year, month 1-12, day 1-31} */
    public static int[] fromGregorian(int gy, int gm, int gd) {
        long jdn = gregorianToJdn(gy, gm, gd);
        int idx = clampIndex(gy - 621);
        while (idx > 0 && NORUZ[idx] > jdn) idx--;
        while (idx < NORUZ.length - 2 && NORUZ[idx + 1] <= jdn) idx++;
        int year = BASE + idx;
        long doy = jdn - NORUZ[idx] + 1;
        int month, day;
        if (doy <= 186) {
            month = (int) ((doy - 1) / 31) + 1;
            day = (int) ((doy - 1) % 31) + 1;
        } else {
            long rest = doy - 187;
            month = (int) (rest / 30) + 7;
            day = (int) (rest % 30) + 1;
        }
        return new int[]{year, month, day};
    }

    public static int[] toGregorian(int py, int pm, int pd) {
        int idx = clampIndex(py);
        long jdn = NORUZ[idx] + offset(pm, pd);
        return jdnToGregorian(jdn);
    }

    private static long offset(int month, int day) {
        long o;
        if (month <= 7) o = (month - 1L) * 31 + (day - 1);
        else o = 186L + (month - 7L) * 30 + (day - 1);
        return o;
    }

    /** دقیقاً بر اساس جدول نوروز */
    public static boolean isLeap(int py) {
        int idx = clampIndex(py);
        return NORUZ[idx + 1] - NORUZ[idx] == 366;
    }

    public static int daysInMonth(int py, int pm) {
        if (pm <= 6) return 31;
        if (pm <= 11) return 30;
        return isLeap(py) ? 30 : 29;
    }

    public static String digits(String s) {
        char[] persian = {'۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹'};
        char[] out = s.toCharArray();
        for (int i = 0; i < out.length; i++) {
            char c = out[i];
            if (c >= '0' && c <= '9') out[i] = persian[c - '0'];
        }
        return new String(out);
    }

    public static String format(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        int[] p = fromGregorian(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
        return digits(String.valueOf(p[2])) + " " + MONTHS[p[1] - 1] + " " + digits(String.valueOf(p[0]));
    }

    public static String formatShort(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        int[] p = fromGregorian(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
        return digits(p[0] + "/" + p[1] + "/" + p[2]);
    }

    public static String weekday(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        int idx = c.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY;
        if (idx < 0) idx += 7;
        // یکشنبه=۰ در Calendar; شنبه=۰ در جدول فارسی
        int persianIdx = (idx + 1) % 7;
        return WEEKDAYS[persianIdx];
    }

    /** کلید تاریخ محلی «yyyy-MM-dd» (میلادی) برای گروهبندیها */
    public static String dateKey(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        return String.format("%04d-%02d-%02d", c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
    }

    public static long startOfToday() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }
}
