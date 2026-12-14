package com.example.stratos.dbtv02;

public final class PatientRecord {
    public final long id;
    public final String name;
    public final String surname;
    public final String address;
    public final String hometown;
    public final String postalCode;
    public final String email;
    public final String phone;
    public final String mobile;

    public PatientRecord(long id, String name, String surname, String address, String hometown,
                         String postalCode, String email, String phone, String mobile) {
        this.id = id;
        this.name = name;
        this.surname = surname;
        this.address = address;
        this.hometown = hometown;
        this.postalCode = postalCode;
        this.email = email;
        this.phone = phone;
        this.mobile = mobile;
    }
}
