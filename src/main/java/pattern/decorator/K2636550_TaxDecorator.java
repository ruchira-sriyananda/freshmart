package pattern.decorator;

// Decorator adding calculated category taxes to the bill.
public class K2636550_TaxDecorator extends K2636550_BillDecorator {
    private final double taxAmount;

    public K2636550_TaxDecorator(K2636550_BillComponent wrappee, double taxAmount) {
        super(wrappee);
        this.taxAmount = taxAmount;
    }

    @Override
    public double getCost() {
        return wrappee.getCost() + taxAmount;
    }

    @Override
    public String getDescription() {
        return wrappee.getDescription() + "\nApplicable Taxes: +" + 
                String.format("%.2f LKR", taxAmount);
    }
}
