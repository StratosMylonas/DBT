package com.example.stratos.dbtv02;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class MeasurementInputTest {

    @Test
    public void acceptsTwoOrMoreDigits() {
        assertTrue(MeasurementInput.isAcceptable("12"));
        assertTrue(MeasurementInput.isAcceptable("140"));
    }

    @Test
    public void rejectsBlankSingleDigitsAndText() {
        assertFalse(MeasurementInput.isAcceptable(""));
        assertFalse(MeasurementInput.isAcceptable("7"));
        assertFalse(MeasurementInput.isAcceptable("12a"));
        assertFalse(MeasurementInput.isAcceptable(null));
    }

    @Test
    public void rejectsNumbersThatDoNotFitInAnInteger() {
        assertFalse(MeasurementInput.isAcceptable("9999999999"));
    }
}
