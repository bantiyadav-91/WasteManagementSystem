package com.wastemanagement.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * SHA-256 password hashing for the academic login.
 * The database stores the hex digest of SALT + password, never the password itself.
 * This is appropriate for a classroom project. A production system would use a
 * slower algorithm such as bcrypt or PBKDF2.
 */
public final class PasswordUtil {

    public static final String SALT = "WMS-ACADEMIC-SALT-v1:";

    private PasswordUtil() {
    }

    // REPORT:START password-hash
    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest((SALT + password).getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(hashed.length * 2);
            for (byte value : hashed) {
                hex.append(String.format("%02x", value));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is not available in this JDK.", ex);
        }
    }
    // REPORT:END password-hash

    public static boolean matches(String expectedHex, String actualHex) {
        if (expectedHex == null || actualHex == null) {
            return false;
        }
        return MessageDigest.isEqual(
                expectedHex.getBytes(StandardCharsets.UTF_8),
                actualHex.getBytes(StandardCharsets.UTF_8));
    }
}
