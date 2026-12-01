package com.hamrahman.mylife.core;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** حالت روز سخت — کاهش برنامه به چند کار ضروری، بدون قضاوت و بدون تنبیه. */
public final class HardDay {
    private HardDay() {}

    public static List<Models.Task> reduce(List<Models.Task> tasks, int max) {
        List<Models.Task> open = new ArrayList<Models.Task>();
        for (Models.Task t : tasks) if (!t.done && !t.archived) open.add(t);
        open.sort(new Comparator<Models.Task>() {
            public int compare(Models.Task a, Models.Task b) {
                if (a.priority != b.priority) return b.priority - a.priority;
                long da = a.dueAt == 0 ? Long.MAX_VALUE : a.dueAt;
                long db2 = b.dueAt == 0 ? Long.MAX_VALUE : b.dueAt;
                return Long.compare(da, db2);
            }
        });
        return new ArrayList<Models.Task>(open.subList(0, Math.min(Math.max(1, max), open.size())));
    }

    public static String message() { return "امروز لازم نیست همه چیز انجام شود. یک قدم کوچک کافی است."; }
}
