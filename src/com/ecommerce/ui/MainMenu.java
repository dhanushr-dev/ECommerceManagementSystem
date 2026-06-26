package com.ecommerce.ui;

import com.ecommerce.model.User;
import com.ecommerce.service.UserService;

import java.util.Scanner;

/**
 * Main menu console UI — the application's entry point menu.
 * Provides Register, Login, and Exit options.
 */
public class MainMenu {

    private final Scanner scanner = new Scanner(System.in);
    private final UserService userService = new UserService();

    /**
     * Starts the main menu loop.
     */
    public void start() {
        int choice;
        do {
            printMainMenu();
            choice = readInt();

            switch (choice) {
                case 1:
                    registerUser();
                    break;
                case 2:
                    loginUser();
                    break;
                case 3:
                    System.out.println("\n  ══════════════════════════════════════════");
                    System.out.println("   Thank you for using E-Commerce System!");
                    System.out.println("   Goodbye! 👋");
                    System.out.println("  ══════════════════════════════════════════\n");
                    break;
                default:
                    System.out.println("  [!] Invalid choice. Please enter 1, 2, or 3.");
            }
        } while (choice != 3);
    }

    /**
     * Handles user registration flow.
     */
    private void registerUser() {
        System.out.println("\n  ─────────────── REGISTER ───────────────");
        System.out.print("  Enter Name     : ");
        String name = scanner.nextLine().trim();
        System.out.print("  Enter Email    : ");
        String email = scanner.nextLine().trim();
        System.out.print("  Enter Password : ");
        String password = scanner.nextLine().trim();

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(password);
        user.setRole("customer");

        if (userService.register(user)) {
            System.out.println("  ✔ Registration successful! You can now login.");
        } else {
            System.out.println("  ✘ Registration failed.");
        }
        System.out.println("  ──────────────────────────────────────────");
    }

    /**
     * Handles user login flow and routes to the appropriate menu.
     */
    private void loginUser() {
        System.out.println("\n  ──────────────── LOGIN ─────────────────");
        System.out.print("  Enter Email    : ");
        String email = scanner.nextLine().trim();
        System.out.print("  Enter Password : ");
        String password = scanner.nextLine().trim();

        User user = userService.login(email, password);

        if (user != null) {
            System.out.println("  ✔ Welcome, " + user.getName() + "!");
            System.out.println("  ──────────────────────────────────────────");

            if ("admin".equalsIgnoreCase(user.getRole())) {
                new AdminMenu(user, scanner).start();
            } else {
                new UserMenu(user, scanner).start();
            }
        }
        System.out.println("  ──────────────────────────────────────────");
    }

    /**
     * Prints the main menu options.
     */
    private void printMainMenu() {
        System.out.println("\n  ══════════════════════════════════════════");
        System.out.println("  ║     E-COMMERCE MANAGEMENT SYSTEM      ║");
        System.out.println("  ══════════════════════════════════════════");
        System.out.println("  ║  1. Register                          ║");
        System.out.println("  ║  2. Login                             ║");
        System.out.println("  ║  3. Exit                              ║");
        System.out.println("  ══════════════════════════════════════════");
        System.out.print("  Enter your choice: ");
    }

    /**
     * Safely reads an integer from the scanner.
     */
    private int readInt() {
        try {
            int value = Integer.parseInt(scanner.nextLine().trim());
            return value;
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
