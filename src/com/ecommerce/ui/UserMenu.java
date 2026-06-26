package com.ecommerce.ui;

import com.ecommerce.model.CartItem;
import com.ecommerce.model.Order;
import com.ecommerce.model.Product;
import com.ecommerce.model.User;
import com.ecommerce.service.CartService;
import com.ecommerce.service.OrderService;
import com.ecommerce.service.ProductService;

import java.util.List;
import java.util.Scanner;

/**
 * Console menu for customers (role = 'customer').
 * Provides product browsing, cart management, and order placement.
 */
public class UserMenu {

    private final User user;
    private final Scanner scanner;
    private final ProductService productService = new ProductService();
    private final CartService cartService = new CartService();
    private final OrderService orderService = new OrderService();

    public UserMenu(User user, Scanner scanner) {
        this.user = user;
        this.scanner = scanner;
    }

    /**
     * Starts the customer menu loop.
     */
    public void start() {
        int choice;
        do {
            printMenu();
            choice = readInt();

            switch (choice) {
                case 1:
                    browseProducts();
                    break;
                case 2:
                    addToCart();
                    break;
                case 3:
                    viewCart();
                    break;
                case 4:
                    placeOrder();
                    break;
                case 5:
                    viewMyOrders();
                    break;
                case 6:
                    System.out.println("\n  ✔ Logged out successfully.");
                    break;
                default:
                    System.out.println("  [!] Invalid choice. Please enter 1-6.");
            }
        } while (choice != 6);
    }

    /**
     * Displays all available products.
     */
    private void browseProducts() {
        List<Product> products = productService.getAllProducts();

        if (products.isEmpty()) {
            System.out.println("\n  No products available.");
            return;
        }

        System.out.println("\n  ╔══════╦════════════════════════════════╦══════════╦═══════╗");
        System.out.println("  ║  ID  ║ Product Name                   ║ Price    ║ Stock ║");
        System.out.println("  ╠══════╬════════════════════════════════╬══════════╬═══════╣");

        for (Product p : products) {
            System.out.printf("  ║ %-4d ║ %-30s ║ %8.2f ║ %5d ║%n",
                    p.getProductId(),
                    truncate(p.getName(), 30),
                    p.getPrice(),
                    p.getStockQuantity());
        }

        System.out.println("  ╚══════╩════════════════════════════════╩══════════╩═══════╝");
    }

    /**
     * Adds a product to the user's cart.
     */
    private void addToCart() {
        browseProducts();
        System.out.print("\n  Enter Product ID to add : ");
        int productId = readInt();
        System.out.print("  Enter Quantity          : ");
        int qty = readInt();

        if (cartService.addToCart(user.getUserId(), productId, qty)) {
            System.out.println("  ✔ Product added to cart!");
        } else {
            System.out.println("  ✘ Failed to add product to cart.");
        }
    }

    /**
     * Displays the user's cart.
     */
    private void viewCart() {
        cartService.viewCart(user.getUserId());

        List<CartItem> items = cartService.getCartByUser(user.getUserId());
        if (!items.isEmpty()) {
            new CartMenu(user, scanner, cartService, orderService).start();
        }
    }

    /**
     * Places an order from the cart.
     */
    private void placeOrder() {
        List<CartItem> items = cartService.getCartByUser(user.getUserId());

        if (items.isEmpty()) {
            System.out.println("\n  [!] Your cart is empty. Add products first.");
            return;
        }

        cartService.viewCart(user.getUserId());
        System.out.print("\n  Confirm order? (yes/no): ");
        String confirm = scanner.nextLine().trim();

        if ("yes".equalsIgnoreCase(confirm)) {
            if (orderService.placeOrder(user.getUserId(), items)) {
                System.out.println("  ✔ Order placed successfully!");
            } else {
                System.out.println("  ✘ Order failed. Please try again.");
            }
        } else {
            System.out.println("  Order cancelled.");
        }
    }

    /**
     * Displays the user's order history.
     */
    private void viewMyOrders() {
        List<Order> orders = orderService.getOrdersByUser(user.getUserId());
        orderService.printOrderSummary(orders);
    }

    /**
     * Prints the customer menu options.
     */
    private void printMenu() {
        System.out.println("\n  ══════════════════════════════════════════");
        System.out.println("  ║         CUSTOMER DASHBOARD             ║");
        System.out.println("  ══════════════════════════════════════════");
        System.out.println("  ║  1. Browse All Products                ║");
        System.out.println("  ║  2. Add Product to Cart                ║");
        System.out.println("  ║  3. View My Cart                       ║");
        System.out.println("  ║  4. Place Order                        ║");
        System.out.println("  ║  5. View My Orders                     ║");
        System.out.println("  ║  6. Logout                             ║");
        System.out.println("  ══════════════════════════════════════════");
        System.out.printf("  [Logged in as: %s]%n", user.getName());
        System.out.print("  Enter your choice: ");
    }

    private int readInt() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private String truncate(String text, int maxLen) {
        if (text == null) return "";
        return text.length() <= maxLen ? text : text.substring(0, maxLen - 2) + "..";
    }
}
