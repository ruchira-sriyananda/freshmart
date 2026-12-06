package model;

// Represents an individual item within an order containing product reference, unit price, and quantity
public class K2636550_OrderItem {
    private int id;
    private int productId;
    private String productName;
    private String category;
    private double unitPrice;
    private double quantity;
    private String unit;

    // Constructor for new order item with complete product metadata
    public K2636550_OrderItem(int productId, String productName, String category, double unitPrice, double quantity, String unit) {
        this.productId = productId;
        this.productName = productName;
        this.category = category != null ? category : "";
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.unit = unit != null ? unit : "pieces";
    }

    // Constructor for DB retrieved order item with item ID
    public K2636550_OrderItem(int id, int productId, String productName, String category, double unitPrice, double quantity, String unit) {
        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.category = category != null ? category : "";
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.unit = unit != null ? unit : "pieces";
    }

    // Overloaded constructor for legacy basic item creation
    public K2636550_OrderItem(int productId, String productName, double unitPrice, double quantity) {
        this(productId, productName, "", unitPrice, quantity, "pieces");
    }

    // Overloaded constructor for legacy retrieved item creation
    public K2636550_OrderItem(int id, int productId, String productName, double unitPrice, double quantity) {
        this(id, productId, productName, "", unitPrice, quantity, "pieces");
    }

    // Getter methods for order item properties
    public int getId() { return id; }
    public int getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getCategory() { return category; }
    public double getUnitPrice() { return unitPrice; }
    public double getQuantity() { return quantity; }
    public String getUnit() { return unit; }

    // Calculates total subtotal for this item (unit price * quantity)
    public double getSubtotal() { return unitPrice * quantity; }
}
