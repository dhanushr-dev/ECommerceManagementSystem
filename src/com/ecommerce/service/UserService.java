package com.ecommerce.service;

import com.ecommerce.dao.UserDAO;
import com.ecommerce.model.User;

import java.util.List;

/**
 * Service layer for User operations.
 * Provides validation logic before delegating to UserDAO.
 */
public class UserService {

    private final UserDAO userDAO = new UserDAO();

    /**
     * Registers a new user after validating email format and password.
     *
     * @param user the User to register
     * @return true if registration was successful
     */
    public boolean register(User user) {
        // Validate name
        if (user.getName() == null || user.getName().trim().isEmpty()) {
            System.out.println("  [!] Name cannot be empty.");
            return false;
        }

        // Validate email format (basic check)
        if (user.getEmail() == null || !user.getEmail().matches("^[\\w.-]+@[\\w.-]+\\.\\w{2,}$")) {
            System.out.println("  [!] Invalid email format. Example: user@example.com");
            return false;
        }

        // Validate password is not empty
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            System.out.println("  [!] Password cannot be empty.");
            return false;
        }

        // Set default role to customer if not specified
        if (user.getRole() == null || user.getRole().trim().isEmpty()) {
            user.setRole("customer");
        }

        return userDAO.registerUser(user);
    }

    /**
     * Attempts to log in a user with the given credentials.
     *
     * @param email    the user's email
     * @param password the user's password
     * @return User object if credentials match, null otherwise
     */
    public User login(String email, String password) {
        if (email == null || email.trim().isEmpty()) {
            System.out.println("  [!] Email cannot be empty.");
            return null;
        }
        if (password == null || password.trim().isEmpty()) {
            System.out.println("  [!] Password cannot be empty.");
            return null;
        }

        User user = userDAO.loginUser(email, password);
        if (user == null) {
            System.out.println("  [!] Invalid credentials. Please try again.");
        }
        return user;
    }

    /**
     * Gets a user by ID.
     */
    public User getUserById(int userId) {
        return userDAO.getUserById(userId);
    }

    /**
     * Gets all users (admin operation).
     */
    public List<User> getAllUsers() {
        return userDAO.getAllUsers();
    }

    /**
     * Deletes a user by ID.
     */
    public boolean deleteUser(int userId) {
        return userDAO.deleteUser(userId);
    }
}
