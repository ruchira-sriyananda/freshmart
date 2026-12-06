package pattern.strategy;

import model.K2636550_Product;

// Strategy interface defining category-specific financial rates, minimum order values, and billing calculations.
public interface K2636550_PricingStrategy {
    double getMinimumOrderValue();
    double getDeliveryFee();
    double getDiscountRate();
    double getTaxRate();
    double calculateSubtotal(double price, double quantity);
    double calculatePrice(K2636550_Product product, double quantity);
}
