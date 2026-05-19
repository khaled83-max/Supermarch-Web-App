// ============================================
//  CLASSE COMMANDE DAO
//  Concepts : JDBC, INSERT, SELECT
// ============================================

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class CommandeDAO {

    // ---- SAUVEGARDER UNE COMMANDE EN BD ----
    public static void sauvegarderCommande(String clientNom, String produitNom, double prix) {
        try {
            Connection co = ConnexionDB.getConnexion();

            // Requete SQL : inserer la commande
            String sql = "INSERT INTO commandes (client_nom, produit_nom, prix) VALUES (?, ?, ?)";
            PreparedStatement ps = co.prepareStatement(sql);
            ps.setString(1, clientNom);
            ps.setString(2, produitNom);
            ps.setDouble(3, prix);
            ps.executeUpdate();
            ps.close();

        } catch (Exception e) {
            System.out.println("  Erreur sauvegarde commande : " + e.getMessage());
        }
    }

    // ---- VOIR TOUTES LES COMMANDES (pour Admin) ----
    public static void afficherToutesCommandes() {
        try {
            Connection co = ConnexionDB.getConnexion();

            String sql = "SELECT client_nom, produit_nom, prix, date_commande FROM commandes ORDER BY date_commande DESC";
            PreparedStatement ps = co.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            System.out.println("\n  ======= HISTORIQUE COMMANDES =======");
            boolean vide = true;

            while (rs.next()) {
                vide = false;
                System.out.println("  Client  : " + rs.getString("client_nom"));
                System.out.println("  Produit : " + rs.getString("produit_nom"));
                System.out.println("  Prix    : " + rs.getDouble("prix") + " DT");
                System.out.println("  Date    : " + rs.getTimestamp("date_commande"));
                System.out.println("  -----------------------------------");
            }

            if (vide) {
                System.out.println("  Aucune commande enregistree.");
            }

            rs.close();
            ps.close();

        } catch (Exception e) {
            System.out.println("  Erreur affichage commandes : " + e.getMessage());
        }
    }
}
