package model;

// Abstract base class representing system users with shared credentials and profile details
public abstract class K2636550_User {
    protected int id;
    protected String username;
    protected String password;
    protected String name;
    protected String email;
    protected String phone;
    protected String nic = "";
    protected String deliveryAddress = "";
    protected K2636550_UserRole role;

    // Constructor initializing shared user attributes
    public K2636550_User(int id, String username, String password, String name, String email, String phone, K2636550_UserRole role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.role = role;
    }

    // Getter methods for user attributes
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getNic() { return nic; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public K2636550_UserRole getRole() { return role; }

    // Setter methods for user profile updates
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setNic(String nic) { this.nic = nic; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }

    // Abstract method to display role-specific menu
    public abstract void displayRoleMenu();
}
