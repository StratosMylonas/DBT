package com.example.stratos.dbtv02;

import android.os.Bundle;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class TheBook extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_the_book);

        ListView list = findViewById(R.id.list1);
        Bundle extras = getIntent().getExtras();
        String startText = extras == null ? null : extras.getString("date1");
        String endText = extras == null ? null : extras.getString("date2");
        Date start = MeasurementDates.parseUi(startText);
        Date end = MeasurementDates.parseUi(endText);
        if (start == null || end == null) {
            Toast.makeText(this, "You must select a proper Date", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        DatabaseHelper database = new DatabaseHelper(this);
        List<MeasurementRecord> rows = database.getMeasurements();
        if (rows.isEmpty()) {
            Toast.makeText(this, "No Measurements", Toast.LENGTH_SHORT).show();
            list.setAdapter(new Book_Table(this, new String[0]));
            return;
        }

        StringBuilder buffer = new StringBuilder();
        ArrayList<String> weeksText = new ArrayList<>();
        Calendar currentCalendar = Calendar.getInstance();
        Calendar previousCalendar = Calendar.getInstance();
        Date previousDate = null;
        int week = 1;

        for (MeasurementRecord row : rows) {
            Date currentDate = MeasurementDates.parseStorage(row.storedDateTime);
            if (currentDate == null || !MeasurementDates.isWithinInclusive(currentDate, start, end)) {
                continue;
            }
            currentCalendar.setTime(currentDate);
            if (previousDate != null) {
                previousCalendar.setTime(previousDate);
                if (currentCalendar.get(Calendar.WEEK_OF_YEAR) != previousCalendar.get(Calendar.WEEK_OF_YEAR)) {
                    weeksText.add(buffer.toString());
                    buffer = new StringBuilder();
                    week++;
                }
            }
            buffer.append("Week").append(week).append(' ')
                    .append(MeasurementDates.formatUi(currentDate)).append(' ')
                    .append(row.value).append(' ')
                    .append(row.type).append(' ')
                    .append(row.dayOfWeek).append('\n');
            previousDate = currentDate;
        }

        if (buffer.length() > 0) {
            weeksText.add(buffer.toString());
        }
        if (weeksText.isEmpty()) {
            Toast.makeText(this, "No Measurements", Toast.LENGTH_SHORT).show();
        }
        list.setAdapter(new Book_Table(this, weeksText.toArray(new String[0])));
    }
}
