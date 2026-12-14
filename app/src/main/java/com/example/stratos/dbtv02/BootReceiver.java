package com.example.stratos.dbtv02;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

public class BootReceiver extends BroadcastReceiver {
    private static final String TAG = "DBT";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || !Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            return;
        }
        DatabaseHelper database = new DatabaseHelper(context);
        for (ReminderRecord reminder : database.getReminders()) {
            if (!reminder.enabled) {
                continue;
            }
            int[] time = ReminderSchedule.parseTime(reminder.time);
            if (time == null) {
                Log.e(TAG, "Skipping a reminder with an unreadable time");
                continue;
            }
            ReminderScheduler.schedule(context, time[0], time[1], (int) reminder.id);
        }
    }
}
