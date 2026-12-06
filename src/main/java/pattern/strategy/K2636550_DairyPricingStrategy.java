package pattern.strategy;

import model.K2636550_Product;

// Pricing strategy for Dairy category enforcing LKR 3000 min order, LKR 400 delivery fee, 8% discount, and 8% tax.
public class K2636550_DairyPricingStrategy implements K2636550_PricingStrategy {

    @Override
    public double getMinimumOrderValue() {
        return 3000.00;
    }

    @Override
    public double getDeliveryFee() {
        return 400.00;
    }

    @Override
    public double getDiscountRate() {
        return 0.08; // 8%
    }

    @Override
    public double getTaxRate() {
        return 0.08; // 8%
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
