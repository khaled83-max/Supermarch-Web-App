import java.util.LinkedHashMap;
import java.util.Map;

public class CommandeItem implements JSONUtils.ToJson {

    private int id;
    private int commandeId;
    private int produitId;
    private int quantite;
    private double prixUnitaire;
    private Produit produit; // Optional nested object

    public CommandeItem() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCommandeId() { return commandeId; }
    public void setCommandeId(int commandeId) { this.commandeId = commandeId; }

    public int getProduitId() { return produitId; }
    public void setProduitId(int produitId) { this.produitId = produitId; }

    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }

    public double getPrixUnitaire() { return prixUnitaire; }
    public void setPrixUnitaire(double prixUnitaire) { this.prixUnitaire = prixUnitaire; }

    public Produit getProduit() { return produit; }
    public void setProduit(Produit produit) { this.produit = produit; }

    @Override
    public String toJson() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", id);
        map.put("commandeId", commandeId);
        map.put("produitId", produitId);
        map.put("quantite", quantite);
        map.put("prixUnitaire", prixUnitaire);
        if (produit != null) {
            map.put("produit", produit);
        }
        return JSONUtils.mapToJson(map);
    }
}
