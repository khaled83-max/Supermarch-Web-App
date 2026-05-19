import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        System.out.println("  Connexion a la base de donnees...");

        Produit[] produits = new Produit[50];
        int nbProduits = ProduitDAO.chargerProduits(produits);
        System.out.println("  " + nbProduits + " produits charges depuis la BD.");

        Client[] clients = UtilisateurDAO.chargerClients();
        System.out.println("  Clients charges depuis la BD.");

        LoginUI loginUI = new LoginUI();
        Admin admin = new Admin("Admin", "admin123");

        boolean continuer = true;

        while (continuer) {
            SessionManager.Session session = loginUI.showLoginScreen();

            if (session == null) {
                continuer = false;
                break;
            }

            String username = session.getUsername();
            String role = session.getRole();

            if (role.equals("admin")) {
                nbProduits = handleAdminSession(admin, produits, nbProduits, loginUI);
            } else if (role.equals("client")) {
                Client clientConnecte = findClient(clients, username);
                if (clientConnecte == null) {
                    clientConnecte = new Client(username, "");
                }
                handleClientSession(clientConnecte, produits, nbProduits, loginUI);
            }
        }

        System.out.println("\n  Fermeture de la connexion BD...");
        ConnexionDB.fermer();
        System.out.println("  Merci ! A bientot !");
    }

    private static int handleAdminSession(Admin admin, Produit[] produits, int nbProduits, LoginUI loginUI) {
        Scanner sc = new Scanner(System.in);
        boolean sessionActive = true;

        while (sessionActive) {
            admin.afficherMenu();
            try {
                int choix = Integer.parseInt(sc.nextLine().trim());
                switch (choix) {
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
                        loginUI.showLogoutMessage(admin.getNom());
                        sessionActive = false;
                        break;
                    default:
                        System.out.println("  Choix invalide !");
                }
            } catch (NumberFormatException e) {
                System.out.println("  Veuillez entrer un nombre valide.");
            }
        }
        return nbProduits;
    }

    private static void handleClientSession(Client client, Produit[] produits, int nbProduits, LoginUI loginUI) {
        Scanner sc = new Scanner(System.in);
        boolean sessionActive = true;

        while (sessionActive) {
            client.afficherMenu();
            try {
                int choix = Integer.parseInt(sc.nextLine().trim());
                switch (choix) {
                    case 1:
                        client.voirCatalogue(produits, nbProduits);
                        break;
                    case 2:
                        client.ajouterAuPanier(produits, nbProduits);
                        break;
                    case 3:
                        client.voirPanier();
                        break;
                    case 4:
                        client.passerCommande();
                        break;
                    case 0:
                        loginUI.showLogoutMessage(client.getNom());
                        sessionActive = false;
                        break;
                    default:
                        System.out.println("  Choix invalide !");
                }
            } catch (NumberFormatException e) {
                System.out.println("  Veuillez entrer un nombre valide.");
            }
        }
    }

    private static Client findClient(Client[] clients, String username) {
        for (Client client : clients) {
            if (client != null && client.getNom().equals(username)) {
                return client;
            }
        }
        return null;
    }
}
