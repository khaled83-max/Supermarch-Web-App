import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public class CredentialManager {

    private static final String CREDENTIALS_FILE =
        System.getProperty("user.home") + File.separator + ".supermarcher_credentials";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_PASSWORD = "password";
    private static final int OBFUSCATION_KEY = 0x5A;

    public static void saveCredentials(String username, String password) {
        try {
            Properties props = new Properties();
            props.setProperty(KEY_USERNAME, obfuscate(username));
            props.setProperty(KEY_PASSWORD, obfuscate(password));

            try (OutputStream out = Files.newOutputStream(
                    Paths.get(CREDENTIALS_FILE),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING)) {
                props.store(out, "Supermarcher Saved Credentials");
            }

            File file = new File(CREDENTIALS_FILE);
            file.setReadable(true, true);
            file.setWritable(true, true);
            file.setExecutable(false);

        } catch (IOException e) {
            System.err.println("  Impossible de sauvegarder les identifiants : " + e.getMessage());
        }
    }

    public static String[] loadCredentials() {
        File file = new File(CREDENTIALS_FILE);
        if (!file.exists()) {
            return null;
        }

        try {
            Properties props = new Properties();
            try (InputStream in = Files.newInputStream(Paths.get(CREDENTIALS_FILE))) {
                props.load(in);
            }

            String username = props.getProperty(KEY_USERNAME);
            String password = props.getProperty(KEY_PASSWORD);

            if (username == null || password == null) {
                return null;
            }

            return new String[]{deobfuscate(username), deobfuscate(password)};

        } catch (IOException e) {
            System.err.println("  Impossible de charger les identifiants : " + e.getMessage());
            return null;
        }
    }

    public static void clearCredentials() {
        try {
            Files.deleteIfExists(Paths.get(CREDENTIALS_FILE));
        } catch (IOException e) {
            System.err.println("  Impossible d'effacer les identifiants : " + e.getMessage());
        }
    }

    public static boolean hasSavedCredentials() {
        return new File(CREDENTIALS_FILE).exists();
    }

    private static String obfuscate(String input) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < input.length(); i++) {
            result.append((char) (input.charAt(i) ^ OBFUSCATION_KEY));
        }
        return result.toString();
    }

    private static String deobfuscate(String input) {
        return obfuscate(input);
    }
}
