package pattern.builder;

import model.K2636550_DeliveryTimeSlot;
import model.K2636550_Order;
import model.K2636550_OrderItem;
import model.K2636550_OrderStatus;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

// Implements the Builder Pattern with pre-construction validation for Order objects
public class K2636550_OrderBuilder {
    private int customerId;
    private List<K2636550_OrderItem> items = new ArrayList<>();
    private double totalAmount;
    private String deliveryDate;
    private K2636550_DeliveryTimeSlot deliverySlot;
    private K2636550_OrderStatus status = K2636550_OrderStatus.PLACED;

    // Sets customer ID for the order
    public K2636550_OrderBuilder setCustomerId(int customerId) {
        this.customerId = customerId;
        return this;
    }

    // Sets the list of order items
    public K2636550_OrderBuilder setItems(List<K2636550_OrderItem> items) {
        this.items = items;
        return this;
    }

    // Adds an individual item to the order list
    public K2636550_OrderBuilder addItem(K2636550_OrderItem item) {
        this.items.add(item);
        return this;
    }

    // Sets total calculated amount for the order
    public K2636550_OrderBuilder setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
        return this;
    }

    // Sets scheduled delivery date
    public K2636550_OrderBuilder setDeliveryDate(String deliveryDate) {
        this.deliveryDate = deliveryDate;
        return this;
    }

    // Sets selected delivery time slot
    public K2636550_OrderBuilder setDeliverySlot(K2636550_DeliveryTimeSlot deliverySlot) {
        this.deliverySlot = deliverySlot;
        return this;
    }

    // Sets initial order status
    public K2636550_OrderBuilder setStatus(K2636550_OrderStatus status) {
        this.status = status;
        return this;
    }

    // Validates business constraints (cart empty, slot required, future date, valid status) before creating Order
    public K2636550_Order build() {
        if (customerId <= 0) {
            throw new IllegalStateException("Order validation failed: Invalid customer ID.");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalStateException("Order validation failed: Shopping cart cannot be empty.");
        }
        if (deliverySlot == null) {
            throw new IllegalStateException("Order validation failed: Delivery time slot is required.");
        }
        if (deliveryDate == null || deliveryDate.trim().isEmpty()) {
            throw new IllegalStateException("Order validation failed: Delivery date is required.");
        }

        // Validate date format and ensure delivery date is strictly in the future
        try {
            LocalDate date = LocalDate.parse(deliveryDate.trim(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            LocalDate today = LocalDate.now();
            if (date.isBefore(today)) {
                throw new IllegalStateException("Order validation failed: Past delivery dates are prohibited.");
            }
            if (date.isEqual(today)) {
                throw new IllegalStateException("Order validation failed: Same-day delivery is prohibited. Select a future delivery date.");
            }
        } catch (DateTimeParseException e) {
            throw new IllegalStateException("Order validation failed: Invalid delivery date format. Use YYYY-MM-DD.");
        }

        if (status != K2636550_OrderStatus.PLACED) {
            throw new IllegalStateException("Order validation failed: Newly created orders must begin in PLACED status.");
        }

        // Validate item quantities and unit prices
        for (K2636550_OrderItem item : items) {
            if (item.getQuantity() <= 0) {
                throw new IllegalStateException("Order validation failed: Product quantity must be greater than zero.");
            }
            if (item.getUnitPrice() < 0) {
                throw new IllegalStateException("Order validation failed: Product unit price cannot be negative.");
            }
        }

        return new K2636550_Order(customerId, items, totalAmount, deliveryDate, deliverySlot, status);
    }
}
