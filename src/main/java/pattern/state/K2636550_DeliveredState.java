package pattern.state;

import model.K2636550_Order;
import model.K2636550_OrderStatus;

// Represents the final Delivered state of an order.
public class K2636550_DeliveredState implements K2636550_OrderState {
    @Override
    public void nextState(K2636550_Order order) {
        System.out.println("Order is already delivered.");
    }

    @Override
    public void cancelState(K2636550_Order order) {
        System.out.println("Cannot cancel delivered order.");
    }

    @Override
    public K2636550_OrderStatus getStatus() {
        return K2636550_OrderStatus.DELIVERED;
    }
}
