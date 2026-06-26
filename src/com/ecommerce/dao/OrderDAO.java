package com.ecommerce.dao;

import com.ecommerce.db.DBConnection;
import com.ecommerce.model.CartItem;
import com.ecommerce.model.Order;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Order-related database operations.
 * The placeOrder method uses JDBC transactions for atomicity.
 */
public class OrderDAO {

    /**
     * Places an order using a full JDBC transaction:
     * 1. INSERT into orders
     * 2. INSERT each cart item into order_items
     * 3. UPDATE product stock for each item
     * 4. Clear the user's cart
     *
     * Rolls back on any failure.
     *
     * @param userId the user's ID
     * @param items  the list of CartItem objects from the user's cart
     * @return true if the order was placed successfully
     */
    public boolean placeOrder(int userId, List<CartItem> items) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // BEGIN TRANSACTION

            // 1. Calculate total amount
            double totalAmount = 0;
            for (CartItem item : items) {
                totalAmount += item.getPrice() * item.getQuantity();
            }

            // 2. INSERT into orders
            String orderSql = "INSERT INTO orders (user_id, total_amount, status) VALUES (?, ?, 'pending')";
            int orderId;
            try (PreparedStatement ps = conn.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, userId);
                ps.setDouble(2, totalAmount);
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        orderId = keys.getInt(1);
                    } else {
                        throw new SQLException("Failed to get generated order ID.");
                    }
                }
            }

            // 3. INSERT each item into order_items and UPDATE product stock
            String itemSql = "INSERT INTO order_items (order_id, product_id, quantity, price_at_purchase) VALUES (?, ?, ?, ?)";
            String stockSql = "UPDATE products SET stock_quantity = stock_quantity - ? WHERE product_id = ? AND stock_quantity >= ?";

            for (CartItem item : items) {
                // Insert order item
                try (PreparedStatement itemPs = conn.prepareStatement(itemSql)) {
                    itemPs.setInt(1, orderId);
                    itemPs.setInt(2, item.getProductId());
                    itemPs.setInt(3, item.getQuantity());
                    itemPs.setDouble(4, item.getPrice());
                    itemPs.executeUpdate();
                }

                // Update stock (with check to prevent negative stock)
                try (PreparedStatement stockPs = conn.prepareStatement(stockSql)) {
                    stockPs.setInt(1, item.getQuantity());
                    stockPs.setInt(2, item.getProductId());
                    stockPs.setInt(3, item.getQuantity());
                    int updated = stockPs.executeUpdate();
                    if (updated == 0) {
                        throw new SQLException("Insufficient stock for product: " + item.getProductName());
                    }
                }
            }

            // 4. Clear the user's cart
            String clearCartSql = "DELETE FROM cart WHERE user_id = ?";
            try (PreparedStatement clearPs = conn.prepareStatement(clearCartSql)) {
                clearPs.setInt(1, userId);
                clearPs.executeUpdate();
            }

            conn.commit(); // COMMIT TRANSACTION
            return true;

        } catch (SQLException e) {
            System.err.println("  [ERROR] Order failed: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback(); // ROLLBACK TRANSACTION
                    System.out.println("  [INFO] Transaction rolled back.");
                } catch (SQLException rollbackEx) {
                    System.err.println("  [ERROR] Rollback failed: " + rollbackEx.getMessage());
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true); // Restore default
                } catch (SQLException e) {
                    System.err.println("  [ERROR] Failed to reset auto-commit: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Retrieves all orders for a specific user.
     *
     * @param userId the user's ID
     * @return list of Order objects
     */
    public List<Order> getOrdersByUser(int userId) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE user_id = ? ORDER BY order_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(extractOrder(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("  [ERROR] Failed to get orders: " + e.getMessage());
        }
        return orders;
    }

    /**
     * Retrieves all orders (admin operation).
     *
     * @return list of all Order objects
     */
    public List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders ORDER BY order_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                orders.add(extractOrder(rs));
            }
        } catch (SQLException e) {
            System.err.println("  [ERROR] Failed to get all orders: " + e.getMessage());
        }
        return orders;
    }

    /**
     * Updates the status of an order (admin operation).
     *
     * @param orderId the order's ID
     * @param status  the new status ('pending', 'confirmed', or 'cancelled')
     * @return true if update was successful
     */
    public boolean updateOrderStatus(int orderId, String status) {
        String sql = "UPDATE orders SET status = ? WHERE order_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, orderId);

            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            System.err.println("  [ERROR] Failed to update order status: " + e.getMessage());
            return false;
        }
    }

    /**
     * Helper method to extract an Order from a ResultSet row.
     */
    private Order extractOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setOrderId(rs.getInt("order_id"));
        order.setUserId(rs.getInt("user_id"));
        order.setTotalAmount(rs.getDouble("total_amount"));
        order.setStatus(rs.getString("status"));
        order.setOrderDate(rs.getTimestamp("order_date"));
        return order;
    }
}
