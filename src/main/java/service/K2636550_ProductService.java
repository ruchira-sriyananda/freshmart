package service;

import model.K2636550_Product;
import model.K2636550_ProductCategory;
import repository.K2636550_ProductRepository;

import java.util.List;
import java.util.Optional;

// Service layer managing grocery product inventory catalog, listing, and stock operations
public class K2636550_ProductService {
    private final K2636550_ProductRepository productRepository = new K2636550_ProductRepository();

    // Returns a list of all products in the inventory catalog
    public List<K2636550_Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Returns an optional product matching the given ID
    public Optional<K2636550_Product> getProductById(int id) {
        return productRepository.findById(id);
    }

    // Adds a new product to inventory catalog
    public boolean addProduct(String name, K2636550_ProductCategory category, double price, double stock, String unit) {
        return productRepository.addProduct(name, category, price, stock, unit);
    }

    // Updates stock quantity for a product
    public boolean updateStock(int productId, double stock) {
        return productRepository.updateStock(productId, stock);
    }

    // Updates product details and stock information
    public boolean updateProduct(int productId, String name, K2636550_ProductCategory category, double price, double stock, String unit) {
        return productRepository.updateProduct(productId, name, category, price, stock, unit);
    }

    // Deletes a product from inventory catalog
    public boolean deleteProduct(int productId) {
        return productRepository.deleteProduct(productId);
    }
}
