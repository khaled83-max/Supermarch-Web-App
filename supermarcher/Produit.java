import java.util.LinkedHashMap;
import java.util.Map;

public class Produit implements JSONUtils.ToJson {

    private int id;
    private String nom;
    private double prix;
    private int quantite;
    private String categorie;
    private String emoji;

    // constructeur avec id pour les produits deja existant dans la base de donnee.
    public Produit(int id, String nom, double prix, int quantite, String categorie, String emoji) {
        this.id = id;
        this.nom = nom;
        this.prix = prix;
        this.quantite = quantite;
        this.categorie = categorie;
        this.emoji = emoji;
    }

    //constructeur sans id pour les nouveaux produits qui seront enregistrer pour la premiere fois dans la base de donnee.
    public Produit(String nom, double prix, int quantite, String categorie, String emoji) {
        this.nom = nom;
        this.prix = prix;
        this.quantite = quantite;
        this.categorie = categorie;
        this.emoji = emoji;
    }

    public int getId() { 
        return id; 
    }
    
    public void setId(int id) { 
        this.id = id; 
    }
    
    public String getNom() { 
        return nom;
    }
    
    public void setNom(String nom) { 
        this.nom = nom; 
    }

    public double getPrix() { 
        return prix; 
    }
    
    public void setPrix(double prix) { 
        this.prix = prix; 
    }

    public int getQuantite() { 
        return quantite; 
    }
    
    public void setQuantite(int quantite) { 
        this.quantite = quantite; 
    }

    public String getCategorie() { 
        return categorie; 
    }
    
    public void setCategorie(String categorie) { 
        this.categorie = categorie; 
    }

    public String getEmoji() { 
        return emoji; 
    }
    
    public void setEmoji(String emoji) { 
        this.emoji = emoji; 
    }

    //conversion d'un objet en json pour l'envoi de donnee au serveur http.
    @Override //de la classe JsonUtils.toJson
    public String toJson() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", id);
        map.put("nom", nom);
        map.put("prix", prix);
        map.put("quantite", quantite);
        map.put("categorie", categorie);
        map.put("emoji", emoji);
        return JSONUtils.mapToJson(map);
    }
}

// Après la conversion :
// {
//   "id": 1,                
//   "nom": "Café",          
//   "prix": 2.5,            
//   "quantite": 100,       
//   "categorie": "Boissons",
//   "emoji": "☕"            
// }