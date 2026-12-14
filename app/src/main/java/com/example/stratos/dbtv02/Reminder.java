package com.example.stratos.dbtv02;

import android.Manifest;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.Calendar;
import java.util.List;

public class Reminder extends AppCompatActivity implements ReminderListAdapter.customSwitchListener {
    private static final int NOTIFICATION_PERMISSION_REQUEST = 42;

    private DatabaseHelper database;
    private String[] times = new String[0];
    private String[] states = new String[0];
    private long[] ids = new long[0];
    private int pendingPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        setContentView(R.layout.activity_reminder);
        database = new DatabaseHelper(this);

        Button addButton = findViewById(R.id.displayBtn);
        addButton.setOnClickListener(v -> {
            Animation animation = new AlphaAnimation(1, 0);
            animation.setDuration(300);
            animation.setInterpolator(new LinearInterpolator());
            addButton.startAnimation(animation);
            showTimePicker();
        });

        List<ReminderRecord> reminders = database.getReminders();
        if (reminders.isEmpty()) {
            Toast.makeText(this, "Add a new alert notification", Toast.LENGTH_SHORT).show();
            return;
        }

        times = new String[reminders.size()];
        states = new String[reminders.size()];
        ids = new long[reminders.size()];
        for (int i = 0; i < reminders.size(); i++) {
            ReminderRecord reminder = reminders.get(i);
            times[i] = reminder.time;
            states[i] = reminder.enabled ? "1" : "0";
            ids[i] = reminder.id;
        }

        ListView list = findViewById(R.id.list1);
        ReminderListAdapter adapter = new ReminderListAdapter(this, times, states);
        adapter.setCustomSwitchListener(this);
        list.setAdapter(adapter);
        list.setOnItemClickListener((adapterView, view, position, id) -> confirmDelete(position));
    }

    private void showTimePicker() {
        Calendar current = Calendar.getInstance();
        new android.app.TimePickerDialog(this, (TimePicker timePicker, int hour, int minute) -> {
            String formatted = String.format(java.util.Locale.US, "%02d:%02d", hour, minute);
            if (!database.insertReminder(formatted)) {
                Toast.makeText(this, R.string.save_failed, Toast.LENGTH_SHORT).show();
                return;
            }
            reload();
        }, current.get(Calendar.HOUR_OF_DAY), current.get(Calendar.MINUTE), true).show();
    }

    private void confirmDelete(int position) {
        AlertDialog alertDialog = new AlertDialog.Builder(this).create();
        alertDialog.setTitle("Delete?");
        alertDialog.setButton(AlertDialog.BUTTON_NEUTRAL, "Yes", (dialog, which) -> {
            ReminderScheduler.cancel(this, (int) ids[position]);
            database.deleteReminder(ids[position]);
            reload();
            dialog.dismiss();
        });
        alertDialog.show();
    }

    @Override
    public void onSwitchClickListener(int position, boolean enabled) {
        if (enabled && !hasNotificationPermission()) {
            pendingPosition = position;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, NOTIFICATION_PERMISSION_REQUEST);
            }
            return;
        }
        applySwitch(position, enabled);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != NOTIFICATION_PERMISSION_REQUEST) {
            return;
        }
        int position = pendingPosition;
        pendingPosition = -1;
        boolean granted = grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED;
        if (granted && position >= 0) {
            applySwitch(position, true);
        } else {
            Toast.makeText(this, R.string.notifications_permission_required, Toast.LENGTH_SHORT).show();
            reload();
        }
    }

    private void applySwitch(int position, boolean enabled) {
        int[] time = ReminderSchedule.parseTime(times[position]);
        if (time == null) {
            Toast.makeText(this, R.string.save_failed, Toast.LENGTH_SHORT).show();
            return;
        }
        if (enabled) {
            ReminderScheduler.schedule(this, time[0], time[1], (int) ids[position]);
        } else {
            ReminderScheduler.cancel(this, (int) ids[position]);
        }
        if (!database.updateReminderEnabled(enabled, ids[position])) {
            Toast.makeText(this, R.string.save_failed, Toast.LENGTH_SHORT).show();
            return;
        }
        reload();
    }

    private boolean hasNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return true;
        }
        return ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
    }

    private void reload() {
        Intent intent = getIntent();
        finish();
        startActivity(intent);
    }
}
