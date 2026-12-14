package com.example.stratos.dbtv02;

import org.junit.Test;

import java.util.Calendar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class ReminderScheduleTest {

    @Test
    public void laterTodayStaysToday() {
        Calendar now = calendarAt(8, 0);
        long trigger = ReminderSchedule.nextTriggerMillis(9, 30, now.getTimeInMillis());

        Calendar expected = calendarAt(9, 30);
        assertEquals(expected.getTimeInMillis(), trigger);
    }

    @Test
    public void aTimeThatHasPassedMovesToTomorrow() {
        Calendar now = calendarAt(10, 0);
        long trigger = ReminderSchedule.nextTriggerMillis(9, 30, now.getTimeInMillis());

        Calendar expected = calendarAt(9, 30);
        expected.add(Calendar.DATE, 1);
        assertEquals(expected.getTimeInMillis(), trigger);
    }

    @Test
    public void theCurrentMinuteMovesToTomorrow() {
        Calendar now = calendarAt(9, 30);
        long trigger = ReminderSchedule.nextTriggerMillis(9, 30, now.getTimeInMillis());

        Calendar expected = calendarAt(9, 30);
        expected.add(Calendar.DATE, 1);
        assertEquals(expected.getTimeInMillis(), trigger);
    }

    @Test
    public void parsesSavedReminderTimes() {
        int[] parsed = ReminderSchedule.parseTime("09:05");
        assertEquals(9, parsed[0]);
        assertEquals(5, parsed[1]);
        assertNull(ReminderSchedule.parseTime("9:05"));
        assertNull(ReminderSchedule.parseTime("24:00"));
    }

    private static Calendar calendarAt(int hour, int minute) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(2024, Calendar.JUNE, 15, hour, minute, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar;
    }
}
