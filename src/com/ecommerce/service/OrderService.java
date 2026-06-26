package com.ecommerce.service;

import com.ecommerce.dao.OrderDAO;
import com.ecommerce.model.CartItem;
import com.ecommerce.model.Order;

import java.util.List;

/**
 * Service layer for Order operations.
 * Validates cart before placing orders and provides formatted order display.
 */
public class OrderService {

    private final OrderDAO orderDAO = new OrderDAO();

    /**
     * Places an order for the user. Validates that the cart is not empty.
     *
     * @param userId the user's ID
     * @param items  the user's cart items
     * @return true if the order was placed successfully
     */
    public boolean placeOrder(int userId, List<CartItem> items) {
        if (items == null || items.isEmpty()) {
            System.out.println("  [!] Your cart is empty. Add items before placing an order.");
            return false;
        }
        return orderDAO.placeOrder(userId, items);
    }

    /**
     * Retrieves all orders for a user.
     */
    public List<Order> getOrdersByUser(int userId) {
        return orderDAO.getOrdersByUser(userId);
    }

    /**
     * Retrieves all orders (admin operation).
     */
    public List<Order> getAllOrders() {
        return orderDAO.getAllOrders();
    }

    /**
     * Updates the status of an order (admin operation).
     *
     * @param orderId the order's ID
     * @param status  the new status
     * @return true if update was successful
     */
    public boolean updateOrderStatus(int orderId, String status) {
        if (status == null || status.trim().isEmpty()) {
            System.out.println("  [!] Status cannot be empty.");
            return false;
        }

        String normalizedStatus = status.trim().toLowerCase();
        if (!normalizedStatus.equals("pending") &&
            !normalizedStatus.equals("confirmed") &&
            !normalizedStatus.equals("cancelled")) {
            System.out.println("  [!] Invalid status. Use: pending, confirmed, or cancelled.");
            return false;
        }

        return orderDAO.updateOrderStatus(orderId, normalizedStatus);
    }

    /**
     * Prints a formatted order summary for a list of orders.
     *
     * @param orders the list of orders to display
     */
    public void printOrderSummary(List<Order> orders) {
        if (orders.isEmpty()) {
            System.out.println("\n  No orders found.");
            return;
        }

        System.out.println("\n  ╔══════════╦══════════╦══════════════╦════════════╦═════════════════════╗");
        System.out.println("  ║ Order ID ║ User ID  ║ Total Amount ║ Status     ║ Order Date          ║");
        System.out.println("  ╠══════════╬══════════╬══════════════╬════════════╬═════════════════════╣");

        for (Order order : orders) {
            System.out.printf("  ║ %-8d ║ %-8d ║ %12.2f ║ %-10s ║ %-19s ║%n",
                    order.getOrderId(),
                    order.getUserId(),
                    order.getTotalAmount(),
                    order.getStatus(),
                    order.getOrderDate() != null ? order.getOrderDate().toString().substring(0, 19) : "N/A");
        }

        System.out.println("  ╚══════════╩══════════╩══════════════╩════════════╩═════════════════════╝");
    }
}
