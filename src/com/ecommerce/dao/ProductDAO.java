package com.ecommerce.dao;

import com.ecommerce.db.DBConnection;
import com.ecommerce.model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Product-related database operations.
 */
public class ProductDAO {

    /**
     * Adds a new product to the database (admin operation).
     *
     * @param product the Product to add
     * @return true if insertion was successful
     */
    public boolean addProduct(Product product) {
        String sql = "INSERT INTO products (name, description, price, stock_quantity) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, product.getName());
            ps.setString(2, product.getDescription());
            ps.setDouble(3, product.getPrice());
            ps.setInt(4, product.getStockQuantity());

            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            System.err.println("  [ERROR] Failed to add product: " + e.getMessage());
            return false;
        }
    }

    /**
     * Retrieves all products from the database.
     *
     * @return list of all Product objects
     */
    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products ORDER BY product_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(extractProduct(rs));
            }
        } catch (SQLException e) {
            System.err.println("  [ERROR] Failed to retrieve products: " + e.getMessage());
        }
        return products;
    }

    /**
     * Retrieves a product by its ID.
     *
     * @param productId the product's ID
     * @return Product object or null
     */
    public Product getProductById(int productId) {
        String sql = "SELECT * FROM products WHERE product_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractProduct(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("  [ERROR] Failed to get product: " + e.getMessage());
        }
        return null;
    }

    /**
     * Updates an existing product (admin operation).
     *
     * @param product the Product with updated values
     * @return true if update was successful
     */
    public boolean updateProduct(Product product) {
        String sql = "UPDATE products SET name = ?, description = ?, price = ?, stock_quantity = ? WHERE product_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, product.getName());
            ps.setString(2, product.getDescription());
            ps.setDouble(3, product.getPrice());
            ps.setInt(4, product.getStockQuantity());
            ps.setInt(5, product.getProductId());

            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            System.err.println("  [ERROR] Failed to update product: " + e.getMessage());
            return false;
        }
    }

    /**
     * Deletes a product by its ID (admin operation).
     *
     * @param productId the product's ID
     * @return true if deletion was successful
     */
    public boolean deleteProduct(int productId) {
        String sql = "DELETE FROM products WHERE product_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, productId);
            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            System.err.println("  [ERROR] Failed to delete product: " + e.getMessage());
            return false;
        }
    }

    /**
     * Updates only the stock quantity of a product.
     *
     * @param productId the product's ID
     * @param newQty    the new stock quantity
     * @return true if update was successful
     */
    public boolean updateStock(int productId, int newQty) {
        String sql = "UPDATE products SET stock_quantity = ? WHERE product_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, newQty);
            ps.setInt(2, productId);

            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            System.err.println("  [ERROR] Failed to update stock: " + e.getMessage());
            return false;
        }
    }

    /**
     * Helper method to extract a Product from a ResultSet row.
     */
    private Product extractProduct(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setProductId(rs.getInt("product_id"));
        product.setName(rs.getString("name"));
        product.setDescription(rs.getString("description"));
        product.setPrice(rs.getDouble("price"));
        product.setStockQuantity(rs.getInt("stock_quantity"));
        return product;
    }
}
