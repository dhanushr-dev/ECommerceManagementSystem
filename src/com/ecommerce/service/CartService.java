package com.ecommerce.service;

import com.ecommerce.dao.CartDAO;
import com.ecommerce.dao.ProductDAO;
import com.ecommerce.model.CartItem;
import com.ecommerce.model.Product;

import java.util.List;

/**
 * Service layer for Cart operations.
 * Provides stock validation and formatted cart display.
 */
public class CartService {

    private final CartDAO cartDAO = new CartDAO();
    private final ProductDAO productDAO = new ProductDAO();

    /**
     * Adds a product to the user's cart after checking stock availability.
     *
     * @param userId    the user's ID
     * @param productId the product's ID
     * @param quantity  the quantity to add
     * @return true if the item was added successfully
     */
    public boolean addToCart(int userId, int productId, int quantity) {
        if (quantity <= 0) {
            System.out.println("  [!] Quantity must be greater than 0.");
            return false;
        }

        // Check if product exists and has sufficient stock
        Product product = productDAO.getProductById(productId);
        if (product == null) {
            System.out.println("  [!] Product not found.");
            return false;
        }
        if (product.getStockQuantity() < quantity) {
            System.out.println("  [!] Insufficient stock. Available: " + product.getStockQuantity());
            return false;
        }

        return cartDAO.addToCart(userId, productId, quantity);
    }

    /**
     * Retrieves cart items for a user.
     */
    public List<CartItem> getCartByUser(int userId) {
        return cartDAO.getCartByUser(userId);
    }

    /**
     * Removes an item from the cart.
     */
    public boolean removeFromCart(int cartId) {
        return cartDAO.removeFromCart(cartId);
    }

    /**
     * Clears the user's entire cart.
     */
    public boolean clearCart(int userId) {
        return cartDAO.clearCart(userId);
    }

    /**
     * Displays the user's cart in a formatted table with total price.
     *
     * @param userId the user's ID
     */
    public void viewCart(int userId) {
        List<CartItem> items = cartDAO.getCartByUser(userId);

        if (items.isEmpty()) {
            System.out.println("\n  Your cart is empty.");
            return;
        }

        double total = 0;

        System.out.println("\n  ╔══════╦════════════════════════════════╦══════════╦══════╦════════════╗");
        System.out.println("  ║ ID   ║ Product Name                   ║ Price    ║ Qty  ║ Subtotal   ║");
        System.out.println("  ╠══════╬════════════════════════════════╬══════════╬══════╬════════════╣");

        for (CartItem item : items) {
            double subtotal = item.getPrice() * item.getQuantity();
            total += subtotal;
            System.out.printf("  ║ %-4d ║ %-30s ║ %8.2f ║ %4d ║ %10.2f ║%n",
                    item.getCartId(),
                    truncate(item.getProductName(), 30),
                    item.getPrice(),
                    item.getQuantity(),
                    subtotal);
        }

        System.out.println("  ╠══════╩════════════════════════════════╩══════════╩══════╬════════════╣");
        System.out.printf("  ║                                          TOTAL        ║ %10.2f ║%n", total);
        System.out.println("  ╚═══════════════════════════════════════════════════════╩════════════╝");
    }

    /**
     * Truncates a string to the specified max length.
     */
    private String truncate(String text, int maxLen) {
        if (text == null) return "";
        return text.length() <= maxLen ? text : text.substring(0, maxLen - 2) + "..";
    }
}
