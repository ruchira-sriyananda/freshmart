package pattern.observer;

import model.K2636550_Order;

// Observer interface for receiving order status update notifications.
public interface K2636550_OrderObserver {
    void update(K2636550_Order order);
}
