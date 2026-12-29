package com.sit.ipmanager.application.security;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import java.util.Objects;

/**
 * Provides methods for securely hashing passwords and checking whether a
 * password matches a previously stored hash.
 *
 * This class uses the PBKDF2 algorithm with HMAC-SHA256. Each new password hash
 * is created with a randomly generated salt, making it harder to compare
 * password hashes directly. The hash, salt, and iteration count are combined
 * into a single encoded string for storage.
 */
public class PasswordHasher {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 65_536;
    private static final int KEY_LENGTH_BITS = 256;
    private static final int SALT_BYTES = 16;

    private final SecureRandom secureRandom = new SecureRandom();

    /**
     * Creates a secure hash from the supplied password.
     *
     * A new random salt is generated for every call. The password and salt are
     * processed using PBKDF2, and the resulting hash is encoded together with
     * the iteration count and salt. The returned string follows this format:
     * iteration count, salt, and derived hash, separated by colons.
     *
     * @param password the password to hash, provided as a character array;
     *                 must not be null
     * @return a string containing the iteration count, encoded salt, and
     *         encoded password hash
     * @throws NullPointerException if the password is null
     * @throws IllegalStateException if the required password hashing algorithm
     *                               or key specification is unavailable
     */
    public String hash(char[] password) {
        Objects.requireNonNull(password, "password must not be null");
        byte[] salt = new byte[SALT_BYTES];
        secureRandom.nextBytes(salt);
        byte[] derived = pbkdf2(password, salt, ITERATIONS);
        return ITERATIONS + ":"
                + Base64.getEncoder().encodeToString(salt) + ":"
                + Base64.getEncoder().encodeToString(derived);
    }

    /**
     * Checks whether the supplied password matches a previously generated
     * password hash.
     *
     * The method separates the stored iteration count, salt, and expected hash.
     * It then uses the stored salt and iteration count to generate a new hash
     * from the supplied password. The two hashes are compared using
     * {@link MessageDigest#isEqual(byte[], byte[])}, which performs a
     * constant-time comparison.
     *
     * Invalid or incomplete encoded values return false instead of being
     * treated as valid password hashes.
     *
     * @param password the password to check
     * @param encodedHash the stored password hash containing the iteration
     *                    count, salt, and derived hash
     * @return true if the generated hash matches the stored hash; false if
     *         either argument is invalid or the hashes do not match
     * @throws IllegalStateException if the required password hashing algorithm
     *                               or key specification is unavailable
     */
    public boolean verify(char[] password, String encodedHash) {
        if (password == null || encodedHash == null || encodedHash.isBlank()) {
            return false;
        }
        String[] parts = encodedHash.split(":");
        if (parts.length != 3) {
            return false;
        }
        try {
            int iterations = Integer.parseInt(parts[0]);
            byte[] salt = Base64.getDecoder().decode(parts[1]);
            byte[] expected = Base64.getDecoder().decode(parts[2]);
            byte[] actual = pbkdf2(password, salt, iterations);
            return MessageDigest.isEqual(expected, actual);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Generates a password hash using PBKDF2 with the configured algorithm.
     *
     * The method uses the supplied password, salt, and iteration count to
     * generate a derived key of the configured length. It also clears the
     * password stored inside the {@link PBEKeySpec} after processing.
     *
     * @param password the password characters used to generate the hash
     * @param salt the random salt used during the hashing process
     * @param iterations the number of times the hashing operation is applied
     * @return the derived password hash as a byte array
     * @throws IllegalStateException if the hashing algorithm or key
     *                               specification cannot be used
     */
    private byte[] pbkdf2(char[] password, byte[] salt, int iterations) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, KEY_LENGTH_BITS);
        try {
            SecretKeyFactory skf = SecretKeyFactory.getInstance(ALGORITHM);
            return skf.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Password hashing unavailable", e);
        } finally {
            spec.clearPassword();
        }
    }
}
