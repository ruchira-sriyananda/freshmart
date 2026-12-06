package model;

import pattern.observer.K2636550_CustomerObserver;
import pattern.observer.K2636550_OrderObserver;
import pattern.observer.K2636550_OrderSubject;
import pattern.state.K2636550_CancelledState;
import pattern.state.K2636550_DeliveredState;
import pattern.state.K2636550_OrderState;
import pattern.state.K2636550_OutForDeliveryState;
import pattern.state.K2636550_PlacedState;

import java.util.ArrayList;
import java.util.List;

// Represents a customer order implementing OrderSubject (Observer Pattern) and State Pattern for order lifecycle management
public class K2636550_Order implements K2636550_OrderSubject {
    private int id;
    private int customerId;
    private List<K2636550_OrderItem> items;
    private double totalAmount;
    private String deliveryDate;
    private K2636550_DeliveryTimeSlot deliverySlot;
    private K2636550_OrderStatus status;
    private K2636550_OrderState currentState;
    private String createdAt;

    private final List<K2636550_OrderObserver> observers = new ArrayList<>();

    // Constructor for creating new customer orders
    public K2636550_Order(int customerId, List<K2636550_OrderItem> items, double totalAmount, String deliveryDate, K2636550_DeliveryTimeSlot deliverySlot, K2636550_OrderStatus status) {
        this.customerId = customerId;
        this.items = items;
        this.totalAmount = totalAmount;
        this.deliveryDate = deliveryDate != null ? deliveryDate : "";
        this.deliverySlot = deliverySlot;
        this.status = status;
        setStateBasedOnStatus(status);
        registerObserver(new K2636550_CustomerObserver(customerId));
    }

    // Constructor for constructing orders retrieved from database
    public K2636550_Order(int id, int customerId, List<K2636550_OrderItem> items, double totalAmount, String deliveryDate, K2636550_DeliveryTimeSlot deliverySlot, K2636550_OrderStatus status, String createdAt) {
        this.id = id;
        this.customerId = customerId;
        this.items = items;
        this.totalAmount = totalAmount;
        this.deliveryDate = deliveryDate != null ? deliveryDate : "";
        this.deliverySlot = deliverySlot;
        this.status = status;
        this.createdAt = createdAt;
        setStateBasedOnStatus(status);
        registerObserver(new K2636550_CustomerObserver(customerId));
    }

    // Maps order status enum to State pattern concrete state instance
    private void setStateBasedOnStatus(K2636550_OrderStatus status) {
        switch (status) {
            case PLACED -> this.currentState = new K2636550_PlacedState();
            case OUT_FOR_DELIVERY -> this.currentState = new K2636550_OutForDeliveryState();
            case DELIVERED -> this.currentState = new K2636550_DeliveredState();
            case CANCELLED -> this.currentState = new K2636550_CancelledState();
        }
    }

    // Getter and setter methods for order fields
    public void setId(int id) { this.id = id; }
    public int getId() { return id; }
    public int getCustomerId() { return customerId; }
    public List<K2636550_OrderItem> getItems() { return items; }
    public double getTotalAmount() { return totalAmount; }
    public String getDeliveryDate() { return deliveryDate; }
    public K2636550_DeliveryTimeSlot getDeliverySlot() { return deliverySlot; }
    public K2636550_OrderStatus getStatus() { return status; }
    public K2636550_OrderState getCurrentState() { return currentState; }
    public String getCreatedAt() { return createdAt; }

    // Updates order status and notifies registered observers of status change
    public void setStatus(K2636550_OrderStatus status) {
        this.status = status;
        setStateBasedOnStatus(status);
        notifyObservers();
    }

    // Sets concrete state directly and updates status enum
    public void setState(K2636550_OrderState state) {
        this.currentState = state;
        this.status = state.getStatus();
    }

    // Advances order to its next state using State Pattern
    public void nextState() {
        if (currentState != null) {
            currentState.nextState(this);
        }
    }

    // Cancels order state using State Pattern
    public void cancelState() {
        if (currentState != null) {
            currentState.cancelState(this);
        }
    }

    // Registers a new observer to receive order status updates
    @Override
    public void registerObserver(K2636550_OrderObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    // Removes a registered observer
    @Override
    public void removeObserver(K2636550_OrderObserver observer) {
        observers.remove(observer);
    }

    // Notifies all registered observers of order status modifications
    @Override
    public void notifyObservers() {
        for (K2636550_OrderObserver observer : observers) {
            observer.update(this);
        }
    }

    // Returns list of attached order observers
    public List<K2636550_OrderObserver> getObservers() {
        return observers;
    }
}
