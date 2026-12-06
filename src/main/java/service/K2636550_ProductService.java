package service;

import model.K2636550_Product;
import model.K2636550_ProductCategory;
import repository.K2636550_ProductRepository;

import java.util.List;
import java.util.Optional;

// Manages grocery product inventory, catalog listing, and stock management.
public class K2636550_ProductService {
    private final K2636550_ProductRepository productRepository = new K2636550_ProductRepository();

    public List<K2636550_Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Optional<K2636550_Product> getProductById(int id) {
        return productRepository.findById(id);
    }

    public boolean addProduct(String name, K2636550_ProductCategory category, double price, double stock, String unit) {
        return productRepository.addProduct(name, category, price, stock, unit);
    }

    public boolean updateStock(int productId, double stock) {
        return productRepository.updateStock(productId, stock);
    }

    public boolean updateProduct(int productId, String name, K2636550_ProductCategory category, double price, double stock, String unit) {
        return productRepository.updateProduct(productId, name, category, price, stock, unit);
    }

    public boolean deleteProduct(int productId) {
        return productRepository.deleteProduct(productId);
    }
}
