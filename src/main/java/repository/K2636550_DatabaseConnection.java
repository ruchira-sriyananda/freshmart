package repository;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.sql.*;

// Manages SQLite database connection initialization, schema migrations, password hashing migration, and seed data.
public class K2636550_DatabaseConnection {
    private static final String DB_URL = "jdbc:sqlite:freshmart.db";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException ignored) {}
        Connection conn = DriverManager.getConnection(DB_URL);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    public static void initializeDatabase() {
        backupDatabase();

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            // Users table (including NIC and Delivery Address)
            stmt.execute("CREATE TABLE IF NOT EXISTS users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "username TEXT UNIQUE NOT NULL, " +
                    "password TEXT NOT NULL, " +
                    "name TEXT NOT NULL, " +
                    "email TEXT NOT NULL, " +
                    "phone TEXT NOT NULL, " +
                    "nic TEXT DEFAULT '', " +
                    "delivery_address TEXT DEFAULT '', " +
                    "role TEXT NOT NULL" +
                    ")");

            // Safe migration for existing DB columns
            try { stmt.execute("ALTER TABLE users ADD COLUMN nic TEXT DEFAULT ''"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE users ADD COLUMN delivery_address TEXT DEFAULT ''"); } catch (SQLException ignored) {}

            // Products table
            stmt.execute("CREATE TABLE IF NOT EXISTS products (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT NOT NULL, " +
                    "category TEXT NOT NULL, " +
                    "price REAL NOT NULL, " +
                    "stock REAL NOT NULL, " +
                    "unit TEXT DEFAULT 'pieces', " +
                    "stock_status TEXT NOT NULL" +
                    ")");

            try { stmt.execute("ALTER TABLE products ADD COLUMN unit TEXT DEFAULT 'pieces'"); } catch (SQLException ignored) {}

            // Orders table (with delivery_date column)
            stmt.execute("CREATE TABLE IF NOT EXISTS orders (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "customer_id INTEGER NOT NULL, " +
                    "total_amount REAL NOT NULL, " +
                    "delivery_date TEXT DEFAULT '', " +
                    "delivery_slot TEXT NOT NULL, " +
                    "status TEXT NOT NULL, " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "FOREIGN KEY(customer_id) REFERENCES users(id)" +
                    ")");

            try { stmt.execute("ALTER TABLE orders ADD COLUMN delivery_date TEXT DEFAULT ''"); } catch (SQLException ignored) {}

            // Order items table (with category and unit columns)
            stmt.execute("CREATE TABLE IF NOT EXISTS order_items (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "order_id INTEGER NOT NULL, " +
                    "product_id INTEGER NOT NULL, " +
                    "product_name TEXT NOT NULL, " +
                    "category TEXT DEFAULT '', " +
                    "unit_price REAL NOT NULL, " +
                    "quantity REAL NOT NULL, " +
                    "unit TEXT DEFAULT 'pieces', " +
                    "FOREIGN KEY(order_id) REFERENCES orders(id)" +
                    ")");

            try { stmt.execute("ALTER TABLE order_items ADD COLUMN category TEXT DEFAULT ''"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE order_items ADD COLUMN unit TEXT DEFAULT 'pieces'"); } catch (SQLException ignored) {}

            // Invoices table (with customer snapshot columns)
            stmt.execute("CREATE TABLE IF NOT EXISTS invoices (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "order_id INTEGER NOT NULL, " +
                    "customer_name TEXT DEFAULT '', " +
                    "customer_nic TEXT DEFAULT '', " +
                    "customer_phone TEXT DEFAULT '', " +
                    "customer_email TEXT DEFAULT '', " +
                    "customer_address TEXT DEFAULT '', " +
                    "delivery_date TEXT DEFAULT '', " +
                    "bill_details TEXT NOT NULL, " +
                    "final_amount REAL NOT NULL, " +
                    "generated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "FOREIGN KEY(order_id) REFERENCES orders(id)" +
                    ")");

            try { stmt.execute("ALTER TABLE invoices ADD COLUMN customer_name TEXT DEFAULT ''"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE invoices ADD COLUMN customer_nic TEXT DEFAULT ''"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE invoices ADD COLUMN customer_phone TEXT DEFAULT ''"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE invoices ADD COLUMN customer_email TEXT DEFAULT ''"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE invoices ADD COLUMN customer_address TEXT DEFAULT ''"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE invoices ADD COLUMN delivery_date TEXT DEFAULT ''"); } catch (SQLException ignored) {}

            // Notifications table
            stmt.execute("CREATE TABLE IF NOT EXISTS notifications (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "customer_id INTEGER NOT NULL, " +
                    "message TEXT NOT NULL, " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "FOREIGN KEY(customer_id) REFERENCES users(id)" +
                    ")");

            // Seed default admin with hashed password
            String adminHash = K2636550_PasswordHasher.hashPassword("admin123");
            try (PreparedStatement adminCheck = conn.prepareStatement("SELECT id FROM users WHERE username = 'admin'")) {
                if (!adminCheck.executeQuery().next()) {
                    try (PreparedStatement adminInsert = conn.prepareStatement(
                            "INSERT INTO users (username, password, name, email, phone, nic, delivery_address, role) VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) {
                        adminInsert.setString(1, "admin");
                        adminInsert.setString(2, adminHash);
                        adminInsert.setString(3, "System Administrator");
                        adminInsert.setString(4, "admin@freshmart.com");
                        adminInsert.setString(5, "1234567890");
                        adminInsert.setString(6, "199012345V");
                        adminInsert.setString(7, "Head Office, Colombo");
                        adminInsert.setString(8, "ADMIN");
                        adminInsert.executeUpdate();
                    }
                }
            }

            // Seed 11 realistic Sri Lankan grocery products if none exist
            try (ResultSet prodRs = stmt.executeQuery("SELECT COUNT(*) FROM products")) {
                if (prodRs.next() && prodRs.getInt(1) == 0) {
                    stmt.execute("INSERT INTO products (name, category, price, stock, unit, stock_status) VALUES " +
                            "('Red Onions', 'VEGETABLES', 350.00, 25.0, 'kg', 'IN_STOCK')," +
                            "('Carrots', 'VEGETABLES', 220.00, 40.0, 'kg', 'IN_STOCK')," +
                            "('Beans', 'VEGETABLES', 280.00, 30.0, 'kg', 'IN_STOCK')," +
                            "('Banana (Ambul)', 'FRUITS', 180.00, 50.0, 'kg', 'IN_STOCK')," +
                            "('Papaw', 'FRUITS', 200.00, 20.0, 'kg', 'IN_STOCK')," +
                            "('Fresh Milk (1L)', 'DAIRY', 380.00, 35.0, 'l', 'IN_STOCK')," +
                            "('Curd (Pot)', 'DAIRY', 250.00, 15.0, 'pack', 'IN_STOCK')," +
                            "('White Rice (Samba)', 'HOUSEHOLD', 230.00, 100.0, 'kg', 'IN_STOCK')," +
                            "('Coconut Oil (1L)', 'HOUSEHOLD', 750.00, 25.0, 'l', 'IN_STOCK')," +
                            "('Tea Leaves (400g)', 'HOUSEHOLD', 850.00, 30.0, 'pack', 'IN_STOCK')," +
                            "('Red Lentil (Parippu)', 'HOUSEHOLD', 320.00, 60.0, 'kg', 'IN_STOCK')");
                }
            }

            // Seed sample customers with hashed passwords if none exist
            try (ResultSet customerRs = stmt.executeQuery("SELECT COUNT(*) FROM users WHERE role = 'CUSTOMER'")) {
                if (customerRs.next() && customerRs.getInt(1) == 0) {
                    String samanHash = K2636550_PasswordHasher.hashPassword("saman123");
                    String nimalHash = K2636550_PasswordHasher.hashPassword("nimal123");
                    String priyaHash = K2636550_PasswordHasher.hashPassword("priya123");

                    try (PreparedStatement custStmt = conn.prepareStatement(
                            "INSERT INTO users (username, password, name, email, phone, nic, delivery_address, role) VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) {
                        
                        custStmt.setString(1, "saman"); custStmt.setString(2, samanHash); custStmt.setString(3, "Saman Perera");
                        custStmt.setString(4, "saman@gmail.com"); custStmt.setString(5, "0712345678"); custStmt.setString(6, "923456789V");
                        custStmt.setString(7, "No 12, Main Street, Colombo 01"); custStmt.setString(8, "CUSTOMER"); custStmt.executeUpdate();

                        custStmt.setString(1, "nimal"); custStmt.setString(2, nimalHash); custStmt.setString(3, "Nimal Silva");
                        custStmt.setString(4, "nimal@gmail.com"); custStmt.setString(5, "0779876543"); custStmt.setString(6, "851234568V");
                        custStmt.setString(7, "45/B, Temple Road, Kandy"); custStmt.setString(8, "CUSTOMER"); custStmt.executeUpdate();

                        custStmt.setString(1, "priya"); custStmt.setString(2, priyaHash); custStmt.setString(3, "Priya Jayasinghe");
                        custStmt.setString(4, "priya@gmail.com"); custStmt.setString(5, "0701122334"); custStmt.setString(6, "953456789V");
                        custStmt.setString(7, "88, Galle Road, Galle"); custStmt.setString(8, "CUSTOMER"); custStmt.executeUpdate();
                    }
                }
            }

            // Migrate any legacy plaintext passwords to hashed passwords
            migratePlaintextPasswords(conn);

            // Fix any delivery slots stored as display names to enum constant names
            try { stmt.execute("UPDATE orders SET delivery_slot = 'MORNING_8_12' WHERE delivery_slot LIKE '%Morning%'"); } catch (SQLException ignored) {}
            try { stmt.execute("UPDATE orders SET delivery_slot = 'AFTERNOON_12_4' WHERE delivery_slot LIKE '%Afternoon%'"); } catch (SQLException ignored) {}
            try { stmt.execute("UPDATE orders SET delivery_slot = 'EVENING_4_8' WHERE delivery_slot LIKE '%Evening%'"); } catch (SQLException ignored) {}

            // Fix any delivery dates stored with timestamp portion (strip time part)
            try { stmt.execute("UPDATE orders SET delivery_date = SUBSTR(delivery_date, 1, 10) WHERE delivery_date LIKE '% %'"); } catch (SQLException ignored) {}

            // Seed 7 days of active user activity for Saman (2), Nimal (3), and Priya (4)
            try (ResultSet ordCheck = stmt.executeQuery("SELECT COUNT(*) FROM orders WHERE id >= 1002")) {
                if (ordCheck.next() && ordCheck.getInt(1) == 0) {
                    // Order 1002 (7 days ago - Delivered - Saman)
                    stmt.execute("INSERT INTO orders (id, customer_id, total_amount, delivery_date, delivery_slot, status, created_at) VALUES (1002, 2, 4850.00, date('now', '-7 days'), 'MORNING_8_12', 'DELIVERED', datetime('now', '-7 days'))");
                    stmt.execute("INSERT INTO order_items (order_id, product_id, product_name, category, unit_price, quantity, unit) VALUES " +
                            "(1002, 1, 'Red Onions', 'VEGETABLES', 350.00, 5.0, 'kg')," +
                            "(1002, 2, 'Carrots', 'VEGETABLES', 220.00, 5.0, 'kg')," +
                            "(1002, 8, 'White Rice (Samba)', 'HOUSEHOLD', 230.00, 5.0, 'kg')");
                    stmt.execute("INSERT INTO invoices (order_id, customer_name, customer_nic, customer_phone, customer_email, customer_address, delivery_date, bill_details, final_amount, generated_at) VALUES " +
                            "(1002, 'Saman Perera', '923456789V', '0712345678', 'saman@gmail.com', 'No 12, Main Street, Colombo 01', '7 days ago', 'Product total: 5,000.00\nDiscount: -250.00\nDelivery fee: 300.00\nTax: 400.00\nFinal Payable: 4,850.00', 4850.00, datetime('now', '-7 days'))");

                    // Order 1003 (6 days ago - Delivered - Nimal)
                    stmt.execute("INSERT INTO orders (id, customer_id, total_amount, delivery_date, delivery_slot, status, created_at) VALUES (1003, 3, 3420.00, date('now', '-6 days'), 'AFTERNOON_12_4', 'DELIVERED', datetime('now', '-6 days'))");
                    stmt.execute("INSERT INTO order_items (order_id, product_id, product_name, category, unit_price, quantity, unit) VALUES " +
                            "(1003, 3, 'Beans', 'VEGETABLES', 280.00, 4.0, 'kg')," +
                            "(1003, 6, 'Fresh Milk (1L)', 'DAIRY', 380.00, 3.0, 'l')," +
                            "(1003, 10, 'Tea Leaves (400g)', 'HOUSEHOLD', 850.00, 2.0, 'pack')");
                    stmt.execute("INSERT INTO invoices (order_id, customer_name, customer_nic, customer_phone, customer_email, customer_address, delivery_date, bill_details, final_amount, generated_at) VALUES " +
                            "(1003, 'Nimal Silva', '851234568V', '0779876543', 'nimal@gmail.com', '45/B, Temple Road, Kandy', '6 days ago', 'Product total: 3,540.00\nDiscount: -170.00\nDelivery fee: 300.00\nTax: 350.00\nFinal Payable: 3,420.00', 3420.00, datetime('now', '-6 days'))");

                    // Order 1004 (5 days ago - Delivered - Priya)
                    stmt.execute("INSERT INTO orders (id, customer_id, total_amount, delivery_date, delivery_slot, status, created_at) VALUES (1004, 4, 5100.00, date('now', '-5 days'), 'EVENING_4_8', 'DELIVERED', datetime('now', '-5 days'))");
                    stmt.execute("INSERT INTO order_items (order_id, product_id, product_name, category, unit_price, quantity, unit) VALUES " +
                            "(1004, 9, 'Coconut Oil (1L)', 'HOUSEHOLD', 750.00, 3.0, 'l')," +
                            "(1004, 11, 'Red Lentil (Parippu)', 'HOUSEHOLD', 320.00, 5.0, 'kg')," +
                            "(1004, 4, 'Banana (Ambul)', 'FRUITS', 180.00, 5.0, 'kg')");
                    stmt.execute("INSERT INTO invoices (order_id, customer_name, customer_nic, customer_phone, customer_email, customer_address, delivery_date, bill_details, final_amount, generated_at) VALUES " +
                            "(1004, 'Priya Jayasinghe', '953456789V', '0701122334', 'priya@gmail.com', '88, Galle Road, Galle', '5 days ago', 'Product total: 5,250.00\nDiscount: -260.00\nDelivery fee: 300.00\nTax: 410.00\nFinal Payable: 5,100.00', 5100.00, datetime('now', '-5 days'))");

                    // Order 1005 (4 days ago - Delivered - Saman)
                    stmt.execute("INSERT INTO orders (id, customer_id, total_amount, delivery_date, delivery_slot, status, created_at) VALUES (1005, 2, 2150.00, date('now', '-4 days'), 'MORNING_8_12', 'DELIVERED', datetime('now', '-4 days'))");
                    stmt.execute("INSERT INTO order_items (order_id, product_id, product_name, category, unit_price, quantity, unit) VALUES " +
                            "(1005, 5, 'Papaw', 'FRUITS', 200.00, 3.0, 'kg')," +
                            "(1005, 7, 'Curd (Pot)', 'DAIRY', 250.00, 4.0, 'pack')");
                    stmt.execute("INSERT INTO invoices (order_id, customer_name, customer_nic, customer_phone, customer_email, customer_address, delivery_date, bill_details, final_amount, generated_at) VALUES " +
                            "(1005, 'Saman Perera', '923456789V', '0712345678', 'saman@gmail.com', 'No 12, Main Street, Colombo 01', '4 days ago', 'Product total: 1,600.00\nDiscount: -80.00\nDelivery fee: 300.00\nTax: 330.00\nFinal Payable: 2,150.00', 2150.00, datetime('now', '-4 days'))");

                    // Order 1006 (3 days ago - Out for Delivery - Nimal)
                    stmt.execute("INSERT INTO orders (id, customer_id, total_amount, delivery_date, delivery_slot, status, created_at) VALUES (1006, 3, 6200.00, date('now', '-3 days'), 'AFTERNOON_12_4', 'OUT_FOR_DELIVERY', datetime('now', '-3 days'))");
                    stmt.execute("INSERT INTO order_items (order_id, product_id, product_name, category, unit_price, quantity, unit) VALUES " +
                            "(1006, 2, 'Carrots', 'VEGETABLES', 220.00, 10.0, 'kg')," +
                            "(1006, 1, 'Red Onions', 'VEGETABLES', 350.00, 10.0, 'kg')");
                    stmt.execute("INSERT INTO invoices (order_id, customer_name, customer_nic, customer_phone, customer_email, customer_address, delivery_date, bill_details, final_amount, generated_at) VALUES " +
                            "(1006, 'Nimal Silva', '851234568V', '0779876543', 'nimal@gmail.com', '45/B, Temple Road, Kandy', '3 days ago', 'Product total: 5,700.00\nDiscount: -285.00\nDelivery fee: 300.00\nTax: 485.00\nFinal Payable: 6,200.00', 6200.00, datetime('now', '-3 days'))");

                    // Order 1007 (2 days ago - Placed - Priya)
                    stmt.execute("INSERT INTO orders (id, customer_id, total_amount, delivery_date, delivery_slot, status, created_at) VALUES (1007, 4, 3850.00, date('now', '-2 days'), 'EVENING_4_8', 'PLACED', datetime('now', '-2 days'))");
                    stmt.execute("INSERT INTO order_items (order_id, product_id, product_name, category, unit_price, quantity, unit) VALUES " +
                            "(1007, 6, 'Fresh Milk (1L)', 'DAIRY', 380.00, 5.0, 'l')," +
                            "(1007, 4, 'Banana (Ambul)', 'FRUITS', 180.00, 5.0, 'kg')");
                    stmt.execute("INSERT INTO invoices (order_id, customer_name, customer_nic, customer_phone, customer_email, customer_address, delivery_date, bill_details, final_amount, generated_at) VALUES " +
                            "(1007, 'Priya Jayasinghe', '953456789V', '0701122334', 'priya@gmail.com', '88, Galle Road, Galle', '2 days ago', 'Product total: 2,800.00\nDiscount: -140.00\nDelivery fee: 300.00\nTax: 290.00\nFinal Payable: 3,850.00', 3850.00, datetime('now', '-2 days'))");

                    // Order 1008 (Yesterday - Placed - Saman)
                    stmt.execute("INSERT INTO orders (id, customer_id, total_amount, delivery_date, delivery_slot, status, created_at) VALUES (1008, 2, 4500.00, date('now', '-1 day'), 'MORNING_8_12', 'PLACED', datetime('now', '-1 day'))");
                    stmt.execute("INSERT INTO order_items (order_id, product_id, product_name, category, unit_price, quantity, unit) VALUES " +
                            "(1008, 8, 'White Rice (Samba)', 'HOUSEHOLD', 230.00, 10.0, 'kg')," +
                            "(1008, 11, 'Red Lentil (Parippu)', 'HOUSEHOLD', 320.00, 5.0, 'kg')");
                    stmt.execute("INSERT INTO invoices (order_id, customer_name, customer_nic, customer_phone, customer_email, customer_address, delivery_date, bill_details, final_amount, generated_at) VALUES " +
                            "(1008, 'Saman Perera', '923456789V', '0712345678', 'saman@gmail.com', 'No 12, Main Street, Colombo 01', 'Yesterday', 'Product total: 3,900.00\nDiscount: -195.00\nDelivery fee: 300.00\nTax: 395.00\nFinal Payable: 4,500.00', 4500.00, datetime('now', '-1 day'))");

                    // Seed notifications across 7 days for Saman (2), Nimal (3), and Priya (4)
                    stmt.execute("INSERT INTO notifications (customer_id, message, created_at) VALUES " +
                            "(2, 'Your order #1002 has been successfully delivered.', datetime('now', '-7 days'))," +
                            "(3, 'Your order #1003 has been successfully delivered.', datetime('now', '-6 days'))," +
                            "(4, 'Your order #1004 has been successfully delivered.', datetime('now', '-5 days'))," +
                            "(2, 'Your order #1005 has been successfully delivered.', datetime('now', '-4 days'))," +
                            "(3, 'Your order #1006 is now Out for Delivery.', datetime('now', '-3 days'))," +
                            "(4, 'Your order #1007 has been placed successfully.', datetime('now', '-2 days'))," +
                            "(2, 'Your order #1008 has been placed successfully.', datetime('now', '-1 day'))");
                }
            }

        } catch (SQLException ignored) {
        }
    }

    private static void migratePlaintextPasswords(Connection conn) {
        String selectSql = "SELECT id, password FROM users WHERE password NOT LIKE '%$%'";
        String updateSql = "UPDATE users SET password = ? WHERE id = ?";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(selectSql);
             PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
            while (rs.next()) {
                int id = rs.getInt("id");
                String plain = rs.getString("password");
                String hashed = K2636550_PasswordHasher.hashPassword(plain);
                pstmt.setString(1, hashed);
                pstmt.setInt(2, id);
                pstmt.executeUpdate();
            }
        } catch (SQLException ignored) {
        }
    }

    private static void backupDatabase() {
        File dbFile = new File("freshmart.db");
        if (dbFile.exists()) {
            File backupFile = new File("freshmart_backup.db");
            try (FileInputStream fis = new FileInputStream(dbFile);
                 FileOutputStream fos = new FileOutputStream(backupFile)) {
                byte[] buffer = new byte[8192];
                int length;
                while ((length = fis.read(buffer)) > 0) {
                    fos.write(buffer, 0, length);
                }
            } catch (Exception ignored) {
            }
        }
    }
}
