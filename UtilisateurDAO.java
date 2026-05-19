// ============================================
//  CLASSE UTILISATEUR DAO
//  Concepts : JDBC, SELECT avec WHERE
// ============================================

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UtilisateurDAO {

    // ---- VERIFIER LA CONNEXION DANS LA BD ----
    // Retourne le role ('admin' ou 'client') si OK, sinon null
    public static String verifierConnexion(String nom, String mdp) {
        try {
            Connection co = ConnexionDB.getConnexion();

            // Requete SQL : chercher l'utilisateur par nom et mot de passe
            String sql = "SELECT role FROM utilisateurs WHERE nom = ? AND mot_de_passe = ?";
            PreparedStatement ps = co.prepareStatement(sql);
            ps.setString(1, nom);
            ps.setString(2, mdp);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String role = rs.getString("role");
                rs.close();
                ps.close();
                return role;   // 'admin' ou 'client'
            }

            rs.close();
            ps.close();

        } catch (Exception e) {
            System.out.println("  Erreur verification utilisateur : " + e.getMessage());
        }

        return null;   // connexion echouee
    }

    // ---- CHARGER TOUS LES CLIENTS ----
    public static Client[] chargerClients() {
        Client[] clients = new Client[10];
        int nb = 0;
        try {
            Connection co = ConnexionDB.getConnexion();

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
            System.out.println("  Erreur chargement clients : " + e.getMessage());
        }
        return clients;
    }
}
