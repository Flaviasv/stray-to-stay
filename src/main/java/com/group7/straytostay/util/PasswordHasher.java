package com.group7.straytostay.util;

import at.favre.lib.crypto.bcrypt.BCrypt;

import java.nio.charset.StandardCharsets;

/**
 * BCrypt hashing. The salt is stored inside the hash string, so only the hash is saved.
 */
public final class PasswordHasher {

    private static final int COST = 12;
    private static final int MAX_BYTES = 72;

    private PasswordHasher() { }

    public static String hash(String plainPassword) {
        return BCrypt.withDefaults().hashToString(COST, plainPassword.toCharArray());
    }

    /** BCrypt throws on input longer than 72 bytes; such a password can never match. */
    public static boolean verify(String plainPassword, String storedHash) {
        if (plainPassword == null || storedHash == null
                || plainPassword.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES) {
            return false;
        }
        return BCrypt.verifyer().verify(plainPassword.toCharArray(), storedHash).verified;
    }
}
