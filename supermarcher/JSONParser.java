import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class JSONParser {

    public static String getString(String json, String key) {
        Pattern pattern = Pattern.compile("\"" + key + "\"\\s*:\\s*\"(.*?)\"");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    public static Integer getInt(String json, String key) {
        Pattern pattern = Pattern.compile("\"" + key + "\"\\s*:\\s*(\\d+)");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        return null;
    }

    public static Double getDouble(String json, String key) {
        Pattern pattern = Pattern.compile("\"" + key + "\"\\s*:\\s*([0-9]*\\.?[0-9]+)");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            return Double.parseDouble(matcher.group(1));
        }
        return null;
    }

    // Very naive array extraction for commande items: [{"produitId":1,"quantite":2,"prixUnitaire":1.5}, ...]
    public static List<CommandeItem> parseCommandeItems(String json) {
        List<CommandeItem> items = new ArrayList<>();
        Pattern itemPattern = Pattern.compile("\\{[^{}]+\\}");
        Matcher matcher = itemPattern.matcher(json);
        
        // Find the array part
        int start = json.indexOf("[");
        int end = json.lastIndexOf("]");
        if (start != -1 && end != -1) {
            String arrayContent = json.substring(start + 1, end);
            Matcher objMatcher = itemPattern.matcher(arrayContent);
            while (objMatcher.find()) {
                String objJson = objMatcher.group();
                CommandeItem item = new CommandeItem();
                Integer pId = getInt(objJson, "produitId");
                Integer qte = getInt(objJson, "quantite");
                Double prix = getDouble(objJson, "prixUnitaire");
                if (pId != null && qte != null && prix != null) {
                    item.setProduitId(pId);
                    item.setQuantite(qte);
                    item.setPrixUnitaire(prix);
                    items.add(item);
                }
            }
        }
        return items;
    }
}
