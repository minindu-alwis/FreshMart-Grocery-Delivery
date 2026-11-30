package com.freshmart.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Format checks for typed input and money formatting. */
class E314115_InputValidatorTest {

    @Test
    void nicFormats() {
        assertTrue(E314115_InputValidator.isValidNic("991234567V"));
        assertTrue(E314115_InputValidator.isValidNic("991234567x"));
        assertTrue(E314115_InputValidator.isValidNic("199912345678"));
        assertFalse(E314115_InputValidator.isValidNic("99123456V"));    // 8 digits
        assertFalse(E314115_InputValidator.isValidNic("1999123456789")); // 13 digits
        assertFalse(E314115_InputValidator.isValidNic(""));
    }

    @Test
    void phoneFormats() {
        assertTrue(E314115_InputValidator.isValidPhone("0771234567"));
        assertTrue(E314115_InputValidator.isValidPhone("077 123-4567"));
        assertTrue(E314115_InputValidator.isValidPhone("+94771234567"));
        assertFalse(E314115_InputValidator.isValidPhone("771234567"));
        assertFalse(E314115_InputValidator.isValidPhone("07712345678"));
    }

    @Test
    void emailAndNameFormats() {
        assertTrue(E314115_InputValidator.isValidEmail("nimal.perera@gmail.com"));
        assertFalse(E314115_InputValidator.isValidEmail("nimal.perera@"));
        assertTrue(E314115_InputValidator.isValidName("K. M. Perera-Silva"));
        assertFalse(E314115_InputValidator.isValidName("Nimal 2"));
    }

    @Test
    void addressLengthBoundaries() {
        assertFalse(E314115_InputValidator.isValidAddress("123456789"));   // 9 characters
        assertTrue(E314115_InputValidator.isValidAddress("1234567890"));   // 10 characters
        assertFalse(E314115_InputValidator.isValidAddress("x".repeat(201)));
    }

    @Test
    void productIdFormat() {
        assertTrue(E314115_InputValidator.isValidProductId("VEG001"));
        assertTrue(E314115_InputValidator.isValidProductId("hh012"));
        assertFalse(E314115_InputValidator.isValidProductId("VEG01"));
        assertFalse(E314115_InputValidator.isValidProductId("V001"));
    }

    @Test
    void moneyIsFormattedAndRoundedHalfUp() {
        assertEquals("LKR 11,353.00", E314115_MoneyFormatter.format(new BigDecimal("11353")));
        assertEquals("LKR 0.13", E314115_MoneyFormatter.format(new BigDecimal("0.125")));
        assertEquals("8%", E314115_MoneyFormatter.percent(new BigDecimal("0.08")));
    }

    @Test
    void passwordHashDependsOnSalt() {
        String a = E314115_PasswordHasher.hash("200012345678", "customer123");
        String b = E314115_PasswordHasher.hash("991234567V", "customer123");
        assertFalse(a.equals(b));
        assertTrue(E314115_PasswordHasher.matches("200012345678", "customer123", a));
    }
}
