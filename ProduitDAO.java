// ============================================
//  CLASSE PRODUIT DAO
//  DAO = Data Access Object
//  Concepts : JDBC, SELECT, INSERT, UPDATE
// ============================================

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ProduitDAO {

    // ---- CHARGER TOUS LES PRODUITS DEPUIS LA BD ----
    public static int chargerProduits(Produit[] produits) {
        int nb = 0;
        try {
            Connection co = ConnexionDB.getConnexion();

            // Requete SQL : recuperer tous les produits
            String sql = "SELECT nom, prix, quantite FROM produits";
            PreparedStatement ps = co.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            // Parcourir les resultats et remplir le tableau
            while (rs.next() && nb < produits.length) {
                String nom      = rs.getString("nom");
                double prix     = rs.getDouble("prix");
                int    quantite = rs.getInt("quantite");

                produits[nb] = new Produit(nom, prix, quantite);
                nb++;
            }

            rs.close();
            ps.close();

        } catch (Exception e) {
            System.out.println("  Erreur chargement produits : " + e.getMessage());
        }
        return nb;
    }

    // ---- AJOUTER UN PRODUIT DANS LA BD ----
    public static void ajouterProduit(Produit p) {
        try {
            Connection co = ConnexionDB.getConnexion();

            // Requete SQL : inserer un produit
            String sql = "INSERT INTO produits (nom, prix, quantite) VALUES (?, ?, ?)";
            PreparedStatement ps = co.prepareStatement(sql);
            ps.setString(1, p.getNom());
            ps.setDouble(2, p.getPrix());
            ps.setInt   (3, p.getQuantite());
            ps.executeUpdate();
            ps.close();

            System.out.println("  Produit sauvegarde en BD !");

        } catch (Exception e) {
            System.out.println("  Erreur ajout produit BD : " + e.getMessage());
        }
    }

    // ---- METTRE A JOUR LE PRIX DANS LA BD ----
    public static void mettreAJourPrix(String nom, double nouveauPrix) {
        try {
            Connection co = ConnexionDB.getConnexion();

            // Requete SQL : modifier le prix
            String sql = "UPDATE produits SET prix = ? WHERE nom = ?";
            PreparedStatement ps = co.prepareStatement(sql);
            ps.setDouble(1, nouveauPrix);
            ps.setString(2, nom);
            ps.executeUpdate();
            ps.close();

            System.out.println("  Prix mis a jour en BD !");

        } catch (Exception e) {
            System.out.println("  Erreur mise a jour prix BD : " + e.getMessage());
        }
    }

    // ---- METTRE A JOUR LE STOCK DANS LA BD ----
    public static void mettreAJourStock(String nom, int nouvelleQte) {
        try {
            Connection co = ConnexionDB.getConnexion();

            String sql = "UPDATE produits SET quantite = ? WHERE nom = ?";
            PreparedStatement ps = co.prepareStatement(sql);
            ps.setInt   (1, nouvelleQte);
            ps.setString(2, nom);
            ps.executeUpdate();
            ps.close();

        } catch (Exception e) {
            System.out.println("  Erreur mise a jour stock BD : " + e.getMessage());
        }
    }
}
