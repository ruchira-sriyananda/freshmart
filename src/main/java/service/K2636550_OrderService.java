package service;

import model.*;
import pattern.builder.K2636550_OrderBuilder;
import pattern.decorator.K2636550_BillComponent;
import pattern.observer.K2636550_CustomerObserver;
import pattern.observer.K2636550_OrderObserver;
import repository.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;

// Manages order placement transactions, builder pattern construction, inventory deduction/restoration, and state transitions.
public class K2636550_OrderService {
    private final K2636550_OrderRepository orderRepository = new K2636550_OrderRepository();
    private final K2636550_ProductRepository productRepository = new K2636550_ProductRepository();
    private final K2636550_UserRepository userRepository = new K2636550_UserRepository();
    private final K2636550_InvoiceRepository invoiceRepository = new K2636550_InvoiceRepository();
    private final K2636550_NotificationRepository notificationRepository = new K2636550_NotificationRepository();
    private final K2636550_BillingService billingService = new K2636550_BillingService();

    // Places a new customer order wrapped in a single atomic SQL transaction.
    public int placeOrder(int customerId, List<K2636550_OrderItem> items, String deliveryDate, K2636550_DeliveryTimeSlot slot) {
        // Build product category map for category strategies and billing
        Map<Integer, K2636550_ProductCategory> categoryMap = new HashMap<>();
        for (K2636550_OrderItem item : items) {
            Optional<K2636550_Product> prodOpt = productRepository.findById(item.getProductId());
            if (prodOpt.isEmpty()) {
                throw new IllegalStateException("Product #" + item.getProductId() + " not found.");
            }
            K2636550_Product prod = prodOpt.get();
            if (prod.getStockStatus() != K2636550_StockStatus.IN_STOCK) {
                throw new IllegalStateException("Product " + prod.getName() + " is " + prod.getStockStatus() + " and cannot be ordered.");
            }
            categoryMap.put(item.getProductId(), prod.getCategory());
        }

        // Validate category minimum order values
        Optional<String> minOrderError = billingService.validateMinimumOrderValues(items, categoryMap);
        if (minOrderError.isPresent()) {
            throw new IllegalStateException(minOrderError.get());
        }

        // Calculate bill using Strategy & Decorator patterns
        K2636550_BillComponent bill = billingService.generateBillForItems(items, categoryMap);

        // Build Order using Builder pattern with pre-construction validation
        K2636550_Order order = new K2636550_OrderBuilder()
                .setCustomerId(customerId)
                .setItems(items)
                .setTotalAmount(bill.getCost())
                .setDeliveryDate(deliveryDate)
                .setDeliverySlot(slot)
                .setStatus(K2636550_OrderStatus.PLACED)
                .build();

        // Fetch customer details for invoice snapshot
        Optional<K2636550_User> userOpt = userRepository.findById(customerId);
        if (userOpt.isEmpty()) {
            throw new IllegalStateException("Customer account not found.");
        }
        K2636550_User user = userOpt.get();

        // Execute atomic database transaction
        try (Connection conn = K2636550_DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Revalidate stock availability and deduct inventory
                for (K2636550_OrderItem item : items) {
                    Optional<K2636550_Product> prodOpt = productRepository.findById(item.getProductId());
                    if (prodOpt.isEmpty() || prodOpt.get().getStock() < item.getQuantity()) {
                        throw new IllegalStateException("Insufficient stock available for " + item.getProductName());
                    }
                    K2636550_Product prod = prodOpt.get();
                    productRepository.updateStock(conn, prod.getId(), prod.getStock() - item.getQuantity());
                }

                // Save Order and Order Items
                int orderId = orderRepository.saveOrder(conn, order);
                if (orderId <= 0) {
                    throw new SQLException("Failed to persist order record.");
                }
                order.setId(orderId);

                // Save Invoice
                invoiceRepository.saveInvoice(
                        conn, orderId, user.getName(), user.getNic(), user.getPhone(), user.getEmail(), user.getDeliveryAddress(),
                        deliveryDate, bill.getDescription(), bill.getCost()
                );

                // Trigger and persist initial placement notification via Observer pattern
                for (K2636550_OrderObserver obs : order.getObservers()) {
                    if (obs instanceof K2636550_CustomerObserver custObs) {
                        custObs.setConnection(conn);
                    }
                }
                order.notifyObservers();

                conn.commit();
                return orderId;
            } catch (Exception e) {
                conn.rollback();
                throw new RuntimeException(e.getMessage(), e);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database transaction failure during order placement.", e);
        }
    }

    // Cancels a customer order with ownership verification and stock restoration.
    public boolean cancelOrder(int customerId, int orderId) {
        Optional<K2636550_Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isEmpty()) {
            throw new IllegalStateException("Order #" + orderId + " not found.");
        }

        K2636550_Order order = orderOpt.get();

        // Verify customer ownership
        if (order.getCustomerId() != customerId) {
            throw new SecurityException("Unauthorized: You can only cancel your own orders.");
        }

        // Only PLACED orders can be cancelled
        if (order.getStatus() != K2636550_OrderStatus.PLACED) {
            if (order.getStatus() == K2636550_OrderStatus.CANCELLED) {
                throw new IllegalStateException("Order #" + orderId + " is already cancelled.");
            } else {
                throw new IllegalStateException("Failed to cancel Order #" + orderId + ". Order may already be out for delivery or delivered.");
            }
        }

        // Execute atomic database transaction
        try (Connection conn = K2636550_DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Attach active transaction connection to customer observer
                for (K2636550_OrderObserver obs : order.getObservers()) {
                    if (obs instanceof K2636550_CustomerObserver custObs) {
                        custObs.setConnection(conn);
                    }
                }

                // Perform State pattern transition
                order.cancelState();
                if (order.getStatus() != K2636550_OrderStatus.CANCELLED) {
                    conn.rollback();
                    return false; // Transition rejected (e.g. OUT_FOR_DELIVERY or DELIVERED)
                }

                // Update status in orders table
                orderRepository.updateOrderStatus(conn, orderId, K2636550_OrderStatus.CANCELLED);

                // Restore product stock in inventory
                for (K2636550_OrderItem item : order.getItems()) {
                    Optional<K2636550_Product> prodOpt = productRepository.findById(item.getProductId());
                    if (prodOpt.isPresent()) {
                        K2636550_Product prod = prodOpt.get();
                        double restoredStock = prod.getStock() + item.getQuantity();
                        productRepository.updateStock(conn, prod.getId(), restoredStock);
                    }
                }

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                return false;
            }
        } catch (SQLException e) {
            return false;
        }
    }

    // Updates order status by Administrator using strict State pattern transitions.
    public boolean updateOrderStatusByAdmin(int orderId, K2636550_OrderStatus targetStatus) {
        Optional<K2636550_Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isEmpty()) {
            return false;
        }

        K2636550_Order order = orderOpt.get();
        K2636550_OrderStatus currentStatus = order.getStatus();

        // Execute atomic database transaction
        try (Connection conn = K2636550_DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Attach active transaction connection to customer observer
                for (K2636550_OrderObserver obs : order.getObservers()) {
                    if (obs instanceof K2636550_CustomerObserver custObs) {
                        custObs.setConnection(conn);
                    }
                }

                // Execute State pattern transitions strictly
                if (targetStatus == K2636550_OrderStatus.OUT_FOR_DELIVERY) {
                    if (currentStatus == K2636550_OrderStatus.PLACED) {
                        order.nextState();
                    }
                } else if (targetStatus == K2636550_OrderStatus.DELIVERED) {
                    if (currentStatus == K2636550_OrderStatus.OUT_FOR_DELIVERY) {
                        order.nextState();
                    }
                } else if (targetStatus == K2636550_OrderStatus.CANCELLED) {
                    if (currentStatus == K2636550_OrderStatus.PLACED) {
                        order.cancelState();
                    }
                }

                // Verify transition succeeded
                if (order.getStatus() != targetStatus) {
                    conn.rollback();
                    return false; // Transition rejected
                }

                orderRepository.updateOrderStatus(conn, orderId, targetStatus);

                // If admin cancelled the order, restore inventory stock
                if (targetStatus == K2636550_OrderStatus.CANCELLED) {
                    for (K2636550_OrderItem item : order.getItems()) {
                        Optional<K2636550_Product> prodOpt = productRepository.findById(item.getProductId());
                        if (prodOpt.isPresent()) {
                            K2636550_Product prod = prodOpt.get();
                            productRepository.updateStock(conn, prod.getId(), prod.getStock() + item.getQuantity());
                        }
                    }
                }

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                return false;
            }
        } catch (SQLException e) {
            return false;
        }
    }

    public List<K2636550_Order> getOrdersByCustomer(int customerId) {
        return orderRepository.findByCustomerId(customerId);
    }

    public List<K2636550_Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Optional<K2636550_Order> getOrderById(int orderId) {
        return orderRepository.findById(orderId);
    }

    // Deprecated status update helper delegating to admin status update
    public void updateOrderStatus(int orderId, K2636550_OrderStatus status) {
        updateOrderStatusByAdmin(orderId, status);
    }
}
