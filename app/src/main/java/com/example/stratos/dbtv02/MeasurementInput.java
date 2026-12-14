package com.example.stratos.dbtv02;

/**
 * Accepts the same manual glucose entry the save button already allowed:
 * at least two digits, and a value that fits in an integer.
 */
public final class MeasurementInput {

    private MeasurementInput() {
    }

    public static boolean isAcceptable(String raw) {
        if (raw == null || !raw.matches("[0-9]+") || raw.length() < 2) {
            return false;
        }
        try {
            Integer.parseInt(raw);
            return true;
        } catch (NumberFormatException ex) {
            return false;
        }
    }
}
