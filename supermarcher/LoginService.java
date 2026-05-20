public class LoginService {

    private AdminDAO adminDAO;
    private ClientDAO clientDAO;

    public LoginService() {
        this.adminDAO = new AdminDAO();
        this.clientDAO = new ClientDAO();
    }

    public Utilisateur loginAdmin(String username, String password) {
        Utilisateur admin = adminDAO.findByUsername(username);
        if (admin != null) {
            if (PasswordUtils.verifyPassword(password, admin.getPasswordHash())) {
                return admin;
            }
        }
        return null;
    }

    public Utilisateur loginClient(String username, String password) {
        Utilisateur client = clientDAO.findByUsername(username);
        if (client != null) {
            if (PasswordUtils.verifyPassword(password, client.getPasswordHash())) {
                return client;
            }
        }
        return null;
    }

    public boolean registerClient(String username, String password) {
        if (clientDAO.findByUsername(username) != null) {
            return false; // Username already exists
        }
        String salt = PasswordUtils.generateSalt();
        String hash = PasswordUtils.hashPassword(password, salt);
        String storedValue = PasswordUtils.createStoredValue(salt, hash);

        Utilisateur u = new Utilisateur(username, storedValue, "client");
        return clientDAO.creerClient(u);
    }
}
