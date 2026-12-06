package pattern.state;

import model.K2636550_Order;
import model.K2636550_OrderStatus;

// Represents the Out for Delivery state of an order.
public class K2636550_OutForDeliveryState implements K2636550_OrderState {
    @Override
    public void nextState(K2636550_Order order) {
        order.setState(new K2636550_DeliveredState());
        order.setStatus(K2636550_OrderStatus.DELIVERED);
    }

    @Override
    public void cancelState(K2636550_Order order) {
        System.out.println("Cannot cancel order that is already out for delivery.");
    }

    @Override
    public K2636550_OrderStatus getStatus() {
        return K2636550_OrderStatus.OUT_FOR_DELIVERY;
    }
}
