package com.example.stratos.dbtv02;

public final class DoctorRecord {
    public final long id;
    public final String name;
    public final String surname;
    public final String address;
    public final String email;
    public final String phone;

    public DoctorRecord(long id, String name, String surname, String address, String email, String phone) {
        this.id = id;
        this.name = name;
        this.surname = surname;
        this.address = address;
        this.email = email;
        this.phone = phone;
    }
}
