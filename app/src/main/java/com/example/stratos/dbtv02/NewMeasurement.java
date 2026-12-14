package com.example.stratos.dbtv02;

import android.os.Bundle;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class NewMeasurement extends AppCompatActivity {
    private EditText txtNewMeasurement;
    private Spinner measurementType;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_new_measurement);

        txtNewMeasurement = findViewById(R.id.txtNewMeasurement);
        measurementType = findViewById(R.id.measurementType);
        ArrayAdapter<CharSequence> typeAdapter = ArrayAdapter.createFromResource(
                this, R.array.measurement_types, android.R.layout.simple_spinner_item);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        measurementType.setAdapter(typeAdapter);

        Button saveButton = findViewById(R.id.saveButton);
        saveButton.setOnClickListener(view -> saveMeasurement());
    }

    private void saveMeasurement() {
        String editText = txtNewMeasurement.getText().toString();
        if (editText.isEmpty()) {
            Toast.makeText(this, "Please enter a new measurement", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!MeasurementInput.isAcceptable(editText)) {
            Toast.makeText(this, "Invalid value entered", Toast.LENGTH_SHORT).show();
            return;
        }
        if (measurementType.getSelectedItemPosition() == 0) {
            Toast.makeText(this, R.string.select_measurement_type, Toast.LENGTH_SHORT).show();
            return;
        }

        String type = measurementType.getSelectedItem().toString();
        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(NewMeasurement.this, R.style.MyAlertDialogStyle);
        alertDialogBuilder.setMessage("Confirm Measurement?");
        alertDialogBuilder.setPositiveButton("Yes", (dialogInterface, i) -> {
            DatabaseHelper database = new DatabaseHelper(NewMeasurement.this);
            boolean saved = database.insertMeasurement(Integer.parseInt(editText), type);
            if (!saved) {
                Toast.makeText(this, R.string.save_failed, Toast.LENGTH_SHORT).show();
            }
        });
        alertDialogBuilder.setNegativeButton("No", (dialogInterface, i) -> dialogInterface.cancel());
        alertDialogBuilder.create().show();
    }
}
