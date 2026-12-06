package repository;

import model.K2636550_Notification;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Handles database persistence and retrieval for customer notification logs
public class K2636550_NotificationRepository {

    // Saves a notification using an active transaction connection
    public void saveNotification(Connection conn, int customerId, String message) throws SQLException {
        String sql = "INSERT INTO notifications (customer_id, message) VALUES (?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, customerId);
            pstmt.setString(2, message);
            pstmt.executeUpdate();
        }
    }

    // Saves a notification using a standalone database connection
    public void saveNotification(int customerId, String message) {
        try (Connection conn = K2636550_DatabaseConnection.getConnection()) {
            saveNotification(conn, customerId, message);
        } catch (SQLException ignored) {
        }
    }

    // Retrieves all notification messages for a specific customer ordered by date
    public List<K2636550_Notification> findByCustomerId(int customerId) {
        List<K2636550_Notification> list = new ArrayList<>();
        String sql = "SELECT * FROM notifications WHERE customer_id = ? ORDER BY created_at DESC, id DESC";
        try (Connection conn = K2636550_DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, customerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(new K2636550_Notification(
                        rs.getInt("id"),
                        rs.getInt("customer_id"),
                        rs.getString("message"),
                        rs.getString("created_at")
                ));
            }
        } catch (SQLException ignored) {
        }
        return list;
    }
}
