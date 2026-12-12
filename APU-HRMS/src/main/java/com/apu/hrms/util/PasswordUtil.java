package com.apu.hrms.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Additional feature: password hashing with PBKDF2-HMAC-SHA1, the algorithm
 * recommended by the OWASP Password Storage Cheat Sheet for platforms without
 * bcrypt/Argon2 available.
 *
 * <p>Passwords are never stored in plain text. Each password gets a fresh
 * 16-byte random salt and is stretched over {@value #ITERATIONS} iterations,
 * which makes brute-force attacks orders of magnitude more expensive than a
 * single SHA-256 pass. The stored format is:</p>
 *
 * <pre>pbkdf2:&lt;iterations&gt;:&lt;saltHex&gt;:&lt;hashHex&gt;</pre>
 *
 * <p>Hashes written by the earlier salted SHA-256 scheme ("saltHex:hashHex")
 * are still verified, so existing accounts keep working after an upgrade.</p>
 */
public final class PasswordUtil {

    /** Deliberately expensive: tuned so one hash costs roughly 50-100 ms. */
    public static final int ITERATIONS = 120_000;

    private static final int SALT_BYTES = 16;
    private static final int KEY_BITS = 256;
    private static final String ALGORITHM = "PBKDF2WithHmacSHA1";
    private static final String PREFIX = "pbkdf2";

    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    /** Hash a plain-text password with a fresh random salt. */
    public static String hash(String plainText) {
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        byte[] key = pbkdf2(plainText, salt, ITERATIONS);
        return PREFIX + ":" + ITERATIONS + ":" + toHex(salt) + ":" + toHex(key);
    }

    /**
     * Constant-time verification of a plain-text password against a stored
     * hash. Understands both the PBKDF2 format and the legacy SHA-256 format.
     */
    public static boolean verify(String plainText, String stored) {
        if (plainText == null || stored == null) {
            return false;
        }
        if (stored.startsWith(PREFIX + ":")) {
            String[] parts = stored.split(":");
            if (parts.length != 4) {
                return false;
            }
            int iterations = Integer.parseInt(parts[1]);
            byte[] salt = fromHex(parts[2]);
            byte[] expected = fromHex(parts[3]);
            return MessageDigest.isEqual(expected, pbkdf2(plainText, salt, iterations));
        }
        return verifyLegacySha256(plainText, stored);
    }

    /**
     * True when a stored hash still uses the superseded SHA-256 scheme, so the
     * caller may transparently re-hash it on the next successful sign-in.
     */
    public static boolean needsUpgrade(String stored) {
        return stored != null && !stored.startsWith(PREFIX + ":");
    }

    // ---------------------------------------------------------------- internals

    private static byte[] pbkdf2(String plainText, byte[] salt, int iterations) {
        try {
            PBEKeySpec spec = new PBEKeySpec(
                    plainText.toCharArray(), salt, iterations, KEY_BITS);
            return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("PBKDF2 is not available", e);
        }
    }

    /** Legacy scheme kept only so pre-existing rows can still authenticate. */
    private static boolean verifyLegacySha256(String plainText, String stored) {
        if (!stored.contains(":")) {
            return false;
        }
        String[] parts = stored.split(":", 2);
        byte[] salt = fromHex(parts[0]);
        byte[] expected = fromHex(parts[1]);
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] actual = md.digest(plainText.getBytes(StandardCharsets.UTF_8));
            return MessageDigest.isEqual(expected, actual);
        } catch (NoSuchAlgorithmException e) {
            return false;
        }
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private static byte[] fromHex(String hex) {
        byte[] bytes = new byte[hex.length() / 2];
        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte) Integer.parseInt(hex.substring(i * 2, i * 2 + 2), 16);
        }
        return bytes;
    }
}
