package pattern.state;

import model.K2636550_Order;
import model.K2636550_OrderStatus;

// Represents the Cancelled state of an order.
public class K2636550_CancelledState implements K2636550_OrderState {
    @Override
    public void nextState(K2636550_Order order) {
        System.out.println("Cannot transition cancelled order.");
    }

    @Override
    public void cancelState(K2636550_Order order) {
        System.out.println("Order is already cancelled.");
    }

    @Override
    public K2636550_OrderStatus getStatus() {
        return K2636550_OrderStatus.CANCELLED;
    }
}
