// ============================================
//  CLASSE CLIENT (herite de Utilisateur)
//  Concepts : heritage, tableaux, boucles, JDBC
// ============================================

import java.util.Scanner;

public class Client extends Utilisateur {

    private String[] panierNoms;
    private double[] panierPrix;
    private int nbPanier;

    public Client(String nom, String motDePasse) {
        super(nom, motDePasse);
        this.panierNoms = new String[20];
        this.panierPrix = new double[20];
        this.nbPanier   = 0;
    }

    // ---- VOIR LE CATALOGUE ----
    public void voirCatalogue(Produit[] produits, int nbProduits) {
        System.out.println("\n  ======= CATALOGUE =======");
        if (nbProduits == 0) {
            System.out.println("  Aucun produit disponible.");
        } else {
            for (int i = 0; i < nbProduits; i++) {
                System.out.println("  [" + (i + 1) + "]  " + produits[i].getNom()
                        + "   ->   " + produits[i].getPrix() + " DT"
                        + "   (stock: " + produits[i].getQuantite() + ")");
            }
        }
    }

    // ---- AJOUTER AU PANIER ----
    public void ajouterAuPanier(Produit[] produits, int nbProduits) {
        Scanner sc = new Scanner(System.in);

        voirCatalogue(produits, nbProduits);

        System.out.print("  Choisir le numero du produit : ");
        int choix = sc.nextInt();

        if (choix < 1 || choix > nbProduits) {
            System.out.println("  Numero invalide !");
            return;
        }

        Produit p = produits[choix - 1];

        if (p.getQuantite() == 0) {
            System.out.println("  Produit en rupture de stock !");
            return;
        }

        panierNoms[nbPanier] = p.getNom();
        panierPrix[nbPanier] = p.getPrix();
        nbPanier++;

        // Reduire le stock en memoire et en BD
        p.setQuantite(p.getQuantite() - 1);
        ProduitDAO.mettreAJourStock(p.getNom(), p.getQuantite());

        System.out.println("  '" + p.getNom() + "' ajoute au panier !");
    }

    // ---- VOIR LE PANIER ----
    public void voirPanier() {
        System.out.println("\n  ======= MON PANIER =======");
        if (nbPanier == 0) {
            System.out.println("  Votre panier est vide.");
            return;
        }
        double total = 0;
        for (int i = 0; i < nbPanier; i++) {
            System.out.println("  - " + panierNoms[i] + "  :  " + panierPrix[i] + " DT");
            total += panierPrix[i];
        }
        System.out.println("  --------------------------");
        System.out.println("  TOTAL : " + total + " DT");
    }

    // ---- PASSER LA COMMANDE (recu + sauvegarde BD) ----
    public void passerCommande() {
        if (nbPanier == 0) {
            System.out.println("  Panier vide ! Rien a commander.");
            return;
        }

        double total = 0;
        for (int i = 0; i < nbPanier; i++) {
            total += panierPrix[i];
        }

        // Afficher le recu
        System.out.println("\n  ╔══════════════════════════════╗");
        System.out.println("  ║           RECU               ║");
        System.out.println("  ╠══════════════════════════════╣");
        System.out.println("  ║  Client : " + getNom());
        System.out.println("  ╠══════════════════════════════╣");
        for (int i = 0; i < nbPanier; i++) {
            System.out.println("  ║  " + panierNoms[i] + "  :  " + panierPrix[i] + " DT");

            // Sauvegarder chaque article en BD
            CommandeDAO.sauvegarderCommande(getNom(), panierNoms[i], panierPrix[i]);
        }
        System.out.println("  ╠══════════════════════════════╣");
        System.out.println("  ║  TOTAL : " + total + " DT");
        System.out.println("  ║  Merci pour votre achat !    ║");
        System.out.println("  ╚══════════════════════════════╝");

        // Vider le panier
        nbPanier = 0;
    }

    // ---- MENU CLIENT ----
    public void afficherMenu() {
        System.out.println("\n  ╔══════════════════════════════╗");
        System.out.println("  ║      INTERFACE CLIENT        ║");
        System.out.println("  ╠══════════════════════════════╣");
        System.out.println("  ║  1. Voir le catalogue        ║");
        System.out.println("  ║  2. Ajouter au panier        ║");
        System.out.println("  ║  3. Voir mon panier          ║");
        System.out.println("  ║  4. Passer la commande       ║");
        System.out.println("  ║  0. Se deconnecter           ║");
        System.out.println("  ╚══════════════════════════════╝");
        System.out.print("  Votre choix : ");
    }
}
