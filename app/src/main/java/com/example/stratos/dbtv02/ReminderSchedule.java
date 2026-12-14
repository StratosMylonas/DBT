package com.example.stratos.dbtv02;

import java.util.Calendar;

/**
 * Chooses the next time a saved reminder should fire.
 * A time that has already passed, or that is firing now, is moved to the next day.
 */
public final class ReminderSchedule {

    static final long SAME_SLOT_WINDOW_MS = 60_000L;

    private ReminderSchedule() {
    }

    public static long nextTriggerMillis(int hour, int minute, long nowMillis) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(nowMillis);
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        if (calendar.getTimeInMillis() - nowMillis < SAME_SLOT_WINDOW_MS) {
            calendar.add(Calendar.DATE, 1);
        }
        return calendar.getTimeInMillis();
    }

    public static int[] parseTime(String time) {
        if (time == null || !time.matches("\\d{2}:\\d{2}")) {
            return null;
        }
        int hour = Integer.parseInt(time.substring(0, 2));
        int minute = Integer.parseInt(time.substring(3, 5));
        if (hour > 23 || minute > 59) {
            return null;
        }
        return new int[]{hour, minute};
    }
}
