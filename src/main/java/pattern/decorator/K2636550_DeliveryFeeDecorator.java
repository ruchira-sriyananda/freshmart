package pattern.decorator;

// Decorator adding delivery fees to the bill.
public class K2636550_DeliveryFeeDecorator extends K2636550_BillDecorator {
    private final double deliveryFee;

    public K2636550_DeliveryFeeDecorator(K2636550_BillComponent wrappee, double deliveryFee) {
        super(wrappee);
        this.deliveryFee = deliveryFee;
    }

    @Override
    public double getCost() {
        return wrappee.getCost() + deliveryFee;
    }

    @Override
    public String getDescription() {
        return wrappee.getDescription() + "\nDelivery Fee: +" + String.format("%.2f LKR", deliveryFee);
    }
}
