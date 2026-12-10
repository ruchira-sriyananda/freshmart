package view;

import model.K2636550_OrderItem;
import service.K2636550_BillingService;

import java.util.List;

// Manages standard ANSI color themes, banners, status badges, and styled formatting for terminal UI/UX.
public class K2636550_ConsoleTheme {
    // Reset
    public static final String RESET = "\u001B[0m";

    // Text Styles
    public static final String BOLD = "\u001B[1m";
    public static final String DIM = "\u001B[2m";
    public static final String ITALIC = "\u001B[3m";

    // Standard & Bright Text Colors
    public static final String BLACK = "\u001B[30m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String PURPLE = "\u001B[35m";
    public static final String CYAN = "\u001B[36m";
    public static final String WHITE = "\u001B[37m";

    public static final String BRIGHT_BLACK = "\u001B[90m";
    public static final String BRIGHT_RED = "\u001B[91m";
    public static final String BRIGHT_GREEN = "\u001B[92m";
    public static final String BRIGHT_YELLOW = "\u001B[93m";
    public static final String BRIGHT_BLUE = "\u001B[94m";
    public static final String BRIGHT_PURPLE = "\u001B[95m";
    public static final String BRIGHT_CYAN = "\u001B[96m";
    public static final String BRIGHT_WHITE = "\u001B[97m";

    // Header Banners using standard ASCII characters (+, =, |)
    public static void printMainHeader(String title) {
        int width = 64;
        String border = "=".repeat(width);
        System.out.println("\n" + BRIGHT_GREEN + "+" + border + "+" + RESET);
        int padding = (width - title.length()) / 2;
        String paddedTitle = " ".repeat(Math.max(0, padding)) + title;
        System.out.printf(BRIGHT_GREEN + "|" + BOLD + BRIGHT_WHITE + "%-" + width + "s" + RESET + BRIGHT_GREEN + "|\n" + RESET, paddedTitle);
        System.out.println(BRIGHT_GREEN + "+" + border + "+" + RESET);
    }

    public static void printSectionHeader(String title) {
        System.out.println("\n" + BOLD + BRIGHT_CYAN + "=== " + title.toUpperCase() + " ===" + RESET);
    }

    // Status Messages using standard ASCII tags
    public static void printSuccess(String message) {
        System.out.println(BOLD + BRIGHT_GREEN + "[SUCCESS] " + message + RESET);
    }

    public static void printError(String message) {
        System.out.println(BOLD + BRIGHT_RED + "[ERROR] " + message + RESET);
    }

    public static void printWarning(String message) {
        System.out.println(BOLD + BRIGHT_YELLOW + "[WARNING] " + message + RESET);
    }

    public static void printInfo(String message) {
        System.out.println(BRIGHT_CYAN + "[INFO] " + message + RESET);
    }

    public static void printOption(int num, String label) {
        System.out.println(BRIGHT_CYAN + "[" + num + "]" + RESET + " " + BRIGHT_WHITE + label + RESET);
    }

    public static String formatPrompt(String prompt) {
        return BOLD + BRIGHT_CYAN + ">> " + RESET + prompt;
    }

    public static String formatStockStatus(String status) {
        if (status == null) return "";
        return switch (status.toUpperCase()) {
            case "IN_STOCK" -> BOLD + BRIGHT_GREEN + "[IN STOCK]" + RESET;
            case "LOW_STOCK" -> BOLD + BRIGHT_YELLOW + "[LOW STOCK]" + RESET;
            case "OUT_OF_STOCK" -> BOLD + BRIGHT_RED + "[OUT OF STOCK]" + RESET;
            default -> status;
        };
    }

    public static String formatOrderStatus(String status) {
        if (status == null) return "";
        return switch (status.toUpperCase()) {
            case "PLACED" -> BOLD + BRIGHT_CYAN + "[PLACED]" + RESET;
            case "OUT_FOR_DELIVERY" -> BOLD + BRIGHT_YELLOW + "[OUT FOR DELIVERY]" + RESET;
            case "DELIVERED" -> BOLD + BRIGHT_GREEN + "[DELIVERED]" + RESET;
            case "CANCELLED" -> BOLD + BRIGHT_RED + "[CANCELLED]" + RESET;
            default -> status;
        };
    }

    // Professional Billing Summary Layout matching coursework requirements and reference
    public static void printBillingSummary(String customerName, String deliveryDate, String deliverySlot,
                                           K2636550_BillingService.K2636550_BillingReport report, List<K2636550_OrderItem> items) {
        int width = 64;
        String line = "=".repeat(width);
        String dash = "-".repeat(width);

        System.out.println(BRIGHT_GREEN + line + RESET);
        System.out.println(centerText("FRESHMART GROCERY DELIVERY", width));
        System.out.println(centerText("BILLING SUMMARY", width));
        System.out.println(BRIGHT_GREEN + line + RESET);
        System.out.println();
        System.out.printf("Customer Name  : %s\n", customerName);
        System.out.printf("Delivery Date  : %s\n", deliveryDate);
        System.out.printf("Delivery Slot  : %s\n", deliverySlot);
        System.out.printf("Order Type     : %s\n", report.getOrderType());
        System.out.println();
        System.out.println(dash);
        System.out.println(BOLD + "PRODUCT DETAILS" + RESET);
        System.out.println(dash);
        System.out.printf("%-3s | %-13s | %-10s | %-8s | %7s | %8s\n", "ID", "Product", "Category", "Qty", "Price", "Subtotal");
        System.out.println(dash);
        for (K2636550_OrderItem item : items) {
            String qtyStr = String.format("%.1f %s", item.getQuantity(), item.getUnit());
            System.out.printf("%-3d | %-13s | %-10s | %-8s | %7.2f | %8.2f\n",
                    item.getProductId(),
                    truncate(item.getProductName(), 13),
                    truncate(item.getCategory(), 10),
                    qtyStr,
                    item.getUnitPrice(),
                    item.getSubtotal());
        }
        System.out.println(dash);
        System.out.println();
        System.out.println(BOLD + "BILLING BREAKDOWN" + RESET);
        System.out.println();
        System.out.printf("Total Product Value                  LKR %10.2f\n", report.getTotalProductValue());
        String elig = report.isQualifiesForDiscount() ? "ELIGIBLE" : "NOT ELIGIBLE";
        System.out.printf("Discount Eligibility                     %10s\n", elig);
        if (report.getTotalDiscount() > 0) {
            System.out.printf("Discount                             -LKR %10.2f\n", report.getTotalDiscount());
            System.out.printf("Discounted Product Value             LKR %10.2f\n", report.getDiscountedProductValue());
        }
        if (report.getTotalDeliveryFee() > 0) {
            System.out.printf("Delivery Fee                         LKR %10.2f\n", report.getTotalDeliveryFee());
        }
        System.out.printf("Taxable Amount                       LKR %10.2f\n", report.getTaxableAmount());
        if (report.getTotalTax() > 0) {
            System.out.printf("Tax                                  LKR %10.2f\n", report.getTotalTax());
        }

        // If mixed-category, show breakdown per category
        if (report.getCategoryDetails().size() > 1) {
            System.out.println();
            System.out.println(dash);
            System.out.println(BOLD + "CATEGORY-SPECIFIC FINANCIAL BREAKDOWN" + RESET);
            System.out.println(dash);
            for (K2636550_BillingService.CategoryDetail cd : report.getCategoryDetails()) {
                System.out.printf("Category : %s\n", cd.getCategory());
                System.out.printf("  Subtotal : LKR %9.2f | Discount : LKR %9.2f\n", cd.getSubtotal(), cd.getDiscountAmount());
                System.out.printf("  Delivery : LKR %9.2f | Tax      : LKR %9.2f\n", cd.getDeliveryFee(), cd.getTaxAmount());
            }
            System.out.println(dash);
        }

        System.out.println();
        System.out.println(BRIGHT_GREEN + line + RESET);
        System.out.printf(BOLD + "FINAL PAYABLE AMOUNT                 LKR %10.2f" + RESET + "\n", report.getFinalAmount());
        System.out.println(BRIGHT_GREEN + line + RESET);
    }

    // Professional Customer Invoice Layout matching coursework requirements and reference
    public static void printCustomerInvoice(String invoiceId, String orderId, String generatedDate, String orderStatus,
                                          String customerName, String customerId, String nic, String phone, String email, String address,
                                          String deliveryDate, String deliverySlot, List<K2636550_OrderItem> items,
                                          K2636550_BillingService.K2636550_BillingReport report) {
        int width = 64;
        String line = "=".repeat(width);
        String dash = "-".repeat(width);

        System.out.println(BRIGHT_GREEN + line + RESET);
        System.out.println(centerText("FRESHMART GROCERY DELIVERY", width));
        System.out.println(centerText("CUSTOMER INVOICE", width));
        System.out.println(BRIGHT_GREEN + line + RESET);
        System.out.println();
        System.out.println(BOLD + "INVOICE INFORMATION" + RESET);
        System.out.println(dash);
        System.out.printf("Invoice ID      : %s\n", invoiceId);
        System.out.printf("Order ID        : %s\n", orderId);
        System.out.printf("Generated Date  : %s\n", generatedDate);
        System.out.printf("Order Status    : %s\n", orderStatus);
        System.out.println();
        System.out.println(BOLD + "CUSTOMER INFORMATION" + RESET);
        System.out.println(dash);
        System.out.printf("Customer Name   : %s\n", customerName);
        System.out.printf("Customer ID     : %s\n", customerId);
        System.out.printf("NIC             : %s\n", nic);
        System.out.printf("Contact Number  : %s\n", phone);
        System.out.printf("Email Address   : %s\n", email);
        System.out.printf("Delivery Address: %s\n", address);
        System.out.println();
        System.out.println(BOLD + "DELIVERY INFORMATION" + RESET);
        System.out.println(dash);
        System.out.printf("Delivery Date   : %s\n", deliveryDate);
        System.out.printf("Delivery Slot   : %s\n", deliverySlot);
        System.out.println();
        System.out.println(BOLD + "ITEMISED PRODUCT DETAILS" + RESET);
        System.out.println(dash);
        System.out.printf("%-3s | %-13s | %-10s | %-8s | %7s | %8s\n", "ID", "Product", "Category", "Qty", "Price", "Subtotal");
        System.out.println(dash);
        for (K2636550_OrderItem item : items) {
            String qtyStr = String.format("%.1f %s", item.getQuantity(), item.getUnit());
            System.out.printf("%-3d | %-13s | %-10s | %-8s | %7.2f | %8.2f\n",
                    item.getProductId(),
                    truncate(item.getProductName(), 13),
                    truncate(item.getCategory(), 10),
                    qtyStr,
                    item.getUnitPrice(),
                    item.getSubtotal());
        }
        System.out.println(dash);
        System.out.println();
        System.out.println(BOLD + "FINANCIAL SUMMARY" + RESET);
        System.out.println(dash);
        System.out.printf("Total Product Value                  LKR %10.2f\n", report.getTotalProductValue());
        if (report.getTotalDiscount() > 0) {
            System.out.printf("Discount                             -LKR %10.2f\n", report.getTotalDiscount());
            System.out.printf("Discounted Product Value             LKR %10.2f\n", report.getDiscountedProductValue());
        }
        if (report.getTotalDeliveryFee() > 0) {
            System.out.printf("Delivery Fee                         LKR %10.2f\n", report.getTotalDeliveryFee());
        }
        System.out.printf("Taxable Amount                       LKR %10.2f\n", report.getTaxableAmount());
        if (report.getTotalTax() > 0) {
            System.out.printf("Tax                                  LKR %10.2f\n", report.getTotalTax());
        }
        System.out.println();
        System.out.println(BRIGHT_GREEN + line + RESET);
        System.out.printf(BOLD + "FINAL PAYABLE AMOUNT                 LKR %10.2f" + RESET + "\n", report.getFinalAmount());
        System.out.println(BRIGHT_GREEN + line + RESET);
        System.out.println();
        System.out.println(centerText("Thank you for shopping with FreshMart!", width));
        System.out.println(BRIGHT_GREEN + line + RESET);
    }

    // Professional Minimum Order Validation Layout matching coursework requirements
    public static void printMinimumOrderValidation(service.K2636550_BillingService.MinimumOrderValidationReport report) {
        int width = 68;
        String line = "=".repeat(width);
        String dash = "-".repeat(width);

        System.out.println("\n" + BRIGHT_CYAN + line + RESET);
        System.out.println(BOLD + BRIGHT_CYAN + centerText("FRESHMART GROCERY DELIVERY", width) + RESET);
        System.out.println(BOLD + BRIGHT_CYAN + centerText("MINIMUM ORDER VALIDATION", width) + RESET);
        System.out.println(BRIGHT_CYAN + line + RESET);
        System.out.println();

        System.out.printf(BOLD + "%-14s %12s %13s %15s %10s\n" + RESET,
                "Category", "Subtotal", "Minimum", "Remaining", "Status");
        System.out.println(BRIGHT_BLACK + dash + RESET);

        for (service.K2636550_BillingService.CategoryValidationResult cat : report.getCategoryResults()) {
            String catName = formatCategoryDisplay(cat.getCategory());
            String subtotalStr = String.format("%,.2f", cat.getSubtotal());
            String minStr = String.format("%,.2f", cat.getMinimumRequired());
            String remStr = String.format("%,.2f", cat.getRemainingRequired());
            String statusBadge = cat.isPassed()
                    ? BOLD + BRIGHT_GREEN + "PASSED" + RESET
                    : BOLD + BRIGHT_RED + "FAILED" + RESET;

            System.out.printf("%-14s %12s %13s %15s %10s\n",
                    catName, subtotalStr, minStr, remStr, statusBadge);
        }
        System.out.println(BRIGHT_BLACK + dash + RESET);
        System.out.println();

        String totalStr = String.format("LKR %,.2f", report.getTotalProductValue());
        System.out.printf(BOLD + "%-20s: %s\n" + RESET, "Total Product Value", BRIGHT_GREEN + totalStr + RESET);

        String overallStatus = report.isValid()
                ? BOLD + BRIGHT_GREEN + "PASSED" + RESET
                : BOLD + BRIGHT_RED + "FAILED" + RESET;
        System.out.printf(BOLD + "%-20s: %s\n" + RESET, "Validation Result", overallStatus);
        System.out.println();

        if (!report.isValid()) {
            for (service.K2636550_BillingService.CategoryValidationResult failed : report.getFailedCategories()) {
                String catName = formatCategoryDisplay(failed.getCategory());
                if (failed.getCategory() == model.K2636550_ProductCategory.HOUSEHOLD) {
                    catName = "Household Essentials";
                }
                System.out.printf(BOLD + BRIGHT_RED + "Please add LKR %,.2f more of %s.\n" + RESET,
                        failed.getRemainingRequired(), catName);
            }
            System.out.println();
            System.out.println(BRIGHT_YELLOW + "Your order cannot proceed until all selected categories" + RESET);
            System.out.println(BRIGHT_YELLOW + "satisfy their minimum order requirements." + RESET);
            System.out.println();
            System.out.println(BRIGHT_CYAN + line + RESET);
        } else {
            System.out.println(BOLD + BRIGHT_GREEN + "All selected categories satisfy their minimum order requirements!" + RESET);
            System.out.println(BRIGHT_CYAN + line + RESET);
        }
    }

    private static String formatCategoryDisplay(model.K2636550_ProductCategory category) {
        if (category == null) return "Unknown";
        return switch (category) {
            case VEGETABLES -> "Vegetables";
            case FRUITS -> "Fruits";
            case DAIRY -> "Dairy";
            case HOUSEHOLD -> "Household";
        };
    }

    // Strips ANSI escape sequences to compute true visible string length
    public static String stripAnsi(String text) {
        if (text == null) return "";
        return text.replaceAll("\u001B\\[[;\\d]*m", "");
    }

    // ANSI-aware right padding for table formatting with colored status badges
    public static String padRightVisible(String text, int width) {
        if (text == null) text = "";
        String visible = stripAnsi(text);
        int visibleLength = visible.length();
        if (visibleLength >= width) {
            return text;
        }
        return text + " ".repeat(width - visibleLength);
    }

    private static String padRight(String text, int width) {
        if (text == null) text = "";
        if (text.length() >= width) return text.substring(0, width);
        return text + " ".repeat(width - text.length());
    }

    public static String centerText(String text, int width) {
        int padding = (width - text.length()) / 2;
        return " ".repeat(Math.max(0, padding)) + text;
    }

    private static String truncate(String text, int maxLen) {
        if (text == null) return "";
        if (text.length() <= maxLen) return text;
        return text.substring(0, maxLen - 2) + "..";
    }
}
