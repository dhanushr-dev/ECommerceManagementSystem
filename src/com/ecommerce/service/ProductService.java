package com.ecommerce.service;

import com.ecommerce.dao.ProductDAO;
import com.ecommerce.model.Product;

import java.util.List;

/**
 * Service layer for Product operations.
 * Provides validation logic before delegating to ProductDAO.
 */
public class ProductService {

    private final ProductDAO productDAO = new ProductDAO();

    /**
     * Adds a new product after validation.
     *
     * @param product the Product to add
     * @return true if product was added successfully
     */
    public boolean addProduct(Product product) {
        if (!validateProduct(product)) {
            return false;
        }
        return productDAO.addProduct(product);
    }

    /**
     * Retrieves all products.
     */
    public List<Product> getAllProducts() {
        return productDAO.getAllProducts();
    }

    /**
     * Retrieves a product by ID.
     */
    public Product getProductById(int productId) {
        return productDAO.getProductById(productId);
    }

    /**
     * Updates an existing product after validation.
     *
     * @param product the Product with updated values
     * @return true if update was successful
     */
    public boolean updateProduct(Product product) {
        if (!validateProduct(product)) {
            return false;
        }
        return productDAO.updateProduct(product);
    }

    /**
     * Deletes a product by ID.
     */
    public boolean deleteProduct(int productId) {
        return productDAO.deleteProduct(productId);
    }

    /**
     * Updates stock quantity for a product.
     */
    public boolean updateStock(int productId, int newQty) {
        if (newQty < 0) {
            System.out.println("  [!] Stock quantity cannot be negative.");
            return false;
        }
        return productDAO.updateStock(productId, newQty);
    }

    /**
     * Validates product fields: name not empty, price > 0, stock >= 0.
     */
    private boolean validateProduct(Product product) {
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            System.out.println("  [!] Product name cannot be empty.");
            return false;
        }
        if (product.getPrice() <= 0) {
            System.out.println("  [!] Product price must be greater than 0.");
            return false;
        }
        if (product.getStockQuantity() < 0) {
            System.out.println("  [!] Stock quantity cannot be negative.");
            return false;
        }
        return true;
    }
}
