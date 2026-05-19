import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UtilisateurDAO {

    public static String verifierConnexion(String nom, String mdp) {
        try {
            Connection co = ConnexionDB.getConnexion();
            if (co == null) return null;

            String sql = "SELECT role, mot_de_passe FROM utilisateurs WHERE nom = ?";
            PreparedStatement ps = co.prepareStatement(sql);
            ps.setString(1, nom);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String storedPassword = rs.getString("mot_de_passe");
                String role = rs.getString("role");

                boolean passwordMatch = PasswordUtils.verifyPassword(mdp, storedPassword);

                if (passwordMatch) {
                    if (!PasswordUtils.isHashedFormat(storedPassword)) {
                        migrerMotDePasse(nom, mdp);
                    }
                    rs.close();
                    ps.close();
                    return role;
                }
            }

            rs.close();
            ps.close();

        } catch (Exception e) {
            System.err.println("  Erreur verification utilisateur : " + e.getMessage());
        }

        return null;
    }

    private static void migrerMotDePasse(String nom, String mdp) {
        try {
            Connection co = ConnexionDB.getConnexion();
            if (co == null) return;

            String salt = PasswordUtils.generateSalt();
            String hash = PasswordUtils.hashPassword(mdp, salt);
            String storedValue = PasswordUtils.createStoredValue(salt, hash);

            String sql = "UPDATE utilisateurs SET mot_de_passe = ? WHERE nom = ?";
            PreparedStatement ps = co.prepareStatement(sql);
            ps.setString(1, storedValue);
            ps.setString(2, nom);
            ps.executeUpdate();
            ps.close();

        } catch (Exception e) {
            System.err.println("  Erreur migration mot de passe : " + e.getMessage());
        }
    }

    public static boolean creerClient(String nom, String salt, String hash) {
        try {
            Connection co = ConnexionDB.getConnexion();
            if (co == null) return false;

            String storedValue = PasswordUtils.createStoredValue(salt, hash);
            String sql = "INSERT INTO utilisateurs (nom, mot_de_passe, role) VALUES (?, ?, 'client')";
            PreparedStatement ps = co.prepareStatement(sql);
            ps.setString(1, nom);
            ps.setString(2, storedValue);
            int rows = ps.executeUpdate();
            ps.close();

            return rows > 0;

        } catch (Exception e) {
            System.err.println("  Erreur creation client : " + e.getMessage());
            return false;
        }
    }

    public static Client[] chargerClients() {
        Client[] clients = new Client[10];
        int nb = 0;
        try {
            Connection co = ConnexionDB.getConnexion();
            if (co == null) return clients;

            String sql = "SELECT nom, mot_de_passe FROM utilisateurs WHERE role = 'client'";
            PreparedStatement ps = co.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next() && nb < clients.length) {
                String nom = rs.getString("nom");
                String mdp = rs.getString("mot_de_passe");
                clients[nb] = new Client(nom, mdp);
                nb++;
            }

            rs.close();
            ps.close();

        } catch (Exception e) {
            System.err.println("  Erreur chargement clients : " + e.getMessage());
        }
        return clients;
    }
}
