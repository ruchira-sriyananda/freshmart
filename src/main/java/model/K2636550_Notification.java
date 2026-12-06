package model;

// Represents a real-time notification sent to a customer regarding order status changes.
public class K2636550_Notification {
    private int id;
    private int customerId;
    private String message;
    private String createdAt;

    public K2636550_Notification(int id, int customerId, String message, String createdAt) {
        this.id = id;
        this.customerId = customerId;
        this.message = message;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public int getCustomerId() { return customerId; }
    public String getMessage() { return message; }
    public String getCreatedAt() { return createdAt; }
}
