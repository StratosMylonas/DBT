package com.example.stratos.dbtv02;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Toast;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Created by Stratos on 11/18/2016.
 */

public class Tab3Book extends Fragment {

    EditText date1,date2;
    DatabaseHelper myDb;
    Calendar myCalendar;
    Calendar myCalendar2;
    Button  display;
    DatePickerDialog.OnDateSetListener datepicker1;
    DatePickerDialog.OnDateSetListener datepicker2;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.tab3_book, container, false);
        myDb = new DatabaseHelper(getContext());
        date1 = (EditText)rootView.findViewById(R.id.date1);
        date2 = (EditText)rootView.findViewById(R.id.date2);
        display=(Button)rootView.findViewById(R.id.displayBtn) ;

        List<MeasurementRecord> rows = myDb.getMeasurements();
        if (rows.isEmpty()) {
            Toast.makeText(getContext(), "No Measurements", Toast.LENGTH_SHORT).show();
            return rootView;
        }

        Date firstStored = MeasurementDates.parseStorage(rows.get(0).storedDateTime);
        if (firstStored == null) {
            Toast.makeText(getContext(), "No Measurements", Toast.LENGTH_SHORT).show();
            return rootView;
        }
        myCalendar = Calendar.getInstance();
        myCalendar.setTime(firstStored);
        myCalendar2 = Calendar.getInstance();
        date1.setText(MeasurementDates.formatUi(firstStored));

        display.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final Animation animation = new AlphaAnimation(1, 0); // Change alpha from fully visible to invisible
                animation.setDuration(300); // duration - half a second
                animation.setInterpolator(new LinearInterpolator()); // do not alter animation rate

                display.startAnimation(animation);

                if(date1.getText().toString().equals("Select Date")){
                    Toast.makeText(getContext(),"You must select a proper Date",Toast.LENGTH_SHORT).show();
                    return ;
                }
                if(date2.getText().toString().equals("Select Date")){
                    Toast.makeText(getContext(),"You must select a proper Date",Toast.LENGTH_SHORT).show();
                    return;
                }

                if (MeasurementDates.isAfterDay(myCalendar.getTime(), myCalendar2.getTime())) {
                    Toast.makeText(getContext(),"Second Date must be after the first one",Toast.LENGTH_SHORT).show();
                    return;
                }

                Intent intent = new Intent(getContext(),TheBook.class);
                intent.putExtra("date1", date1.getText().toString());
                intent.putExtra("date2", date2.getText().toString());
                startActivity(intent);
            }
        });

      datepicker1 = new DatePickerDialog.OnDateSetListener() {

            @Override
            public void onDateSet(DatePicker view, int year, int monthOfYear,
                                  int dayOfMonth) {
                // TODO Auto-generated method stub
                myCalendar.set(Calendar.YEAR, year);
                myCalendar.set(Calendar.MONTH, monthOfYear);
                myCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                updateLabel();
//                if (time1>time2){
//                    updateLabel();
//                }
//                  else{
//                    Toast.makeText(getContext(),"No entries on that Date",Toast.LENGTH_SHORT).show();
//
//                }
            }

        };

        datepicker2 = new DatePickerDialog.OnDateSetListener() {

            @Override
            public void onDateSet(DatePicker view, int year, int monthOfYear,
                                  int dayOfMonth) {
                // TODO Auto-generated method stub
                myCalendar2.set(Calendar.YEAR, year);
                myCalendar2.set(Calendar.MONTH, monthOfYear);
                myCalendar2.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                updateLabel2();

            }

        };


        date1.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                new DatePickerDialog(getContext(), datepicker1, myCalendar
                        .get(Calendar.YEAR), myCalendar.get(Calendar.MONTH),
                        myCalendar.get(Calendar.DAY_OF_MONTH)).show();

            }
        });

        date2.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                new DatePickerDialog(getContext(), datepicker2, myCalendar2
                        .get(Calendar.YEAR), myCalendar2.get(Calendar.MONTH),
                        myCalendar2.get(Calendar.DAY_OF_MONTH)).show();

            }
        });

        return rootView;
    }


    private void updateLabel() {
        date1.setText(MeasurementDates.formatUi(myCalendar.getTime()));
    }

    private void updateLabel2() {
        date2.setText(MeasurementDates.formatUi(myCalendar2.getTime()));
    }

}