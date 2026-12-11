package view;

import model.K2636550_Administrator;
import model.K2636550_Order;
import model.K2636550_OrderStatus;
import model.K2636550_Product;
import model.K2636550_ProductCategory;
import service.K2636550_AuthenticationService;
import service.K2636550_OrderService;
import service.K2636550_ProductService;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

// Manages the administrator dashboard, inventory, order status transitions, and admin profile updates.
public class K2636550_AdminMenu {
    private final K2636550_Administrator admin;
    private final Scanner scanner;
    private final K2636550_ProductService productService = new K2636550_ProductService();
    private final K2636550_OrderService orderService = new K2636550_OrderService();
    private final K2636550_AuthenticationService authService = new K2636550_AuthenticationService();

    public K2636550_AdminMenu(K2636550_Administrator admin, Scanner scanner) {
        this.admin = admin;
        this.scanner = scanner;
    }

    public void show() {
        while (true) {
            K2636550_ConsoleTheme.printMainHeader("ADMINISTRATOR PANEL - " + admin.getName().toUpperCase());
            K2636550_ConsoleTheme.printOption(1, "View & Filter Inventory by Category");
            K2636550_ConsoleTheme.printOption(2, "Add New Product");
            K2636550_ConsoleTheme.printOption(3, "Update Product Details & Stock");
            K2636550_ConsoleTheme.printOption(4, "Remove Product");
            K2636550_ConsoleTheme.printOption(5, "View All Customer Orders");
            K2636550_ConsoleTheme.printOption(6, "Update Order Status");
            K2636550_ConsoleTheme.printOption(7, "Update Admin Profile & Credentials");
            K2636550_ConsoleTheme.printOption(8, "Logout");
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
                    case 1 -> viewProducts();
                    case 2 -> addProduct();
                    case 3 -> updateProductDetails();
                    case 4 -> removeProduct();
                    case 5 -> viewAllOrders();
                    case 6 -> updateOrderStatus();
                    case 7 -> updateAdminProfile();
                    case 8 -> {
                        K2636550_ConsoleTheme.printInfo("Logging out from Admin account.");
                        return;
                    }
                    default -> K2636550_ConsoleTheme.printError("Invalid choice. Please select 1-8.");
                }
            } catch (K2636550_BackException e) {
                K2636550_ConsoleTheme.printInfo("Returning to Administrator Panel...");
            }
        }
    }

    // Displays inventory products with category filtering and stock status badges
    private void viewProducts() {
        K2636550_ConsoleTheme.printSectionHeader("INVENTORY PRODUCTS");
        System.out.println("Filter View: [1] All Products | [2] Vegetables | [3] Fruits | [4] Dairy | [5] Household");
        int filterChoice = K2636550_InputValidator.getValidIntRange(scanner, "Select filter (1-5): ", 1, 5);

        List<K2636550_Product> products = productService.getAllProducts();
        if (filterChoice >= 2 && filterChoice <= 5) {
            K2636550_ProductCategory targetCat = switch (filterChoice) {
                case 2 -> K2636550_ProductCategory.VEGETABLES;
                case 3 -> K2636550_ProductCategory.FRUITS;
                case 4 -> K2636550_ProductCategory.DAIRY;
                case 5 -> K2636550_ProductCategory.HOUSEHOLD;
                default -> throw new IllegalStateException("Unexpected filter: " + filterChoice);
            };
            products = products.stream().filter(p -> p.getCategory() == targetCat).toList();
        }

        if (products.isEmpty()) {
            K2636550_ConsoleTheme.printWarning("No products found matching the filter.");
            return;
        }
        System.out.println(K2636550_ConsoleTheme.BOLD + K2636550_ConsoleTheme.BRIGHT_CYAN +
                String.format("%-5s | %-20s | %-15s | %-12s | %-12s | %-10s | %-16s", "ID", "Name", "Category", "Price", "Unit", "Stock", "Status") +
                K2636550_ConsoleTheme.RESET);
        System.out.println(K2636550_ConsoleTheme.BRIGHT_BLACK + "------------------------------------------------------------------------------------------------------------" + K2636550_ConsoleTheme.RESET);
        for (K2636550_Product p : products) {
            String statusBadge = K2636550_ConsoleTheme.formatStockStatus(p.getStockStatus().name());
            String priceStr = String.format("%.2f LKR", p.getPrice());
            String unitStr = "per 1 " + p.getUnit();
            String stockStr = String.format("%.1f", p.getStock());
            System.out.printf("%-5d | %-20s | %-15s | " + K2636550_ConsoleTheme.BRIGHT_GREEN + "%-12s" + K2636550_ConsoleTheme.RESET + " | %-12s | %-10s | %s\n",
                    p.getId(), p.getName(), p.getCategory(), priceStr, unitStr, stockStr, statusBadge);
        }
    }

    // Prompts admin to add a new product to inventory catalog
    private void addProduct() {
        K2636550_ConsoleTheme.printSectionHeader("ADD NEW PRODUCT");
        String name = K2636550_InputValidator.getValidString(scanner, "Product Name: ");
        System.out.println(K2636550_ConsoleTheme.BRIGHT_CYAN + "Categories:" + K2636550_ConsoleTheme.RESET +
                " [1] VEGETABLES | [2] FRUITS | [3] DAIRY | [4] HOUSEHOLD");
        int catChoice = K2636550_InputValidator.getValidIntRange(scanner, "Select Category (1-4): ", 1, 4);
        K2636550_ProductCategory category = switch (catChoice) {
            case 1 -> K2636550_ProductCategory.VEGETABLES;
            case 2 -> K2636550_ProductCategory.FRUITS;
            case 3 -> K2636550_ProductCategory.DAIRY;
            case 4 -> K2636550_ProductCategory.HOUSEHOLD;
            default -> throw new IllegalStateException("Unexpected category: " + catChoice);
        };

        double price = K2636550_InputValidator.getValidPositiveDouble(scanner, "Price per Unit (LKR): ");
        double stock = K2636550_InputValidator.getValidNonNegativeDouble(scanner, "Initial Stock Quantity: ");

        System.out.println(K2636550_ConsoleTheme.BRIGHT_CYAN + "Units:" + K2636550_ConsoleTheme.RESET +
                " [1] kg | [2] g | [3] l | [4] ml | [5] pieces | [6] pack");
        int unitChoice = K2636550_InputValidator.getValidIntRange(scanner, "Select Unit (1-6): ", 1, 6);
        String unit = switch (unitChoice) {
            case 1 -> "kg";
            case 2 -> "g";
            case 3 -> "l";
            case 4 -> "ml";
            case 5 -> "pieces";
            case 6 -> "pack";
            default -> throw new IllegalStateException("Unexpected unit: " + unitChoice);
        };

        boolean success = productService.addProduct(name, category, price, stock, unit);
        if (success) {
            K2636550_ConsoleTheme.printSuccess("Product added successfully with unit " + unit + "!");
        } else {
            K2636550_ConsoleTheme.printError("Failed to add product.");
        }
    }

    // Prompts admin to update product details and stock quantities
    private void updateProductDetails() {
        viewProducts();
        K2636550_ConsoleTheme.printSectionHeader("UPDATE PRODUCT DETAILS");
        int productId = K2636550_InputValidator.getValidInt(scanner, "Enter Product ID to update: ");
        Optional<K2636550_Product> prodOpt = productService.getProductById(productId);
        if (prodOpt.isEmpty()) {
            K2636550_ConsoleTheme.printError("Product with ID " + productId + " not found.");
            return;
        }

        K2636550_Product existing = prodOpt.get();
        System.out.println("Current Name:     " + existing.getName());
        System.out.println("Current Category: " + existing.getCategory());
        System.out.println("Current Price:    " + existing.getPrice() + " LKR per 1 " + existing.getUnit());
        System.out.println("Current Stock:    " + existing.getStock() + " " + existing.getUnit());
        System.out.println(K2636550_ConsoleTheme.BRIGHT_BLACK + "----------------------------------------------------" + K2636550_ConsoleTheme.RESET);
        K2636550_ConsoleTheme.printInfo("Tip: Press Enter to keep current value for any field, or type 'back'.");

        String nameInput = promptOptionalUpdate(scanner, "New Product Name", existing.getName());
        String name = nameInput.isEmpty() ? existing.getName() : nameInput;

        System.out.println(K2636550_ConsoleTheme.BRIGHT_CYAN + "Categories:" + K2636550_ConsoleTheme.RESET +
                " [1] VEGETABLES | [2] FRUITS | [3] DAIRY | [4] HOUSEHOLD (Current: " + existing.getCategory() + ")");
        System.out.print(K2636550_ConsoleTheme.formatPrompt("Select Category (1-4) or press Enter to keep: "));
        String catInput = scanner.nextLine().trim();
        if (catInput.equalsIgnoreCase("back")) {
            throw new K2636550_BackException();
        }
        K2636550_ProductCategory category = existing.getCategory();
        if (!catInput.isEmpty()) {
            try {
                int catChoice = Integer.parseInt(catInput);
                category = switch (catChoice) {
                    case 1 -> K2636550_ProductCategory.VEGETABLES;
                    case 2 -> K2636550_ProductCategory.FRUITS;
                    case 3 -> K2636550_ProductCategory.DAIRY;
                    default -> K2636550_ProductCategory.HOUSEHOLD;
                };
            } catch (NumberFormatException ignored) {}
        }

        String priceInput = promptOptionalUpdate(scanner, "New Price (LKR)", String.valueOf(existing.getPrice()));
        double price = existing.getPrice();
        if (!priceInput.isEmpty()) {
            try {
                double parsedPrice = Double.parseDouble(priceInput);
                if (parsedPrice > 0) {
                    price = parsedPrice;
                } else {
                    K2636550_ConsoleTheme.printError("Invalid price. Keeping current: " + existing.getPrice());
                }
            } catch (NumberFormatException ignored) {}
        }

        String stockInput = promptOptionalUpdate(scanner, "New Stock Quantity", String.valueOf(existing.getStock()));
        double stock = existing.getStock();
        if (!stockInput.isEmpty()) {
            try {
                double parsedStock = Double.parseDouble(stockInput);
                if (parsedStock >= 0) {
                    stock = parsedStock;
                } else {
                    K2636550_ConsoleTheme.printError("Invalid stock quantity. Keeping current: " + existing.getStock());
                }
            } catch (NumberFormatException ignored) {}
        }

        System.out.println(K2636550_ConsoleTheme.BRIGHT_CYAN + "Units:" + K2636550_ConsoleTheme.RESET +
                " [1] kg | [2] g | [3] l | [4] ml | [5] pieces | [6] pack (Current: " + existing.getUnit() + ")");
        System.out.print(K2636550_ConsoleTheme.formatPrompt("Select Unit (1-6) or press Enter to keep: "));
        String unitInput = scanner.nextLine().trim();
        if (unitInput.equalsIgnoreCase("back")) {
            throw new K2636550_BackException();
        }
        String unit = existing.getUnit();
        if (!unitInput.isEmpty()) {
            try {
                int unitChoice = Integer.parseInt(unitInput);
                unit = switch (unitChoice) {
                    case 1 -> "kg";
                    case 2 -> "g";
                    case 3 -> "l";
                    case 4 -> "ml";
                    case 5 -> "pieces";
                    default -> "pack";
                };
            } catch (NumberFormatException ignored) {}
        }

        boolean success = productService.updateProduct(productId, name, category, price, stock, unit);
        if (success) {
            K2636550_ConsoleTheme.printSuccess("Product details updated successfully!");
        } else {
            K2636550_ConsoleTheme.printError("Failed to update product details.");
        }
    }

    // Prompts admin to remove a product from inventory catalog
    private void removeProduct() {
        viewProducts();
        K2636550_ConsoleTheme.printSectionHeader("REMOVE PRODUCT");
        int productId = K2636550_InputValidator.getValidInt(scanner, "Enter Product ID to remove: ");
        boolean success = productService.deleteProduct(productId);
        if (success) {
            K2636550_ConsoleTheme.printSuccess("Product #" + productId + " removed successfully!");
        } else {
            K2636550_ConsoleTheme.printError("Failed to remove product. Product ID may be invalid.");
        }
    }

    private void viewAllOrders() {
        K2636550_ConsoleTheme.printSectionHeader("CUSTOMER ORDERS");
        List<K2636550_Order> orders = orderService.getAllOrders();
        if (orders.isEmpty()) {
            K2636550_ConsoleTheme.printInfo("No customer orders found.");
            return;
        }
        System.out.println(K2636550_ConsoleTheme.BOLD + K2636550_ConsoleTheme.BRIGHT_CYAN +
                String.format("%-10s | %-12s | %-15s | %-18s | %-25s | %-20s | %-19s",
                        "Order ID", "Customer ID", "Total (LKR)", "Delivery Date", "Delivery Slot", "Status", "Created At") +
                K2636550_ConsoleTheme.RESET);
        System.out.println(K2636550_ConsoleTheme.BRIGHT_BLACK + "--------------------------------------------------------------------------------------------------------------------------------------------------------------" + K2636550_ConsoleTheme.RESET);

        for (K2636550_Order o : orders) {
            String orderIdStr = "#" + o.getId();
            String custIdStr = "Cust-" + o.getCustomerId();
            String totalStr = String.format("%.2f LKR", o.getTotalAmount());
            String paddedTotal = K2636550_ConsoleTheme.padRightVisible(totalStr, 15);
            String coloredPaddedTotal = K2636550_ConsoleTheme.BRIGHT_GREEN + paddedTotal + K2636550_ConsoleTheme.RESET;

            String dateStr = o.getDeliveryDate() != null ? o.getDeliveryDate() : "N/A";
            String slotStr = o.getDeliverySlot() != null ? o.getDeliverySlot().getDisplayName() : "Standard";

            String statusBadge = K2636550_ConsoleTheme.formatOrderStatus(o.getStatus().name());
            String paddedStatus = K2636550_ConsoleTheme.padRightVisible(statusBadge, 20);

            String createdAtStr = o.getCreatedAt() != null ? o.getCreatedAt() : "N/A";

            System.out.printf("%-10s | %-12s | %s | %-18s | %-25s | %s | %-19s\n",
                    orderIdStr, custIdStr, coloredPaddedTotal, dateStr, slotStr, paddedStatus, createdAtStr);
        }
    }

    private void updateOrderStatus() {
        viewAllOrders();
        K2636550_ConsoleTheme.printSectionHeader("UPDATE ORDER STATUS");
        int orderId = K2636550_InputValidator.getValidInt(scanner, "Enter Order ID: ");
        System.out.println(K2636550_ConsoleTheme.BRIGHT_CYAN + "Statuses:" + K2636550_ConsoleTheme.RESET +
                " [1] PLACED | [2] OUT_FOR_DELIVERY | [3] DELIVERED | [4] CANCELLED");
        int statusChoice = K2636550_InputValidator.getValidIntRange(scanner, "Select new status (1-4): ", 1, 4);
        K2636550_OrderStatus status = switch (statusChoice) {
            case 1 -> K2636550_OrderStatus.PLACED;
            case 2 -> K2636550_OrderStatus.OUT_FOR_DELIVERY;
            case 3 -> K2636550_OrderStatus.DELIVERED;
            case 4 -> K2636550_OrderStatus.CANCELLED;
            default -> throw new IllegalStateException("Unexpected status: " + statusChoice);
        };

        boolean success = orderService.updateOrderStatusByAdmin(orderId, status);
        if (success) {
            K2636550_ConsoleTheme.printSuccess("Order #" + orderId + " status updated to " + status.name() + "!");
        } else {
            K2636550_ConsoleTheme.printError("Invalid order state transition. Order #" + orderId + " cannot transition to " + status.name() + ".");
        }
    }

    private void updateAdminProfile() {
        K2636550_ConsoleTheme.printSectionHeader("UPDATE ADMIN PROFILE & CREDENTIALS");
        System.out.println("Current Username: " + admin.getUsername());
        System.out.println("Current Name:     " + admin.getName());
        System.out.println("Current Email:    " + admin.getEmail());
        System.out.println("Current Phone:    " + admin.getPhone());
        System.out.println("NIC (Read-Only):  " + admin.getNic());
        System.out.println(K2636550_ConsoleTheme.BRIGHT_BLACK + "----------------------------------------------------" + K2636550_ConsoleTheme.RESET);
        K2636550_ConsoleTheme.printInfo("Tip: Press Enter to keep the current value for any field.");

        String newUsername = promptOptionalUsername(scanner, "New Username", admin.getUsername());
        String newPassword = promptOptionalPassword(scanner, admin.getPassword());
        String newName = promptOptionalUpdate(scanner, "New Full Name", admin.getName());
        String newEmail = promptOptionalEmail(scanner, "New Email", admin.getEmail());
        String newPhone = promptOptionalPhone(scanner, "New Phone", admin.getPhone());

        boolean success = authService.updateProfile(admin.getId(), newUsername, newPassword, newName, newEmail, newPhone, admin.getNic(), admin.getDeliveryAddress());
        if (success) {
            admin.setUsername(newUsername);
            admin.setPassword(newPassword);
            admin.setName(newName);
            admin.setEmail(newEmail);
            admin.setPhone(newPhone);
            K2636550_ConsoleTheme.printSuccess("Admin profile and login credentials updated successfully!");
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
