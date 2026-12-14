package com.example.stratos.dbtv02;

import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class Measurement_List extends AppCompatActivity {

    private DatabaseHelper database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        setContentView(R.layout.activity_measurment__list);
        database = new DatabaseHelper(this);

        List<MeasurementRecord> rows = database.getMeasurementsNewestFirst();
        if (rows.isEmpty()) {
            Toast.makeText(this, "No Measurements", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] ids = new String[rows.size()];
        String[] dates = new String[rows.size()];
        String[] values = new String[rows.size()];
        String[] types = new String[rows.size()];
        for (int i = 0; i < rows.size(); i++) {
            MeasurementRecord row = rows.get(i);
            ids[i] = Long.toString(row.id);
            dates[i] = row.storedDateTime;
            values[i] = row.value + " mg/dl";
            types[i] = row.type;
        }

        ListView list = findViewById(R.id.list1);
        list.setAdapter(new CustomListAdapter(this, values, dates, types));
        list.setOnItemClickListener((adapterView, view, position, id) -> {
            AlertDialog alertDialog = new AlertDialog.Builder(this).create();
            alertDialog.setTitle("Delete?");
            alertDialog.setButton(AlertDialog.BUTTON_NEUTRAL, "Yes", (dialog, which) -> {
                database.deleteMeasurement(Long.parseLong(ids[position]));
                finish();
                startActivity(getIntent());
                dialog.dismiss();
            });
            alertDialog.show();
        });
    }
}
