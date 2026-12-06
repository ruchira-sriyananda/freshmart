package pattern.observer;

import model.K2636550_Order;
import model.K2636550_OrderStatus;
import repository.K2636550_NotificationRepository;

import java.sql.Connection;
import java.sql.SQLException;

// Concrete customer observer handling real-time order notifications.
public class K2636550_CustomerObserver implements K2636550_OrderObserver {
    private final int customerId;
    private final K2636550_NotificationRepository notificationRepository = new K2636550_NotificationRepository();
    private Connection connection;

    public K2636550_CustomerObserver(int customerId) {
        this.customerId = customerId;
    }

    public void setConnection(Connection connection) {
        this.connection = connection;
    }

    public Connection getConnection() {
        return connection;
    }

    @Override
    public void update(K2636550_Order order) {
        if (order == null) return;
        K2636550_OrderStatus status = order.getStatus();
        if (status == null) return;

        String statusDisplay = status == K2636550_OrderStatus.OUT_FOR_DELIVERY ? "OUT FOR DELIVERY" : status.name();
        String messageText = switch (status) {
            case PLACED -> "Your order has been successfully placed.";
            case OUT_FOR_DELIVERY -> "Your order is out for delivery.";
            case DELIVERED -> "Your order has been successfully delivered.";
            case CANCELLED -> "Your order has been successfully cancelled.";
        };

        String msg;
        if (status == K2636550_OrderStatus.PLACED && order.getDeliveryDate() != null && !order.getDeliveryDate().trim().isEmpty()) {
            msg = "Order #" + order.getId() + " - " + statusDisplay + " | " + messageText + " | Delivery Date: " + order.getDeliveryDate();
        } else {
            msg = "Order #" + order.getId() + " - " + statusDisplay + " | " + messageText;
        }

        String alertMsg = "Notification: Order #" + order.getId() + " status updated to " + status;
        System.out.println("[ALERT] Customer " + customerId + " -> " + alertMsg);

        try {
            if (connection != null && !connection.isClosed()) {
                notificationRepository.saveNotification(connection, customerId, msg);
            } else {
                notificationRepository.saveNotification(customerId, msg);
            }
        } catch (SQLException e) {
            notificationRepository.saveNotification(customerId, msg);
        } finally {
            this.connection = null;
        }
    }
}

