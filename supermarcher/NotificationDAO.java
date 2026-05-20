import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO {

    public boolean sendNotification(Notification n) {
        String sql = "INSERT INTO notifications (titre, message, client_id) VALUES (?, ?, ?)";
        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, n.getTitre());
            pstmt.setString(2, n.getMessage());
            if (n.getClientId() != null) {
                pstmt.setInt(3, n.getClientId());
            } else {
                pstmt.setNull(3, Types.INTEGER);
            }
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Notification> getNotificationsForClient(int clientId) {
        List<Notification> notifs = new ArrayList<>();
        String sql = "SELECT * FROM notifications WHERE client_id = ? OR client_id IS NULL ORDER BY created_at DESC LIMIT 50";
        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, clientId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    // Check if it's read (null client_id might need special handling for read status, 
                    // but for now we follow the schema strictly)
                    notifs.add(new Notification(
                            rs.getInt("id"),
                            rs.getString("titre"),
                            rs.getString("message"),
                            rs.getObject("client_id") != null ? rs.getInt("client_id") : null,
                            rs.getBoolean("is_read"),
                            rs.getString("created_at")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return notifs;
    }

    public boolean markAsRead(int id) {
        String sql = "UPDATE notifications SET is_read = TRUE WHERE id = ?";
        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
