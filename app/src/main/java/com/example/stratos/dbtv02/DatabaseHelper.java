package com.example.stratos.dbtv02;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String TAG = "DBT";

    public static final String DATABASE_NAME = "Measurements.db";
    public static final String TABLE_NAME = "Data";
    public static final String TABLE_NAME2 = "Notifications";
    public static final String TABLE_NAME3 = "Patient";
    public static final String TABLE_NAME4 = "Doctors";

    public static final String COL_1 = "ID";
    public static final String COL_2 = "DATEOFMEASURE";
    public static final String COL_3 = "VALUE";
    public static final String COL_4 = "TYPE";
    public static final String COL_5 = "DAY";

    public static final String COL_2_1 = "TIME";
    public static final String COL_2_2 = "ON_OFF";

    public static final String COL_3_1 = "NAME";
    public static final String COL_3_2 = "SURNAME";
    public static final String COL_3_3 = "ADDRESS";
    public static final String COL_3_4 = "HOMETOWN";
    public static final String COL_3_5 = "TK";
    public static final String COL_3_6 = "EMAIL";
    public static final String COL_3_7 = "PHONE";
    public static final String COL_3_8 = "CELLPHONE";

    public static final String COL_4_1 = "NAME";
    public static final String COL_4_2 = "SURNAME";
    public static final String COL_4_3 = "ADDRESS";
    public static final String COL_4_4 = "EMAIL";
    public static final String COL_4_5 = "PHONE";

    private static final int DATABASE_VERSION = 14;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (ID INTEGER PRIMARY KEY AUTOINCREMENT,DATEOFMEASURE DATETIME,VALUE INT, TYPE TEXT, DAY TEXT)");
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_NAME2 + " (ID INTEGER PRIMARY KEY AUTOINCREMENT,TIME TEXT,ON_OFF INT)");
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_NAME3 + " (ID INTEGER PRIMARY KEY AUTOINCREMENT,NAME TEXT, SURNAME TEXT, ADDRESS TEXT, HOMETOWN TEXT, TK TEXT, EMAIL TEXT, PHONE TEXT, CELLPHONE TEXT)");
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_NAME4 + " (ID INTEGER PRIMARY KEY AUTOINCREMENT,NAME TEXT, SURNAME TEXT,ADDRESS TEXT, EMAIL TEXT, PHONE TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.w(TAG, "Database version changed from " + oldVersion + " to " + newVersion + ". Existing rows were kept.");
        onCreate(db);
    }

    public boolean insertMeasurement(int value, String type) {
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_2, MeasurementDates.formatStorage(new Date()));
        contentValues.put(COL_3, value);
        contentValues.put(COL_4, type);
        contentValues.put(COL_5, Calendar.getInstance().get(Calendar.DAY_OF_WEEK));
        return insert(TABLE_NAME, contentValues, "measurement");
    }

    public boolean insertPatient(String name, String surname, String address, String hometown,
                                 String postalCode, String email, String phone, String mobile) {
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_3_1, name);
        contentValues.put(COL_3_2, surname);
        contentValues.put(COL_3_3, address);
        contentValues.put(COL_3_4, hometown);
        contentValues.put(COL_3_5, postalCode);
        contentValues.put(COL_3_6, email);
        contentValues.put(COL_3_7, phone);
        contentValues.put(COL_3_8, mobile);
        return insert(TABLE_NAME3, contentValues, "patient");
    }

    public boolean insertReminder(String time) {
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_2_1, time);
        contentValues.put(COL_2_2, 0);
        return insert(TABLE_NAME2, contentValues, "reminder");
    }

    public boolean insertDoctor(String name, String surname, String address, String email, String phone) {
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_4_1, name);
        contentValues.put(COL_4_2, surname);
        contentValues.put(COL_4_3, address);
        contentValues.put(COL_4_4, email);
        contentValues.put(COL_4_5, phone);
        return insert(TABLE_NAME4, contentValues, "doctor");
    }

    public List<DoctorRecord> getDoctors() {
        List<DoctorRecord> rows = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().rawQuery("SELECT * FROM " + TABLE_NAME4 + " ORDER BY ID ASC", null)) {
            while (cursor.moveToNext()) {
                rows.add(new DoctorRecord(
                        cursor.getLong(cursor.getColumnIndexOrThrow(COL_1)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_4_1)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_4_2)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_4_3)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_4_4)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_4_5))));
            }
        } catch (SQLException ex) {
            Log.e(TAG, "Unable to read doctors", ex);
        }
        return rows;
    }

    public boolean updateDoctor(String name, String surname, String address, String email, String phone, long id) {
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_4_1, name);
        contentValues.put(COL_4_2, surname);
        contentValues.put(COL_4_3, address);
        contentValues.put(COL_4_4, email);
        contentValues.put(COL_4_5, phone);
        return update(TABLE_NAME4, contentValues, id, "doctor");
    }

    public List<PatientRecord> getPatients() {
        List<PatientRecord> rows = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().rawQuery("SELECT * FROM " + TABLE_NAME3 + " ORDER BY ID ASC", null)) {
            while (cursor.moveToNext()) {
                rows.add(new PatientRecord(
                        cursor.getLong(cursor.getColumnIndexOrThrow(COL_1)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_3_1)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_3_2)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_3_3)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_3_4)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_3_5)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_3_6)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_3_7)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_3_8))));
            }
        } catch (SQLException ex) {
            Log.e(TAG, "Unable to read patients", ex);
        }
        return rows;
    }

    public boolean updatePatient(String name, String surname, String address, String hometown,
                                 String postalCode, String email, String phone, String mobile, long id) {
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_3_1, name);
        contentValues.put(COL_3_2, surname);
        contentValues.put(COL_3_3, address);
        contentValues.put(COL_3_4, hometown);
        contentValues.put(COL_3_5, postalCode);
        contentValues.put(COL_3_6, email);
        contentValues.put(COL_3_7, phone);
        contentValues.put(COL_3_8, mobile);
        return update(TABLE_NAME3, contentValues, id, "patient");
    }

    public boolean updateReminderEnabled(boolean enabled, long id) {
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_2_2, enabled ? 1 : 0);
        return update(TABLE_NAME2, contentValues, id, "reminder");
    }

    public List<MeasurementRecord> getMeasurements() {
        return queryMeasurements("SELECT * FROM " + TABLE_NAME + " ORDER BY " + COL_1 + " ASC");
    }

    public List<MeasurementRecord> getMeasurementsNewestFirst() {
        return queryMeasurements("SELECT * FROM " + TABLE_NAME + " ORDER BY " + COL_1 + " DESC");
    }

    public List<MeasurementRecord> getLast24Hours() {
        return queryMeasurements("SELECT * FROM " + TABLE_NAME
                + " WHERE " + COL_2 + " >= DATE('now', '-1 days') ORDER BY " + COL_2 + " ASC");
    }

    public List<ReminderRecord> getReminders() {
        List<ReminderRecord> rows = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().rawQuery("SELECT * FROM " + TABLE_NAME2 + " ORDER BY ID ASC", null)) {
            while (cursor.moveToNext()) {
                rows.add(new ReminderRecord(
                        cursor.getLong(cursor.getColumnIndexOrThrow(COL_1)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_2_1)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_2_2)) != 0));
            }
        } catch (SQLException ex) {
            Log.e(TAG, "Unable to read reminders", ex);
        }
        return rows;
    }

    public void deleteMeasurement(long id) {
        delete(TABLE_NAME, id, "measurement");
    }

    public void deleteReminder(long id) {
        delete(TABLE_NAME2, id, "reminder");
    }

    private List<MeasurementRecord> queryMeasurements(String sql) {
        List<MeasurementRecord> rows = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().rawQuery(sql, null)) {
            while (cursor.moveToNext()) {
                rows.add(new MeasurementRecord(
                        cursor.getLong(cursor.getColumnIndexOrThrow(COL_1)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_2)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_3)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_4)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_5))));
            }
        } catch (SQLException ex) {
            Log.e(TAG, "Unable to read measurements", ex);
        }
        return rows;
    }

    private boolean insert(String table, ContentValues values, String label) {
        try {
            long result = getWritableDatabase().insert(table, null, values);
            if (result == -1) {
                Log.e(TAG, "Unable to insert " + label);
                return false;
            }
            return true;
        } catch (SQLException ex) {
            Log.e(TAG, "Unable to insert " + label, ex);
            return false;
        }
    }

    private boolean update(String table, ContentValues values, long id, String label) {
        try {
            int updated = getWritableDatabase().update(table, values, "ID = ?", new String[]{Long.toString(id)});
            if (updated == 0) {
                Log.e(TAG, "No " + label + " row matched the requested id");
                return false;
            }
            return true;
        } catch (SQLException ex) {
            Log.e(TAG, "Unable to update " + label, ex);
            return false;
        }
    }

    private void delete(String table, long id, String label) {
        try {
            getWritableDatabase().delete(table, "ID = ?", new String[]{Long.toString(id)});
        } catch (SQLException ex) {
            Log.e(TAG, "Unable to delete " + label, ex);
        }
    }
}
