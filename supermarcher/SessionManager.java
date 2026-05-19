import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SessionManager {

    private static final long SESSION_TIMEOUT_MS = 30 * 60 * 1000;
    private static SessionManager instance;
    private final Map<String, Session> activeSessions;

    private SessionManager() {
        this.activeSessions = new ConcurrentHashMap<>();
    }

    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public Session createSession(String username, String role) {
        String token = UUID.randomUUID().toString();
        Session session = new Session(token, username, role, System.currentTimeMillis());
        activeSessions.put(token, session);
        return session;
    }

    public Session validateSession(String token) {
        if (token == null) return null;
        Session session = activeSessions.get(token);
        if (session == null) return null;
        if (isExpired(session)) {
            activeSessions.remove(token);
            return null;
        }
        return session;
    }

    public boolean removeSession(String token) {
        return activeSessions.remove(token) != null;
    }

    private boolean isExpired(Session session) {
        return System.currentTimeMillis() - session.getCreatedAt() > SESSION_TIMEOUT_MS;
    }

    public int getActiveSessionCount() {
        return activeSessions.size();
    }

    public static class Session {
        private final String token;
        private final String username;
        private final String role;
        private final long createdAt;

        public Session(String token, String username, String role, long createdAt) {
            this.token = token;
            this.username = username;
            this.role = role;
            this.createdAt = createdAt;
        }

        public String getToken() { return token; }
        public String getUsername() { return username; }
        public String getRole() { return role; }
        public long getCreatedAt() { return createdAt; }
    }
}
