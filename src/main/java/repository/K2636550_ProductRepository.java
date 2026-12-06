package repository;

import model.K2636550_Product;
import model.K2636550_ProductCategory;
import model.K2636550_StockStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Handles database CRUD operations for grocery products, inventory catalog, stock, and unit tracking
public class K2636550_ProductRepository {

    // Retrieves all products from the database catalog table
    public List<K2636550_Product> findAll() {
        List<K2636550_Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products";
        try (Connection conn = K2636550_DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return products;
    }

    // Finds a specific product by its unique database ID
    public Optional<K2636550_Product> findById(int id) {
        String sql = "SELECT * FROM products WHERE id = ?";
        try (Connection conn = K2636550_DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToProduct(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    // Inserts a new product into inventory with price/stock validation and stock status evaluation
    public boolean addProduct(String name, K2636550_ProductCategory category, double price, double stock, String unit) {
        if (price <= 0 || stock < 0 || name == null || name.trim().isEmpty()) {
            return false;
        }
        // Determine stock status based on quantity (OUT_OF_STOCK, LOW_STOCK, IN_STOCK)
        K2636550_StockStatus status = stock <= 0 ? K2636550_StockStatus.OUT_OF_STOCK : (stock <= 5 ? K2636550_StockStatus.LOW_STOCK : K2636550_StockStatus.IN_STOCK);
        String sql = "INSERT INTO products (name, category, price, stock, unit, stock_status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = K2636550_DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name.trim());
            pstmt.setString(2, category.name());
            pstmt.setDouble(3, price);
            pstmt.setDouble(4, stock);
            pstmt.setString(5, unit != null ? unit : "pieces");
            pstmt.setString(6, status.name());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException ignored) {
            return false;
        }
    }

    // Updates product stock using an existing connection (used during order transactions)
    public boolean updateStock(Connection conn, int productId, double newStock) throws SQLException {
        if (newStock < 0) {
            return false;
        }
        K2636550_StockStatus status = newStock <= 0 ? K2636550_StockStatus.OUT_OF_STOCK : (newStock <= 5 ? K2636550_StockStatus.LOW_STOCK : K2636550_StockStatus.IN_STOCK);
        String sql = "UPDATE products SET stock = ?, stock_status = ? WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, newStock);
            pstmt.setString(2, status.name());
            pstmt.setInt(3, productId);
            return pstmt.executeUpdate() > 0;
        }
    }

    // Updates product stock using a standalone connection
    public boolean updateStock(int productId, double newStock) {
        try (Connection conn = K2636550_DatabaseConnection.getConnection()) {
            return updateStock(conn, productId, newStock);
        } catch (SQLException ignored) {
            return false;
        }
    }

    // Updates existing product details (name, category, price, stock, unit) in database
    public boolean updateProduct(int productId, String name, K2636550_ProductCategory category, double price, double stock, String unit) {
        if (price <= 0 || stock < 0 || name == null || name.trim().isEmpty()) {
            return false;
        }
        K2636550_StockStatus status = stock <= 0 ? K2636550_StockStatus.OUT_OF_STOCK : (stock <= 5 ? K2636550_StockStatus.LOW_STOCK : K2636550_StockStatus.IN_STOCK);
        String sql = "UPDATE products SET name = ?, category = ?, price = ?, stock = ?, unit = ?, stock_status = ? WHERE id = ?";
        try (Connection conn = K2636550_DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name.trim());
            pstmt.setString(2, category.name());
            pstmt.setDouble(3, price);
            pstmt.setDouble(4, stock);
            pstmt.setString(5, unit != null ? unit : "pieces");
            pstmt.setString(6, status.name());
            pstmt.setInt(7, productId);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException ignored) {
            return false;
        }
    }

    // Deletes a product from the inventory catalog by its ID
    public boolean deleteProduct(int productId) {
        String sql = "DELETE FROM products WHERE id = ?";
        try (Connection conn = K2636550_DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, productId);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException ignored) {
            return false;
        }
    }

    // Helper method to map SQL ResultSet row data to a Product model object
    private K2636550_Product mapResultSetToProduct(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String name = rs.getString("name");
        K2636550_ProductCategory category = K2636550_ProductCategory.valueOf(rs.getString("category"));
        double price = rs.getDouble("price");
        double stock = rs.getDouble("stock");
        String unit = rs.getString("unit");
        K2636550_StockStatus status = K2636550_StockStatus.valueOf(rs.getString("stock_status"));
        return new K2636550_Product(id, name, category, price, stock, unit, status);
    }
}
