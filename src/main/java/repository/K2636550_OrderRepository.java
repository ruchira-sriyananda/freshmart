package repository;

import model.K2636550_DeliveryTimeSlot;
import model.K2636550_Order;
import model.K2636550_OrderItem;
import model.K2636550_OrderStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Handles database persistence and retrieval for customer orders and order items
public class K2636550_OrderRepository {

    // Saves an order and its items in database using an active transaction connection
    public int saveOrder(Connection conn, K2636550_Order order) throws SQLException {
        String orderSql = "INSERT INTO orders (customer_id, total_amount, delivery_date, delivery_slot, status) VALUES (?, ?, ?, ?, ?)";
        String itemSql = "INSERT INTO order_items (order_id, product_id, product_name, category, unit_price, quantity, unit) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement orderStmt = conn.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
            orderStmt.setInt(1, order.getCustomerId());
            orderStmt.setDouble(2, order.getTotalAmount());
            orderStmt.setString(3, order.getDeliveryDate());
            orderStmt.setString(4, order.getDeliverySlot().name());
            orderStmt.setString(5, order.getStatus().name());
            orderStmt.executeUpdate();

            ResultSet rs = orderStmt.getGeneratedKeys();
            int orderId = -1;
            if (rs.next()) {
                orderId = rs.getInt(1);
            }

            try (PreparedStatement itemStmt = conn.prepareStatement(itemSql)) {
                for (K2636550_OrderItem item : order.getItems()) {
                    itemStmt.setInt(1, orderId);
                    itemStmt.setInt(2, item.getProductId());
                    itemStmt.setString(3, item.getProductName());
                    itemStmt.setString(4, item.getCategory() != null ? item.getCategory() : "");
                    itemStmt.setDouble(5, item.getUnitPrice());
                    itemStmt.setDouble(6, item.getQuantity());
                    itemStmt.setString(7, item.getUnit() != null ? item.getUnit() : "pieces");
                    itemStmt.addBatch();
                }
                itemStmt.executeBatch();
            }

            return orderId;
        }
    }

    // Saves an order with automatic transaction management and rollback handling
    public int saveOrder(K2636550_Order order) {
        try (Connection conn = K2636550_DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int orderId = saveOrder(conn, order);
                conn.commit();
                return orderId;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException ignored) {
            return -1;
        }
    }

    // Retrieves all orders belonging to a specific customer ID
    public List<K2636550_Order> findByCustomerId(int customerId) {
        List<K2636550_Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE customer_id = ? ORDER BY created_at DESC";
        try (Connection conn = K2636550_DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, customerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                orders.add(mapResultSetToOrder(conn, rs));
            }
        } catch (SQLException ignored) {
        }
        return orders;
    }

    // Retrieves all customer orders for administrator review
    public List<K2636550_Order> findAll() {
        List<K2636550_Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders ORDER BY created_at DESC";
        try (Connection conn = K2636550_DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                orders.add(mapResultSetToOrder(conn, rs));
            }
        } catch (SQLException ignored) {
        }
        return orders;
    }

    // Finds a specific order by its unique ID
    public Optional<K2636550_Order> findById(int orderId) {
        String sql = "SELECT * FROM orders WHERE id = ?";
        try (Connection conn = K2636550_DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToOrder(conn, rs));
            }
        } catch (SQLException ignored) {
        }
        return Optional.empty();
    }

    // Updates order status using an active transaction connection
    public boolean updateOrderStatus(Connection conn, int orderId, K2636550_OrderStatus status) throws SQLException {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status.name());
            pstmt.setInt(2, orderId);
            return pstmt.executeUpdate() > 0;
        }
    }

    // Updates order status using a standalone connection
    public boolean updateOrderStatus(int orderId, K2636550_OrderStatus status) {
        try (Connection conn = K2636550_DatabaseConnection.getConnection()) {
            return updateOrderStatus(conn, orderId, status);
        } catch (SQLException ignored) {
            return false;
        }
    }

    // Maps a database ResultSet row to an Order object with associated OrderItem children
    private K2636550_Order mapResultSetToOrder(Connection conn, ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int customerId = rs.getInt("customer_id");
        double totalAmount = rs.getDouble("total_amount");
        String deliveryDate = rs.getString("delivery_date");
        K2636550_DeliveryTimeSlot slot = K2636550_DeliveryTimeSlot.valueOf(rs.getString("delivery_slot"));
        K2636550_OrderStatus status = K2636550_OrderStatus.valueOf(rs.getString("status"));
        String createdAt = rs.getString("created_at");

        List<K2636550_OrderItem> items = new ArrayList<>();
        String itemSql = "SELECT * FROM order_items WHERE order_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(itemSql)) {
            pstmt.setInt(1, id);
            ResultSet itemRs = pstmt.executeQuery();
            while (itemRs.next()) {
                items.add(new K2636550_OrderItem(
                        itemRs.getInt("id"),
                        itemRs.getInt("product_id"),
                        itemRs.getString("product_name"),
                        itemRs.getString("category"),
                        itemRs.getDouble("unit_price"),
                        itemRs.getDouble("quantity"),
                        itemRs.getString("unit")
                ));
            }
        }

        return new K2636550_Order(id, customerId, items, totalAmount, deliveryDate, slot, status, createdAt);
    }
}
