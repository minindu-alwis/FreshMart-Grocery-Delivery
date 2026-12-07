package com.freshmart.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Format checks for typed input and money formatting. */
class K2703093_InputValidatorTest {

    @Test
    void nicFormats() {
        assertTrue(K2703093_InputValidator.isValidNic("991234567V"));
        assertTrue(K2703093_InputValidator.isValidNic("991234567x"));
        assertTrue(K2703093_InputValidator.isValidNic("199912345678"));
        assertFalse(K2703093_InputValidator.isValidNic("99123456V"));    // 8 digits
        assertFalse(K2703093_InputValidator.isValidNic("1999123456789")); // 13 digits
        assertFalse(K2703093_InputValidator.isValidNic(""));
    }

    @Test
    void phoneFormats() {
        assertTrue(K2703093_InputValidator.isValidPhone("0771234567"));
        assertTrue(K2703093_InputValidator.isValidPhone("077 123-4567"));
        assertTrue(K2703093_InputValidator.isValidPhone("+94771234567"));
        assertFalse(K2703093_InputValidator.isValidPhone("771234567"));
        assertFalse(K2703093_InputValidator.isValidPhone("07712345678"));
    }

    @Test
    void emailAndNameFormats() {
        assertTrue(K2703093_InputValidator.isValidEmail("nimal.perera@gmail.com"));
        assertFalse(K2703093_InputValidator.isValidEmail("nimal.perera@"));
        assertTrue(K2703093_InputValidator.isValidName("K. M. Perera-Silva"));
        assertFalse(K2703093_InputValidator.isValidName("Nimal 2"));
    }

    @Test
    void addressLengthBoundaries() {
        assertFalse(K2703093_InputValidator.isValidAddress("123456789"));   // 9 characters
        assertTrue(K2703093_InputValidator.isValidAddress("1234567890"));   // 10 characters
        assertFalse(K2703093_InputValidator.isValidAddress("x".repeat(201)));
    }

    @Test
    void productIdFormat() {
        assertTrue(K2703093_InputValidator.isValidProductId("VEG001"));
        assertTrue(K2703093_InputValidator.isValidProductId("hh012"));
        assertFalse(K2703093_InputValidator.isValidProductId("VEG01"));
        assertFalse(K2703093_InputValidator.isValidProductId("V001"));
    }

    @Test
    void moneyIsFormattedAndRoundedHalfUp() {
        assertEquals("LKR 11,353.00", K2703093_MoneyFormatter.format(new BigDecimal("11353")));
        assertEquals("LKR 0.13", K2703093_MoneyFormatter.format(new BigDecimal("0.125")));
        assertEquals("8%", K2703093_MoneyFormatter.percent(new BigDecimal("0.08")));
    }

    @Test
    void passwordHashDependsOnSalt() {
        String a = K2703093_PasswordHasher.hash("200012345678", "customer123");
        String b = K2703093_PasswordHasher.hash("991234567V", "customer123");
        assertFalse(a.equals(b));
        assertTrue(K2703093_PasswordHasher.matches("200012345678", "customer123", a));
    }
}
