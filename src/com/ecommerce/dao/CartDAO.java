package com.ecommerce.dao;

import com.ecommerce.db.DBConnection;
import com.ecommerce.model.CartItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Cart-related database operations.
 */
public class CartDAO {

    /**
     * Adds a product to the user's cart. If the product already exists
     * in the cart, the quantity is updated (incremented).
     *
     * @param userId    the user's ID
     * @param productId the product's ID
     * @param qty       the quantity to add
     * @return true if the operation was successful
     */
    public boolean addToCart(int userId, int productId, int qty) {
        // First, check if this product is already in the user's cart
        String checkSql = "SELECT cart_id, quantity FROM cart WHERE user_id = ? AND product_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement checkPs = conn.prepareStatement(checkSql)) {

            checkPs.setInt(1, userId);
            checkPs.setInt(2, productId);

            try (ResultSet rs = checkPs.executeQuery()) {
                if (rs.next()) {
                    // Product already in cart — update quantity
                    int existingQty = rs.getInt("quantity");
                    int cartId = rs.getInt("cart_id");
                    String updateSql = "UPDATE cart SET quantity = ? WHERE cart_id = ?";
                    try (PreparedStatement updatePs = conn.prepareStatement(updateSql)) {
                        updatePs.setInt(1, existingQty + qty);
                        updatePs.setInt(2, cartId);
                        return updatePs.executeUpdate() > 0;
                    }
                } else {
                    // New product in cart — insert
                    String insertSql = "INSERT INTO cart (user_id, product_id, quantity) VALUES (?, ?, ?)";
                    try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
                        insertPs.setInt(1, userId);
                        insertPs.setInt(2, productId);
                        insertPs.setInt(3, qty);
                        return insertPs.executeUpdate() > 0;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("  [ERROR] Failed to add to cart: " + e.getMessage());
            return false;
        }
    }

    /**
     * Retrieves all cart items for a user, including product name and price
     * via a JOIN on the products table.
     *
     * @param userId the user's ID
     * @return list of CartItem objects
     */
    public List<CartItem> getCartByUser(int userId) {
        List<CartItem> items = new ArrayList<>();
        String sql = "SELECT c.cart_id, c.user_id, c.product_id, c.quantity, " +
                     "p.name AS product_name, p.price " +
                     "FROM cart c " +
                     "JOIN products p ON c.product_id = p.product_id " +
                     "WHERE c.user_id = ? " +
                     "ORDER BY c.cart_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CartItem item = new CartItem();
                    item.setCartId(rs.getInt("cart_id"));
                    item.setUserId(rs.getInt("user_id"));
                    item.setProductId(rs.getInt("product_id"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setProductName(rs.getString("product_name"));
                    item.setPrice(rs.getDouble("price"));
                    items.add(item);
                }
            }
        } catch (SQLException e) {
            System.err.println("  [ERROR] Failed to get cart: " + e.getMessage());
        }
        return items;
    }

    /**
     * Removes a single item from the cart by cart_id.
     *
     * @param cartId the cart entry's ID
     * @return true if removal was successful
     */
    public boolean removeFromCart(int cartId) {
        String sql = "DELETE FROM cart WHERE cart_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, cartId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("  [ERROR] Failed to remove from cart: " + e.getMessage());
            return false;
        }
    }

    /**
     * Clears the entire cart for a user.
     *
     * @param userId the user's ID
     * @return true if clearing was successful
     */
    public boolean clearCart(int userId) {
        String sql = "DELETE FROM cart WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("  [ERROR] Failed to clear cart: " + e.getMessage());
            return false;
        }
    }
}
