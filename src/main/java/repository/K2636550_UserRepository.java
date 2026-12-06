package repository;

import model.K2636550_Administrator;
import model.K2636550_Customer;
import model.K2636550_User;
import model.K2636550_UserRole;

import java.sql.*;
import java.util.Optional;

// Handles database operations for user accounts, credentials, and profile updates
public class K2636550_UserRepository {

    // Finds a user account by unique username
    public Optional<K2636550_User> findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection conn = K2636550_DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToUser(rs));
            }
        } catch (SQLException ignored) {
        }
        return Optional.empty();
    }

    // Finds a user account by unique user ID
    public Optional<K2636550_User> findById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection conn = K2636550_DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToUser(rs));
            }
        } catch (SQLException ignored) {
        }
        return Optional.empty();
    }

    // Registers a new user (Customer or Admin) in the database
    public boolean saveUser(String username, String password, String name, String email, String phone, String nic, String deliveryAddress, K2636550_UserRole role) {
        String sql = "INSERT INTO users (username, password, name, email, phone, nic, delivery_address, role) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = K2636550_DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, name);
            pstmt.setString(4, email);
            pstmt.setString(5, phone);
            pstmt.setString(6, nic != null ? nic : "");
            pstmt.setString(7, deliveryAddress != null ? deliveryAddress : "");
            pstmt.setString(8, role.name());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException ignored) {
            return false;
        }
    }

    // Updates existing user account details and credentials
    public boolean updateUserDetails(int userId, String username, String password, String name, String email, String phone, String nic, String deliveryAddress) {
        String sql = "UPDATE users SET username = ?, password = ?, name = ?, email = ?, phone = ?, nic = ?, delivery_address = ? WHERE id = ?";
        try (Connection conn = K2636550_DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, name);
            pstmt.setString(4, email);
            pstmt.setString(5, phone);
            pstmt.setString(6, nic != null ? nic : "");
            pstmt.setString(7, deliveryAddress != null ? deliveryAddress : "");
            pstmt.setInt(8, userId);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException ignored) {
            return false;
        }
    }

    // Maps a database ResultSet row to an Administrator or Customer object
    private K2636550_User mapResultSetToUser(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String uname = rs.getString("username");
        String pass = rs.getString("password");
        String name = rs.getString("name");
        String email = rs.getString("email");
        String phone = rs.getString("phone");
        String nic = rs.getString("nic");
        String address = rs.getString("delivery_address");
        K2636550_UserRole role = K2636550_UserRole.valueOf(rs.getString("role"));

        if (role == K2636550_UserRole.ADMIN) {
            return new K2636550_Administrator(id, uname, pass, name, email, phone);
        } else {
            return new K2636550_Customer(id, uname, pass, name, email, phone, nic, address);
        }
    }
}
