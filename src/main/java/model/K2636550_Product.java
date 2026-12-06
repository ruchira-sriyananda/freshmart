package model;

// Represents a grocery product entity with pricing, category, unit of measurement, and stock status tracking (AS03).
public class K2636550_Product {
    private int id;
    private String name;
    private K2636550_ProductCategory category;
    private double price;
    private double stock;
    private String unit;
    private K2636550_StockStatus stockStatus;

    public K2636550_Product(int id, String name, K2636550_ProductCategory category, double price, double stock, String unit, K2636550_StockStatus stockStatus) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.unit = unit != null ? unit : "pieces";
        this.stockStatus = stockStatus;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public K2636550_ProductCategory getCategory() { return category; }
    public double getPrice() { return price; }
    public double getStock() { return stock; }
    public String getUnit() { return unit; }
    public K2636550_StockStatus getStockStatus() { return stockStatus; }

    public void setStock(double stock) {
        this.stock = stock;
        if (stock <= 0) {
            this.stockStatus = K2636550_StockStatus.OUT_OF_STOCK;
        } else if (stock <= 5) {
            this.stockStatus = K2636550_StockStatus.LOW_STOCK; // AS03: quantities between 1 and 5
        } else {
            this.stockStatus = K2636550_StockStatus.IN_STOCK; // AS03: quantities above 5
        }
    }
}
