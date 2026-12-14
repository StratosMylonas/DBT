package com.example.stratos.dbtv02;

import android.app.AlertDialog;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.widget.CalendarView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class MCalendarActivity extends AppCompatActivity {
    private DatabaseHelper database;
    private TextView date;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        setContentView(R.layout.activity_mcalendar);
        database = new DatabaseHelper(this);
        CalendarView calendarView = findViewById(R.id.calendarView3);
        date = findViewById(R.id.textView2);

        Calendar today = Calendar.getInstance();
        date.setText(convertWeekDate(today.get(Calendar.DAY_OF_WEEK), today.get(Calendar.DAY_OF_MONTH)));

        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            Calendar selected = Calendar.getInstance();
            selected.set(year, month, dayOfMonth);
            date.setText(convertWeekDate(selected.get(Calendar.DAY_OF_WEEK), dayOfMonth));
            viewDayData(dayOfMonth, month, year);
        });
    }

    public String convertWeekDate(int dayOfWeek, int dayOfMonth) {
        if (dayOfWeek == Calendar.SUNDAY) {
            return "SUN " + dayOfMonth;
        } else if (dayOfWeek == Calendar.MONDAY) {
            return "MON " + dayOfMonth;
        } else if (dayOfWeek == Calendar.TUESDAY) {
            return "TUE " + dayOfMonth;
        } else if (dayOfWeek == Calendar.WEDNESDAY) {
            return "WED " + dayOfMonth;
        } else if (dayOfWeek == Calendar.THURSDAY) {
            return "THU " + dayOfMonth;
        } else if (dayOfWeek == Calendar.FRIDAY) {
            return "FRI " + dayOfMonth;
        } else {
            return "SAT " + dayOfMonth;
        }
    }

    public void viewDayData(int day, int month, int year) {
        List<MeasurementRecord> rows = database.getMeasurements();
        if (rows.isEmpty()) {
            Toast.makeText(this, "No Measurements", Toast.LENGTH_SHORT).show();
            return;
        }

        ArrayList<String> list = new ArrayList<>();
        for (MeasurementRecord row : rows) {
            Date stored = MeasurementDates.parseStorage(row.storedDateTime);
            if (stored == null || !MeasurementDates.isSameDay(stored, year, month, day)) {
                continue;
            }
            String clock = row.storedDateTime.length() >= 16 ? row.storedDateTime.substring(11, 16) : row.storedDateTime;
            list.add(clock + "\n" + row.value + " mg/dl\n");
        }
        showMessage("Measurements", list);
    }

    public void showMessage(String title, ArrayList<String> list) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setCancelable(true);
        builder.setTitle(title);
        builder.setItems(list.toArray(new String[0]), (dialogInterface, i) -> {
        });
        builder.show();
    }
}
