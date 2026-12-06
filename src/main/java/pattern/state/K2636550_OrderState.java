package pattern.state;

import model.K2636550_Order;
import model.K2636550_OrderStatus;

// State interface for managing order lifecycle transitions.
public interface K2636550_OrderState {
    void nextState(K2636550_Order order);
    void cancelState(K2636550_Order order);
    K2636550_OrderStatus getStatus();
}
