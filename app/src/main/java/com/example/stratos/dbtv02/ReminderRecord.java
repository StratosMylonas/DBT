package com.example.stratos.dbtv02;

public final class ReminderRecord {
    public final long id;
    public final String time;
    public final boolean enabled;

    public ReminderRecord(long id, String time, boolean enabled) {
        this.id = id;
        this.time = time;
        this.enabled = enabled;
    }
}
