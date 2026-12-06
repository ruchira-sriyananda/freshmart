package pattern.decorator;

// Decorator implementing category discount calculations on bills.
public class K2636550_DiscountDecorator extends K2636550_BillDecorator {
    private final double discountAmount;

    public K2636550_DiscountDecorator(K2636550_BillComponent wrappee, double discountAmount) {
        super(wrappee);
        this.discountAmount = discountAmount;
    }

    @Override
    public double getCost() {
        return Math.max(0.0, wrappee.getCost() - discountAmount);
    }

    @Override
    public String getDescription() {
        return wrappee.getDescription() + "\nDiscount: -" + String.format("%.2f LKR", discountAmount);
    }
}
