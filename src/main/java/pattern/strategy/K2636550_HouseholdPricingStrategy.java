package pattern.strategy;

import model.K2636550_Product;

// Pricing strategy for Household category enforcing LKR 4000 min order, LKR 500 delivery fee, 10% discount, and 10% tax.
public class K2636550_HouseholdPricingStrategy implements K2636550_PricingStrategy {

    @Override
    public double getMinimumOrderValue() {
        return 4000.00;
    }

    @Override
    public double getDeliveryFee() {
        return 500.00;
    }

    @Override
    public double getDiscountRate() {
        return 0.10; // 10%
    }

    @Override
    public double getTaxRate() {
        return 0.10; // 10%
    }

    @Override
    public double calculateSubtotal(double price, double quantity) {
        return price * quantity;
    }

    @Override
    public double calculatePrice(K2636550_Product product, double quantity) {
        return product.getPrice() * quantity;
    }
}
