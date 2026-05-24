import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class CredentialManager {

    private static final String CONFIG_FILE = "config.properties";
    private static Properties properties = new Properties();

    static {
        try (java.io.InputStream in = CredentialManager.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (in != null) {
                properties.load(in);
            } else {
                System.err.println("Warning: " + CONFIG_FILE + " not found in classpath. Falling back to defaults.");
            }
        } catch (IOException e) {
            System.err.println("Warning: Error reading " + CONFIG_FILE + ". Falling back to defaults.");
        }
    }

    public static String getDbHost() {
        return properties.getProperty("db.host", "localhost");
    }

    public static String getDbPort() {
        return properties.getProperty("db.port", "3306");
    }

    public static String getDbName() {
        return properties.getProperty("db.name", "supermarche_java");
    }

    public static String getDbUser() {
        return properties.getProperty("db.user", "root");
    }

    public static String getDbPassword() {
        return properties.getProperty("db.password", "");
    }
}
