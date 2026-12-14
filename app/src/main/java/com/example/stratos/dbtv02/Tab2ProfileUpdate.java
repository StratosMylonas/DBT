package com.example.stratos.dbtv02;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import java.util.List;

/**
 * Created by Stratos on 11/22/2016.
 */

public class Tab2ProfileUpdate extends AppCompatActivity {

    DatabaseHelper myDb;
    EditText name;
    EditText surname;
    EditText address;
    EditText email;
    EditText phone;
    Button save;
    int id;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tab2_doctor_update);
        myDb = new DatabaseHelper(this);
        name = (EditText) findViewById(R.id.editName);
        surname = (EditText) findViewById(R.id.editSurname);
        address = (EditText) findViewById(R.id.editAddress);
        email = (EditText) findViewById(R.id.editMail);
        phone = (EditText) findViewById(R.id.editPhone);
        save = (Button) findViewById(R.id.displayBtn);

        Toast.makeText(Tab2ProfileUpdate.this, "Insert your doctors Data", Toast.LENGTH_SHORT).show();

        List<DoctorRecord> doctors = myDb.getDoctors();
        if(!doctors.isEmpty()) {
            DoctorRecord doctor = doctors.get(0);
            id = (int) doctor.id;
            name.setText(doctor.name);
            surname.setText(doctor.surname);
            address.setText(doctor.address);
            email.setText(doctor.email);
            phone.setText(doctor.phone);


            save.setOnClickListener(
                    new View.OnClickListener() {
                        public void onClick(View view) {
                            final Animation animation = new AlphaAnimation(1, 0); // Change alpha from fully visible to invisible
                            animation.setDuration(300); // duration - half a second
                            animation.setInterpolator(new LinearInterpolator()); // do not alter animation rate

                            save.startAnimation(animation);
                            if (checkEntries(name.getText().toString(),
                                    surname.getText().toString(),
                                    address.getText().toString(),
                                    email.getText().toString(),
                                    phone.getText().toString())){

                                boolean saved = myDb.updateDoctor(
                                        capitalize(name.getText().toString()),
                                        capitalize(surname.getText().toString()),
                                        capitalize(address.getText().toString()),
                                        email.getText().toString(),
                                        phone.getText().toString(), id);
                                if (!saved) {
                                    Toast.makeText(Tab2ProfileUpdate.this, R.string.save_failed, Toast.LENGTH_SHORT).show();
                                    return;
                                }

                                Intent intent = new Intent(Tab2ProfileUpdate.this, MedBook.class);
                                startActivity(intent);
                            }
                        }

                    });
        }
        else{

            save.setOnClickListener(
                    new View.OnClickListener() {
                        public void onClick(View view) {
                            final Animation animation = new AlphaAnimation(1, 0); // Change alpha from fully visible to invisible
                            animation.setDuration(300); // duration - half a second
                            animation.setInterpolator(new LinearInterpolator()); // do not alter animation rate

                            save.startAnimation(animation);
                            if (checkEntries(name.getText().toString(),
                                    surname.getText().toString(),
                                    address.getText().toString(),
                                    email.getText().toString(),
                                    phone.getText().toString())){

                                boolean saved = myDb.insertDoctor(
                                        capitalize(name.getText().toString()),
                                        capitalize(surname.getText().toString()),
                                        capitalize(address.getText().toString()),
                                        email.getText().toString(),
                                        phone.getText().toString());
                                if (!saved) {
                                    Toast.makeText(Tab2ProfileUpdate.this, R.string.save_failed, Toast.LENGTH_SHORT).show();
                                    return;
                                }

                                Intent intent = new Intent(Tab2ProfileUpdate.this, MedBook.class);
                                startActivity(intent);
                            }
                        }

                    });

        }
    }

    private static String capitalize(String value) {
        return value.substring(0, 1).toUpperCase() + value.substring(1);
    }

    public boolean checkEntries(String name, String surname, String address, String email, String phone){
        switch (ProfileValidator.validateDoctor(name, surname, address, email, phone)) {
            case REQUIRED:
                Toast.makeText(Tab2ProfileUpdate.this,"All fields should be filled",Toast.LENGTH_SHORT).show();
                return false;
            case NAME:
                Toast.makeText(Tab2ProfileUpdate.this,"Name and surname have to contain only characters",Toast.LENGTH_SHORT).show();
                return false;
            case PHONE:
                Toast.makeText(Tab2ProfileUpdate.this, "Phone number should contain 10 digits", Toast.LENGTH_SHORT).show();
                return false;
            case EMAIL:
                Toast.makeText(Tab2ProfileUpdate.this,"Invalid E-mail",Toast.LENGTH_SHORT).show();
                return false;
            case OK:
                return true;
            default:
                return false;
        }
    }



}



