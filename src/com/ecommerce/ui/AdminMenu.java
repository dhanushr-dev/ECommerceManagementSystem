package com.ecommerce.ui;

import com.ecommerce.model.Order;
import com.ecommerce.model.Product;
import com.ecommerce.model.User;
import com.ecommerce.service.OrderService;
import com.ecommerce.service.ProductService;
import com.ecommerce.service.UserService;

import java.util.List;
import java.util.Scanner;

/**
 * Console menu for administrators (role = 'admin').
 * Provides product management, order management, and user listing.
 */
public class AdminMenu {

    private final User admin;
    private final Scanner scanner;
    private final ProductService productService = new ProductService();
    private final OrderService orderService = new OrderService();
    private final UserService userService = new UserService();

    public AdminMenu(User admin, Scanner scanner) {
        this.admin = admin;
        this.scanner = scanner;
    }

    /**
     * Starts the admin menu loop.
     */
    public void start() {
        int choice;
        do {
            printMenu();
            choice = readInt();

            switch (choice) {
                case 1:
                    viewAllProducts();
                    break;
                case 2:
                    addNewProduct();
                    break;
                case 3:
                    updateProduct();
                    break;
                case 4:
                    deleteProduct();
                    break;
                case 5:
                    viewAllOrders();
                    break;
                case 6:
                    updateOrderStatus();
                    break;
                case 7:
                    viewAllUsers();
                    break;
                case 8:
                    System.out.println("\n  ✔ Admin logged out successfully.");
                    break;
                default:
                    System.out.println("  [!] Invalid choice. Please enter 1-8.");
            }
        } while (choice != 8);
    }

    /**
     * Displays all products in a formatted table.
     */
    private void viewAllProducts() {
        List<Product> products = productService.getAllProducts();

        if (products.isEmpty()) {
            System.out.println("\n  No products found.");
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
     * Prompts admin to add a new product.
     */
    private void addNewProduct() {
        System.out.println("\n  ─────────── ADD NEW PRODUCT ────────────");
        System.out.print("  Product Name        : ");
        String name = scanner.nextLine().trim();
        System.out.print("  Description         : ");
        String description = scanner.nextLine().trim();
        System.out.print("  Price               : ");
        double price = readDouble();
        System.out.print("  Stock Quantity      : ");
        int stock = readInt();

        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setStockQuantity(stock);

        if (productService.addProduct(product)) {
            System.out.println("  ✔ Product added successfully!");
        } else {
            System.out.println("  ✘ Failed to add product.");
        }
        System.out.println("  ──────────────────────────────────────────");
    }

    /**
     * Prompts admin to update an existing product.
     */
    private void updateProduct() {
        viewAllProducts();
        System.out.print("\n  Enter Product ID to update: ");
        int productId = readInt();

        Product existing = productService.getProductById(productId);
        if (existing == null) {
            System.out.println("  [!] Product not found.");
            return;
        }

        System.out.println("\n  ─────────── UPDATE PRODUCT ─────────────");
        System.out.println("  (Press Enter to keep current value)\n");

        System.out.printf("  Current Name [%s]: ", existing.getName());
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) name = existing.getName();

        System.out.printf("  Current Description [%s]: ", truncate(existing.getDescription(), 40));
        String desc = scanner.nextLine().trim();
        if (desc.isEmpty()) desc = existing.getDescription();

        System.out.printf("  Current Price [%.2f]: ", existing.getPrice());
        String priceStr = scanner.nextLine().trim();
        double price = priceStr.isEmpty() ? existing.getPrice() : Double.parseDouble(priceStr);

        System.out.printf("  Current Stock [%d]: ", existing.getStockQuantity());
        String stockStr = scanner.nextLine().trim();
        int stock = stockStr.isEmpty() ? existing.getStockQuantity() : Integer.parseInt(stockStr);

        existing.setName(name);
        existing.setDescription(desc);
        existing.setPrice(price);
        existing.setStockQuantity(stock);

        if (productService.updateProduct(existing)) {
            System.out.println("  ✔ Product updated successfully!");
        } else {
            System.out.println("  ✘ Failed to update product.");
        }
        System.out.println("  ──────────────────────────────────────────");
    }

    /**
     * Prompts admin to delete a product.
     */
    private void deleteProduct() {
        viewAllProducts();
        System.out.print("\n  Enter Product ID to delete: ");
        int productId = readInt();

        System.out.print("  Are you sure? (yes/no): ");
        String confirm = scanner.nextLine().trim();

        if ("yes".equalsIgnoreCase(confirm)) {
            if (productService.deleteProduct(productId)) {
                System.out.println("  ✔ Product deleted successfully!");
            } else {
                System.out.println("  ✘ Failed to delete product.");
            }
        } else {
            System.out.println("  Deletion cancelled.");
        }
    }

    /**
     * Displays all orders.
     */
    private void viewAllOrders() {
        List<Order> orders = orderService.getAllOrders();
        orderService.printOrderSummary(orders);
    }

    /**
     * Prompts admin to update an order's status.
     */
    private void updateOrderStatus() {
        viewAllOrders();
        System.out.print("\n  Enter Order ID to update: ");
        int orderId = readInt();
        System.out.print("  Enter new status (pending/confirmed/cancelled): ");
        String status = scanner.nextLine().trim();

        if (orderService.updateOrderStatus(orderId, status)) {
            System.out.println("  ✔ Order status updated!");
        } else {
            System.out.println("  ✘ Failed to update order status.");
        }
    }

    /**
     * Displays all registered users.
     */
    private void viewAllUsers() {
        List<User> users = userService.getAllUsers();

        if (users.isEmpty()) {
            System.out.println("\n  No users found.");
            return;
        }

        System.out.println("\n  ╔══════╦════════════════════════╦══════════════════════════╦══════════╗");
        System.out.println("  ║  ID  ║ Name                   ║ Email                    ║ Role     ║");
        System.out.println("  ╠══════╬════════════════════════╬══════════════════════════╬══════════╣");

        for (User u : users) {
            System.out.printf("  ║ %-4d ║ %-22s ║ %-24s ║ %-8s ║%n",
                    u.getUserId(),
                    truncate(u.getName(), 22),
                    truncate(u.getEmail(), 24),
                    u.getRole());
        }

        System.out.println("  ╚══════╩════════════════════════╩══════════════════════════╩══════════╝");
    }

    /**
     * Prints the admin menu options.
     */
    private void printMenu() {
        System.out.println("\n  ══════════════════════════════════════════");
        System.out.println("  ║           ADMIN DASHBOARD              ║");
        System.out.println("  ══════════════════════════════════════════");
        System.out.println("  ║  1. View All Products                  ║");
        System.out.println("  ║  2. Add New Product                    ║");
        System.out.println("  ║  3. Update Product                     ║");
        System.out.println("  ║  4. Delete Product                     ║");
        System.out.println("  ║  5. View All Orders                    ║");
        System.out.println("  ║  6. Update Order Status                ║");
        System.out.println("  ║  7. View All Users                     ║");
        System.out.println("  ║  8. Logout                             ║");
        System.out.println("  ══════════════════════════════════════════");
        System.out.printf("  [Admin: %s]%n", admin.getName());
        System.out.print("  Enter your choice: ");
    }

    private int readInt() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private double readDouble() {
        try {
            return Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private String truncate(String text, int maxLen) {
        if (text == null) return "";
        return text.length() <= maxLen ? text : text.substring(0, maxLen - 2) + "..";
    }
}
