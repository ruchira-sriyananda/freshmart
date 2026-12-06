package pattern.decorator;

// Abstract decorator class wrapping bill components for dynamic additions.
public abstract class K2636550_BillDecorator implements K2636550_BillComponent {
    protected K2636550_BillComponent wrappee;

    public K2636550_BillDecorator(K2636550_BillComponent wrappee) {
        this.wrappee = wrappee;
    }

    @Override
    public double getCost() {
        return wrappee.getCost();
    }

    @Override
    public String getDescription() {
        return wrappee.getDescription();
    }
}
