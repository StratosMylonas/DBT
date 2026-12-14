package com.example.stratos.dbtv02;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ProfileValidatorTest {

    @Test
    public void acceptsACompletePatient() {
        assertEquals(ProfileValidator.Result.OK, ProfileValidator.validatePatient(
                "Ada", "Lovelace", "1 Street", "Athens", "12345", "Ada@mail.com", "", "6912345678"));
    }

    @Test
    public void patientPhoneIsOptionalAndMustBeTenDigits() {
        assertEquals(ProfileValidator.Result.PHONE, ProfileValidator.validatePatient(
                "Ada", "Lovelace", "1 Street", "Athens", "12345", "ada@mail.com", "12345abcde", "6912345678"));
    }

    @Test
    public void postalCodeMustBeFiveDigits() {
        assertEquals(ProfileValidator.Result.POSTAL, ProfileValidator.validatePatient(
                "Ada", "Lovelace", "1 Street", "Athens", "12a45", "ada@mail.com", "", "6912345678"));
    }

    @Test
    public void namesMayContainAnApostrophe() {
        assertEquals(ProfileValidator.Result.OK, ProfileValidator.validatePatient(
                "O'Brien", "Anne", "1 Street", "Athens", "12345", "ada@mail.com", "", "6912345678"));
    }

    @Test
    public void doctorRequiresATenDigitPhone() {
        assertEquals(ProfileValidator.Result.REQUIRED, ProfileValidator.validateDoctor(
                "Ada", "Lovelace", "1 Street", "ada@mail.com", ""));
        assertEquals(ProfileValidator.Result.PHONE, ProfileValidator.validateDoctor(
                "Ada", "Lovelace", "1 Street", "ada@mail.com", "123"));
    }
}
