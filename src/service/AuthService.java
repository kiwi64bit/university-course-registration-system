package service;

import model.User;
import model.Role;
import repository.CsvTable;
import service.exception.AuthenticationException;

import java.util.*;

public class AuthService {

    private final CsvTable usersTable;
    private User currentUser;

    // Constructor
    public AuthService(CsvTable usersTable) {
        this.usersTable = usersTable;
        currentUser = null;
    }

    public User login(String username, String password) {

        if (username == null || username.isBlank()) {
            throw new AuthenticationException("Username is required.");
        }

        if (password == null || password.isBlank()) {
            throw new AuthenticationException("Password is required.");
        }

        // Search for username
        List<Map<String, String>> foundUsers = usersTable.find(row -> username.equals(row.get("username")));

        // User does not exist
        if (foundUsers.isEmpty()) {
            currentUser = null;
            throw new AuthenticationException("Incorrect username '%s'.".formatted(username));
        }

        Map<String, String> foundUser = foundUsers.getFirst();

        // Check password
        if (!foundUser.get("password").equals(password)) {
            currentUser = null;
            throw new AuthenticationException("Incorrect password '%s'.".formatted(password));
        }

        // Convert Map to User
        User user = new User(
                foundUser.get("id"),
                foundUser.get("fullName"),
                foundUser.get("username"),
                foundUser.get("password"),
                Role.valueOf(foundUser.get("role"))
        );

        currentUser = user;
        return user;
    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean hasRole(Role role) {
        return currentUser != null && currentUser.role() == role;
    }
}