// ============================================
//  CLASSE UTILISATEUR (classe mere)
//  Concepts : encapsulation, classe de base
// ============================================

public class Utilisateur {

    // Attributs
    private String nom;
    private String motDePasse;

    // Constructeur
    public Utilisateur(String nom, String motDePasse) {
        this.nom = nom;
        this.motDePasse = motDePasse;
    }

    // Getters
    public String getNom() {
        return nom;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    // Methode de connexion
    public boolean seConnecter(String mdp) {
        if (this.motDePasse.equals(mdp)) {
            System.out.println("  Connexion reussie ! Bienvenue " + nom);
            return true;
        } else {
            System.out.println("  Mot de passe incorrect !");
            return false;
        }
    }
}
