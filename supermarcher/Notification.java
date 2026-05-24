import java.util.LinkedHashMap;
import java.util.Map;

public class Notification implements JSONUtils.ToJson {

    private int id;
    private String titre;
    private String message;
    private Integer clientId;
    private boolean isRead;
    private String createdAt;

    public Notification(int id, String titre, String message, Integer clientId, boolean isRead, String createdAt) {
        this.id = id;
        this.titre = titre;
        this.message = message;
        this.clientId = clientId;
        this.isRead = isRead;
        this.createdAt = createdAt;
    }

    public Notification(String titre, String message, Integer clientId) {
        this.titre = titre;
        this.message = message;
        this.clientId = clientId;
        this.isRead = false;
    }

    public int getId() { 
        return id; 
    }
    public String getTitre() { 
        return titre; 
    }
    public String getMessage() { 
        return message; 
    }
    public Integer getClientId() { 
        return clientId; 
    }
    public boolean isRead() { 
        return isRead; 
    }
    public String getCreatedAt() { 
        return createdAt; 
    }

    @Override
    public String toJson() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", id);
        map.put("titre", titre);
        map.put("message", message);
        map.put("clientId", clientId);
        map.put("isRead", isRead);
        map.put("createdAt", createdAt);
        return JSONUtils.mapToJson(map);
    }
}
