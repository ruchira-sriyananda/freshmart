package repository;

import model.K2636550_Invoice;

import java.sql.*;
import java.util.Optional;

// Handles database persistence and retrieval for billing invoices
public class K2636550_InvoiceRepository {

    // Saves an invoice to the database using an active transaction connection
    public void saveInvoice(Connection conn, int orderId, String customerName, String customerNic, String customerPhone, String customerEmail, String customerAddress, String deliveryDate, String billDetails, double finalAmount) throws SQLException {
        String sql = "INSERT INTO invoices (order_id, customer_name, customer_nic, customer_phone, customer_email, customer_address, delivery_date, bill_details, final_amount) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);
            pstmt.setString(2, customerName != null ? customerName : "");
            pstmt.setString(3, customerNic != null ? customerNic : "");
            pstmt.setString(4, customerPhone != null ? customerPhone : "");
            pstmt.setString(5, customerEmail != null ? customerEmail : "");
            pstmt.setString(6, customerAddress != null ? customerAddress : "");
            pstmt.setString(7, deliveryDate != null ? deliveryDate : "");
            pstmt.setString(8, billDetails);
            pstmt.setDouble(9, finalAmount);
            pstmt.executeUpdate();
        }
    }

    // Saves an invoice to the database using a standalone connection
    public void saveInvoice(int orderId, String customerName, String customerNic, String customerPhone, String customerEmail, String customerAddress, String deliveryDate, String billDetails, double finalAmount) {
        try (Connection conn = K2636550_DatabaseConnection.getConnection()) {
            saveInvoice(conn, orderId, customerName, customerNic, customerPhone, customerEmail, customerAddress, deliveryDate, billDetails, finalAmount);
        } catch (SQLException ignored) {
        }
    }

    // Retrieves a stored invoice by associated order ID
    public Optional<K2636550_Invoice> findByOrderId(int orderId) {
        String sql = "SELECT * FROM invoices WHERE order_id = ?";
        try (Connection conn = K2636550_DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return Optional.of(new K2636550_Invoice(
                        rs.getInt("id"),
                        rs.getInt("order_id"),
                        rs.getString("customer_name"),
                        rs.getString("customer_nic"),
                        rs.getString("customer_phone"),
                        rs.getString("customer_email"),
                        rs.getString("customer_address"),
                        rs.getString("delivery_date"),
                        rs.getString("bill_details"),
                        rs.getDouble("final_amount"),
                        rs.getString("generated_at")
                ));
            }
        } catch (SQLException ignored) {
        }
        return Optional.empty();
    }
}
