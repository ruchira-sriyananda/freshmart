package model;

// Enum representing inventory stock availability status (IN_STOCK, LOW_STOCK, OUT_OF_STOCK)
public enum K2636550_StockStatus {
    IN_STOCK,     // Stock level is above 5 units
    LOW_STOCK,    // Stock level is between 1 and 5 units
    OUT_OF_STOCK  // Stock level is 0 or negative
}
