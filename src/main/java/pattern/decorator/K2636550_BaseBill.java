package pattern.decorator;

// Base concrete bill component for subtotal cost calculation.
public class K2636550_BaseBill implements K2636550_BillComponent {
    private final double subtotal;

    public K2636550_BaseBill(double subtotal) {
        this.subtotal = subtotal;
    }

    @Override
    public double getCost() {
        return subtotal;
    }

    @Override
    public String getDescription() {
        return "Subtotal: " + String.format("%.2f LKR", subtotal);
    }
}
