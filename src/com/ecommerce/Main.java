package com.ecommerce;

import com.ecommerce.ui.MainMenu;

/**
 * Main entry point for the E-Commerce Management System.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println();
        System.out.println();

        MainMenu mainMenu = new MainMenu();
        mainMenu.start();
    }
}
