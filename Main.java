// ============================================
//  CLASSE MAIN - Programme Principal
//  Concepts : Scanner, switch, boucles, BD
// ============================================

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.println("  Connexion a la base de donnees...");

        // ---- CHARGER LES PRODUITS DEPUIS LA BD ----
        Produit[] produits = new Produit[50];
        int nbProduits = ProduitDAO.chargerProduits(produits);
        System.out.println("  " + nbProduits + " produits charges depuis la BD.");

        // ---- CHARGER LES CLIENTS DEPUIS LA BD ----
        Client[] clients = UtilisateurDAO.chargerClients();
        System.out.println("  Clients charges depuis la BD.");

        // ---- CREATION ADMIN (depuis BD via UtilisateurDAO) ----
        Admin admin = new Admin("Admin", "admin123");

        // ---- BOUCLE PRINCIPALE ----
        boolean continuer = true;

        while (continuer) {

            System.out.println("\n  ╔══════════════════════════════════╗");
            System.out.println("  ║    SUPERMARCHE JAVA              ║");
            System.out.println("  ╠══════════════════════════════════╣");
            System.out.println("  ║  1. Connexion Admin              ║");
            System.out.println("  ║  2. Connexion Client             ║");
            System.out.println("  ║  0. Quitter                      ║");
            System.out.println("  ╚══════════════════════════════════╝");
            System.out.print("  Votre choix : ");

            int choixPrincipal = sc.nextInt();

            switch (choixPrincipal) {

                // ========== CONNEXION ADMIN ==========
                case 1:
                    System.out.print("\n  Nom       : ");
                    String nomAdmin = sc.next();
                    System.out.print("  Mot de passe : ");
                    String mdpAdmin = sc.next();

                    // Verifier dans la BD
                    String roleAdmin = UtilisateurDAO.verifierConnexion(nomAdmin, mdpAdmin);

                    if (roleAdmin != null && roleAdmin.equals("admin")) {
                        System.out.println("  Connexion Admin reussie ! Bienvenue " + nomAdmin);

                        boolean sessionAdmin = true;
                        while (sessionAdmin) {

                            admin.afficherMenu();
                            int choixAdmin = sc.nextInt();

                            switch (choixAdmin) {
                                case 1:
                                    admin.afficherProduits(produits, nbProduits);
                                    break;
                                case 2:
                                    nbProduits = admin.ajouterProduit(produits, nbProduits);
                                    break;
                                case 3:
                                    admin.modifierPrix(produits, nbProduits);
                                    break;
                                case 4:
                                    admin.voirAlertesStock(produits, nbProduits);
                                    break;
                                case 5:
                                    admin.voirCommandes();
                                    break;
                                case 0:
                                    System.out.println("  Au revoir Admin !");
                                    sessionAdmin = false;
                                    break;
                                default:
                                    System.out.println("  Choix invalide !");
                            }
                        }

                    } else {
                        System.out.println("  Nom ou mot de passe incorrect !");
                    }
                    break;

                // ========== CONNEXION CLIENT ==========
                case 2:
                    System.out.print("\n  Nom       : ");
                    String nomClient = sc.next();
                    System.out.print("  Mot de passe : ");
                    String mdpClient = sc.next();

                    // Verifier dans la BD
                    String roleClient = UtilisateurDAO.verifierConnexion(nomClient, mdpClient);

                    if (roleClient != null && roleClient.equals("client")) {
                        System.out.println("  Connexion reussie ! Bienvenue " + nomClient);

                        // Trouver le client dans le tableau
                        Client clientConnecte = null;
                        for (int i = 0; i < clients.length; i++) {
                            if (clients[i] != null && clients[i].getNom().equals(nomClient)) {
                                clientConnecte = clients[i];
                                break;
                            }
                        }

                        if (clientConnecte == null) {
                            clientConnecte = new Client(nomClient, mdpClient);
                        }

                        boolean sessionClient = true;
                        while (sessionClient) {

                            clientConnecte.afficherMenu();
                            int choixClient = sc.nextInt();

                            switch (choixClient) {
                                case 1:
                                    clientConnecte.voirCatalogue(produits, nbProduits);
                                    break;
                                case 2:
                                    clientConnecte.ajouterAuPanier(produits, nbProduits);
                                    break;
                                case 3:
                                    clientConnecte.voirPanier();
                                    break;
                                case 4:
                                    clientConnecte.passerCommande();
                                    break;
                                case 0:
                                    System.out.println("  Au revoir " + nomClient + " !");
                                    sessionClient = false;
                                    break;
                                default:
                                    System.out.println("  Choix invalide !");
                            }
                        }

                    } else {
                        System.out.println("  Nom ou mot de passe incorrect !");
                    }
                    break;

                // ========== QUITTER ==========
                case 0:
                    System.out.println("\n  Fermeture de la connexion BD...");
                    ConnexionDB.fermer();
                    System.out.println("  Merci ! A bientot !");
                    continuer = false;
                    break;

                default:
                    System.out.println("  Choix invalide !");
            }
        }

        sc.close();
    }
}
