package com.example.stratos.dbtv02;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

public final class ReminderScheduler {
    private static final String TAG = "DBT";

    public static final String EXTRA_HOUR = "hour";
    public static final String EXTRA_MINUTE = "minute";
    public static final String EXTRA_ID = "reminder_id";

    private ReminderScheduler() {
    }

    public static void schedule(Context context, int hour, int minute, int id) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            Log.e(TAG, "Alarm service is unavailable");
            return;
        }
        long triggerAt = ReminderSchedule.nextTriggerMillis(hour, minute, System.currentTimeMillis());
        PendingIntent pendingIntent = pendingIntent(context, hour, minute, id);
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent);
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent);
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent);
            }
        } catch (SecurityException ex) {
            Log.e(TAG, "Exact alarm was not allowed. Scheduling a normal alarm.", ex);
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent);
        }
    }

    public static void scheduleFromFiredAlarm(Context context, Intent fired) {
        if (fired == null || !fired.hasExtra(EXTRA_HOUR) || !fired.hasExtra(EXTRA_MINUTE)) {
            return;
        }
        schedule(context, fired.getIntExtra(EXTRA_HOUR, 0), fired.getIntExtra(EXTRA_MINUTE, 0), fired.getIntExtra(EXTRA_ID, 0));
    }

    public static void cancel(Context context, int id) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return;
        }
        PendingIntent pendingIntent = pendingIntent(context, 0, 0, id);
        alarmManager.cancel(pendingIntent);
        pendingIntent.cancel();
    }

    private static PendingIntent pendingIntent(Context context, int hour, int minute, int id) {
        Intent intent = new Intent(context, AlarmReceiver.class);
        intent.setAction("android.media.action.DISPLAY_NOTIFICATION");
        intent.addCategory(Intent.CATEGORY_DEFAULT);
        intent.putExtra(EXTRA_HOUR, hour);
        intent.putExtra(EXTRA_MINUTE, minute);
        intent.putExtra(EXTRA_ID, id);
        return PendingIntent.getBroadcast(context, id, intent, pendingFlags());
    }

    private static int pendingFlags() {
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        return flags;
    }
}
