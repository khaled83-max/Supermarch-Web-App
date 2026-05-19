import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SessionManager {

    // Simple token-based session storage
    private static Map<String, Utilisateur> activeSessions = new HashMap<>();

    public static String createSession(Utilisateur u) {
        String token = UUID.randomUUID().toString();
        activeSessions.put(token, u);
        return token;
    }

    public static Utilisateur getUser(String token) {
        if (token == null) return null;
        return activeSessions.get(token);
    }

    public static void logout(String token) {
        if (token != null) {
            activeSessions.remove(token);
        }
    }
}
