package model;

// Represents the system administrator user entity with elevated management privileges
public class K2636550_Administrator extends K2636550_User {

    // Constructor initializing administrator account details
    public K2636550_Administrator(int id, String username, String password, String name, String email, String phone) {
        super(id, username, password, name, email, phone, K2636550_UserRole.ADMIN);
    }

    // Displays the administrator dashboard header
    @Override
    public void displayRoleMenu() {
        System.out.println("=== Administrator Dashboard ===");
    }
}
