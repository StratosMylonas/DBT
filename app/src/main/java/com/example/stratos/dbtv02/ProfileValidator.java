package com.example.stratos.dbtv02;

import java.util.regex.Pattern;

/**
 * Field checks for the patient and doctor forms.
 * Phone and postal rules match the messages already shown on those screens:
 * a 5-digit postal code and 10-digit phone numbers.
 */
public final class ProfileValidator {

    public enum Result {
        OK,
        REQUIRED,
        NAME,
        POSTAL,
        PHONE,
        MOBILE,
        EMAIL
    }

    private static final Pattern EMAIL = Pattern.compile(
            "^[a-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[a-z0-9!#$%&'*+/=?^_`{|}~-]+)*@(?:[a-z0-9](?:[a-z0-9-]*[a-z0-9])?\\.)+[a-z0-9](?:[a-z0-9-]*[a-z0-9])?$",
            Pattern.CASE_INSENSITIVE);

    private ProfileValidator() {
    }

    public static Result validatePatient(String name, String surname, String address, String hometown,
                                         String postalCode, String email, String phone, String mobile) {
        if (isBlank(name) || isBlank(surname) || isBlank(address) || isBlank(hometown)
                || isBlank(postalCode) || isBlank(email) || isBlank(mobile)) {
            return Result.REQUIRED;
        }
        if (containsDigit(name) || containsDigit(surname)) {
            return Result.NAME;
        }
        if (!postalCode.matches("\\d{5}")) {
            return Result.POSTAL;
        }
        if (!phone.isEmpty() && !phone.matches("\\d{10}")) {
            return Result.PHONE;
        }
        if (!mobile.matches("\\d{10}")) {
            return Result.MOBILE;
        }
        if (!EMAIL.matcher(email).matches()) {
            return Result.EMAIL;
        }
        return Result.OK;
    }

    public static Result validateDoctor(String name, String surname, String address, String email, String phone) {
        if (isBlank(name) || isBlank(surname) || isBlank(address) || isBlank(email) || isBlank(phone)) {
            return Result.REQUIRED;
        }
        if (containsDigit(name) || containsDigit(surname)) {
            return Result.NAME;
        }
        if (!phone.matches("\\d{10}")) {
            return Result.PHONE;
        }
        if (!EMAIL.matcher(email).matches()) {
            return Result.EMAIL;
        }
        return Result.OK;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isEmpty();
    }

    private static boolean containsDigit(String value) {
        return value.matches(".*\\d+.*");
    }
}
