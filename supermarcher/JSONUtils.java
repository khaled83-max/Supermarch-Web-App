import java.util.List;
import java.util.Map;

public class JSONUtils {

    public static String escape(String input) {
        if (input == null) return "null";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < input.length(); i++) {
            char ch = input.charAt(i);
            switch (ch) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default: sb.append(ch); break;
            }
        }
        return sb.toString();
    }

    public static String quote(String input) {
        if (input == null) return "null";
        return "\"" + escape(input) + "\"";
    }

    public static String mapToJson(Map<String, Object> map) {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (!first) sb.append(",");
            sb.append(quote(entry.getKey())).append(":");
            Object value = entry.getValue();
            if (value instanceof String) {
                sb.append(quote((String) value));
            } else if (value instanceof Number || value instanceof Boolean) {
                sb.append(value);
            } else if (value == null) {
                sb.append("null");
            } else if (value instanceof Map) {
                sb.append(mapToJson((Map<String, Object>) value));
            } else if (value instanceof List) {
                sb.append(listToJson((List<?>) value));
            } else if (value instanceof ToJson) {
                sb.append(((ToJson) value).toJson());
            } else {
                sb.append(quote(value.toString()));
            }
            first = false;
        }
        sb.append("}");
        return sb.toString();
    }

    public static String listToJson(List<?> list) {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Object item : list) {
            if (!first) sb.append(",");
            if (item instanceof String) {
                sb.append(quote((String) item));
            } else if (item instanceof Number || item instanceof Boolean) {
                sb.append(item);
            } else if (item instanceof Map) {
                sb.append(mapToJson((Map<String, Object>) item));
            } else if (item instanceof List) {
                sb.append(listToJson((List<?>) item));
            } else if (item instanceof ToJson) {
                sb.append(((ToJson) item).toJson());
            } else {
                sb.append(item == null ? "null" : quote(item.toString()));
            }
            first = false;
        }
        sb.append("]");
        return sb.toString();
    }

    // Interface for objects that can convert themselves to JSON
    public interface ToJson {
        String toJson();
    }
}
