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
 * Created by Stratos on 11/21/2016.
 */

public class Tab1ProfileUpdate extends AppCompatActivity {

    DatabaseHelper myDb;
    EditText name;
    EditText surname;
    EditText address;
    EditText hometown;
    EditText tk;
    EditText email;
    EditText phone;
    EditText cell;
    Button save;
    long profileId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tab1_profile_update);
        myDb = new DatabaseHelper(this);

        Toast.makeText(Tab1ProfileUpdate.this, "Insert your personal Data", Toast.LENGTH_SHORT).show();

        name = (EditText) findViewById(R.id.editName);
        surname = (EditText) findViewById(R.id.editSurname);
        address = (EditText) findViewById(R.id.editAddress);
        hometown = (EditText) findViewById(R.id.editCity);
        tk = (EditText) findViewById(R.id.editPostal);
        email = (EditText) findViewById(R.id.editMail);
        phone = (EditText) findViewById(R.id.editPhone);
        cell = (EditText) findViewById(R.id.editMobile);
        save = (Button) findViewById(R.id.displayBtn);

        List<PatientRecord> patients = myDb.getPatients();
        if(!patients.isEmpty()) {
            PatientRecord patient = patients.get(0);
            profileId = patient.id;
            name.setText(patient.name);
            surname.setText(patient.surname);
            address.setText(patient.address);
            hometown.setText(patient.hometown);
            tk.setText(patient.postalCode);
            email.setText(patient.email);
            phone.setText(patient.phone);
            cell.setText(patient.mobile);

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
                                hometown.getText().toString(),
                                tk.getText().toString(),
                                email.getText().toString(),
                                phone.getText().toString(),
                                cell.getText().toString())){

                                    boolean saved = myDb.updatePatient(
                                            capitalize(name.getText().toString()),
                                            capitalize(surname.getText().toString()),
                                            capitalize(address.getText().toString()),
                                            capitalize(hometown.getText().toString()),
                                            tk.getText().toString(),
                                            email.getText().toString(),
                                            phone.getText().toString(),
                                            cell.getText().toString(),
                                            profileId);
                                    if (!saved) {
                                        Toast.makeText(Tab1ProfileUpdate.this, R.string.save_failed, Toast.LENGTH_SHORT).show();
                                        return;
                                    }

                                    Intent intent = new Intent(Tab1ProfileUpdate.this, MedBook.class);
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
                                    hometown.getText().toString(),
                                    tk.getText().toString(),
                                    email.getText().toString(),
                                    phone.getText().toString(),
                                    cell.getText().toString())){

                                boolean saved = myDb.insertPatient(
                                        capitalize(name.getText().toString()),
                                        capitalize(surname.getText().toString()),
                                        capitalize(address.getText().toString()),
                                        capitalize(hometown.getText().toString()),
                                        tk.getText().toString(),
                                        email.getText().toString(),
                                        phone.getText().toString(),
                                        cell.getText().toString());
                                if (!saved) {
                                    Toast.makeText(Tab1ProfileUpdate.this, R.string.save_failed, Toast.LENGTH_SHORT).show();
                                    return;
                                }

                                Intent intent = new Intent(Tab1ProfileUpdate.this, MedBook.class);
                                startActivity(intent);
                            }
                        }

                    });

        }
    }

    private static String capitalize(String value) {
        return value.substring(0, 1).toUpperCase() + value.substring(1);
    }

    public boolean checkEntries(String name, String surname, String address, String hometown, String tk, String email, String phone, String cell){
        switch (ProfileValidator.validatePatient(name, surname, address, hometown, tk, email, phone, cell)) {
            case REQUIRED:
                Toast.makeText(Tab1ProfileUpdate.this,"All fields should be filled",Toast.LENGTH_SHORT).show();
                return false;
            case NAME:
                Toast.makeText(Tab1ProfileUpdate.this,"Name and surname have to contain only characters",Toast.LENGTH_SHORT).show();
                return false;
            case POSTAL:
                Toast.makeText(Tab1ProfileUpdate.this,"Postal Code should contain 5 digits",Toast.LENGTH_SHORT).show();
                return false;
            case PHONE:
                Toast.makeText(Tab1ProfileUpdate.this, "Phone number should contain 10 digits", Toast.LENGTH_SHORT).show();
                return false;
            case MOBILE:
                Toast.makeText(Tab1ProfileUpdate.this, "Cell phone number should contain 10 digits", Toast.LENGTH_SHORT).show();
                return false;
            case EMAIL:
                Toast.makeText(Tab1ProfileUpdate.this,"Invalid E-mail",Toast.LENGTH_SHORT).show();
                return false;
            case OK:
                return true;
            default:
                return false;
        }
    }

    @Override
    public void onBackPressed() {
        Intent intent = new Intent(Tab1ProfileUpdate.this, MainActivity.class);
        startActivity(intent);
        super.onBackPressed();
    }
}
