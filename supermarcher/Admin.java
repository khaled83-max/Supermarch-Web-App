// ============================================
//  CLASSE ADMIN (herite de Utilisateur)
//  Concepts : heritage, polymorphisme, JDBC
// ============================================

import java.util.Scanner;

public class Admin extends Utilisateur {

    public Admin(String nom, String motDePasse) {
        super(nom, motDePasse);
    }

    // ---- AFFICHER TOUS LES PRODUITS ----
    public void afficherProduits(Produit[] produits, int nbProduits) {
        System.out.println("\n  ======= CATALOGUE COMPLET =======");
        if (nbProduits == 0) {
            System.out.println("  Aucun produit disponible.");
        } else {
            for (int i = 0; i < nbProduits; i++) {
                System.out.println("  [" + (i + 1) + "]");
                produits[i].afficher();
            }
        }
    }

    // ---- AJOUTER UN PRODUIT (+ sauvegarde BD) ----
    public int ajouterProduit(Produit[] produits, int nbProduits) {
        Scanner sc = new Scanner(System.in);

        if (nbProduits >= produits.length) {
            System.out.println("  Stock plein ! Impossible d'ajouter.");
            return nbProduits;
        }

        System.out.print("  Nom du produit    : ");
        String nom = sc.next();

        System.out.print("  Prix (DT)         : ");
        double prix = sc.nextDouble();

        System.out.print("  Quantite en stock : ");
        int qte = sc.nextInt();

        Produit p = new Produit(nom, prix, qte);
        produits[nbProduits] = p;
        nbProduits++;

        // Sauvegarder dans la base de donnees
        ProduitDAO.ajouterProduit(p);

        System.out.println("  Produit '" + nom + "' ajoute avec succes !");
        return nbProduits;
    }

    // ---- MODIFIER LE PRIX (+ mise a jour BD) ----
    public void modifierPrix(Produit[] produits, int nbProduits) {
        Scanner sc = new Scanner(System.in);

        afficherProduits(produits, nbProduits);

        System.out.print("  Choisir le numero du produit : ");
        int choix = sc.nextInt();

        if (choix < 1 || choix > nbProduits) {
            System.out.println("  Numero invalide !");
            return;
        }

        System.out.print("  Nouveau prix : ");
        double nouveauPrix = sc.nextDouble();

        produits[choix - 1].setPrix(nouveauPrix);
        ProduitDAO.mettreAJourPrix(produits[choix - 1].getNom(), nouveauPrix);

        System.out.println("  Prix mis a jour !");
    }

    // ---- VOIR ALERTES STOCK BAS ----
    public void voirAlertesStock(Produit[] produits, int nbProduits) {
        System.out.println("\n  ======= ALERTES STOCK BAS =======");
        boolean alerte = false;
        for (int i = 0; i < nbProduits; i++) {
            if (produits[i].getQuantite() < 3) {
                System.out.println("  ALERTE : " + produits[i].getNom()
                        + " - seulement " + produits[i].getQuantite() + " restant(s)");
                alerte = true;
            }
        }
        if (!alerte) {
            System.out.println("  Tout le stock est correct.");
        }
    }

    // ---- VOIR HISTORIQUE COMMANDES ----
    public void voirCommandes() {
        CommandeDAO.afficherToutesCommandes();
    }

    // ---- MENU ADMIN ----
    public void afficherMenu() {
        System.out.println("\n  ╔══════════════════════════════╗");
        System.out.println("  ║      INTERFACE ADMIN         ║");
        System.out.println("  ╠══════════════════════════════╣");
        System.out.println("  ║  1. Voir tous les produits   ║");
        System.out.println("  ║  2. Ajouter un produit       ║");
        System.out.println("  ║  3. Modifier un prix         ║");
        System.out.println("  ║  4. Alertes stock bas        ║");
        System.out.println("  ║  5. Historique commandes     ║");
        System.out.println("  ║  0. Se deconnecter           ║");
        System.out.println("  ╚══════════════════════════════╝");
        System.out.print("  Votre choix : ");
    }
}
