package com.example.stratos.dbtv02;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import androidx.core.app.NotificationCompat;

public class AlarmReceiver extends BroadcastReceiver {
    private static final String TAG = "DBT";

    @Override
    public void onReceive(Context context, Intent intent) {
        Intent openMeasurement = new Intent(context, NewMeasurement.class);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        PendingIntent contentIntent = PendingIntent.getActivity(context, 0, openMeasurement, flags);

        Notification notification = new NotificationCompat.Builder(context, DbtApplication.REMINDER_CHANNEL_ID)
                .setContentTitle("DBT Notification Alert")
                .setContentText("You have to take a measurement!")
                .setTicker("New Message Alert!")
                .setSmallIcon(R.drawable.ic_stat_logo1)
                .setContentIntent(contentIntent)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setDefaults(Notification.DEFAULT_SOUND | Notification.DEFAULT_VIBRATE)
                .build();

        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager != null) {
            notificationManager.notify(0, notification);
        } else {
            Log.e(TAG, "Notification service is unavailable");
        }
        ReminderScheduler.scheduleFromFiredAlarm(context, intent);
    }
}
