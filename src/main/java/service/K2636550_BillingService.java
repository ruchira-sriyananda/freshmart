package service;

import model.K2636550_OrderItem;
import model.K2636550_ProductCategory;
import pattern.decorator.*;
import pattern.strategy.K2636550_PricingStrategy;
import pattern.strategy.K2636550_PricingStrategyRegistry;
import repository.K2636550_InvoiceRepository;

import java.util.*;

// Manages dynamic multi-category bill calculations using Strategy & Decorator patterns, minimum order validation, and invoice persistence.
public class K2636550_BillingService {
    private final K2636550_InvoiceRepository invoiceRepository = new K2636550_InvoiceRepository();

    public static class CategoryDetail {
        private final K2636550_ProductCategory category;
        private final double subtotal;
        private final double discountRate;
        private final double discountAmount;
        private final double deliveryFee;
        private final double taxRate;
        private final double taxAmount;
        private final double taxableAmount;

        public CategoryDetail(K2636550_ProductCategory category, double subtotal, double discountRate, double discountAmount, double deliveryFee, double taxRate, double taxAmount, double taxableAmount) {
            this.category = category;
            this.subtotal = subtotal;
            this.discountRate = discountRate;
            this.discountAmount = discountAmount;
            this.deliveryFee = deliveryFee;
            this.taxRate = taxRate;
            this.taxAmount = taxAmount;
            this.taxableAmount = taxableAmount;
        }

        public K2636550_ProductCategory getCategory() { return category; }
        public double getSubtotal() { return subtotal; }
        public double getDiscountRate() { return discountRate; }
        public double getDiscountAmount() { return discountAmount; }
        public double getDeliveryFee() { return deliveryFee; }
        public double getTaxRate() { return taxRate; }
        public double getTaxAmount() { return taxAmount; }
        public double getTaxableAmount() { return taxableAmount; }
    }

    public static class K2636550_BillingReport {
        private final double totalProductValue;
        private final boolean qualifiesForDiscount;
        private final double totalDiscount;
        private final double discountedProductValue;
        private final double totalDeliveryFee;
        private final double taxableAmount;
        private final double totalTax;
        private final double finalAmount;
        private final String orderType;
        private final List<CategoryDetail> categoryDetails;

        public K2636550_BillingReport(double totalProductValue, boolean qualifiesForDiscount, double totalDiscount, double discountedProductValue, double totalDeliveryFee, double taxableAmount, double totalTax, double finalAmount, String orderType, List<CategoryDetail> categoryDetails) {
            this.totalProductValue = totalProductValue;
            this.qualifiesForDiscount = qualifiesForDiscount;
            this.totalDiscount = totalDiscount;
            this.discountedProductValue = discountedProductValue;
            this.totalDeliveryFee = totalDeliveryFee;
            this.taxableAmount = taxableAmount;
            this.totalTax = totalTax;
            this.finalAmount = finalAmount;
            this.orderType = orderType;
            this.categoryDetails = categoryDetails;
        }

        public double getTotalProductValue() { return totalProductValue; }
        public boolean isQualifiesForDiscount() { return qualifiesForDiscount; }
        public double getTotalDiscount() { return totalDiscount; }
        public double getDiscountedProductValue() { return discountedProductValue; }
        public double getTotalDeliveryFee() { return totalDeliveryFee; }
        public double getTaxableAmount() { return taxableAmount; }
        public double getTotalTax() { return totalTax; }
        public double getFinalAmount() { return finalAmount; }
        public String getOrderType() { return orderType; }
        public List<CategoryDetail> getCategoryDetails() { return categoryDetails; }
    }

    public static class CategoryValidationResult {
        private final K2636550_ProductCategory category;
        private final double subtotal;
        private final double minimumRequired;
        private final double remainingRequired;
        private final boolean passed;

        public CategoryValidationResult(K2636550_ProductCategory category, double subtotal, double minimumRequired) {
            this.category = category;
            this.subtotal = subtotal;
            this.minimumRequired = minimumRequired;
            this.remainingRequired = Math.max(0.0, minimumRequired - subtotal);
            this.passed = subtotal >= minimumRequired;
        }

        public K2636550_ProductCategory getCategory() { return category; }
        public double getSubtotal() { return subtotal; }
        public double getMinimumRequired() { return minimumRequired; }
        public double getRemainingRequired() { return remainingRequired; }
        public boolean isPassed() { return passed; }
    }

    public static class MinimumOrderValidationReport {
        private final List<CategoryValidationResult> categoryResults;
        private final double totalProductValue;
        private final boolean isValid;

        public MinimumOrderValidationReport(List<CategoryValidationResult> categoryResults, double totalProductValue, boolean isValid) {
            this.categoryResults = categoryResults;
            this.totalProductValue = totalProductValue;
            this.isValid = isValid;
        }

        public List<CategoryValidationResult> getCategoryResults() { return categoryResults; }
        public double getTotalProductValue() { return totalProductValue; }
        public boolean isValid() { return isValid; }

        public List<CategoryValidationResult> getFailedCategories() {
            return categoryResults.stream().filter(c -> !c.isPassed()).toList();
        }
    }

    // Evaluates category-specific minimum order values dynamically retrieved from Strategy pattern.
    public MinimumOrderValidationReport validateMinimumOrders(List<K2636550_OrderItem> items, Map<Integer, K2636550_ProductCategory> categoryMap) {
        Map<K2636550_ProductCategory, Double> categorySubtotals = calculateCategorySubtotals(items, categoryMap);
        List<CategoryValidationResult> results = new ArrayList<>();
        double totalProductValue = 0.0;
        boolean allPassed = true;

        for (Map.Entry<K2636550_ProductCategory, Double> entry : categorySubtotals.entrySet()) {
            K2636550_ProductCategory category = entry.getKey();
            double subtotal = entry.getValue();
            totalProductValue += subtotal;

            K2636550_PricingStrategy strategy = K2636550_PricingStrategyRegistry.getStrategy(category);
            double minRequired = strategy.getMinimumOrderValue();

            CategoryValidationResult catResult = new CategoryValidationResult(category, subtotal, minRequired);
            results.add(catResult);

            if (!catResult.isPassed()) {
                allPassed = false;
            }
        }

        return new MinimumOrderValidationReport(results, totalProductValue, allPassed);
    }

    // Validates if each category present in the order items satisfies its category-specific minimum order value.
    public Optional<String> validateMinimumOrderValues(List<K2636550_OrderItem> items, Map<Integer, K2636550_ProductCategory> categoryMap) {
        MinimumOrderValidationReport report = validateMinimumOrders(items, categoryMap);
        if (report.isValid()) {
            return Optional.empty();
        }
        CategoryValidationResult firstFail = report.getFailedCategories().get(0);
        return Optional.of(String.format("Minimum order value for %s is %.2f LKR. Your current category total is %.2f LKR. Please add %.2f LKR more of %s.",
                firstFail.getCategory().name(), firstFail.getMinimumRequired(), firstFail.getSubtotal(), firstFail.getRemainingRequired(), firstFail.getCategory().name()));
    }

    // Generates a comprehensive billing report with category breakdowns and Decorator pattern bill component.
    public K2636550_BillingReport generateBillingReport(List<K2636550_OrderItem> items, Map<Integer, K2636550_ProductCategory> categoryMap) {
        if (items == null || items.isEmpty()) {
            return generateFallbackReport(0.0);
        }

        Map<K2636550_ProductCategory, Double> categorySubtotals = calculateCategorySubtotals(items, categoryMap);

        double totalProductValue = 0.0;
        for (double subtotal : categorySubtotals.values()) {
            totalProductValue += subtotal;
        }

        boolean qualifiesForDiscount = totalProductValue > 10000.00; // Strict > LKR 10,000 threshold

        double totalDiscount = 0.0;
        double totalDeliveryFee = 0.0;
        double totalTax = 0.0;
        List<CategoryDetail> categoryDetails = new ArrayList<>();

        for (Map.Entry<K2636550_ProductCategory, Double> entry : categorySubtotals.entrySet()) {
            K2636550_ProductCategory category = entry.getKey();
            double catSubtotal = entry.getValue();
            K2636550_PricingStrategy strategy = K2636550_PricingStrategyRegistry.getStrategy(category);

            double catDiscount = qualifiesForDiscount ? (catSubtotal * strategy.getDiscountRate()) : 0.0;
            double catDeliveryFee = strategy.getDeliveryFee(); // Fee charged once per distinct category
            double catTaxableBase = catSubtotal - catDiscount + catDeliveryFee;
            double catTax = catTaxableBase * strategy.getTaxRate();

            totalDiscount += catDiscount;
            totalDeliveryFee += catDeliveryFee;
            totalTax += catTax;

            categoryDetails.add(new CategoryDetail(
                    category, catSubtotal, strategy.getDiscountRate(), catDiscount,
                    catDeliveryFee, strategy.getTaxRate(), catTax, catTaxableBase
            ));
        }

        double discountedProductValue = totalProductValue - totalDiscount;
        double taxableAmount = discountedProductValue + totalDeliveryFee;
        double finalAmount = discountedProductValue + totalDeliveryFee + totalTax;
        String orderType = categorySubtotals.size() <= 1 ? "Single-Category Order" : "Mixed-Category Order";

        return new K2636550_BillingReport(
                totalProductValue, qualifiesForDiscount, totalDiscount, discountedProductValue,
                totalDeliveryFee, taxableAmount, totalTax, finalAmount, orderType, categoryDetails
        );
    }

    public K2636550_BillingReport generateFallbackReport(double totalAmount) {
        List<CategoryDetail> details = List.of(new CategoryDetail(
                K2636550_ProductCategory.VEGETABLES, totalAmount, 0.0, 0.0, 0.0, 0.0, 0.0, totalAmount
        ));
        return new K2636550_BillingReport(
                totalAmount, false, 0.0, totalAmount, 0.0, totalAmount, 0.0, totalAmount, "Single-Category Order", details
        );
    }

    public K2636550_BillComponent generateBillForItems(List<K2636550_OrderItem> items, Map<Integer, K2636550_ProductCategory> categoryMap) {
        K2636550_BillingReport report = generateBillingReport(items, categoryMap);

        K2636550_BillComponent bill = new K2636550_BaseBill(report.getTotalProductValue());
        if (report.getTotalDiscount() > 0) {
            bill = new K2636550_DiscountDecorator(bill, report.getTotalDiscount());
        }
        if (report.getTotalDeliveryFee() > 0) {
            bill = new K2636550_DeliveryFeeDecorator(bill, report.getTotalDeliveryFee());
        }
        if (report.getTotalTax() > 0) {
            bill = new K2636550_TaxDecorator(bill, report.getTotalTax());
        }

        return bill;
    }

    // Legacy compatibility method for basic bill generation.
    public K2636550_BillComponent generateBill(double subtotal, double discount, double deliveryFee, double taxRate) {
        K2636550_BillComponent bill = new K2636550_BaseBill(subtotal);
        if (discount > 0) {
            bill = new K2636550_DiscountDecorator(bill, discount);
        }
        if (deliveryFee > 0) {
            bill = new K2636550_DeliveryFeeDecorator(bill, deliveryFee);
        }
        if (taxRate > 0) {
            double taxAmount = (subtotal - discount + deliveryFee) * taxRate;
            bill = new K2636550_TaxDecorator(bill, taxAmount);
        }
        return bill;
    }

    // Persists the generated invoice details to the database with duplicate prevention.
    public void saveInvoice(int orderId, String customerName, String customerNic, String customerPhone, String customerEmail, String customerAddress, String deliveryDate, String billDetails, double finalAmount) {
        if (invoiceRepository.findByOrderId(orderId).isEmpty()) {
            invoiceRepository.saveInvoice(orderId, customerName, customerNic, customerPhone, customerEmail, customerAddress, deliveryDate, billDetails, finalAmount);
        }
    }

    private Map<K2636550_ProductCategory, Double> calculateCategorySubtotals(List<K2636550_OrderItem> items, Map<Integer, K2636550_ProductCategory> categoryMap) {
        Map<K2636550_ProductCategory, Double> categorySubtotals = new EnumMap<>(K2636550_ProductCategory.class);
        for (K2636550_OrderItem item : items) {
            K2636550_ProductCategory category = categoryMap.getOrDefault(item.getProductId(), K2636550_ProductCategory.VEGETABLES);
            categorySubtotals.put(category, categorySubtotals.getOrDefault(category, 0.0) + item.getSubtotal());
        }
        return categorySubtotals;
    }
}
