import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Commande implements JSONUtils.ToJson {

    private int id;
    private int clientId;
    private String clientUsername;
    private double total;
    private String dateCommande;
    private String statut;
    private List<CommandeItem> items;

    public Commande() {}

    public int getId() { 
        return id; 
    }
    
    public void setId(int id) { 
        this.id = id; 
    }

    public int getClientId() { 
        return clientId; 
    }
    
    public void setClientId(int clientId) { 
        this.clientId = clientId; 
    }

    public String getClientUsername() { 
        return clientUsername; 
    }
    
    public void setClientUsername(String clientUsername) { 
        this.clientUsername = clientUsername; 
    }

    public double getTotal() { 
        return total; 
    }
    
    public void setTotal(double total) { 
        this.total = total; 
    }

    public String getDateCommande() { 
        return dateCommande; 
    }
    
    public void setDateCommande(String dateCommande) { 
        this.dateCommande = dateCommande; 
    }

    public String getStatut() { 
        return statut; 
    }
    
    public void setStatut(String statut) { 
        this.statut = statut; 
    }

    public List<CommandeItem> getItems() { 
        return items; 
    }
    
    public void setItems(List<CommandeItem> items) { 
        this.items = items; 
    }

    @Override //de la classe JsonUtils.ToJson
    public String toJson() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", id);
        map.put("clientId", clientId);
        if (clientUsername != null) map.put("client", clientUsername);
        map.put("total", total);
        map.put("date", dateCommande);
        map.put("statut", statut);
        if (items != null) {
            map.put("items", items);
        }
        return JSONUtils.mapToJson(map);
    }
}
