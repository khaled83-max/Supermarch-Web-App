public class LoginService {

    private UtilisateurDAO utilisateurDAO;

    public LoginService() {
        this.utilisateurDAO = new UtilisateurDAO();
    }

    public Utilisateur login(String username, String password) {
        Utilisateur user = utilisateurDAO.findByUsername(username);
        if (user != null) {
            String storedValue = user.getPasswordHash();
            if (PasswordUtils.verifyPassword(password, storedValue)) {
                return user;
            }
        }
        return null;
    }

    public boolean register(String username, String password, String role) {
        if (utilisateurDAO.findByUsername(username) != null) {
            return false; // User exists
        }
        String salt = PasswordUtils.generateSalt();
        String hash = PasswordUtils.hashPassword(password, salt);
        String storedValue = PasswordUtils.createStoredValue(salt, hash);

        Utilisateur u = new Utilisateur(username, storedValue, role);
        return utilisateurDAO.creerUtilisateur(u);
    }
}
