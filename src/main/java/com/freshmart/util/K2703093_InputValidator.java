package com.freshmart.util;

import com.freshmart.exception.K2703093_ValidationException;

import java.util.regex.Pattern;

/**
 * Format checks for everything a user can type in.
 *
 * The patterns are compiled once (static final) because compiling a regular
 * expression costs far more than matching it, and these checks run on every
 * form submission.
 */
public final class K2703093_InputValidator {

    /** Old Sri Lankan NIC: 9 digits + V or X. New NIC: 12 digits. */
    private static final Pattern NIC_PATTERN = Pattern.compile("^(\\d{9}[VvXx]|\\d{12})$");

    /** Letters plus space, dot, apostrophe and hyphen, 2 to 100 characters. */
    private static final Pattern NAME_PATTERN = Pattern.compile("^[A-Za-z][A-Za-z .'-]{1,99}$");

    /** Local number 0XXXXXXXXX or +94XXXXXXXXX. */
    private static final Pattern PHONE_PATTERN = Pattern.compile("^(0\\d{9}|\\+94\\d{9})$");

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    /** Product code: 2-4 capital letters followed by 3 digits, e.g. VEG001 or HH012. */
    private static final Pattern PRODUCT_ID_PATTERN = Pattern.compile("^[A-Z]{2,4}\\d{3}$");

    /** Order reference such as ORD00012. */
    private static final Pattern ORDER_ID_PATTERN = Pattern.compile("^ORD\\d{5}$");

    public static final int MIN_ADDRESS_LENGTH = 10;
    public static final int MAX_ADDRESS_LENGTH = 200;
    public static final int MIN_PASSWORD_LENGTH = 6;

    private K2703093_InputValidator() {
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidNic(String value) {
        return !isBlank(value) && NIC_PATTERN.matcher(value.trim()).matches();
    }

    public static boolean isValidName(String value) {
        return !isBlank(value) && NAME_PATTERN.matcher(value.trim()).matches();
    }

    /** Spaces and dashes are allowed while typing, so they are removed before checking. */
    public static boolean isValidPhone(String value) {
        return !isBlank(value) && PHONE_PATTERN.matcher(normalisePhone(value)).matches();
    }

    public static boolean isValidEmail(String value) {
        return !isBlank(value) && value.length() <= 254 && EMAIL_PATTERN.matcher(value.trim()).matches();
    }

    /** A delivery address needs enough detail for a rider to find the house. */
    public static boolean isValidAddress(String value) {
        if (isBlank(value)) {
            return false;
        }
        int length = value.trim().length();
        return length >= MIN_ADDRESS_LENGTH && length <= MAX_ADDRESS_LENGTH;
    }

    public static boolean isValidPassword(String value) {
        return value != null && value.length() >= MIN_PASSWORD_LENGTH;
    }

    public static boolean isValidProductId(String value) {
        return !isBlank(value) && PRODUCT_ID_PATTERN.matcher(value.trim().toUpperCase()).matches();
    }

    public static boolean isValidOrderId(String value) {
        return !isBlank(value) && ORDER_ID_PATTERN.matcher(value.trim().toUpperCase()).matches();
    }

    public static String normalisePhone(String value) {
        return value == null ? "" : value.replaceAll("[\\s-]", "");
    }

    /** Old NICs are stored with a capital V/X so the same person cannot register twice. */
    public static String normaliseNic(String value) {
        return value == null ? "" : value.trim().toUpperCase();
    }

    /** Throws with a friendly message if the check fails; keeps service code short. */
    public static void require(boolean condition, String message) {
        if (!condition) {
            throw new K2703093_ValidationException(message);
        }
    }
}
