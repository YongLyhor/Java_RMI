package encryption;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

/**
 * AESUtil - Utility class for AES symmetric encryption and decryption.
 *
 * Algorithm : AES/ECB/PKCS5Padding  (128-bit key)
 * Usage     : Encrypt passwords before storing in MySQL.
 *             Encrypt input password before comparing with stored value.
 *
 * Note: ECB mode is used here for simplicity in a learning project.
 *       For production systems, prefer AES/CBC or AES/GCM with a random IV.
 *
 * Secret Key Rules:
 *   - Must be exactly 16 characters (128-bit AES)
 *   - Keep this key secure and never expose it in public repositories
 */
public class AESUtil {

    // ─── Configuration ───────────────────────────────────────────────────────

    /** 16-character (128-bit) secret key for AES encryption */
    private static final String SECRET_KEY = "SecureKey1234567";

    /** AES algorithm mode and padding scheme */
    private static final String ALGORITHM = "AES/ECB/PKCS5Padding";

    // ─── Encryption ──────────────────────────────────────────────────────────

    /**
     * Encrypts a plain-text string using AES and returns a Base64-encoded result.
     *
     * Steps:
     *  1. Build AES key from SECRET_KEY bytes
     *  2. Initialize Cipher in ENCRYPT mode
     *  3. Perform encryption
     *  4. Encode result as Base64 string (safe to store in VARCHAR column)
     *
     * @param plainText  The original text to encrypt (e.g., plain-text password)
     * @return           Base64-encoded AES-encrypted string
     * @throws Exception If encryption fails
     */
    public static String encrypt(String plainText) throws Exception {
        // Create AES key specification from the secret key bytes
        SecretKeySpec keySpec = new SecretKeySpec(SECRET_KEY.getBytes("UTF-8"), "AES");

        // Get a Cipher instance for AES/ECB/PKCS5Padding
        Cipher cipher = Cipher.getInstance(ALGORITHM);

        // Initialize cipher in ENCRYPT mode with the key
        cipher.init(Cipher.ENCRYPT_MODE, keySpec);

        // Perform encryption → returns raw encrypted bytes
        byte[] encryptedBytes = cipher.doFinal(plainText.getBytes("UTF-8"));
        String x = Base64.getEncoder().encodeToString(encryptedBytes);
        System.out.println(cipher);
        System.out.println("Encrypted bytes: " + (encryptedBytes));
        System.out.println("base64"+  x);
        // Encode encrypted bytes as Base64 string for safe storage
        return Base64.getEncoder().encodeToString(encryptedBytes);
    }

    // ─── Decryption ──────────────────────────────────────────────────────────

    /**
     * Decrypts a Base64-encoded AES-encrypted string back to plain-text.
     *
     * Steps:
     *  1. Decode Base64 string to raw bytes
     *  2. Build AES key from SECRET_KEY bytes
     *  3. Initialize Cipher in DECRYPT mode
     *  4. Perform decryption
     *  5. Return original plain-text string
     *
     * @param encryptedText  Base64-encoded encrypted string
     * @return               Original plain-text string
     * @throws Exception     If decryption fails
     */
    public static String decrypt(String encryptedText) throws Exception {
        // Decode Base64 back to raw encrypted bytes
        byte[] decodedBytes = Base64.getDecoder().decode(encryptedText);

        // Create AES key specification from the secret key bytes
        SecretKeySpec keySpec = new SecretKeySpec(SECRET_KEY.getBytes("UTF-8"), "AES");

        // Get a Cipher instance for AES/ECB/PKCS5Padding
        Cipher cipher = Cipher.getInstance(ALGORITHM);

        // Initialize cipher in DECRYPT mode with the key
        cipher.init(Cipher.DECRYPT_MODE, keySpec);

        // Perform decryption → returns original plain-text bytes
        byte[] decryptedBytes = cipher.doFinal(decodedBytes);

        // Convert bytes back to String
        return new String(decryptedBytes, "UTF-8");
    }
}
