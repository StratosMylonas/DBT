package com.example.stratos.dbtv02;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Converts between the stored measurement timestamp and the dates shown in the calendar and book.
 * Storage is always {@code yyyy-MM-dd HH:mm:ss}. Screen dates are {@code dd-MM-yyyy}.
 */
public final class MeasurementDates {

    public static final String STORAGE_PATTERN = "yyyy-MM-dd HH:mm:ss";
    public static final String UI_DATE_PATTERN = "dd-MM-yyyy";

    private static final Locale LOCALE = Locale.US;

    private MeasurementDates() {
    }

    public static String formatStorage(Date date) {
        return storageFormat().format(date);
    }

    public static Date parseStorage(String value) {
        return parse(storageFormat(), value);
    }

    public static String formatUi(Date date) {
        return uiFormat().format(date);
    }

    public static Date parseUi(String value) {
        return parse(uiFormat(), value);
    }

    public static boolean isSameDay(Date date, int year, int monthIndex, int dayOfMonth) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        return calendar.get(Calendar.YEAR) == year
                && calendar.get(Calendar.MONTH) == monthIndex
                && calendar.get(Calendar.DAY_OF_MONTH) == dayOfMonth;
    }

    public static boolean isAfterDay(Date first, Date second) {
        return dayKey(first) > dayKey(second);
    }

    public static boolean isWithinInclusive(Date value, Date start, Date end) {
        int key = dayKey(value);
        return key >= dayKey(start) && key <= dayKey(end);
    }

    private static int dayKey(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        return calendar.get(Calendar.YEAR) * 10000
                + (calendar.get(Calendar.MONTH) + 1) * 100
                + calendar.get(Calendar.DAY_OF_MONTH);
    }

    private static Date parse(SimpleDateFormat format, String value) {
        if (value == null) {
            return null;
        }
        try {
            return format.parse(value);
        } catch (ParseException ex) {
            return null;
        }
    }

    private static SimpleDateFormat storageFormat() {
        SimpleDateFormat format = new SimpleDateFormat(STORAGE_PATTERN, LOCALE);
        format.setLenient(false);
        return format;
    }

    private static SimpleDateFormat uiFormat() {
        SimpleDateFormat format = new SimpleDateFormat(UI_DATE_PATTERN, LOCALE);
        format.setLenient(false);
        return format;
    }
}
