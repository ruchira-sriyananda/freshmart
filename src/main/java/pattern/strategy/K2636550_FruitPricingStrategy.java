package pattern.strategy;

import model.K2636550_Product;

// Pricing strategy for Fruits category enforcing LKR 2500 min order, LKR 350 delivery fee, 5% discount, and 5% tax.
public class K2636550_FruitPricingStrategy implements K2636550_PricingStrategy {

    @Override
    public double getMinimumOrderValue() {
        return 2500.00;
    }

    @Override
    public double getDeliveryFee() {
        return 350.00;
    }

    @Override
    public double getDiscountRate() {
        return 0.05; // 5%
    }

    @Override
    public double getTaxRate() {
        return 0.05; // 5%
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
