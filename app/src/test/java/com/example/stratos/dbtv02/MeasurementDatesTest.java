package com.example.stratos.dbtv02;

import org.junit.Test;

import java.util.Calendar;
import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class MeasurementDatesTest {

    @Test
    public void storesTimestampsInYearMonthDayOrder() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(2022, Calendar.APRIL, 7, 14, 5, 9);
        calendar.set(Calendar.MILLISECOND, 0);

        String stored = MeasurementDates.formatStorage(calendar.getTime());

        assertEquals("2022-04-07 14:05:09", stored);
        assertEquals(calendar.getTimeInMillis(), MeasurementDates.parseStorage(stored).getTime());
    }

    @Test
    public void screenDatesStayDayMonthYear() {
        Date stored = MeasurementDates.parseStorage("2022-04-07 14:05:09");

        assertEquals("07-04-2022", MeasurementDates.formatUi(stored));
        assertTrue(MeasurementDates.isSameDay(stored, 2022, Calendar.APRIL, 7));
        assertFalse(MeasurementDates.isSameDay(stored, 2022, Calendar.APRIL, 8));
    }

    @Test
    public void doesNotReadAStoredTimestampAsAScreenDate() {
        assertNull(MeasurementDates.parseUi("2022-04-07"));
        assertNotNull(MeasurementDates.parseStorage("2022-04-07 14:05:09"));
        assertNull(MeasurementDates.parseStorage("07-04-2022"));
    }

    @Test
    public void rangeIncludesTheFirstAndLastSelectedDay() {
        Date start = MeasurementDates.parseUi("01-04-2022");
        Date end = MeasurementDates.parseUi("07-04-2022");

        assertTrue(MeasurementDates.isWithinInclusive(MeasurementDates.parseStorage("2022-04-01 00:05:00"), start, end));
        assertTrue(MeasurementDates.isWithinInclusive(MeasurementDates.parseStorage("2022-04-07 23:10:00"), start, end));
        assertFalse(MeasurementDates.isWithinInclusive(MeasurementDates.parseStorage("2022-03-31 12:00:00"), start, end));
        assertTrue(MeasurementDates.isAfterDay(end, start));
    }
}
