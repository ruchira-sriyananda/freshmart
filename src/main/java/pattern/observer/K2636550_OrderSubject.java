package pattern.observer;

// Subject interface for the Observer Pattern managing order status observers.
public interface K2636550_OrderSubject {
    void registerObserver(K2636550_OrderObserver observer);
    void removeObserver(K2636550_OrderObserver observer);
    void notifyObservers();
}
