package model;

// Represents a registered customer entity with NIC and delivery address
public class K2636550_Customer extends K2636550_User {
    private String nic;
    private String deliveryAddress;

    // Constructor initializing customer account details including NIC and address
    public K2636550_Customer(int id, String username, String password, String name, String email, String phone, String nic, String deliveryAddress) {
        super(id, username, password, name, email, phone, K2636550_UserRole.CUSTOMER);
        this.nic = nic;
        this.deliveryAddress = deliveryAddress;
    }

    // Returns customer National Identity Card (NIC) number
    public String getNic() { return nic; }

    // Returns primary delivery address for orders
    public String getDeliveryAddress() { return deliveryAddress; }

    // Updates customer NIC number
    public void setNic(String nic) { this.nic = nic; }

    // Updates customer delivery address
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }

    // Displays the customer menu dashboard header
    @Override
    public void displayRoleMenu() {
        System.out.println("=== Customer Dashboard ===");
    }
}
