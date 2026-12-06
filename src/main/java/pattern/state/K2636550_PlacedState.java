package pattern.state;

import model.K2636550_Order;
import model.K2636550_OrderStatus;

// Represents the initial Placed state of an order.
public class K2636550_PlacedState implements K2636550_OrderState {
    @Override
    public void nextState(K2636550_Order order) {
        order.setState(new K2636550_OutForDeliveryState());
        order.setStatus(K2636550_OrderStatus.OUT_FOR_DELIVERY);
    }

    @Override
    public void cancelState(K2636550_Order order) {
        order.setState(new K2636550_CancelledState());
        order.setStatus(K2636550_OrderStatus.CANCELLED);
    }

    @Override
    public K2636550_OrderStatus getStatus() {
        return K2636550_OrderStatus.PLACED;
    }
}
