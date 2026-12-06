package pattern.strategy;

import model.K2636550_Product;

// Pricing strategy for Vegetables category enforcing LKR 2000 min order, LKR 300 delivery fee, 5% discount, and 5% tax.
public class K2636550_VegetablePricingStrategy implements K2636550_PricingStrategy {

    @Override
    public double getMinimumOrderValue() {
        return 2000.00;
    }

    @Override
    public double getDeliveryFee() {
        return 300.00;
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
