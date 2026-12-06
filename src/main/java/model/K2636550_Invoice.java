package model;

// Represents a generated billing invoice for an order with customer and billing details
public class K2636550_Invoice {
    private int id;
    private int orderId;
    private String customerName;
    private String customerNic;
    private String customerPhone;
    private String customerEmail;
    private String customerAddress;
    private String deliveryDate;
    private String billDetails;
    private double finalAmount;
    private String generatedAt;

    // Constructor initializing complete invoice details
    public K2636550_Invoice(int id, int orderId, String customerName, String customerNic, String customerPhone, String customerEmail, String customerAddress, String deliveryDate, String billDetails, double finalAmount, String generatedAt) {
        this.id = id;
        this.orderId = orderId;
        this.customerName = customerName != null ? customerName : "";
        this.customerNic = customerNic != null ? customerNic : "";
        this.customerPhone = customerPhone != null ? customerPhone : "";
        this.customerEmail = customerEmail != null ? customerEmail : "";
        this.customerAddress = customerAddress != null ? customerAddress : "";
        this.deliveryDate = deliveryDate != null ? deliveryDate : "";
        this.billDetails = billDetails != null ? billDetails : "";
        this.finalAmount = finalAmount;
        this.generatedAt = generatedAt;
    }

    // Getter methods for invoice properties
    public int getId() { return id; }
    public int getOrderId() { return orderId; }
    public String getCustomerName() { return customerName; }
    public String getCustomerNic() { return customerNic; }
    public String getCustomerPhone() { return customerPhone; }
    public String getCustomerEmail() { return customerEmail; }
    public String getCustomerAddress() { return customerAddress; }
    public String getDeliveryDate() { return deliveryDate; }
    public String getBillDetails() { return billDetails; }
    public double getFinalAmount() { return finalAmount; }
    public String getGeneratedAt() { return generatedAt; }
}
