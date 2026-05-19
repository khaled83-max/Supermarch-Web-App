public class LoginService {

    private final SessionManager sessionManager;

    public LoginService() {
        this.sessionManager = SessionManager.getInstance();
    }

    public LoginResult authenticate(String username, String password, boolean rememberMe) {
        InputValidator.ValidationResult usernameValidation = InputValidator.validateUsername(username);
        if (!usernameValidation.isValid()) {
            return LoginResult.failure(usernameValidation.getErrorMessage());
        }

        InputValidator.ValidationResult passwordValidation = InputValidator.validatePassword(password);
        if (!passwordValidation.isValid()) {
            return LoginResult.failure(passwordValidation.getErrorMessage());
        }

        String usernameTrimmed = username.trim();
        String role = UtilisateurDAO.verifierConnexion(usernameTrimmed, password);

        if (role == null) {
            return LoginResult.failure("Nom d'utilisateur ou mot de passe incorrect.");
        }

        SessionManager.Session session = sessionManager.createSession(usernameTrimmed, role);

        if (rememberMe) {
            CredentialManager.saveCredentials(usernameTrimmed, password);
        } else {
            CredentialManager.clearCredentials();
        }

        return LoginResult.success(session, "Connexion réussie ! Bienvenue " + usernameTrimmed + ".");
    }

    public boolean logout(String token) {
        if (token != null) {
            SessionManager.Session session = sessionManager.validateSession(token);
            if (session != null) {
                sessionManager.removeSession(token);
                return true;
            }
        }
        return false;
    }

    public SessionManager.Session getValidSession(String token) {
        return sessionManager.validateSession(token);
    }

    public LoginResult tryAutoLogin() {
        if (!CredentialManager.hasSavedCredentials()) {
            return LoginResult.failure("Aucun identifiant sauvegardé.");
        }

        String[] credentials = CredentialManager.loadCredentials();
        if (credentials == null) {
            CredentialManager.clearCredentials();
            return LoginResult.failure("Identifiants sauvegardés invalides ou corrompus.");
        }

        return authenticate(credentials[0], credentials[1], true);
    }

    public SessionManager getSessionManager() {
        return sessionManager;
    }

    public static class LoginResult {
        private final boolean success;
        private final SessionManager.Session session;
        private final String message;

        private LoginResult(boolean success, SessionManager.Session session, String message) {
            this.success = success;
            this.session = session;
            this.message = message;
        }

        public static LoginResult success(SessionManager.Session session, String message) {
            return new LoginResult(true, session, message);
        }

        public static LoginResult failure(String message) {
            return new LoginResult(false, null, message);
        }

        public boolean isSuccess() { return success; }
        public SessionManager.Session getSession() { return session; }
        public String getMessage() { return message; }
    }
}
