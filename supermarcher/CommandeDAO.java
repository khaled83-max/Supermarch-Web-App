import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CommandeDAO {

    public int creerCommande(int clientId, List<CommandeItem> items) {
        String sqlCommande = "INSERT INTO commandes (client_id, total) VALUES (?, ?)";
        String sqlItem = "INSERT INTO commande_items (commande_id, produit_id, quantite, prix_unitaire) VALUES (?, ?, ?, ?)";
        String sqlUpdateStock = "UPDATE produits SET quantite = quantite - ? WHERE id = ?";
        
        Connection conn = null;
        try {
            conn = ConnexionDB.getConnection();
            conn.setAutoCommit(false); // Start transaction
            
            // Calculate total
            double total = 0;
            for (CommandeItem item : items) {
                total += item.getQuantite() * item.getPrixUnitaire();
            }

            int commandeId = -1;
            try (PreparedStatement pstmtCmd = conn.prepareStatement(sqlCommande, Statement.RETURN_GENERATED_KEYS)) {
                pstmtCmd.setInt(1, clientId);
                pstmtCmd.setDouble(2, total);
                pstmtCmd.executeUpdate();
                
                try (ResultSet rs = pstmtCmd.getGeneratedKeys()) {
                    if (rs.next()) {
                        commandeId = rs.getInt(1);
                    }
                }
            }

            if (commandeId == -1) {
                conn.rollback();
                return -1;
            }

            try (PreparedStatement pstmtItem = conn.prepareStatement(sqlItem);
                 PreparedStatement pstmtStock = conn.prepareStatement(sqlUpdateStock)) {
                for (CommandeItem item : items) {
                    pstmtItem.setInt(1, commandeId);
                    pstmtItem.setInt(2, item.getProduitId());
                    pstmtItem.setInt(3, item.getQuantite());
                    pstmtItem.setDouble(4, item.getPrixUnitaire());
                    pstmtItem.executeUpdate();

                    pstmtStock.setInt(1, item.getQuantite());
                    pstmtStock.setInt(2, item.getProduitId());
                    pstmtStock.executeUpdate();
                }
            }

            conn.commit();
            return commandeId;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
        return -1;
    }

    public List<Commande> getCommandesByClient(int clientId) {
        return fetchCommandes("SELECT c.*, u.username FROM commandes c JOIN utilisateurs u ON c.client_id = u.id WHERE c.client_id = ? ORDER BY c.date_commande DESC", clientId);
    }

    public List<Commande> getAllCommandes() {
        return fetchCommandes("SELECT c.*, u.username FROM commandes c JOIN utilisateurs u ON c.client_id = u.id ORDER BY c.date_commande DESC", null);
    }

    private List<Commande> fetchCommandes(String sql, Integer clientId) {
        List<Commande> commandes = new ArrayList<>();
        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            if (clientId != null) {
                pstmt.setInt(1, clientId);
            }
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Commande c = new Commande();
                    c.setId(rs.getInt("id"));
                    c.setClientId(rs.getInt("client_id"));
                    c.setClientUsername(rs.getString("username"));
                    c.setTotal(rs.getDouble("total"));
                    c.setDateCommande(rs.getString("date_commande"));
                    c.setStatut(rs.getString("statut"));
                    c.setItems(fetchItemsForCommande(c.getId(), conn));
                    commandes.add(c);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return commandes;
    }

    private List<CommandeItem> fetchItemsForCommande(int commandeId, Connection conn) throws SQLException {
        List<CommandeItem> items = new ArrayList<>();
        String sql = "SELECT ci.*, p.nom, p.image_emoji FROM commande_items ci JOIN produits p ON ci.produit_id = p.id WHERE ci.commande_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, commandeId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    CommandeItem item = new CommandeItem();
                    item.setId(rs.getInt("id"));
                    item.setCommandeId(rs.getInt("commande_id"));
                    item.setProduitId(rs.getInt("produit_id"));
                    item.setQuantite(rs.getInt("quantite"));
                    item.setPrixUnitaire(rs.getDouble("prix_unitaire"));
                    
                    Produit p = new Produit(
                            rs.getInt("produit_id"),
                            rs.getString("nom"),
                            rs.getDouble("prix_unitaire"),
                            0, "", rs.getString("image_emoji")
                    );
                    item.setProduit(p);
                    items.add(item);
                }
            }
        }
        return items;
    }
}
