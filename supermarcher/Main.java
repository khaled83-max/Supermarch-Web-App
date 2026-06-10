import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;u
import java.util.Map;

public class Main {

    private static final int PORT = 8081;
    private static ProditDAO produitDAO = new ProduitDAO();
    private static CommandeDAO commandeDAO = new CommandeDAO();
    private static LoginService loginService = new LoginService();
    private static NotificationDAO notificationDAO = new NotificationDAO();
    private static ClientDAO clientDAO = new ClientDAO();

    public static void main(String[] args) throws Exception {
        // Ensure connection works
        ConnexionDB.getConnection();

        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        // API Endpoints
        server.createContext("/api/produits", new ProduitsHandler());
        server.createContext("/api/admin/login", new AdminLoginHandler());
        server.createContext("/api/client/login", new ClientLoginHandler());
        server.createContext("/api/client/register", new ClientRegisterHandler());
        server.createContext("/api/commande", new CommandeHandler());
        server.createContext("/api/commandes/me", new CommandesClientHandler());
        server.createContext("/api/commandes", new CommandesAdminHandler());
        
        server.createContext("/api/clients", new ClientsHandler());
        server.createContext("/api/admin/notifications", new AdminNotificationsHandler());
        server.createContext("/api/client/notifications", new ClientNotificationsHandler());

        // Static file serving (catch-all for root)
        server.createContext("/", new StaticFileHandler());

        server.setExecutor(null);
        server.start();
        System.out.println("Serveur demarre sur le port " + PORT);
    }

    private static void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String getBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    static class ProduitsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();

            if ("GET".equals(method)) {
                List<Produit> produits = produitDAO.getAllProduits();
                sendResponse(exchange, 200, JSONUtils.listToJson(produits));
            } else if ("POST".equals(method)) {
                String body = getBody(exchange);
                String nom = JSONParser.getString(body, "nom");
                Double prix = JSONParser.getDouble(body, "prix");
                Integer quantite = JSONParser.getInt(body, "quantite");
                String categorie = JSONParser.getString(body, "categorie");
                String emoji = JSONParser.getString(body, "emoji");
                if (categorie == null) categorie = "Autre";
                if (emoji == null) emoji = "📦";

                if (nom != null && prix != null && quantite != null) {
                    Produit p = new Produit(nom, prix, quantite, categorie, emoji);
                    boolean success = produitDAO.ajouterProduit(p);
                    sendResponse(exchange, success ? 201 : 500, "{\"success\":" + success + "}");
                } else {
                    sendResponse(exchange, 400, "{\"error\":\"Missing fields\"}");
                }
            } else if ("PUT".equals(method)) {
                // /api/produits/{id}
                String[] parts = path.split("/");
                if (parts.length == 4) {
                    try {
                        int id = Integer.parseInt(parts[3]);
                        String body = getBody(exchange);
                        Double prix = JSONParser.getDouble(body, "prix");
                        Integer quantite = JSONParser.getInt(body, "quantite");
                        
                        boolean success = false;
                        if (prix != null) success = produitDAO.updatePrix(id, prix);
                        if (quantite != null) success = produitDAO.updateQuantite(id, quantite);
                        
                        sendResponse(exchange, success ? 200 : 400, "{\"success\":" + success + "}");
                    } catch (NumberFormatException e) {
                        sendResponse(exchange, 400, "{\"error\":\"Invalid ID\"}");
                    }
                }
            } else if ("DELETE".equals(method)) {
                String[] parts = path.split("/");
                if (parts.length == 4) {
                    try {
                        int id = Integer.parseInt(parts[3]);
                        boolean success = produitDAO.supprimerProduit(id);
                        sendResponse(exchange, success ? 200 : 400, "{\"success\":" + success + "}");
                    } catch (NumberFormatException e) {
                        sendResponse(exchange, 400, "{\"error\":\"Invalid ID\"}");
                    }
                }
            } else {
                sendResponse(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
            }
        }
    }

    // === Admin Login: POST /api/admin/login ===
    static class AdminLoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                String body = getBody(exchange);
                String username = JSONParser.getString(body, "username");
                String password = JSONParser.getString(body, "password");

                Utilisateur u = loginService.loginAdmin(username, password);
                if (u != null) {
                    Map<String, Object> resp = new HashMap<>();
                    resp.put("success", true);
                    resp.put("id", u.getId());
                    resp.put("username", u.getUsername());
                    resp.put("role", "admin");
                    sendResponse(exchange, 200, JSONUtils.mapToJson(resp));
                } else {
                    sendResponse(exchange, 401, "{\"success\":false,\"error\":\"Identifiants incorrects\"}");
                }
            } else {
                sendResponse(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
            }
        }
    }

    // === Client Login: POST /api/client/login ===
    static class ClientLoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                String body = getBody(exchange);
                String username = JSONParser.getString(body, "username");
                String password = JSONParser.getString(body, "password");

                Utilisateur u = loginService.loginClient(username, password);
                if (u != null) {
                    Map<String, Object> resp = new HashMap<>();
                    resp.put("success", true);
                    resp.put("id", u.getId());
                    resp.put("username", u.getUsername());
                    resp.put("role", "client");
                    sendResponse(exchange, 200, JSONUtils.mapToJson(resp));
                } else {
                    sendResponse(exchange, 401, "{\"success\":false,\"error\":\"Identifiants incorrects\"}");
                }
            } else {
                sendResponse(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
            }
        }
    }

    // === Client Register: POST /api/client/register ===
    static class ClientRegisterHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                String body = getBody(exchange);
                String username = JSONParser.getString(body, "username");
                String password = JSONParser.getString(body, "password");

                if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
                    sendResponse(exchange, 400, "{\"success\":false,\"error\":\"Champs requis manquants\"}");
                    return;
                }

                boolean success = loginService.registerClient(username.trim(), password);
                if (success) {
                    sendResponse(exchange, 201, "{\"success\":true}");
                } else {
                    sendResponse(exchange, 400, "{\"success\":false,\"error\":\"Ce nom d'utilisateur existe deja\"}");
                }
            } else {
                sendResponse(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
            }
        }
    }

    static class CommandeHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                String body = getBody(exchange);
                Integer clientId = JSONParser.getInt(body, "clientId");
                List<CommandeItem> items = JSONParser.parseCommandeItems(body);

                if (clientId != null && !items.isEmpty()) {
                    int id = commandeDAO.creerCommande(clientId, items);
                    if (id != -1) {
                        sendResponse(exchange, 201, "{\"success\":true,\"commandeId\":" + id + "}");
                    } else {
                        sendResponse(exchange, 500, "{\"success\":false,\"error\":\"Server error\"}");
                    }
                } else {
                    sendResponse(exchange, 400, "{\"success\":false,\"error\":\"Invalid payload\"}");
                }
            }
        }
    }

    static class CommandesAdminHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("GET".equals(exchange.getRequestMethod())) {
                List<Commande> commandes = commandeDAO.getAllCommandes();
                sendResponse(exchange, 200, JSONUtils.listToJson(commandes));
            }
        }
    }

    static class CommandesClientHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("GET".equals(exchange.getRequestMethod())) {
                String query = exchange.getRequestURI().getQuery();
                int clientId = -1;
                if (query != null && query.contains("clientId=")) {
                    try {
                        String idStr = query.split("clientId=")[1].split("&")[0];
                        clientId = Integer.parseInt(idStr);
                    } catch (Exception e) {}
                }
                
                if (clientId != -1) {
                    List<Commande> commandes = commandeDAO.getCommandesByClient(clientId);
                    sendResponse(exchange, 200, JSONUtils.listToJson(commandes));
                } else {
                    sendResponse(exchange, 400, "{\"error\":\"Missing clientId\"}");
                }
            }
        }
    }

    static class ClientsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("GET".equals(exchange.getRequestMethod())) {
                List<Utilisateur> clients = clientDAO.getAllClients();
                sendResponse(exchange, 200, JSONUtils.listToJson(clients));
            } else {
                sendResponse(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
            }
        }
    }

    static class AdminNotificationsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                String body = getBody(exchange);
                String titre = JSONParser.getString(body, "titre");
                String message = JSONParser.getString(body, "message");
                Integer clientId = JSONParser.getInt(body, "clientId");

                if (titre != null && message != null) {
                    Notification n = new Notification(titre, message, clientId);
                    boolean success = notificationDAO.sendNotification(n);
                    sendResponse(exchange, success ? 201 : 500, "{\"success\":" + success + "}");
                } else {
                    sendResponse(exchange, 400, "{\"error\":\"Missing fields\"}");
                }
            } else {
                sendResponse(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
            }
        }
    }

    static class ClientNotificationsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();

            if ("GET".equals(method)) {
                String query = exchange.getRequestURI().getQuery();
                int clientId = -1;
                if (query != null && query.contains("clientId=")) {
                    try {
                        String idStr = query.split("clientId=")[1].split("&")[0];
                        clientId = Integer.parseInt(idStr);
                    } catch (Exception e) {}
                }
                
                if (clientId != -1) {
                    List<Notification> notifs = notificationDAO.getNotificationsForClient(clientId);
                    sendResponse(exchange, 200, JSONUtils.listToJson(notifs));
                } else {
                    sendResponse(exchange, 400, "{\"error\":\"Missing clientId\"}");
                }
            } else if ("PUT".equals(method)) {
                // Handle /api/client/notifications/{id}/read
                String[] parts = path.split("/");
                if (parts.length >= 5 && "read".equals(parts[4])) {
                    try {
                        int id = Integer.parseInt(parts[3]);
                        boolean success = notificationDAO.markAsRead(id);
                        sendResponse(exchange, success ? 200 : 400, "{\"success\":" + success + "}");
                    } catch (NumberFormatException e) {
                        sendResponse(exchange, 400, "{\"error\":\"Invalid ID\"}");
                    }
                } else {
                    sendResponse(exchange, 400, "{\"error\":\"Invalid path\"}");
                }
            } else {
                sendResponse(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
            }
        }
    }

    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) {
                path = "/index.html";
            }
            
            // Prevent directory traversal
            path = path.replace("..", "");
            
            File file = new File(System.getProperty("user.dir") + path);
            if (!file.exists()) {
                // If launched from IntelliJ project root, look inside the supermarcher folder
                file = new File(System.getProperty("user.dir") + "/supermarcher" + path);
            }
            if (file.exists() && !file.isDirectory()) {
                String mime = Files.probeContentType(file.toPath());
                if (path.endsWith(".css")) mime = "text/css";
                else if (path.endsWith(".js")) mime = "application/javascript";
                else if (path.endsWith(".html")) mime = "text/html";
                
                if (mime != null) exchange.getResponseHeaders().set("Content-Type", mime);
                
                exchange.sendResponseHeaders(200, file.length());
                try (OutputStream os = exchange.getResponseBody();
                     FileInputStream fs = new FileInputStream(file)) {
                    final byte[] buffer = new byte[0x10000];
                    int count = 0;
                    while ((count = fs.read(buffer)) >= 0) {
                        os.write(buffer,0,count);
                    }
                }
            } else {
                String resp = "404 Not Found";
                exchange.sendResponseHeaders(404, resp.length());
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(resp.getBytes());
                }
            }
        }
    }
}
