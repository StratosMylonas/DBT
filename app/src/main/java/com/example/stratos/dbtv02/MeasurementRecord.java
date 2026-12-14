package com.example.stratos.dbtv02;

public final class MeasurementRecord {
    public final long id;
    public final String storedDateTime;
    public final int value;
    public final String type;
    public final int dayOfWeek;

    public MeasurementRecord(long id, String storedDateTime, int value, String type, int dayOfWeek) {
        this.id = id;
        this.storedDateTime = storedDateTime;
        this.value = value;
        this.type = type == null ? "" : type;
        this.dayOfWeek = dayOfWeek;
    }
}
