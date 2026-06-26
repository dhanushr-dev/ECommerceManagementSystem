package com.ecommerce.model;

/**
 * Model class representing a Cart Item in the e-commerce system.
 * Includes product name and price for display purposes (populated via JOIN).
 */
public class CartItem {

    private int cartId;
    private int userId;
    private int productId;
    private int quantity;
    private String productName;
    private double price;

    // No-arg constructor
    public CartItem() {
    }

    // Parameterized constructor
    public CartItem(int cartId, int userId, int productId, int quantity, String productName, double price) {
        this.cartId = cartId;
        this.userId = userId;
        this.productId = productId;
        this.quantity = quantity;
        this.productName = productName;
        this.price = price;
    }

    // Getters and Setters
    public int getCartId() {
        return cartId;
    }

    public void setCartId(int cartId) {
        this.cartId = cartId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    @Override
    public String toString() {
        return "CartItem{" +
                "cartId=" + cartId +
                ", productName='" + productName + '\'' +
                ", quantity=" + quantity +
                ", price=" + price +
                ", subtotal=" + (price * quantity) +
                '}';
    }
}
