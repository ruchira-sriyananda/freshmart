package view;

import model.*;
import repository.K2636550_InvoiceRepository;
import repository.K2636550_NotificationRepository;
import service.K2636550_AuthenticationService;
import service.K2636550_BillingService;
import service.K2636550_OrderService;
import service.K2636550_ProductService;

import java.util.*;

// Manages customer dashboard operations, product browsing, cumulative cart management, checkout, and order history.
public class K2636550_CustomerMenu {
    private final K2636550_Customer customer;
    private final Scanner scanner;
    private final K2636550_ProductService productService = new K2636550_ProductService();
    private final K2636550_OrderService orderService = new K2636550_OrderService();
    private final K2636550_AuthenticationService authService = new K2636550_AuthenticationService();
    private final K2636550_NotificationRepository notificationRepository = new K2636550_NotificationRepository();
    private final K2636550_InvoiceRepository invoiceRepository = new K2636550_InvoiceRepository();
    private final K2636550_BillingService billingService = new K2636550_BillingService();

    public K2636550_CustomerMenu(K2636550_Customer customer, Scanner scanner) {
        this.customer = customer;
        this.scanner = scanner;
    }

    public void show() {
        while (true) {
            K2636550_ConsoleTheme.printMainHeader("CUSTOMER DASHBOARD - " + customer.getName().toUpperCase());
            K2636550_ConsoleTheme.printOption(1, "Browse & Search Products");
            K2636550_ConsoleTheme.printOption(2, "View My Orders & Invoices");
            K2636550_ConsoleTheme.printOption(3, "Cancel Order");
            K2636550_ConsoleTheme.printOption(4, "View My Notifications");
            K2636550_ConsoleTheme.printOption(5, "Update Customer Profile & Credentials");
            K2636550_ConsoleTheme.printOption(6, "Logout");
            System.out.println(K2636550_ConsoleTheme.BRIGHT_BLACK + "----------------------------------------------------" + K2636550_ConsoleTheme.RESET);

            int choice;
            try {
                choice = K2636550_InputValidator.getValidInt(scanner, "Enter your choice: ");
            } catch (K2636550_BackException e) {
                K2636550_ConsoleTheme.printInfo("Returning to Main Menu...");
                return;
            }

            try {
                switch (choice) {
                    case 1 -> browseAndOrder();
                    case 2 -> viewMyOrders();
                    case 3 -> cancelOrder();
                    case 4 -> viewNotifications();
                    case 5 -> updateCustomerProfile();
                    case 6 -> {
                        K2636550_ConsoleTheme.printInfo("Logging out from Customer account.");
                        return;
                    }
                    default -> K2636550_ConsoleTheme.printError("Invalid choice. Please select 1-6.");
                }
            } catch (K2636550_BackException e) {
                K2636550_ConsoleTheme.printInfo("Returning to Customer Dashboard...");
            }
        }
    }

    // Manages customer catalog browsing, cumulative cart management, and order checkout
    private void browseAndOrder() {
        List<K2636550_Product> allProducts = productService.getAllProducts();
        if (allProducts.isEmpty()) {
            K2636550_ConsoleTheme.printWarning("No products available at the moment.");
            return;
        }

        List<K2636550_OrderItem> cart = new ArrayList<>();

        while (true) {
            K2636550_ConsoleTheme.printSectionHeader("BROWSE & SEARCH PRODUCTS");
            System.out.println("View Mode: [1] All Products | [2] Filter by Category | [3] Search by Name or ID");
            int mode = K2636550_InputValidator.getValidIntRange(scanner, "Select option (1-3): ", 1, 3);

            List<K2636550_Product> products = allProducts;
            if (mode == 2) {
                System.out.println("Categories: [1] VEGETABLES | [2] FRUITS | [3] DAIRY | [4] HOUSEHOLD");
                int catChoice = K2636550_InputValidator.getValidIntRange(scanner, "Select Category (1-4): ", 1, 4);
                K2636550_ProductCategory targetCat = switch (catChoice) {
                    case 1 -> K2636550_ProductCategory.VEGETABLES;
                    case 2 -> K2636550_ProductCategory.FRUITS;
                    case 3 -> K2636550_ProductCategory.DAIRY;
                    case 4 -> K2636550_ProductCategory.HOUSEHOLD;
                    default -> throw new IllegalStateException("Unexpected category: " + catChoice);
                };
                products = allProducts.stream().filter(p -> p.getCategory() == targetCat).toList();
            } else if (mode == 3) {
                String query = K2636550_InputValidator.getValidString(scanner, "Enter product name or ID to search: ").toLowerCase();
                products = allProducts.stream().filter(p -> p.getName().toLowerCase().contains(query) || String.valueOf(p.getId()).equals(query)).toList();
            }

            if (products.isEmpty()) {
                K2636550_ConsoleTheme.printWarning("No products found matching your search or category.");
                continue;
            }

            System.out.println(K2636550_ConsoleTheme.BOLD + K2636550_ConsoleTheme.BRIGHT_CYAN +
                    String.format("%-5s | %-20s | %-15s | %-12s | %-12s | %-10s | %-14s", "ID", "Name", "Category", "Price", "Unit", "Stock", "Status") +
                    K2636550_ConsoleTheme.RESET);
            System.out.println(K2636550_ConsoleTheme.BRIGHT_BLACK + "------------------------------------------------------------------------------------------------------------" + K2636550_ConsoleTheme.RESET);
            for (K2636550_Product p : products) {
                String statusBadge = K2636550_ConsoleTheme.formatStockStatus(p.getStockStatus().name());
                String paddedStatus = K2636550_ConsoleTheme.padRightVisible(statusBadge, 14);
                String priceStr = String.format("%.2f LKR", p.getPrice());
                String unitStr = "per 1 " + p.getUnit();
                String stockStr = String.format("%.1f", p.getStock());
                System.out.printf("%-5d | %-20s | %-15s | %-12s | %-12s | %-10s | %s\n",
                        p.getId(), p.getName(), p.getCategory(), priceStr, unitStr, stockStr, paddedStatus);
            }

            System.out.println("\n" + K2636550_ConsoleTheme.BOLD + K2636550_ConsoleTheme.BRIGHT_YELLOW + "[CART] Shopping Cart Items: " + cart.size() + K2636550_ConsoleTheme.RESET);
            K2636550_ConsoleTheme.printOption(1, "Add Product to Cart");
            K2636550_ConsoleTheme.printOption(2, "Checkout & Place Order");
            K2636550_ConsoleTheme.printOption(3, "Return to Customer Menu");

            int choice = K2636550_InputValidator.getValidIntRange(scanner, "Enter choice: ", 1, 3);
            if (choice == 1) {
                int prodId = K2636550_InputValidator.getValidInt(scanner, "Enter Product ID: ");
                Optional<K2636550_Product> prodOpt = productService.getProductById(prodId);
                if (prodOpt.isPresent()) {
                    K2636550_Product p = prodOpt.get();
                    if (p.getStockStatus() != K2636550_StockStatus.IN_STOCK) {
                        K2636550_ConsoleTheme.printError("Product is Low Stock or Out of Stock and cannot be ordered!");
                        continue;
                    }

                    double newQty = K2636550_InputValidator.getValidPositiveDouble(scanner, "Enter quantity (in " + p.getUnit() + ", e.g. 1.5 or 5.0): ");

                    // Cumulative quantity check against cart
                    double existingQtyInCart = 0.0;
                    for (K2636550_OrderItem item : cart) {
                        if (item.getProductId() == p.getId()) {
                            existingQtyInCart += item.getQuantity();
                        }
                    }

                    double totalCumulativeQty = existingQtyInCart + newQty;
                    if (totalCumulativeQty > p.getStock()) {
                        K2636550_ConsoleTheme.printError(String.format("Cumulative cart quantity (%.1f %s) exceeds available stock (%.1f %s).",
                                totalCumulativeQty, p.getUnit(), p.getStock(), p.getUnit()));
                        continue;
                    }

                    cart.add(new K2636550_OrderItem(p.getId(), p.getName(), p.getCategory().name(), p.getPrice(), newQty, p.getUnit()));
                    System.out.printf("Added %.1f %s of %s to cart. Subtotal: %.2f LKR\n",
                            newQty, p.getUnit(), p.getName(), p.getPrice() * newQty);
                } else {
                    K2636550_ConsoleTheme.printError("Product not found with ID " + prodId);
                }
            } else if (choice == 2) {
                if (cart.isEmpty()) {
                    K2636550_ConsoleTheme.printWarning("Your cart is empty! Add items before checkout.");
                    continue;
                }

                K2636550_ConsoleTheme.printSectionHeader("DELIVERY SCHEDULING");
                String deliveryDate = K2636550_InputValidator.getValidFutureDate(scanner, "Enter Delivery Date (YYYY-MM-DD, e.g. 2026-04-15): ");

                System.out.println("\n" + K2636550_ConsoleTheme.BRIGHT_CYAN + "Delivery Time Slots:" + K2636550_ConsoleTheme.RESET);
                K2636550_ConsoleTheme.printOption(1, "08:00 AM - 12:00 PM (MORNING)");
                K2636550_ConsoleTheme.printOption(2, "12:00 PM - 04:00 PM (AFTERNOON)");
                K2636550_ConsoleTheme.printOption(3, "04:00 PM - 08:00 PM (EVENING)");
                int slotChoice = K2636550_InputValidator.getValidIntRange(scanner, "Select slot (1-3): ", 1, 3);
                K2636550_DeliveryTimeSlot slot = switch (slotChoice) {
                    case 1 -> K2636550_DeliveryTimeSlot.MORNING_8_12;
                    case 2 -> K2636550_DeliveryTimeSlot.AFTERNOON_12_4;
                    case 3 -> K2636550_DeliveryTimeSlot.EVENING_4_8;
                    default -> throw new IllegalStateException("Unexpected slot: " + slotChoice);
                };

                Map<Integer, K2636550_ProductCategory> categoryMap = new HashMap<>();
                for (K2636550_OrderItem item : cart) {
                    Optional<K2636550_Product> prodOpt = productService.getProductById(item.getProductId());
                    if (prodOpt.isPresent()) {
                        categoryMap.put(item.getProductId(), prodOpt.get().getCategory());
                    } else {
                        categoryMap.put(item.getProductId(), K2636550_ProductCategory.VEGETABLES);
                    }
                }

                K2636550_BillingService.MinimumOrderValidationReport valReport = billingService.validateMinimumOrders(cart, categoryMap);
                K2636550_ConsoleTheme.printMinimumOrderValidation(valReport);

                if (!valReport.isValid()) {
                    K2636550_ConsoleTheme.printOption(1, "Return to Shopping Cart");
                    K2636550_ConsoleTheme.printOption(2, "Cancel Checkout");
                    System.out.println(K2636550_ConsoleTheme.BRIGHT_CYAN + "=".repeat(68) + K2636550_ConsoleTheme.RESET);

                    int valChoice = K2636550_InputValidator.getValidIntRange(scanner, "Enter choice (1-2): ", 1, 2);
                    if (valChoice == 1) {
                        K2636550_ConsoleTheme.printInfo("Returning to shopping cart...");
                        continue;
                    } else {
                        K2636550_ConsoleTheme.printInfo("Checkout cancelled.");
                        return;
                    }
                }

                K2636550_BillingService.K2636550_BillingReport report = billingService.generateBillingReport(cart, categoryMap);

                // Print Professional Billing Summary
                K2636550_ConsoleTheme.printBillingSummary(
                        customer.getName(),
                        deliveryDate,
                        slot.getDisplayName(),
                        report,
                        cart
                );

                System.out.println("\n" + K2636550_ConsoleTheme.BOLD + K2636550_ConsoleTheme.BRIGHT_YELLOW + "CHECKOUT OPTIONS:" + K2636550_ConsoleTheme.RESET);
                K2636550_ConsoleTheme.printOption(1, "Confirm and Place Order");
                K2636550_ConsoleTheme.printOption(2, "Return to Shopping Cart");
                K2636550_ConsoleTheme.printOption(3, "Cancel Checkout");

                int checkoutChoice = K2636550_InputValidator.getValidIntRange(scanner, "Enter your choice: ", 1, 3);
                if (checkoutChoice == 1) {
                    try {
                        int orderId = orderService.placeOrder(customer.getId(), cart, deliveryDate, slot);
                        if (orderId > 0) {
                            K2636550_ConsoleTheme.printSuccess("Order placed successfully! Order ID: #" + orderId);
                            Optional<K2636550_Invoice> invOpt = invoiceRepository.findByOrderId(orderId);
                            String invoiceId = invOpt.isPresent() ? "INV-00" + invOpt.get().getId() : "INV-00" + orderId;
                            String generatedDate = invOpt.isPresent() ? invOpt.get().getGeneratedAt() : java.time.LocalDate.now().toString();

                            K2636550_ConsoleTheme.printCustomerInvoice(
                                    invoiceId,
                                    String.valueOf(orderId),
                                    generatedDate,
                                    "PLACED",
                                    customer.getName(),
                                    String.format("%03d", customer.getId()),
                                    customer.getNic(),
                                    customer.getPhone(),
                                    customer.getEmail(),
                                    customer.getDeliveryAddress(),
                                    deliveryDate,
                                    slot.getDisplayName(),
                                    cart,
                                    report
                            );
                            return;
                        } else {
                            K2636550_ConsoleTheme.printError("Failed to place order.");
                        }
                    } catch (Exception e) {
                        K2636550_ConsoleTheme.printError("Order placement failed: " + e.getMessage());
                    }
                } else if (checkoutChoice == 2) {
                    K2636550_ConsoleTheme.printInfo("Returning to shopping cart...");
                    continue;
                } else {
                    K2636550_ConsoleTheme.printInfo("Checkout cancelled.");
                    return;
                }
            } else if (choice == 3) {
                return;
            }
        }
    }

    // Displays order history and detailed invoice views for the logged-in customer
    private void viewMyOrders() {
        while (true) {
            K2636550_ConsoleTheme.printSectionHeader("MY ORDERS & INVOICES");
            List<K2636550_Order> orders = orderService.getOrdersByCustomer(customer.getId());
            if (orders.isEmpty()) {
                K2636550_ConsoleTheme.printInfo("You have no past or current orders.");
                return;
            }

            int tableWidth = 98;
            String tableLine = "=".repeat(tableWidth);
            String tableThinLine = "-".repeat(tableWidth);

            System.out.println(K2636550_ConsoleTheme.BRIGHT_GREEN + tableLine + K2636550_ConsoleTheme.RESET);
            System.out.println(K2636550_ConsoleTheme.BOLD + K2636550_ConsoleTheme.BRIGHT_WHITE + K2636550_ConsoleTheme.centerText("YOUR ORDER HISTORY", tableWidth) + K2636550_ConsoleTheme.RESET);
            System.out.println(K2636550_ConsoleTheme.BRIGHT_GREEN + tableLine + K2636550_ConsoleTheme.RESET);
            System.out.printf(K2636550_ConsoleTheme.BOLD + K2636550_ConsoleTheme.BRIGHT_CYAN + "%-10s | %-20s | %-26s | %-16s | %s\n" + K2636550_ConsoleTheme.RESET,
                    "Order ID", "Delivery Date", "Delivery Slot", "Total Amount", "Status");
            System.out.println(K2636550_ConsoleTheme.BRIGHT_BLACK + tableThinLine + K2636550_ConsoleTheme.RESET);

            for (K2636550_Order o : orders) {
                String statusBadge = K2636550_ConsoleTheme.formatOrderStatus(o.getStatus().name());
                String totalStr = String.format("LKR %,.2f", o.getTotalAmount());
                String slotStr = o.getDeliverySlot() != null ? o.getDeliverySlot().getDisplayName() : "Standard";
                String dateStr = (o.getDeliveryDate() == null || o.getDeliveryDate().isEmpty()) ? "N/A" : o.getDeliveryDate();
                System.out.printf("%-10d | %-20s | %-26s | %-16s | %s\n",
                        o.getId(), dateStr, slotStr, totalStr, statusBadge);
            }
            System.out.println(K2636550_ConsoleTheme.BRIGHT_GREEN + tableLine + K2636550_ConsoleTheme.RESET);

            int selectedOrderId = K2636550_InputValidator.getValidInt(scanner, "Enter Order ID to view details (0 to return): ");
            if (selectedOrderId == 0) {
                return;
            }

            Optional<K2636550_Order> selectedOrderOpt = orders.stream().filter(o -> o.getId() == selectedOrderId).findFirst();
            if (selectedOrderOpt.isEmpty()) {
                K2636550_ConsoleTheme.printError("Order #" + selectedOrderId + " not found in your orders or unauthorised access.");
                System.out.println("\nPress Enter to continue...");
                scanner.nextLine();
                continue;
            }

            K2636550_Order o = selectedOrderOpt.get();

            // Security check: verify ownership
            if (o.getCustomerId() != customer.getId()) {
                K2636550_ConsoleTheme.printError("Security Error: Unauthorised access to order belonging to another customer.");
                System.out.println("\nPress Enter to continue...");
                scanner.nextLine();
                continue;
            }

            Optional<K2636550_Invoice> invOpt = invoiceRepository.findByOrderId(o.getId());
            String invoiceId = invOpt.isPresent() ? "INV-00" + invOpt.get().getId() : "INV-00" + o.getId();
            String originalCustomerName = invOpt.isPresent() && !invOpt.get().getCustomerName().isEmpty() ? invOpt.get().getCustomerName() : customer.getName();

            // Order Details Menu loop
            while (true) {
                int width = 64;
                String line = "=".repeat(width);
                String dash = "-".repeat(width);

                System.out.println(K2636550_ConsoleTheme.BRIGHT_GREEN + line + K2636550_ConsoleTheme.RESET);
                System.out.println(K2636550_ConsoleTheme.centerText("FRESHMART GROCERY DELIVERY", width));
                System.out.println(K2636550_ConsoleTheme.centerText("ORDER DETAILS", width));
                System.out.println(K2636550_ConsoleTheme.BRIGHT_GREEN + line + K2636550_ConsoleTheme.RESET);
                System.out.println();
                System.out.printf("Order ID        : %d\n", o.getId());
                System.out.printf("Customer Name   : %s\n", originalCustomerName);
                System.out.printf("Delivery Date   : %s\n", o.getDeliveryDate());
                System.out.printf("Delivery Slot   : %s\n", o.getDeliverySlot().getDisplayName());
                System.out.printf("Order Status    : %s\n", o.getStatus().name());
                System.out.printf("Invoice ID      : %s\n", invoiceId);
                System.out.printf("Total Amount    : LKR %.2f\n", o.getTotalAmount());
                System.out.println();
                System.out.println(dash);
                K2636550_ConsoleTheme.printOption(1, "View Billing Summary");
                K2636550_ConsoleTheme.printOption(2, "View Customer Invoice");
                K2636550_ConsoleTheme.printOption(3, "Return to Order History");
                K2636550_ConsoleTheme.printOption(0, "Return to Customer Dashboard");
                System.out.println(dash);

                int detailChoice;
                try {
                    detailChoice = K2636550_InputValidator.getValidInt(scanner, "Enter your choice: ");
                } catch (K2636550_BackException e) {
                    break;
                }

                List<K2636550_OrderItem> items = o.getItems();
                if (items == null || items.isEmpty()) {
                    items = List.of(new K2636550_OrderItem(0, "Order Items Total", "VEGETABLES", o.getTotalAmount(), 1.0, "item"));
                }

                Map<Integer, K2636550_ProductCategory> categoryMap = new HashMap<>();
                for (K2636550_OrderItem item : items) {
                    try {
                        categoryMap.put(item.getProductId(), K2636550_ProductCategory.valueOf(item.getCategory().toUpperCase()));
                    } catch (Exception e) {
                        categoryMap.put(item.getProductId(), K2636550_ProductCategory.VEGETABLES);
                    }
                }

                K2636550_BillingService.K2636550_BillingReport report = billingService.generateBillingReport(items, categoryMap);
                if (report.getFinalAmount() <= 0.0 && o.getTotalAmount() > 0.0) {
                    report = billingService.generateFallbackReport(o.getTotalAmount());
                }

                if (detailChoice == 1) {
                    K2636550_ConsoleTheme.printBillingSummary(
                            originalCustomerName,
                            o.getDeliveryDate(),
                            o.getDeliverySlot().getDisplayName(),
                            report,
                            items
                    );
                    System.out.println("\n" + K2636550_ConsoleTheme.BOLD + "Press Enter to return to Order Details menu..." + K2636550_ConsoleTheme.RESET);
                    scanner.nextLine();
                } else if (detailChoice == 2) {
                    String generatedDate = invOpt.isPresent() ? invOpt.get().getGeneratedAt() : o.getCreatedAt();
                    K2636550_ConsoleTheme.printCustomerInvoice(
                            invoiceId,
                            String.valueOf(o.getId()),
                            generatedDate,
                            o.getStatus().name(),
                            originalCustomerName,
                            String.format("%03d", customer.getId()),
                            customer.getNic(),
                            customer.getPhone(),
                            customer.getEmail(),
                            customer.getDeliveryAddress(),
                            o.getDeliveryDate(),
                            o.getDeliverySlot().getDisplayName(),
                            items,
                            report
                    );
                    System.out.println("\n" + K2636550_ConsoleTheme.BOLD + "Press Enter to return to Order Details menu..." + K2636550_ConsoleTheme.RESET);
                    scanner.nextLine();
                } else if (detailChoice == 3) {
                    break; // Return to Order History list
                } else if (detailChoice == 0) {
                    return; // Return to Customer Dashboard
                } else {
                    K2636550_ConsoleTheme.printError("Invalid choice. Please select 0, 1, 2, or 3.");
                    System.out.println("\nPress Enter to continue...");
                    scanner.nextLine();
                }
            }
        }
    }

    // Prompts customer to cancel an order in PLACED status
    private void cancelOrder() {
        K2636550_ConsoleTheme.printSectionHeader("CANCEL ORDER");
        List<K2636550_Order> orders = orderService.getOrdersByCustomer(customer.getId());
        if (orders.isEmpty()) {
            K2636550_ConsoleTheme.printInfo("You have no past or current orders.");
            return;
        }

        int tableWidth = 98;
        String tableLine = "=".repeat(tableWidth);
        String tableThinLine = "-".repeat(tableWidth);

        System.out.println(K2636550_ConsoleTheme.BRIGHT_GREEN + tableLine + K2636550_ConsoleTheme.RESET);
        System.out.println(K2636550_ConsoleTheme.BOLD + K2636550_ConsoleTheme.BRIGHT_WHITE + K2636550_ConsoleTheme.centerText("YOUR ORDER HISTORY", tableWidth) + K2636550_ConsoleTheme.RESET);
        System.out.println(K2636550_ConsoleTheme.BRIGHT_GREEN + tableLine + K2636550_ConsoleTheme.RESET);
        System.out.printf(K2636550_ConsoleTheme.BOLD + K2636550_ConsoleTheme.BRIGHT_CYAN + "%-10s | %-20s | %-26s | %-16s | %s\n" + K2636550_ConsoleTheme.RESET,
                "Order ID", "Delivery Date", "Delivery Slot", "Total Amount", "Status");
        System.out.println(K2636550_ConsoleTheme.BRIGHT_BLACK + tableThinLine + K2636550_ConsoleTheme.RESET);

        for (K2636550_Order o : orders) {
            String statusBadge = K2636550_ConsoleTheme.formatOrderStatus(o.getStatus().name());
            String totalStr = String.format("LKR %,.2f", o.getTotalAmount());
            String slotStr = o.getDeliverySlot() != null ? o.getDeliverySlot().getDisplayName() : "Standard";
            String dateStr = (o.getDeliveryDate() == null || o.getDeliveryDate().isEmpty()) ? "N/A" : o.getDeliveryDate();
            System.out.printf("%-10d | %-20s | %-26s | %-16s | %s\n",
                    o.getId(), dateStr, slotStr, totalStr, statusBadge);
        }
        System.out.println(K2636550_ConsoleTheme.BRIGHT_GREEN + tableLine + K2636550_ConsoleTheme.RESET);

        int orderId = K2636550_InputValidator.getValidInt(scanner, "Enter Order ID to cancel (0 to return): ");
        if (orderId == 0) {
            return;
        }

        try {
            boolean success = orderService.cancelOrder(customer.getId(), orderId);
            if (success) {
                K2636550_ConsoleTheme.printSuccess("Order #" + orderId + " cancelled successfully! Product stock has been restored to inventory.");
            } else {
                K2636550_ConsoleTheme.printError("Failed to cancel Order #" + orderId + ". Order may already be out for delivery or delivered.");
            }
        } catch (SecurityException e) {
            K2636550_ConsoleTheme.printError("Security Error: " + e.getMessage());
        } catch (IllegalStateException e) {
            K2636550_ConsoleTheme.printError(e.getMessage());
        }
    }

    // Displays real-time order status notifications received by the customer
    private void viewNotifications() {
        int width = 60;
        String line = "=".repeat(width);
        String dash = "-".repeat(width);

        System.out.println("\n" + K2636550_ConsoleTheme.BRIGHT_CYAN + line + K2636550_ConsoleTheme.RESET);
        System.out.println(K2636550_ConsoleTheme.BOLD + K2636550_ConsoleTheme.BRIGHT_CYAN +
                K2636550_ConsoleTheme.centerText("FRESHMART GROCERY DELIVERY", width) + K2636550_ConsoleTheme.RESET);
        System.out.println(K2636550_ConsoleTheme.BOLD + K2636550_ConsoleTheme.BRIGHT_CYAN +
                K2636550_ConsoleTheme.centerText("MY NOTIFICATIONS", width) + K2636550_ConsoleTheme.RESET);
        System.out.println(K2636550_ConsoleTheme.BRIGHT_CYAN + line + K2636550_ConsoleTheme.RESET);
        System.out.println();

        List<K2636550_Notification> notifications = notificationRepository.findByCustomerId(customer.getId());
        if (notifications.isEmpty()) {
            K2636550_ConsoleTheme.printInfo("No notifications found.");
            System.out.println();
            System.out.println(K2636550_ConsoleTheme.BRIGHT_CYAN + line + K2636550_ConsoleTheme.RESET);
            return;
        }

        for (K2636550_Notification n : notifications) {
            displayFormattedNotificationCard(n, dash);
        }

        System.out.println(K2636550_ConsoleTheme.BOLD + K2636550_ConsoleTheme.BRIGHT_YELLOW +
                "Total Notifications: " + notifications.size() + K2636550_ConsoleTheme.RESET);
        System.out.println();
        System.out.println(K2636550_ConsoleTheme.BRIGHT_CYAN + line + K2636550_ConsoleTheme.RESET);
    }

    private void displayFormattedNotificationCard(K2636550_Notification n, String dash) {
        String msgStr = n.getMessage() != null ? n.getMessage() : "";
        String orderIdStr = "";
        String statusStr = "";
        String statusDisplay = "";
        String messageText = "";
        String deliveryDate = "";

        if (msgStr.contains("|")) {
            String[] parts = msgStr.split("\\|");
            if (parts.length >= 1) {
                String headerPart = parts[0].trim();
                if (headerPart.contains("#")) {
                    orderIdStr = headerPart.substring(headerPart.indexOf("#") + 1).split(" ")[0].trim();
                }
                if (headerPart.contains("-")) {
                    statusDisplay = headerPart.substring(headerPart.indexOf("-") + 1).trim();
                    statusStr = statusDisplay.replace(" ", "_");
                }
            }
            if (parts.length >= 2) {
                messageText = parts[1].trim();
            }
            if (parts.length >= 3) {
                String ddPart = parts[2].trim();
                if (ddPart.toLowerCase().startsWith("delivery date:")) {
                    deliveryDate = ddPart.substring("delivery date:".length()).trim();
                } else {
                    deliveryDate = ddPart;
                }
            }
        } else {
            // Fallback parser for legacy notification strings
            if (msgStr.contains("#")) {
                int hashIdx = msgStr.indexOf("#");
                StringBuilder sb = new StringBuilder();
                for (int i = hashIdx + 1; i < msgStr.length(); i++) {
                    char c = msgStr.charAt(i);
                    if (Character.isDigit(c)) {
                        sb.append(c);
                    } else if (sb.length() > 0) {
                        break;
                    }
                }
                orderIdStr = sb.toString();
            }
            if (msgStr.contains("PLACED")) {
                statusStr = "PLACED";
                statusDisplay = "PLACED";
                messageText = "Your order has been successfully placed.";
                if (msgStr.contains("delivery on ")) {
                    deliveryDate = msgStr.substring(msgStr.indexOf("delivery on ") + "delivery on ".length()).trim();
                }
            } else if (msgStr.contains("OUT_FOR_DELIVERY") || msgStr.contains("OUT FOR DELIVERY")) {
                statusStr = "OUT_FOR_DELIVERY";
                statusDisplay = "OUT FOR DELIVERY";
                messageText = "Your order is out for delivery.";
            } else if (msgStr.contains("DELIVERED")) {
                statusStr = "DELIVERED";
                statusDisplay = "DELIVERED";
                messageText = "Your order has been successfully delivered.";
            } else if (msgStr.contains("CANCELLED")) {
                statusStr = "CANCELLED";
                statusDisplay = "CANCELLED";
                messageText = "Your order has been successfully cancelled.";
            } else {
                messageText = msgStr;
                statusDisplay = "INFO";
                statusStr = "INFO";
            }
        }

        if (orderIdStr.isEmpty()) orderIdStr = "N/A";
        if (statusDisplay.isEmpty()) statusDisplay = "UNKNOWN";

        String statusColor = switch (statusStr.toUpperCase()) {
            case "PLACED" -> K2636550_ConsoleTheme.BOLD + K2636550_ConsoleTheme.BRIGHT_YELLOW;
            case "OUT_FOR_DELIVERY", "OUT FOR DELIVERY" -> K2636550_ConsoleTheme.BOLD + K2636550_ConsoleTheme.BRIGHT_CYAN;
            case "DELIVERED" -> K2636550_ConsoleTheme.BOLD + K2636550_ConsoleTheme.BRIGHT_GREEN;
            case "CANCELLED" -> K2636550_ConsoleTheme.BOLD + K2636550_ConsoleTheme.BRIGHT_RED;
            default -> K2636550_ConsoleTheme.BOLD + K2636550_ConsoleTheme.BRIGHT_WHITE;
        };

        String formattedDateTime = formatNotificationTimestamp(n.getCreatedAt());
        String formattedDeliveryDate = formatNotificationDate(deliveryDate);

        // Print Card Lines
        System.out.println(K2636550_ConsoleTheme.BOLD + K2636550_ConsoleTheme.BRIGHT_WHITE + "Order #" + orderIdStr + " - " +
                statusColor + statusDisplay + K2636550_ConsoleTheme.RESET);
        System.out.println(K2636550_ConsoleTheme.BOLD + K2636550_ConsoleTheme.BRIGHT_WHITE + "Notification: " +
                K2636550_ConsoleTheme.RESET + messageText);

        if ("PLACED".equalsIgnoreCase(statusStr) && !formattedDeliveryDate.isEmpty()) {
            System.out.println(K2636550_ConsoleTheme.BOLD + K2636550_ConsoleTheme.BRIGHT_WHITE + "Delivery Date: " +
                    K2636550_ConsoleTheme.BRIGHT_CYAN + formattedDeliveryDate + K2636550_ConsoleTheme.RESET);
            System.out.println(K2636550_ConsoleTheme.BOLD + K2636550_ConsoleTheme.BRIGHT_WHITE + "Date & Time  : " +
                    K2636550_ConsoleTheme.BRIGHT_CYAN + formattedDateTime + K2636550_ConsoleTheme.RESET);
        } else {
            System.out.println(K2636550_ConsoleTheme.BOLD + K2636550_ConsoleTheme.BRIGHT_WHITE + "Date & Time : " +
                    K2636550_ConsoleTheme.BRIGHT_CYAN + formattedDateTime + K2636550_ConsoleTheme.RESET);
        }

        System.out.println(K2636550_ConsoleTheme.BRIGHT_BLACK + dash + K2636550_ConsoleTheme.RESET);
        System.out.println();
    }

    private String formatNotificationTimestamp(String rawTimestamp) {
        if (rawTimestamp == null || rawTimestamp.trim().isEmpty()) {
            return java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("dd MMMM yyyy | hh:mm a", java.util.Locale.ENGLISH));
        }
        if (rawTimestamp.contains("|")) {
            return rawTimestamp;
        }
        String str = rawTimestamp.trim();
        java.time.format.DateTimeFormatter outputFormatter = java.time.format.DateTimeFormatter.ofPattern("dd MMMM yyyy | hh:mm a", java.util.Locale.ENGLISH);

        String[] patterns = {
                "yyyy-MM-dd HH:mm:ss.SSS",
                "yyyy-MM-dd HH:mm:ss",
                "yyyy-MM-dd'T'HH:mm:ss",
                "yyyy-MM-dd'T'HH:mm:ss.SSS",
                "yyyy-MM-dd HH:mm"
        };

        for (String pattern : patterns) {
            try {
                java.time.LocalDateTime ldt = java.time.LocalDateTime.parse(str, java.time.format.DateTimeFormatter.ofPattern(pattern));
                return ldt.format(outputFormatter);
            } catch (Exception ignored) {}
        }

        try {
            java.time.LocalDate ld = java.time.LocalDate.parse(str.split(" ")[0]);
            return ld.format(java.time.format.DateTimeFormatter.ofPattern("dd MMMM yyyy", java.util.Locale.ENGLISH)) + " | 12:00 PM";
        } catch (Exception ignored) {}

        return str;
    }

    private String formatNotificationDate(String rawDate) {
        if (rawDate == null || rawDate.trim().isEmpty()) {
            return "";
        }
        String str = rawDate.trim();
        try {
            java.time.LocalDate ld = java.time.LocalDate.parse(str);
            return ld.format(java.time.format.DateTimeFormatter.ofPattern("dd MMMM yyyy", java.util.Locale.ENGLISH));
        } catch (Exception ignored) {}
        return str;
    }

    // Prompts customer to update profile details and account password
    private void updateCustomerProfile() {
        K2636550_ConsoleTheme.printSectionHeader("UPDATE CUSTOMER PROFILE & CREDENTIALS");
        System.out.println("Current Username: " + customer.getUsername());
        System.out.println("Current Name:     " + customer.getName());
        System.out.println("Current Email:    " + customer.getEmail());
        System.out.println("Current Phone:    " + customer.getPhone());
        System.out.println("NIC (Read-Only):  " + customer.getNic());
        System.out.println("Current Address:  " + customer.getDeliveryAddress());
        System.out.println(K2636550_ConsoleTheme.BRIGHT_BLACK + "----------------------------------------------------" + K2636550_ConsoleTheme.RESET);
        K2636550_ConsoleTheme.printInfo("Tip: Press Enter to keep the current value for any field.");

        String newUsername = promptOptionalUsername(scanner, "New Username", customer.getUsername());
        String newPassword = promptOptionalPassword(scanner, customer.getPassword());
        String newName = promptOptionalUpdate(scanner, "New Full Name", customer.getName());
        String newEmail = promptOptionalEmail(scanner, "New Email", customer.getEmail());
        String newPhone = promptOptionalPhone(scanner, "New Phone", customer.getPhone());
        String newAddress = promptOptionalUpdate(scanner, "New Delivery Address", customer.getDeliveryAddress());

        boolean success = authService.updateProfile(customer.getId(), newUsername, newPassword, newName, newEmail, newPhone, customer.getNic(), newAddress);
        if (success) {
            customer.setUsername(newUsername);
            customer.setPassword(newPassword);
            customer.setName(newName);
            customer.setEmail(newEmail);
            customer.setPhone(newPhone);
            customer.setDeliveryAddress(newAddress);
            K2636550_ConsoleTheme.printSuccess("Customer profile and credentials updated successfully!");
        } else {
            K2636550_ConsoleTheme.printError("Failed to update profile. Username may already be in use.");
        }
    }

    private String promptOptionalPassword(Scanner scanner, String currentPassword) {
        System.out.print(K2636550_ConsoleTheme.formatPrompt("New Password (leave blank to keep current): "));
        String val = scanner.nextLine().trim();
        if (val.equalsIgnoreCase("back")) {
            throw new K2636550_BackException();
        }
        return val.isEmpty() ? currentPassword : val;
    }

    private String promptOptionalUpdate(Scanner scanner, String fieldLabel, String currentValue) {
        System.out.print(K2636550_ConsoleTheme.formatPrompt(fieldLabel + " [" + currentValue + "]: "));
        String val = scanner.nextLine().trim();
        if (val.equalsIgnoreCase("back")) {
            throw new K2636550_BackException();
        }
        return val.isEmpty() ? currentValue : val;
    }

    private String promptOptionalUsername(Scanner scanner, String fieldLabel, String currentValue) {
        System.out.print(K2636550_ConsoleTheme.formatPrompt(fieldLabel + " [" + currentValue + "]: "));
        String val = scanner.nextLine().trim();
        if (val.equalsIgnoreCase("back")) {
            throw new K2636550_BackException();
        }
        if (val.isEmpty()) return currentValue;
        if (val.contains(" ") || val.length() < 3) {
            K2636550_ConsoleTheme.printError("Invalid username format. Keeping current: " + currentValue);
            return currentValue;
        }
        return val;
    }

    private String promptOptionalEmail(Scanner scanner, String fieldLabel, String currentValue) {
        System.out.print(K2636550_ConsoleTheme.formatPrompt(fieldLabel + " [" + currentValue + "]: "));
        String val = scanner.nextLine().trim();
        if (val.equalsIgnoreCase("back")) {
            throw new K2636550_BackException();
        }
        if (val.isEmpty()) return currentValue;
        if (!val.contains("@") || !val.contains(".")) {
            K2636550_ConsoleTheme.printError("Invalid email format. Keeping current: " + currentValue);
            return currentValue;
        }
        return val;
    }

    private String promptOptionalPhone(Scanner scanner, String fieldLabel, String currentValue) {
        System.out.print(K2636550_ConsoleTheme.formatPrompt(fieldLabel + " [" + currentValue + "]: "));
        String val = scanner.nextLine().trim();
        if (val.equalsIgnoreCase("back")) {
            throw new K2636550_BackException();
        }
        if (val.isEmpty()) return currentValue;
        String digits = val.replaceAll("[^0-9]", "");
        if (digits.length() >= 9 && digits.length() <= 12) {
            if (digits.length() == 9 && digits.startsWith("7")) {
                return "0" + digits;
            }
            return val;
        }
        K2636550_ConsoleTheme.printError("Invalid phone number. Keeping current: " + currentValue);
        return currentValue;
    }
}
