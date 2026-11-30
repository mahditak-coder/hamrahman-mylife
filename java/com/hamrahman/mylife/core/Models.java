package com.hamrahman.mylife.core;

import java.util.ArrayList;
import java.util.List;

public final class Models {
    private Models() {}

    public static class Task {
        public long id = -1;
        public String title = "";
        public String notes = "";
        public long projectId = 0;
        public int priority = 1;       // 0 کم، 1 متوسط، 2 مهم، 3 فوری
        public long dueAt = 0;         // 0 = بدون تاریخ
        public boolean done = false;
        public long createdAt = 0;
        public long completedAt = 0;
        public String repeatRule = "none"; // none|daily|weekly|monthly
        public int reminderMinutes = 0;    // 0 = بدون یادآوری
        public long goalId = 0;
        public String tags = "";
        public boolean archived = false;
        public String projectName = "";
    }

    public static class Habit {
        public long id = -1;
        public String name = "";
        public String description = "";
        public boolean daily = true;
        public int daysMask = 0x7F;    // bit0=شنبه … bit6=جمعه
        public int timeMinutes = -1;   // -1 = بدون زمان
        public boolean active = true;
        public boolean archived = false;
        public int color = 0;
        public long createdAt = 0;
    }

    public static class HabitLog {
        public long id = -1;
        public long habitId;
        public String date;
        public int status = 1;         // 1 انجام، 0 رد شده
        public long createdAt;
    }

    public static class Goal {
        public long id = -1;
        public String title = "";
        public String description = "";
        public String period = "daily";
        public double target = 1;
        public double current = 0;
        public String unit = "";
        public long deadline = 0;
        public boolean completed = false;
        public long createdAt = 0;
        public boolean archived = false;
    }

    public static class Step {
        public long id = -1;
        public long goalId;
        public String title = "";
        public boolean done = false;
        public int position = 0;
    }

    public static class Note {
        public long id = -1;
        public String title = "";
        public String body = "";
        public String category = "";
        public boolean pinned = false;
        public boolean locked = false;
        public boolean archived = false;
        public long createdAt = 0;
        public long updatedAt = 0;
    }

    public static class Project {
        public long id = -1;
        public String name = "";
        public int color = 0;
        public long createdAt = 0;
    }

    public static class BackupInfo {
        public long id = -1;
        public long createdAt;
        public String displayName = "";
        public int records;
        public String version = "";
        public String uri = "";
    }

    public static <T> List<T> list() { return new ArrayList<T>(); }
}
