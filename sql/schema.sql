-- Create database if not exists and use it
CREATE DATABASE IF NOT EXISTS ecommerce_db;
USE ecommerce_db;

-- Drop tables in reverse order of foreign key dependencies to avoid constraints violation
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS cart;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS users;

-- 1. Create users table
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role ENUM('customer', 'admin') NOT NULL DEFAULT 'customer',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Create products table
CREATE TABLE products (
    product_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    price DECIMAL(10, 2) NOT NULL,
    stock_quantity INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 3. Create cart table
CREATE TABLE cart (
    cart_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE
);

-- 4. Create orders table
CREATE TABLE orders (
    order_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL,
    status ENUM('pending', 'confirmed', 'cancelled') NOT NULL DEFAULT 'pending',
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 5. Create order_items table
CREATE TABLE order_items (
    item_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    price_at_purchase DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE RESTRICT
);

-- Insert 5 sample rows for users (1 admin, 4 customers)
INSERT INTO users (name, email, password, role) VALUES
('System Admin', 'admin@ecommerce.com', 'admin123', 'admin'),
('Alice Smith', 'alice@gmail.com', 'alice123', 'customer'),
('Bob Johnson', 'bob@gmail.com', 'bob123', 'customer'),
('Charlie Brown', 'charlie@gmail.com', 'charlie123', 'customer'),
('Diana Prince', 'diana@gmail.com', 'diana123', 'customer');

-- Insert 5 sample rows for products
INSERT INTO products (name, description, price, stock_quantity) VALUES
('Dell XPS 13 Laptop', '13.3-inch FHD Laptop with Intel Core i7, 16GB RAM, 512GB SSD', 999.99, 10),
('iPhone 15 Pro', 'Apple iPhone 15 Pro, 128GB, Natural Titanium', 1099.00, 15),
('Sony WH-1000XM5', 'Wireless Noise Canceling Overhead Headphones', 348.00, 25),
('Mechanical Keyboard', 'Keychron K2 Wireless Mechanical Keyboard with Gateron Brown Switches', 79.99, 50),
('UltraWide Monitor', 'LG 34-inch UltraWide IPS Monitor with HDR10', 399.99, 8);
