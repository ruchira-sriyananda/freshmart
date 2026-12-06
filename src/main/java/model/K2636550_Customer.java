package model;

// Represents a customer user entity including NIC and delivery address (FR03).
public class K2636550_Customer extends K2636550_User {
    private String nic;
    private String deliveryAddress;

    public K2636550_Customer(int id, String username, String password, String name, String email, String phone, String nic, String deliveryAddress) {
        super(id, username, password, name, email, phone, K2636550_UserRole.CUSTOMER);
        this.nic = nic;
        this.deliveryAddress = deliveryAddress;
    }

    public String getNic() { return nic; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public void setNic(String nic) { this.nic = nic; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }

    @Override
    public void displayRoleMenu() {
        System.out.println("=== Customer Dashboard ===");
    }
}
