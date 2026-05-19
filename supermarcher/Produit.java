// ============================================
//  CLASSE PRODUIT
//  Concepts : encapsulation, getters/setters
// ============================================

public class Produit {

    // Attributs prives (encapsulation)
    private String nom;
    private double prix;
    private int quantite;

    // Constructeur
    public Produit(String nom, double prix, int quantite) {
        this.nom = nom;
        this.prix = prix;
        this.quantite = quantite;
    }

    // Getters
    public String getNom() {
        return nom;
    }

    public double getPrix() {
        return prix;
    }

    public int getQuantite() {
        return quantite;
    }

    // Setters
    public void setPrix(double prix) {
        this.prix = prix;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    // Affichage du produit
    public void afficher() {
        System.out.println("  Produit : " + nom);
        System.out.println("  Prix    : " + prix + " DT");
        System.out.println("  Stock   : " + quantite + " unites");
        System.out.println("  --------------------------------");
    }
}
