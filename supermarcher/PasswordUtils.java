import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

public class PasswordUtils {

    private static final String HASH_ALGORITHM = "SHA-256";
    private static final int SALT_LENGTH = 16;
    private static final int HASH_ITERATIONS = 5;
    private static final String DELIMITER = ":";

    public static String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[SALT_LENGTH];
        random.nextBytes(salt);
        return bytesToHex(salt);
    }

    public static String hashPassword(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance(HASH_ALGORITHM);
            String toHash = salt + password;
            byte[] hash = md.digest(toHash.getBytes());

            for (int i = 1; i < HASH_ITERATIONS; i++) {
                md.reset();
                hash = md.digest(bytesToHex(hash).getBytes());
            }

            return bytesToHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Hashing algorithm not available", e);
        }
    }

    public static boolean verifyPassword(String password, String storedValue) {
        if (storedValue == null || password == null) return false;

        int delimiterIndex = storedValue.indexOf(DELIMITER);

        if (delimiterIndex > 0 && delimiterIndex < storedValue.length() - 1) {
            String salt = storedValue.substring(0, delimiterIndex);
            String expectedHash = storedValue.substring(delimiterIndex + 1);
            String actualHash = hashPassword(password, salt);
            return constantTimeCompare(expectedHash, actualHash);
        } else {
            return storedValue.equals(password);
        }
    }

    public static String createStoredValue(String salt, String hash) {
        return salt + DELIMITER + hash;
    }

    public static boolean isHashedFormat(String storedValue) {
        return storedValue != null && storedValue.contains(DELIMITER);
    }

    private static boolean constantTimeCompare(String a, String b) {
        if (a.length() != b.length()) return false;
        int result = 0;
        for (int i = 0; i < a.length(); i++) {
            result |= a.charAt(i) ^ b.charAt(i);
        }
        return result == 0;
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder hex = new StringBuilder();
        for (byte b : bytes) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }
}
