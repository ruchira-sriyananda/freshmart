package model;

// Represents a real-time notification message for order status updates
public class K2636550_Notification {
    private int id;
    private int customerId;
    private String message;
    private String createdAt;

    // Constructor initializing notification message and timestamp
    public K2636550_Notification(int id, int customerId, String message, String createdAt) {
        this.id = id;
        this.customerId = customerId;
        this.message = message;
        this.createdAt = createdAt;
    }

    // Getter methods for notification attributes
    public int getId() { return id; }
    public int getCustomerId() { return customerId; }
    public String getMessage() { return message; }
    public String getCreatedAt() { return createdAt; }
}
