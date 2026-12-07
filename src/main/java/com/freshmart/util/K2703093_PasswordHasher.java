package com.freshmart.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Stores passwords as salted SHA-256 hashes so the plain password is never
 * written to the database. The NIC (customers) or username (staff) is used as
 * the salt, so two people with the same password get different hashes.
 */
public final class K2703093_PasswordHasher {

    private K2703093_PasswordHasher() {
    }

    public static String hash(String salt, String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest((salt + ":" + password).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            // every Java runtime must provide SHA-256, so this cannot really happen
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }

    public static boolean matches(String salt, String password, String expectedHash) {
        return password != null && hash(salt, password).equals(expectedHash);
    }
}
