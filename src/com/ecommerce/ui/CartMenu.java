package com.ecommerce.ui;

import com.ecommerce.model.CartItem;
import com.ecommerce.model.User;
import com.ecommerce.service.CartService;
import com.ecommerce.service.OrderService;

import java.util.List;
import java.util.Scanner;

/**
 * Cart menu console UI — displays cart items and provides
 * options to remove items or proceed to checkout.
 */
public class CartMenu {

    private final User user;
    private final Scanner scanner;
    private final CartService cartService;
    private final OrderService orderService;

    public CartMenu(User user, Scanner scanner, CartService cartService, OrderService orderService) {
        this.user = user;
        this.scanner = scanner;
        this.cartService = cartService;
        this.orderService = orderService;
    }

    /**
     * Starts the cart menu loop.
     */
    public void start() {
        int choice;
        do {
            printCartMenu();
            choice = readInt();

            switch (choice) {
                case 1:
                    removeItem();
                    break;
                case 2:
                    clearCart();
                    break;
                case 3:
                    checkout();
                    return; // Exit cart menu after checkout attempt
                case 4:
                    return; // Go back
                default:
                    System.out.println("  [!] Invalid choice. Please enter 1-4.");
            }
        } while (true);
    }

    /**
     * Removes a specific item from the cart.
     */
    private void removeItem() {
        System.out.print("\n  Enter Cart ID to remove: ");
        int cartId = readInt();

        if (cartService.removeFromCart(cartId)) {
            System.out.println("  ✔ Item removed from cart.");
        } else {
            System.out.println("  ✘ Failed to remove item. Check the Cart ID.");
        }

        // Refresh cart display
        cartService.viewCart(user.getUserId());
    }

    /**
     * Clears all items from the cart.
     */
    private void clearCart() {
        System.out.print("  Clear entire cart? (yes/no): ");
        String confirm = scanner.nextLine().trim();

        if ("yes".equalsIgnoreCase(confirm)) {
            if (cartService.clearCart(user.getUserId())) {
                System.out.println("  ✔ Cart cleared.");
            } else {
                System.out.println("  ✘ Failed to clear cart.");
            }
        } else {
            System.out.println("  Cart not cleared.");
        }
    }

    /**
     * Proceeds to checkout — places the order.
     */
    private void checkout() {
        List<CartItem> items = cartService.getCartByUser(user.getUserId());

        if (items.isEmpty()) {
            System.out.println("\n  [!] Your cart is empty. Nothing to checkout.");
            return;
        }

        System.out.print("\n  Confirm checkout and place order? (yes/no): ");
        String confirm = scanner.nextLine().trim();

        if ("yes".equalsIgnoreCase(confirm)) {
            if (orderService.placeOrder(user.getUserId(), items)) {
                System.out.println("  ✔ Order placed successfully! Thank you for shopping.");
            } else {
                System.out.println("  ✘ Checkout failed. Please try again.");
            }
        } else {
            System.out.println("  Checkout cancelled.");
        }
    }

    /**
     * Prints the cart menu options.
     */
    private void printCartMenu() {
        System.out.println("\n  ──────────────── CART MENU ─────────────────");
        System.out.println("  │  1. Remove an Item                       │");
        System.out.println("  │  2. Clear Entire Cart                    │");
        System.out.println("  │  3. Proceed to Checkout                  │");
        System.out.println("  │  4. Go Back                              │");
        System.out.println("  ────────────────────────────────────────────");
        System.out.print("  Enter your choice: ");
    }

    private int readInt() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
